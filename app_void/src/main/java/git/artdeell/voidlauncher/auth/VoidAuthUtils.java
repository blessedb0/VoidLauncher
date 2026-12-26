package git.artdeell.voidlauncher.auth;

import android.os.Handler;
import android.os.Looper;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

/** Shared transport helpers for the VOID authentication subsystem. */
public final class VoidAuthUtils {
    public static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private VoidAuthUtils() {}

    /** Reads a UTF-8 response body and closes the supplied stream. */
    public static String read(InputStream input) throws IOException {
        if (input == null) throw new IOException("Response stream is unavailable");
        StringBuilder result = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(input, StandardCharsets.UTF_8))) {
            char[] buffer = new char[4096];
            int count;
            while ((count = reader.read(buffer)) != -1) result.append(buffer, 0, count);
        }
        return result.toString();
    }

    public static void runOnUiThread(Runnable runnable) {
        if (runnable == null) return;
        if (Looper.myLooper() == Looper.getMainLooper()) runnable.run();
        else new Handler(Looper.getMainLooper()).post(runnable);
    }
}
