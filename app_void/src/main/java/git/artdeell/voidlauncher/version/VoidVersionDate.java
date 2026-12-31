package git.artdeell.voidlauncher.version;

import git.artdeell.mojo.JVersionList;

import java.io.File;
import java.io.IOException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.Locale;

/** VOID-owned release-date parsing and original-version date resolution. */
public final class VoidVersionDate {
    private VoidVersionDate() {
    }

    public static Date parseReleaseDate(String releaseTime) throws ParseException {
        if (releaseTime == null) return null;
        int timeSeparator = releaseTime.indexOf('T');
        String date = timeSeparator < 0 ? releaseTime : releaseTime.substring(0, timeSeparator);
        return new SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH).parse(date);
    }

    /** Month is zero-based to preserve the launcher's existing compatibility thresholds. */
    public static boolean dateBefore(Date date, int year, int month, int dayOfMonth) {
        if (date == null) return false;
        return date.before(new Date(new GregorianCalendar(year, month, dayOfMonth)
                .getTimeInMillis()));
    }

    public static Date getOriginalReleaseDate(File gameDirectory,
                                              VoidMinecraftVersion gameVersion)
            throws ParseException, IOException {
        if (gameVersion == null) return null;
        String originalVersionId = gameVersion.inheritsFrom;
        if (originalVersionId == null || originalVersionId.trim().isEmpty()) {
            originalVersionId = gameVersion.id;
        }
        if (originalVersionId == null || originalVersionId.trim().isEmpty()) return null;
        VoidMinecraftVersion originalVersion =
                VoidVersionInfoResolver.loadVoid(gameDirectory, originalVersionId, true);
        return parseReleaseDate(originalVersion.releaseTime);
    }

    public static Date getOriginalReleaseDate(File gameDirectory,
                                              JVersionList.Version gameVersion)
            throws ParseException, IOException {
        if (gameVersion == null) return null;
        String originalVersionId = gameVersion.inheritsFrom;
        if (originalVersionId == null || originalVersionId.trim().isEmpty()) {
            originalVersionId = gameVersion.id;
        }
        if (originalVersionId == null || originalVersionId.trim().isEmpty()) return null;
        JVersionList.Version originalVersion =
                VoidVersionInfoResolver.load(gameDirectory, originalVersionId, true);
        return parseReleaseDate(originalVersion.releaseTime);
    }
}
