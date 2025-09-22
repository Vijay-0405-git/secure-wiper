package com.securewiper.core;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.security.SecureRandom;

public class DataWiper {

    private static final int PASSES = 3;

    // Callback interface to report progress
    public interface ProgressCallback {
        void onProgress(String message, double progress); // progress 0.0 - 1.0
    }

    private ProgressCallback callback;

    public void setProgressCallback(ProgressCallback callback) {
        this.callback = callback;
    }

    public void wipe(File file) throws IOException {
        if (!file.exists() || !file.isFile()) {
            throw new IOException("Invalid file: " + file.getAbsolutePath());
        }

        long length = file.length();
        SecureRandom random = new SecureRandom();

        try (FileOutputStream out = new FileOutputStream(file)) {
            byte[] buffer = new byte[4096];
            for (int pass = 0; pass < PASSES; pass++) {
                long written = 0;
                while (written < length) {
                    random.nextBytes(buffer);
                    int toWrite = (int) Math.min(buffer.length, length - written);
                    out.write(buffer, 0, toWrite);
                    written += toWrite;

                    // Report progress for this pass
                    if (callback != null) {
                        double passProgress = ((double) written / length) * (1.0 / PASSES) + ((double) pass / PASSES);
                        callback.onProgress("Pass " + (pass + 1) + ": " + (int) ((written * 100) / length) + "%", passProgress);
                    }
                }
                out.flush();
            }
        }

        // Report final deletion step
        if (file.delete()) {
            if (callback != null) callback.onProgress("File deleted successfully.", 1.0);
        } else {
            throw new IOException("Failed to delete wiped file.");
        }
    }
}
