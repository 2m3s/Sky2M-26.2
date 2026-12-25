package com.epic60869.sky2m.core.update;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

/**
 * A tiny separate program (it uses nothing but the JDK) that installs a new Sky2M core after the game has closed:
 * Windows keeps a loaded jar locked, so the swap can only happen once the game process is gone. Started by
 * {@link CoreUpdater} as the game exits; it never starts the game itself.
 *
 * <p>Arguments: game pid, the installed jar, the downloaded jar.
 */
public final class CoreSwap {
    private CoreSwap() {}

    public static void main(String[] args) throws Exception {
        long pid = Long.parseLong(args[0]);
        Path installed = Path.of(args[1]);
        Path downloaded = Path.of(args[2]);
        Optional<ProcessHandle> game = ProcessHandle.of(pid);
        if (game.isPresent()) game.get().onExit().get(10, TimeUnit.MINUTES);
        Path target = installed.resolveSibling(downloaded.getFileName());
        // Moved aside first (that fails while the jar is still locked), so there are never two Sky2M jars in mods/.
        Path old = installed.resolveSibling(installed.getFileName() + ".old");
        for (int attempt = 0; attempt < 60; attempt++) {
            try {
                if (Files.exists(installed)) Files.move(installed, old, StandardCopyOption.REPLACE_EXISTING);
                Files.copy(downloaded, target, StandardCopyOption.REPLACE_EXISTING);
                Files.deleteIfExists(old);
                Files.deleteIfExists(downloaded);
                return;
            } catch (Exception locked) {
                Thread.sleep(1000);
            }
        }
    }
}
