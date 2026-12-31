package git.artdeell.voidlauncher.minecraft.options;

import android.os.Build;
import android.os.FileObserver;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import git.artdeell.voidlauncher.VoidAppInfo;
import git.artdeell.voidlauncher.io.VoidFileIO;

import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;
import java.io.FileInputStream;
import java.nio.charset.StandardCharsets;
import java.io.IOException;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** VOID-owned parser, writer and change observer for Minecraft options.txt. */
public final class VoidMinecraftOptions {
    private static final String OPTIONS_FILE_NAME = "options.txt";
    private static final int OBSERVED_EVENTS = FileObserver.MODIFY
            | FileObserver.CLOSE_WRITE | FileObserver.MOVED_TO
            | FileObserver.CREATE | FileObserver.DELETE;
    private static final Map<String, String> VALUES = new LinkedHashMap<>();
    private static final ArrayList<WeakReference<MCOptionListener>> LISTENERS = new ArrayList<>();
    private static FileObserver fileObserver;
    private static File optionDirectory;
    private static File observedFile;

    private VoidMinecraftOptions() {
    }

    public static synchronized void load(@NonNull File gameDirectory) {
        optionDirectory = gameDirectory;
        File optionFile = new File(gameDirectory, OPTIONS_FILE_NAME);
        if (!optionFile.isFile()) {
            try {
                VoidFileIO.write(optionFile, "");
            } catch (IOException exception) {
                Log.w(VoidAppInfo.APP_NAME, "Unable to create options.txt", exception);
            }
        }

        if (fileObserver == null || !optionFile.equals(getObservedFile())) {
            stopObserver();
            setupFileObserver(optionFile);
        }

        VALUES.clear();
        if (!optionFile.isFile()) return;
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(
                new FileInputStream(optionFile), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                int separator = line.indexOf(':');
                if (separator <= 0) {
                    Log.w(VoidAppInfo.APP_NAME, "Skipping malformed options line: " + line);
                    continue;
                }
                VALUES.put(line.substring(0, separator), line.substring(separator + 1));
            }
        } catch (IOException exception) {
            Log.w(VoidAppInfo.APP_NAME, "Unable to load options.txt", exception);
        }
    }

    public static synchronized void set(String key, String value) {
        if (key != null && value != null) VALUES.put(key, value);
    }

    public static synchronized void set(String key, List<String> values) {
        if (key != null && values != null) VALUES.put(key, values.toString());
    }

    public static synchronized String get(String key) {
        return VALUES.get(key);
    }

    public static List<String> parseListValue(String value) {
        if (value == null) return new ArrayList<>();
        String contents = value.replace("[", "").replace("]", "");
        if (contents.isEmpty()) return new ArrayList<>();
        return Arrays.asList(contents.split(","));
    }

    public static synchronized List<String> getAsList(String key) {
        return parseListValue(VALUES.get(key));
    }

    public static synchronized void save() {
        if (optionDirectory == null) return;
        StringBuilder output = new StringBuilder();
        for (Map.Entry<String, String> entry : VALUES.entrySet()) {
            output.append(entry.getKey()).append(':').append(entry.getValue()).append('\n');
        }

        stopObserver();
        try {
            VoidFileIO.write(new File(optionDirectory, OPTIONS_FILE_NAME), output.toString());
        } catch (IOException exception) {
            Log.w(VoidAppInfo.APP_NAME, "Unable to save options.txt", exception);
        } finally {
            setupFileObserver(new File(optionDirectory, "options.txt"));
        }
    }

    public static int getMcScale(int windowWidth, int windowHeight) {
        String value = get("guiScale");
        int configuredScale;
        try {
            configuredScale = value == null ? 0 : Integer.parseInt(value);
        } catch (NumberFormatException exception) {
            configuredScale = 0;
        }
        int maximumScale = Math.max(Math.min(windowWidth / 320, windowHeight / 240), 1);
        return configuredScale == 0 || maximumScale < configuredScale
                ? maximumScale : configuredScale;
    }

    public static synchronized void addListener(MCOptionListener listener) {
        if (listener != null) LISTENERS.add(new WeakReference<>(listener));
    }

    public static synchronized void removeListener(MCOptionListener listener) {
        java.util.Iterator<WeakReference<MCOptionListener>> iterator = LISTENERS.iterator();
        while (iterator.hasNext()) {
            MCOptionListener current = iterator.next().get();
            if (current == null || current == listener) iterator.remove();
        }
    }

    public static void notifyListeners() {
        List<MCOptionListener> snapshot = new ArrayList<>();
        synchronized (VoidMinecraftOptions.class) {
            java.util.Iterator<WeakReference<MCOptionListener>> iterator = LISTENERS.iterator();
            while (iterator.hasNext()) {
                MCOptionListener listener = iterator.next().get();
                if (listener == null) iterator.remove();
                else snapshot.add(listener);
            }
        }
        for (MCOptionListener listener : snapshot) listener.onOptionChanged();
    }

    private static File getObservedFile() {
        return observedFile;
    }

    private static void stopObserver() {
        if (fileObserver != null) {
            fileObserver.stopWatching();
            fileObserver = null;
            observedFile = null;
        }
    }

    static boolean shouldReloadForFileEvent(String path) {
        return OPTIONS_FILE_NAME.equals(path);
    }

    private static void setupFileObserver(File optionFile) {
        if (optionFile == null) return;
        File parent = optionFile.getParentFile();
        if (parent == null || !parent.isDirectory()) return;

        FileObserver observer;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            observer = new FileObserver(parent, OBSERVED_EVENTS) {
                @Override
                public void onEvent(int event, @Nullable String path) {
                    if (!shouldReloadForFileEvent(path)) return;
                    File directory;
                    synchronized (VoidMinecraftOptions.class) {
                        directory = optionDirectory;
                    }
                    if (directory != null) {
                        load(directory);
                        notifyListeners();
                    }
                }
            };
        } else {
            observer = new FileObserver(parent.getAbsolutePath(), OBSERVED_EVENTS) {
                @Override
                public void onEvent(int event, @Nullable String path) {
                    if (!shouldReloadForFileEvent(path)) return;
                    File directory;
                    synchronized (VoidMinecraftOptions.class) {
                        directory = optionDirectory;
                    }
                    if (directory != null) {
                        load(directory);
                        notifyListeners();
                    }
                }
            };
        }
        fileObserver = observer;
        observedFile = optionFile;
        observer.startWatching();
    }

    public interface MCOptionListener {
        void onOptionChanged();
    }
}
