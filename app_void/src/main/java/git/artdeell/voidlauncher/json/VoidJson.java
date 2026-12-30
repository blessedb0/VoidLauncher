package git.artdeell.voidlauncher.json;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import git.artdeell.voidlauncher.io.VoidFileIO;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Map;

import git.artdeell.mojo.utils.maven.MavenName;
import git.artdeell.mojo.utils.maven.MavenNameAdapter;

/** VOID-owned Gson configuration shared by Minecraft metadata and launcher data. */
public final class VoidJson {
    public static final Gson GSON = new GsonBuilder()
            .registerTypeAdapter(MavenName.class, new MavenNameAdapter())
            .setPrettyPrinting()
            .create();


    public static <T> T readFromStream(InputStream input, Class<T> type) throws IOException {
        return GSON.fromJson(VoidFileIO.read(input), type);
    }

    public static <T> T readFromFile(File file, Class<T> type) throws IOException {
        return GSON.fromJson(VoidFileIO.read(file), type);
    }

    public static void writeToFile(File file, Object value) throws IOException {
        VoidFileIO.write(file, GSON.toJson(value));
    }

    public static List<String> insertJSONValueList(List<String> arguments,
                                                    Map<String, String> values) {
        for (int i = 0; i < arguments.size(); i++) {
            arguments.set(i, insertSingleJSONValue(arguments.get(i), values));
        }
        return arguments;
    }

    public static String insertSingleJSONValue(String value, Map<String, String> values) {
        String result = value;
        for (Map.Entry<String, String> entry : values.entrySet()) {
            result = result.replace("\u0024{" + entry.getKey() + "}",
                    entry.getValue() == null ? "" : entry.getValue());
        }
        return result;
    }

    private VoidJson() {
    }
}
