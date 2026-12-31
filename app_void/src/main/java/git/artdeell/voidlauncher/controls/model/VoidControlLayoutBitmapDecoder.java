package git.artdeell.voidlauncher.controls.model;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;

/** Bounded bitmap-entry decoder used by VOID control-layout archive loading. */
public final class VoidControlLayoutBitmapDecoder {
    private static final int MAX_COMPRESSED_BITMAP_BYTES = 8 * 1024 * 1024;
    private static final int MAX_BITMAP_DIMENSION = 8192;
    private static final long MAX_BITMAP_PIXELS = 8L * 1024L * 1024L;
    private static final long MAX_ARCHIVE_BITMAP_PIXELS = 16L * 1024L * 1024L;

    private VoidControlLayoutBitmapDecoder() { }

    /** One session is created per archive so retained bitmaps share one memory budget. */
    public static final class Session {
        private long decodedPixels;

        /** Validate an already-decoded bitmap before writing it into a new archive. */
        public void validateBitmap(Bitmap bitmap) throws IOException {
            if (bitmap == null) return;
            if (bitmap.isRecycled()) {
                throw new IOException("Control-layout bitmap has already been recycled");
            }
            int width = bitmap.getWidth();
            int height = bitmap.getHeight();
            long pixels = (long) width * (long) height;
            if (width <= 0 || height <= 0 || width > MAX_BITMAP_DIMENSION
                    || height > MAX_BITMAP_DIMENSION || pixels <= 0L
                    || pixels > MAX_BITMAP_PIXELS) {
                throw new IOException("Control-layout bitmap dimensions exceed safe limits");
            }
            reserveDecodedPixels(pixels);
        }

        public Bitmap decode(InputStream input) throws IOException {
            byte[] encoded = readBounded(input, MAX_COMPRESSED_BITMAP_BYTES);
            if (encoded.length == 0) return null;

            BitmapFactory.Options bounds = new BitmapFactory.Options();
            bounds.inJustDecodeBounds = true;
            BitmapFactory.decodeByteArray(encoded, 0, encoded.length, bounds);
            long pixels = (long) bounds.outWidth * (long) bounds.outHeight;
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null;
            if (bounds.outWidth > MAX_BITMAP_DIMENSION
                    || bounds.outHeight > MAX_BITMAP_DIMENSION
                    || pixels <= 0L || pixels > MAX_BITMAP_PIXELS) {
                throw new IOException("Control-layout bitmap dimensions exceed safe limits");
            }
            reserveDecodedPixels(pixels);

            try {
                Bitmap bitmap = BitmapFactory.decodeByteArray(encoded, 0, encoded.length);
                if (bitmap == null) {
                    decodedPixels -= pixels;
                    return null;
                }
                return bitmap;
            } catch (OutOfMemoryError error) {
                decodedPixels -= pixels;
                throw new IOException("Insufficient memory to decode control-layout bitmap", error);
            } catch (RuntimeException error) {
                decodedPixels -= pixels;
                throw new IOException("Invalid control-layout bitmap data", error);
            }
        }

        void reserveDecodedPixels(long pixels) throws IOException {
            if (pixels <= 0L || pixels > MAX_ARCHIVE_BITMAP_PIXELS - decodedPixels) {
                throw new IOException("Control-layout archive exceeds the decoded bitmap memory budget");
            }
            decodedPixels += pixels;
        }

        long getDecodedPixelsForTests() {
            return decodedPixels;
        }
    }

    static byte[] readBounded(InputStream input, int maxBytes) throws IOException {
        if (input == null || maxBytes <= 0) throw new IllegalArgumentException("Invalid bitmap stream limit");
        ByteArrayOutputStream output = new ByteArrayOutputStream(Math.min(maxBytes, 32768));
        byte[] buffer = new byte[8192];
        int read;
        int total = 0;
        while ((read = input.read(buffer)) != -1) {
            if (read == 0) continue;
            if (total > maxBytes - read) {
                throw new IOException("Control-layout bitmap entry exceeds the size limit");
            }
            output.write(buffer, 0, read);
            total += read;
        }
        return output.toByteArray();
    }
}
