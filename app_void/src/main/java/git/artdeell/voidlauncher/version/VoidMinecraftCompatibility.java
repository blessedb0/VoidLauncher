package git.artdeell.voidlauncher.version;

import android.util.Log;

import git.artdeell.mojo.JVersionList;
import git.artdeell.voidlauncher.state.VoidExtraKeys;
import git.artdeell.voidlauncher.state.VoidExtraStore;

import java.io.File;
import java.io.IOException;
import java.text.ParseException;
import java.util.Date;

/** VOID-owned version-specific compatibility decisions that affect the legacy OpenGL selector. */
public final class VoidMinecraftCompatibility {
    private VoidMinecraftCompatibility() {
    }

    public static void selectOpenGlVersion(File gameDirectory,
                                           JVersionList.Version version) {
        String creationTime = version == null ? null : version.time;
        if (creationTime == null || creationTime.trim().isEmpty()) {
            VoidExtraStore.setValue(VoidExtraKeys.OPEN_GL_VERSION, "2");
            return;
        }

        try {
            Date creationDate = VoidVersionDate.parseReleaseDate(creationTime);
            if (creationDate == null) {
                Log.e("GL_SELECT", "Failed to parse version date");
                VoidExtraStore.setValue(VoidExtraKeys.OPEN_GL_VERSION, "2");
                return;
            }
            String openGlVersion = VoidVersionDate.dateBefore(
                    creationDate, 2011, 6, 8) ? "1" : "2";
            Log.i("GL_SELECT", openGlVersion);
            VoidExtraStore.setValue(VoidExtraKeys.OPEN_GL_VERSION, openGlVersion);
        } catch (ParseException exception) {
            Log.e("GL_SELECT", exception.toString());
            VoidExtraStore.setValue(VoidExtraKeys.OPEN_GL_VERSION, "2");
        }
    }
}
