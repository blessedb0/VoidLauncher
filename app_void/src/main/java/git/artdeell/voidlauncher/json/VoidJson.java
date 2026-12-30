package git.artdeell.voidlauncher.json;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import git.artdeell.mojo.utils.maven.MavenName;
import git.artdeell.mojo.utils.maven.MavenNameAdapter;

/** VOID-owned Gson configuration shared by Minecraft metadata and launcher data. */
public final class VoidJson {
    public static final Gson GSON = new GsonBuilder()
            .registerTypeAdapter(MavenName.class, new MavenNameAdapter())
            .setPrettyPrinting()
            .create();

    private VoidJson() {
    }
}
