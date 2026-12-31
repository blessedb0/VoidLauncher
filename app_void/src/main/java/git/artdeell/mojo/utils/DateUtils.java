package git.artdeell.mojo.utils;

import androidx.annotation.NonNull;

import git.artdeell.mojo.JVersionList;
import git.artdeell.voidlauncher.VoidApplication;
import git.artdeell.voidlauncher.storage.VoidRuntimePaths;
import git.artdeell.voidlauncher.version.VoidVersionDate;
import git.artdeell.voidlauncher.version.VoidVersionInfoResolver;
import git.artdeell.voidlauncher.version.VoidMinecraftVersion;

import java.io.IOException;
import java.text.ParseException;
import java.util.Date;

/** @deprecated Use the VOID-owned Minecraft release date utilities. */
@Deprecated
public final class DateUtils {
    private DateUtils() {
    }

    public static Date parseReleaseDate(String releaseTime) throws ParseException {
        return VoidVersionDate.parseReleaseDate(releaseTime);
    }

    public static boolean dateBefore(@NonNull Date date, int year, int month, int dayOfMonth) {
        return VoidVersionDate.dateBefore(date, year, month, dayOfMonth);
    }

    public static Date getOriginalReleaseDate(JVersionList.Version gameVersion)
            throws ParseException {
        if (gameVersion == null) return null;
        String originalVersionId = gameVersion.inheritsFrom;
        if (originalVersionId == null || originalVersionId.trim().isEmpty()) {
            originalVersionId = gameVersion.id;
        }
        if (originalVersionId == null || originalVersionId.trim().isEmpty()) return null;
        try {
            VoidMinecraftVersion originalVersion = VoidVersionInfoResolver.loadVoid(
                    VoidRuntimePaths.getGameDirectory(VoidApplication.getInstance()),
                    originalVersionId, true);
            return VoidVersionDate.parseReleaseDate(originalVersion.releaseTime);
        } catch (IOException exception) {
            ParseException wrapped = new ParseException(
                    "Unable to resolve original Minecraft version metadata", 0);
            wrapped.initCause(exception);
            throw wrapped;
        }
    }
}
