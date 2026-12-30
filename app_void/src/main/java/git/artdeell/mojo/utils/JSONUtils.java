package git.artdeell.mojo.utils;

import git.artdeell.voidlauncher.json.VoidJson;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Map;

/** @deprecated Use the VOID-owned JSON utility. */
@Deprecated
public final class JSONUtils {
    private JSONUtils() {
    }

    public static List<String> insertJSONValueList(List<String> args,
                                                    Map<String, String> keyValueMap) {
        return VoidJson.insertJSONValueList(args, keyValueMap);
    }

    public static String insertSingleJSONValue(String value, Map<String, String> keyValueMap) {
        return VoidJson.insertSingleJSONValue(value, keyValueMap);
    }

    public static <T> T readFromStream(InputStream file, Class<T> clazs) throws IOException {
        return VoidJson.readFromStream(file, clazs);
    }

    public static void writeToFile(File file, Object target) throws IOException {
        VoidJson.writeToFile(file, target);
    }

    public static <T> T readFromFile(File file, Class<T> clazs) throws IOException {
        return VoidJson.readFromFile(file, clazs);
    }
}
