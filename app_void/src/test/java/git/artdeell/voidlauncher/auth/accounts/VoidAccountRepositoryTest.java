package git.artdeell.voidlauncher.auth.accounts;

import git.artdeell.voidlauncher.auth.AuthType;
import git.artdeell.voidlauncher.testing.TestSharedPreferences;

import org.junit.Test;

import java.io.File;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

public class VoidAccountRepositoryTest {
    @Test
    public void createsPersistsAndSelectsAccountUsingExistingStorageContract() throws Exception {
        File root = temporaryDirectory("void-accounts");
        File accounts = new File(root, "accounts");
        File cache = new File(root, "cache");
        TestSharedPreferences preferences = new TestSharedPreferences();
        VoidAccountRepository repository = new VoidAccountRepository(accounts, cache, preferences);

        Account created = repository.create(account -> {
            account.username = "VoidPlayer";
            account.authType = AuthType.MICROSOFT;
            account.accessToken = "access-token";
            account.refreshToken = "refresh-token";
        });
        repository.setCurrent(created);

        VoidAccountRepository.Snapshot snapshot = repository.load();
        assertEquals(1, snapshot.accounts.size());
        assertEquals(0, snapshot.selectionIndex);
        assertEquals("VoidPlayer", snapshot.accounts.get(0).username);
        assertEquals(AuthType.MICROSOFT, repository.getCurrent().authType);

        File[] files = accounts.listFiles();
        assertNotNull(files);
        assertEquals(1, files.length);
        String json = new String(Files.readAllBytes(files[0].toPath()), StandardCharsets.UTF_8);
        assertFalse(json.contains("mSaveLocation"));
        assertFalse(json.contains("mRepository"));
    }

    @Test
    public void normalizesLegacyAccountJsonAndHonorsExistingSelectedAccountKey() throws Exception {
        File root = temporaryDirectory("void-legacy-accounts");
        File accounts = new File(root, "accounts");
        assertEquals(true, accounts.mkdirs());
        File legacy = new File(accounts, "legacy-profile");
        String json = "{\"username\":\"LegacyPlayer\",\"accessToken\":\"legacy-token\","
                + "\"refreshToken\":\"legacy-refresh\",\"isMicrosoft\":true}";
        try (FileOutputStream output = new FileOutputStream(legacy)) {
            output.write(json.getBytes(StandardCharsets.UTF_8));
        }

        TestSharedPreferences preferences = new TestSharedPreferences();
        preferences.edit().putString("selected_account_file", "legacy-profile").commit();
        VoidAccountRepository repository = new VoidAccountRepository(
                accounts, new File(root, "cache"), preferences);

        VoidAccountRepository.Snapshot snapshot = repository.load();
        assertEquals(1, snapshot.accounts.size());
        assertEquals(0, snapshot.selectionIndex);
        Account account = snapshot.accounts.get(0);
        assertEquals("LegacyPlayer", account.username);
        assertEquals("00000000-0000-0000-0000-000000000000", account.profileId);
        assertEquals(AuthType.MICROSOFT, account.authType);
    }

    @Test
    public void deletingSelectedAccountRemovesFileAndSelection() throws Exception {
        File root = temporaryDirectory("void-delete-account");
        TestSharedPreferences preferences = new TestSharedPreferences();
        VoidAccountRepository repository = new VoidAccountRepository(
                new File(root, "accounts"), new File(root, "cache"), preferences);
        Account account = repository.create(value -> value.username = "DeleteMe");
        repository.setCurrent(account);

        repository.delete(account);

        assertNull(repository.getCurrent());
        assertEquals(0, repository.load().accounts.size());
        assertFalse(preferences.contains("selected_account_file"));
    }

    @Test
    public void rejectsOversizedAccountJsonWithoutParsingIt() throws Exception {
        File root = temporaryDirectory("void-large-account");
        File accounts = new File(root, "accounts");
        assertEquals(true, accounts.mkdirs());
        File interruptedWrite = new File(accounts, ".void-account-interrupted.tmp");
        try (FileOutputStream output = new FileOutputStream(interruptedWrite)) {
            output.write("{\\"username\\":\\"Incomplete\\"}".getBytes(StandardCharsets.UTF_8));
        }
        File oversized = new File(accounts, "oversized-profile");
        byte[] chunk = new byte[8192];
        java.util.Arrays.fill(chunk, (byte) ' ');
        try (FileOutputStream output = new FileOutputStream(oversized)) {
            for (int i = 0; i < 129; i++) output.write(chunk);
        }

        VoidAccountRepository repository = new VoidAccountRepository(
                accounts, new File(root, "cache"), new TestSharedPreferences());
        assertEquals(0, repository.load().accounts.size());
    }

    @Test
    public void atomicallyReplacesAccountJsonWithoutLeavingTemporaryFiles() throws Exception {
        File root = temporaryDirectory("void-atomic-account");
        File accounts = new File(root, "accounts");
        VoidAccountRepository repository = new VoidAccountRepository(
                accounts, new File(root, "cache"), new TestSharedPreferences());
        Account account = repository.create(value -> value.username = "Before");
        account.username = "After";
        account.save();

        assertEquals("After", repository.load().accounts.get(0).username);
        File[] files = accounts.listFiles();
        assertNotNull(files);
        assertEquals(1, files.length);
        assertFalse(files[0].getName().startsWith(".void-account-"));
    }

    @Test
    public void refusesAccountFilesOutsideItsStorageDirectory() throws Exception {
        File root = temporaryDirectory("void-account-boundary");
        File accounts = new File(root, "accounts");
        File outside = new File(root, "outside-account");
        try (FileOutputStream output = new FileOutputStream(outside)) {
            output.write("{\\"username\\":\\"Outside\\"}".getBytes(StandardCharsets.UTF_8));
        }
        VoidAccountRepository repository = new VoidAccountRepository(
                accounts, new File(root, "cache"), new TestSharedPreferences());
        Account foreign = new Account();
        foreign.mSaveLocation = outside;

        try {
            repository.setCurrent(foreign);
            throw new AssertionError("Expected foreign account rejection");
        } catch (IllegalArgumentException expected) {
            // Expected: an account from another storage root cannot become selected.
        }
        repository.delete(foreign);
        assertEquals(true, outside.isFile());
    }

    private static File temporaryDirectory(String prefix) throws Exception {
        File directory = File.createTempFile(prefix, ".tmp");
        if (!directory.delete() || !directory.mkdir()) {
            throw new java.io.IOException("Unable to create temporary test directory");
        }
        return directory;
    }
}
