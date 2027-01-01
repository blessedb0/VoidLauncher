package git.artdeell.voidlauncher.minecraft;

import git.artdeell.mojo.value.ExtractSettings;
import git.artdeell.voidlauncher.VoidArchitecture;
import git.artdeell.voidlauncher.io.VoidFileIO;
import git.artdeell.voidlauncher.preferences.VoidLauncherPreferences;
import git.artdeell.voidlauncher.storage.VoidRuntimePaths;

import android.content.Context;

import java.io.File;
import java.io.FileInputStream;
import java.io.FilterInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashSet;
import java.util.Set;
import java.util.zip.CRC32;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

/** VOID-owned extraction and collision policy for Minecraft native libraries. */
public final class VoidNativeLibraryExtractor {
    private final File destinationDirectory;
    private final String aarLibraryLocation;
    private final Set<String> protectedLibraries;

    public VoidNativeLibraryExtractor(Context context, File destinationDirectory) {
        if (context == null || destinationDirectory == null) {
            throw new IllegalArgumentException("context and destinationDirectory are required");
        }
        this.destinationDirectory = destinationDirectory;
        this.aarLibraryLocation = "jni/" + getAarArchitectureName() + "/";
        this.protectedLibraries = createProtectedLibrarySet(
                VoidRuntimePaths.getNativeLibraryDirectory(context));
    }

    private static Set<String> createProtectedLibrarySet(File nativeLibraryDirectory) {
        Set<String> protectedFiles = new HashSet<>();
        if (nativeLibraryDirectory == null || !nativeLibraryDirectory.isDirectory()
                || !nativeLibraryDirectory.canRead()) {
            throw new IllegalStateException("Native library directory is unavailable");
        }
        File[] includedLibraries = nativeLibraryDirectory.listFiles();
        if (includedLibraries == null) {
            throw new IllegalStateException("Unable to enumerate native libraries safely");
        }
        for (File library : includedLibraries) {
            String name = library.getName();
            // The integrated JNA dispatch library may be older than the game dependency.
            if (!"libjnidispatch.so".equals(name)) protectedFiles.add(name);
        }
        return protectedFiles;
    }

    private static String getAarArchitectureName() {
        switch (VoidArchitecture.getDeviceArchitecture()) {
            case VoidArchitecture.ARCH_ARM:
                return "armeabi-v7a";
            case VoidArchitecture.ARCH_ARM64:
                return "arm64-v8a";
            case VoidArchitecture.ARCH_X86:
                return "x86";
            case VoidArchitecture.ARCH_X86_64:
                return "x86_64";
            default:
                throw new IllegalStateException(
                        "Unknown CPU architecture: " + VoidArchitecture.getDeviceArchitecture());
        }
    }

    public void extractFromAar(File source) throws IOException {
        extract(source, name -> name.startsWith(aarLibraryLocation));
    }

    public void extractMoJson(File source, ExtractSettings settings) throws IOException {
        extract(source, name -> {
            if (settings == null || settings.exclude == null) return true;
            for (String exclude : settings.exclude) {
                if (name.startsWith(exclude)) return false;
            }
            return true;
        });
    }

    private void extract(File source, ExtractFilter filter) throws IOException {
        if (source == null || !source.isFile()) throw new IOException("Native archive is missing");
        git.artdeell.voidlauncher.io.VoidFiles.ensureDirectory(destinationDirectory);
        byte[] buffer = new byte[8192];
        try (FileInputStream fileInput = new FileInputStream(source);
             ZipInputStream zipInput = new ZipInputStream(fileInput)) {
            NonClosingInputStream entryStream = new NonClosingInputStream(zipInput);
            ZipEntry entry;
            while ((entry = zipInput.getNextEntry()) != null) {
                String archivePath = entry.getName();
                if (entry.isDirectory() || !filter.shouldExtract(archivePath)) continue;
                String fileName = new File(archivePath).getName();
                if (fileName.isEmpty() || protectedLibraries.contains(fileName)) continue;
                processEntry(entryStream, entry, new File(destinationDirectory, fileName), buffer);
                zipInput.closeEntry();
            }
        }
    }

    private static long fileCrc32(File target, byte[] buffer) throws IOException {
        CRC32 crc32 = new CRC32();
        try (FileInputStream input = new FileInputStream(target)) {
            int length;
            while ((length = input.read(buffer)) != -1) crc32.update(buffer, 0, length);
        }
        return crc32.getValue();
    }

    static boolean isExistingEntryValid(File destination, long expectedSize,
                                         long expectedCrc, boolean rapidStart,
                                         byte[] buffer) throws IOException {
        if (destination == null || !destination.isFile() || expectedSize < 0L
                || destination.length() != expectedSize) return false;
        // Rapid start already accepts same-size cached game files. Apply the same explicit
        // policy to extracted natives, whose source archive has already passed integrity checks.
        return rapidStart || fileCrc32(destination, buffer) == expectedCrc;
    }

    private static void processEntry(InputStream source, ZipEntry entry,
                                     File destination, byte[] buffer) throws IOException {
        if (isExistingEntryValid(destination, entry.getSize(), entry.getCrc(),
                VoidLauncherPreferences.PREF_RAPID_START, buffer)) return;
        VoidFileIO.write(source, destination);
    }

    private interface ExtractFilter {
        boolean shouldExtract(String archivePath);
    }

    private static final class NonClosingInputStream extends FilterInputStream {
        private NonClosingInputStream(InputStream input) {
            super(input);
        }

        @Override
        public void close() {
            // ZipInputStream owns the archive stream and must remain open for the next entry.
        }
    }
}
