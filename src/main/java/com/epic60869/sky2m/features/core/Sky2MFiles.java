package com.epic60869.sky2m.features.core;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.function.Supplier;

/** Small file helpers shared by the trackers that save their own JSON files. */
public final class Sky2MFiles {
    private Sky2MFiles() {}

    /** Writes the text to the file, making its folder first, and ignores any failure (building the text included). */
    public static void writeQuietly(Path file, Supplier<String> text) {
        try {
            Files.createDirectories(file.getParent());
            Files.writeString(file, text.get(), StandardCharsets.UTF_8);
        } catch (Exception ignored) {}
    }

    /** Like {@link #writeQuietly}, but prints {@code failure} and the error's message to the error log when it fails. */
    public static void write(Path file, Supplier<String> text, String failure) {
        try {
            Files.createDirectories(file.getParent());
            Files.writeString(file, text.get(), StandardCharsets.UTF_8);
        } catch (Exception e) {
            System.err.println(failure + e.getMessage());
        }
    }
}
