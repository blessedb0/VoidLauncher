package git.artdeell.voidlauncher.auth.accounts;

import android.content.SharedPreferences;
import android.util.Log;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import git.artdeell.voidlauncher.auth.AuthType;

import java.io.File;
import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

/**
 * VOID-owned persistence boundary for player accounts.
 *
 * The account JSON schema, storage directory and selected-account preference
 * key are intentionally unchanged for existing installations.
 */
public final class VoidAccountRepository {
    private static final String SELECTED_ACCOUNT_KEY = "selected_account_file";
    private static final String EMPTY_PROFILE_ID = "00000000-0000-0000-0000-000000000000";
    private static final int MAX_ACCOUNT_JSON_CHARS = 1024 * 1024;

    private final File accountsDirectory;
    private final File cacheDirectory;
    private final SharedPreferences preferences;
    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();

    public VoidAccountRepository(File accountsDirectory, File cacheDirectory,
                                 SharedPreferences preferences) {
        if (accountsDirectory == null) throw new IllegalArgumentException("accountsDirectory == null");
        if (cacheDirectory == null) throw new IllegalArgumentException("cacheDirectory == null");
        if (preferences == null) throw new IllegalArgumentException("preferences == null");
        this.accountsDirectory = accountsDirectory;
        this.cacheDirectory = cacheDirectory;
        this.preferences = preferences;
    }

    public synchronized Snapshot load() throws IOException {
        ensureDirectory();
        File[] files = accountsDirectory.listFiles();
        if (files == null) throw new IOException("Failed to enumerate account directory");

        String selectedName = preferences.getString(SELECTED_ACCOUNT_KEY, "");
        ArrayList<Account> result = new ArrayList<>(files.length);
        int selectedIndex = 0;
        for (File file : files) {
            if (!file.isFile() || file.getName().startsWith(".void-account-")) continue;
            Account account = readAccount(file);
            if (account == null) continue;
            result.add(account);
            if (file.getName().equals(selectedName)) selectedIndex = result.size() - 1;
        }
        result.trimToSize();
        return new Snapshot(Collections.unmodifiableList(result), selectedIndex);
    }

    public synchronized Account getCurrent() {
        String selectedName = preferences.getString(SELECTED_ACCOUNT_KEY, "");
        if (selectedName == null || selectedName.isEmpty()) return null;
        File selectedFile = new File(accountsDirectory, selectedName);
        return isOwnedAccountFile(selectedFile) && selectedFile.isFile()
                ? readAccount(selectedFile) : null;
    }

    public synchronized Account create(Setter setter) throws IOException {
        if (setter == null) throw new IllegalArgumentException("setter == null");
        ensureDirectory();
        Account account = new Account();
        File destination;
        do {
            destination = new File(accountsDirectory, UUID.randomUUID().toString());
        } while (destination.exists());
        attach(account, destination);
        // Attach storage before applying the setter: provider login setters may
        // refresh the skin cache as part of populating the account.
        setter.writeAccount(account);
        save(account);
        return account;
    }

    public synchronized void setCurrent(Account account) {
        if (account == null || account.mSaveLocation == null
                || !isOwnedAccountFile(account.mSaveLocation) || !account.mSaveLocation.isFile()) {
            throw new IllegalArgumentException("Account must belong to this repository");
        }
        preferences.edit().putString(SELECTED_ACCOUNT_KEY, account.mSaveLocation.getName()).apply();
    }

    public synchronized void delete(Account account) {
        if (account == null || account.mSaveLocation == null
                || !isOwnedAccountFile(account.mSaveLocation)) return;
        String fileName = account.mSaveLocation.getName();
        if (fileName.equals(preferences.getString(SELECTED_ACCOUNT_KEY, ""))) {
            preferences.edit().remove(SELECTED_ACCOUNT_KEY).apply();
        }
        if (account.mSaveLocation.exists() && !account.mSaveLocation.delete()) {
            logWarning("Unable to delete account " + fileName);
        }
    }

    synchronized void save(Account account) throws IOException {
        if (account == null || account.mSaveLocation == null) {
            throw new IllegalStateException("Not supposed to save ephemeral account");
        }
        ensureDirectory();
        if (!isOwnedAccountFile(account.mSaveLocation)) {
            throw new IOException("Account file is outside the repository directory");
        }
        if (account.mSaveLocation.isDirectory()) {
            throw new IOException("Account file destination is a directory");
        }

        File temporary = File.createTempFile(".void-account-", ".tmp", accountsDirectory);
        boolean published = false;
        try {
            try (FileOutputStream output = new FileOutputStream(temporary);
                 OutputStreamWriter writer = new OutputStreamWriter(output, StandardCharsets.UTF_8)) {
                gson.toJson(account, writer);
                writer.flush();
                output.getFD().sync();
            }
            // Both files are in the same directory, so Android's filesystem rename
            // publishes the complete JSON atomically instead of truncating a live file.
            if (!temporary.renameTo(account.mSaveLocation)) {
                throw new IOException("Unable to atomically publish account data");
            }
            published = true;
        } finally {
            if (!published && temporary.exists() && !temporary.delete()) {
                logWarning("Unable to remove temporary account file");
            }
        }
    }

    synchronized Account reload(Account account) {
        if (account == null || account.mSaveLocation == null
                || !isOwnedAccountFile(account.mSaveLocation)) return null;
        return readAccount(account.mSaveLocation);
    }

    File skinFaceFile(Account account) {
        return new File(cacheDirectory,
                "skin-face-" + account.profileId + "-" + account.authType.name() + ".webp");
    }

    private boolean isOwnedAccountFile(File file) {
        if (file == null) return false;
        try {
            File parent = file.getCanonicalFile().getParentFile();
            return parent != null && parent.equals(accountsDirectory.getCanonicalFile());
        } catch (IOException exception) {
            logWarning("Unable to validate account storage path", exception);
            return false;
        }
    }

    private void ensureDirectory() throws IOException {
        if (!accountsDirectory.isDirectory()
                && !accountsDirectory.mkdirs()
                && !accountsDirectory.isDirectory()) {
            throw new IOException("Unable to create account directory: " + accountsDirectory);
        }
    }

    private Account readAccount(File source) {
        if (!isOwnedAccountFile(source)) return null;
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(
                new FileInputStream(source), StandardCharsets.UTF_8))) {
            StringBuilder jsonText = new StringBuilder();
            char[] buffer = new char[4096];
            int count;
            while ((count = reader.read(buffer)) != -1) {
                if (jsonText.length() > MAX_ACCOUNT_JSON_CHARS - count) {
                    throw new IOException("Account JSON exceeds the size limit");
                }
                jsonText.append(buffer, 0, count);
            }

            JsonElement parsed = new JsonParser().parse(jsonText.toString());
            if (parsed == null || !parsed.isJsonObject()) return null;
            JsonObject object = parsed.getAsJsonObject();
            Account account = gson.fromJson(object, Account.class);
            if (account == null) return null;

            // Older account files may only contain isMicrosoft. Gson preserves
            // field initializers for omitted properties, so infer authType
            // explicitly only when the serialized key is absent or null.
            if (!object.has("authType") || object.get("authType").isJsonNull()) {
                account.authType = account.isMicrosoft ? AuthType.MICROSOFT : AuthType.LOCAL;
            }
            attach(account, source);
            normalize(account);
            return account;
        } catch (IOException | JsonParseException | IllegalStateException exception) {
            logWarning("Failed to load account " + source.getName(), exception);
            return null;
        }
    }

    private static void logWarning(String message) {
        try {
            Log.w("VoidAccountRepository", message);
        } catch (RuntimeException ignored) {
            // Android's android.util.Log methods are stubs in plain JVM unit tests.
        }
    }

    private static void logWarning(String message, Throwable error) {
        try {
            Log.w("VoidAccountRepository", message, error);
        } catch (RuntimeException ignored) {
            // Preserve repository error handling when running without Android.
        }
    }

    private void attach(Account account, File location) {
        account.mSaveLocation = location;
        account.mRepository = this;
    }

    private static void normalize(Account account) {
        if (account.accessToken == null) account.accessToken = "0";
        if (account.profileId == null) account.profileId = EMPTY_PROFILE_ID;
        if (account.username == null) account.username = "0";
        if (account.refreshToken == null) account.refreshToken = "0";
        if (account.authType == null) {
            account.authType = account.isMicrosoft ? AuthType.MICROSOFT : AuthType.LOCAL;
        }
    }

    public static final class Snapshot {
        public final List<Account> accounts;
        public final int selectionIndex;

        private Snapshot(List<Account> accounts, int selectionIndex) {
            this.accounts = accounts;
            this.selectionIndex = selectionIndex;
        }
    }

    public interface Setter {
        void writeAccount(Account account) throws IOException;
    }
}
