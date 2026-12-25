package com.epic60869.sky2m.core.module;

import com.epic60869.sky2m.core.CoreInfo;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Set;

/**
 * Keeps a module build that crashed the game from loading again. A module counts as started once the game has run
 * for a minute with it, or exits cleanly; if the game dies before that, the next start skips that build (unless it is
 * the one bundled in the core jar, which is the fallback of last resort).
 */
final class CrashGuard {
    private static final long SAFE_AFTER_MS = 60_000L;
    private static volatile int pending = -1;

    private CrashGuard() {}

    private static Path startingFile() {
        return ModuleManager.dir().resolve("starting.txt");
    }

    private static Path badFile() {
        return ModuleManager.dir().resolve("bad-builds.txt");
    }

    static Set<Integer> badBuilds() {
        Set<Integer> bad = new HashSet<>();
        try {
            if (Files.isRegularFile(startingFile())) {
                int crashed = Integer.parseInt(Files.readString(startingFile()).trim());
                Files.deleteIfExists(startingFile());
                if (crashed != CoreInfo.BUILD) markBad(crashed);
            }
            if (Files.isRegularFile(badFile())) {
                for (String line : Files.readAllLines(badFile())) {
                    if (!line.isBlank()) bad.add(Integer.parseInt(line.trim()));
                }
            }
        } catch (IOException | NumberFormatException ignored) {}
        bad.remove(CoreInfo.BUILD);
        return bad;
    }

    static void markBad(int build) {
        if (build == CoreInfo.BUILD) return;
        try {
            Files.createDirectories(ModuleManager.dir());
            Files.writeString(badFile(), build + System.lineSeparator(), java.nio.file.StandardOpenOption.CREATE,
                java.nio.file.StandardOpenOption.APPEND);
        } catch (IOException ignored) {}
    }

    static void starting(ModuleManager.Source source) {
        if (source == null || !source.isJar()) return;
        int build = source.build();
        pending = build;
        try {
            Files.createDirectories(ModuleManager.dir());
            Files.writeString(startingFile(), Integer.toString(build));
        } catch (IOException ignored) {}
        Thread t = new Thread(() -> {
            try {
                Thread.sleep(SAFE_AFTER_MS);
            } catch (InterruptedException e) {
                return;
            }
            started(build);
        }, "Sky2M module crash guard");
        t.setDaemon(true);
        t.start();
    }

    /** The module ran long enough (or the game is closing normally): it is not a crashing build. */
    static void started(int build) {
        if (pending != build) return;
        pending = -1;
        try {
            Files.deleteIfExists(startingFile());
        } catch (IOException ignored) {}
    }

    static void clean() {
        if (pending >= 0) started(pending);
    }
}
