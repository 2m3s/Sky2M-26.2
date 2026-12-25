package com.epic60869.sky2m.core.module;

import com.mojang.logging.LogUtils;
import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;

/**
 * Clean-up the feature module asks for when it is unloaded: thread pools, timers, sockets, anything the core can't see.
 * Event listeners, key mappings, HUD elements and hook slots are removed by the core on its own.
 */
public final class ModuleLife {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final List<Runnable> ON_UNLOAD = new ArrayList<>();

    private ModuleLife() {}

    /** Runs {@code task} when the module is unloaded (newest first). */
    public static synchronized void onUnload(Runnable task) {
        ON_UNLOAD.add(task);
    }

    /** Shuts {@code pool} down when the module is unloaded, and returns it (for field initialisers). */
    public static <T extends ExecutorService> T managed(T pool) {
        // Queued work (e.g. a file being saved) gets a moment to finish; repeating tasks stop at once.
        onUnload(() -> {
            pool.shutdown();
            try {
                if (!pool.awaitTermination(2, java.util.concurrent.TimeUnit.SECONDS)) pool.shutdownNow();
            } catch (InterruptedException e) {
                pool.shutdownNow();
                Thread.currentThread().interrupt();
            }
        });
        return pool;
    }

    /** Starts {@code thread} as a daemon that is interrupted when the module is unloaded, and returns it. */
    public static Thread managed(Thread thread) {
        thread.setDaemon(true);
        onUnload(thread::interrupt);
        return thread;
    }

    static void runAll() {
        List<Runnable> tasks;
        synchronized (ModuleLife.class) {
            tasks = new ArrayList<>(ON_UNLOAD);
            ON_UNLOAD.clear();
        }
        for (int i = tasks.size() - 1; i >= 0; i--) {
            try {
                tasks.get(i).run();
            } catch (Throwable t) {
                LOGGER.warn("[Sky2M] A module clean-up task failed", t);
            }
        }
    }
}
