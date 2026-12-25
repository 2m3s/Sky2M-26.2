package com.epic60869.sky2m.core.update;

import com.epic60869.sky2m.core.CoreInfo;
import com.epic60869.sky2m.core.module.ModuleManager;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.logging.LogUtils;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import org.slf4j.Logger;

import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.time.Duration;
import java.util.HexFormat;
import java.util.concurrent.CompletableFuture;
import java.util.function.DoubleConsumer;

/**
 * Finds new Sky2M builds on GitHub and installs them.
 * <ul>
 *   <li>A build whose core is this core's: its feature module is downloaded when the player clicks "Update Sky2M" on
 *   the title screen and swapped in while the game stays open ({@link ModuleManager#swap}).</li>
 *   <li>A build that changes the core: it is downloaded in the background and installed after the game closes
 *   ({@link CoreSwap}); the player is never made to restart.</li>
 * </ul>
 * Both are only installed from a manifest signed with Sky2M's release key, with matching SHA-256 hashes.
 */
public final class CoreUpdater {
    public enum State { IDLE, MODULE_READY, RESTART_READY, WORKING }

    private static final Logger LOGGER = LogUtils.getLogger();
    private static final long CHECK_EVERY_MS = 10 * 60_000L;
    private static final HttpClient HTTP = HttpClient.newBuilder()
        .followRedirects(HttpClient.Redirect.NORMAL).connectTimeout(Duration.ofSeconds(10)).build();

    private static volatile boolean stable;
    private static volatile Release available;
    private static volatile State state = State.IDLE;
    private static volatile Path stagedCore;
    private static volatile int stagedBuild;
    private static volatile String status = "";
    private static volatile long lastCheck;
    private static volatile boolean checking;
    private static volatile int announced;
    private static volatile boolean notify = true;
    private static String etag;
    private static String etagUrl;
    private static boolean etagStable;
    /** The newest signed main (or Stable) build and testing build on GitHub, whether newer than this one or not. */
    private static volatile Release latestMain, testingRelease;
    /** The player is installing a build they picked (the title screen's Update Sky2M menu). */
    private static volatile boolean busy;

    private CoreUpdater() {}

    public static State state() {
        return state;
    }

    public static Release available() {
        return available;
    }

    /** True while a check runs or one was asked for and hasn't started yet. */
    public static boolean checking() {
        return checking || lastCheck == 0;
    }

    public static String status() {
        return status;
    }

    /** The Update Notifications setting: off means no chat line (the title screen button still shows). */
    public static void setNotifications(boolean on) {
        notify = on;
    }

    /** Another source (the Sky2M server) already told the player about this build. */
    public static void markAnnounced(int build) {
        announced = Math.max(announced, build);
    }

    /** The feature module's Update Channel setting (Every Build or Stable). */
    public static void setChannel(boolean stableChannel) {
        if (stable != stableChannel) {
            stable = stableChannel;
            lastCheck = 0;
        }
    }

    public static void init() {
        Thread t = new Thread(() -> {
            while (true) {
                try {
                    Thread.sleep(5_000L);
                    if (System.currentTimeMillis() - lastCheck >= CHECK_EVERY_MS) check();
                } catch (InterruptedException e) {
                    return;
                } catch (Throwable t2) {
                    LOGGER.warn("[Sky2M] Update check failed: {}", t2.toString());
                }
            }
        }, "Sky2M update checker");
        t.setDaemon(true);
        t.start();
    }

    /** Checks again soon (e.g. the Sky2M server said a new build is out). */
    public static void checkNow() {
        lastCheck = 0;
    }

    private static synchronized void check() throws Exception {
        if (checking || state == State.WORKING) return;
        checking = true;
        lastCheck = System.currentTimeMillis();
        try {
            // One request for both channels: the newest main build (or the Stable one) and the newest testing build.
            String url = "https://api.github.com/repos/" + CoreInfo.REPO + "/releases?per_page=30";
            HttpRequest.Builder req = HttpRequest.newBuilder(URI.create(url)).timeout(Duration.ofSeconds(15))
                .header("Accept", "application/vnd.github+json").header("User-Agent", "Sky2M/" + CoreInfo.BUILD);
            if (etag != null && url.equals(etagUrl) && stable == etagStable) req.header("If-None-Match", etag);
            HttpResponse<String> res = HTTP.send(req.build(), HttpResponse.BodyHandlers.ofString());
            if (res.statusCode() == 304) return;
            if (res.statusCode() != 200) {
                LOGGER.info("[Sky2M] Update check: GitHub answered HTTP {}", res.statusCode());
                return;
            }
            JsonObject mainJson = null, testingJson = null;
            for (JsonElement e : JsonParser.parseString(res.body()).getAsJsonArray()) {
                JsonObject rel = e.getAsJsonObject();
                if (rel.has("draft") && rel.get("draft").getAsBoolean()) continue;
                String tag = rel.get("tag_name").getAsString();
                boolean pre = rel.has("prerelease") && rel.get("prerelease").getAsBoolean();
                if (pre && tag.startsWith("testing-")) {
                    if (testingJson == null) testingJson = rel;
                } else if (stable ? tag.equals("stable") : !pre && tag.startsWith("build-")) {
                    if (mainJson == null) mainJson = rel;
                }
            }
            Release main = mainJson == null ? null : read(mainJson, false);
            Release test = testingJson == null ? null : read(testingJson, true);
            // Only now: a failed download above is retried at the next check instead of being skipped as unchanged.
            res.headers().firstValue("ETag").ifPresent(tag -> {
                etag = tag;
                etagUrl = url;
                etagStable = stable;
            });
            latestMain = main;
            testingRelease = test;
            if (main == null) {
                LOGGER.info("[Sky2M] Update check: no signed main build yet");
                return;
            }
            onRelease(main);
        } finally {
            checking = false;
        }
    }

    /** Reads and checks one GitHub release's signed manifest; null when it has none, isn't signed or is for another Minecraft. */
    private static Release read(JsonObject release, boolean testing) {
        try {
            String manifestUrl = null, sigUrl = null;
            for (JsonElement e : release.getAsJsonArray("assets")) {
                JsonObject a = e.getAsJsonObject();
                String name = a.get("name").getAsString();
                if (name.matches("sky2m-\\d+\\.json")) manifestUrl = a.get("browser_download_url").getAsString();
                else if (name.matches("sky2m-\\d+\\.json\\.sig")) sigUrl = a.get("browser_download_url").getAsString();
            }
            if (manifestUrl == null || sigUrl == null) return null; // an older build, from before signed manifests
            byte[] manifest = bytes(manifestUrl);
            String sig = new String(bytes(sigUrl), java.nio.charset.StandardCharsets.US_ASCII);
            String page = release.has("html_url") ? release.get("html_url").getAsString() : "https://github.com/" + CoreInfo.REPO + "/releases";
            Release r = Release.verify(manifest, sig, page, testing);
            return !r.minecraft().equals(CoreInfo.MINECRAFT) && !CoreInfo.MINECRAFT.isEmpty() ? null : r;
        } catch (Exception e) {
            LOGGER.warn("[Sky2M] Update check: {} release {} can't be used: {}", testing ? "testing" : "main",
                release.get("tag_name").getAsString(), e.toString());
            return null;
        }
    }

    /** The newest signed main (or Stable, on that channel) build, or null. */
    public static Release latestMain() {
        return latestMain;
    }

    /** The newest signed testing build (a GitHub pre-release), or null. */
    public static Release latestTesting() {
        return testingRelease;
    }

    /** True for a build newer than the one running (and than one already waiting for the next start), so the player can install it. */
    public static boolean newer(Release r) {
        return r != null && r.build() > Math.max(ModuleManager.build(), stagedBuild);
    }

    /** True when the main or the testing channel has a build newer than this one. */
    public static boolean updateWaiting() {
        return newer(latestMain) || newer(testingRelease);
    }

    public static boolean busy() {
        return busy;
    }

    private static void onRelease(Release r) throws Exception {
        if (r.coreHash().equals(CoreInfo.CORE_HASH)) {
            if (r.build() <= ModuleManager.build()) return;
            available = r;
            state = State.MODULE_READY;
            announce(r, false);
        } else {
            if (!newer(r)) return; // also when a newer testing build is installed
            if (stagedCore != null && stagedBuild >= r.build()) return; // this build, or a newer testing one, waits already
            available = r;
            state = State.WORKING;
            try {
                Path dir = FabricLoader.getInstance().getConfigDir().resolve("sky2m").resolve("update");
                Files.createDirectories(dir);
                Path jar = dir.resolve(r.mod().file());
                download(r, r.mod(), jar, p -> {});
                stagedCore = jar;
                stagedBuild = r.build();
                state = State.RESTART_READY;
                announce(r, true);
            } catch (Exception e) {
                state = State.IDLE;
                throw e;
            }
        }
    }

    private static void announce(Release r, boolean restart) {
        if (!notify || announced >= r.build()) return;
        announced = r.build();
        Minecraft mc = Minecraft.getInstance();
        mc.execute(() -> {
            if (mc.player == null) return;
            Component text = restart
                ? Component.literal("[S2M] ").withStyle(ChatFormatting.AQUA).append(Component.literal("Sky2M build " + r.build()
                    + " changes the core, so it installs the next time you start the game.").withStyle(ChatFormatting.GRAY))
                : Component.literal("[S2M] ").withStyle(ChatFormatting.AQUA).append(Component.literal("Sky2M build " + r.build()
                    + " is ready: leave the server and click Update Sky2M on the main menu. No restart needed.").withStyle(ChatFormatting.GREEN));
            mc.player.sendSystemMessage(text);
        });
    }

    /** Installs the waiting main build's features (see {@link #install}). */
    public static void installModule(DoubleConsumer progress, java.util.function.Consumer<String> done) {
        Release r = available;
        if (r == null || state != State.MODULE_READY) {
            done.accept("No update is waiting.");
            return;
        }
        install(r, progress, done);
    }

    /**
     * Installs a build the player picked (main or testing). One with this core: its feature module is downloaded,
     * checked and swapped in on the render thread while the game stays open. One that changes the core: it is
     * downloaded now and installs when the game next starts. Calls {@code done} on the render thread with null when
     * the features were swapped, "restart" when the build waits for the next start, else the reason it failed.
     */
    public static void install(Release r, DoubleConsumer progress, java.util.function.Consumer<String> done) {
        Minecraft mc = Minecraft.getInstance();
        if (!newer(r)) {
            done.accept("You already have this build or a newer one.");
            return;
        }
        if (busy || state == State.WORKING) {
            done.accept("Sky2M is already downloading an update.");
            return;
        }
        busy = true;
        CompletableFuture.runAsync(() -> {
            try {
                if (!r.coreHash().equals(CoreInfo.CORE_HASH)) {
                    Path dir = FabricLoader.getInstance().getConfigDir().resolve("sky2m").resolve("update");
                    Path jar = dir.resolve(r.mod().file());
                    download(r, r.mod(), jar, progress);
                    stagedCore = jar;
                    stagedBuild = r.build();
                    available = r;
                    state = State.RESTART_READY;
                    mc.execute(() -> {
                        busy = false;
                        done.accept("restart");
                    });
                    return;
                }
                Path jar = ModuleManager.dir().resolve(r.module().file());
                download(r, r.module(), jar, progress);
                ModuleManager.Source source = ModuleManager.read(jar);
                if (source == null || source.build() != r.build() || !source.coreHash().equals(r.coreHash())) {
                    throw new IllegalStateException("The downloaded module doesn't match its manifest");
                }
                mc.execute(() -> {
                    String error = ModuleManager.swap(source);
                    busy = false;
                    if (error == null && available != null && !newer(available) && state == State.MODULE_READY) {
                        available = null;
                        state = State.IDLE;
                    }
                    done.accept(error);
                });
            } catch (Exception e) {
                LOGGER.error("[Sky2M] Couldn't download the update", e);
                mc.execute(() -> {
                    busy = false;
                    done.accept("Couldn't download the update: " + e.getMessage());
                });
            }
        });
    }

    private static void download(Release r, Release.Asset asset, Path target, DoubleConsumer progress) throws Exception {
        if (Files.isRegularFile(target) && Files.size(target) == asset.size() && sha256(target).equals(asset.sha256())) return;
        String url = "https://github.com/" + CoreInfo.REPO + "/releases/download/" + r.tag() + "/" + asset.file();
        HttpResponse<InputStream> res = HTTP.send(HttpRequest.newBuilder(URI.create(url)).timeout(Duration.ofMinutes(5))
            .header("User-Agent", "Sky2M/" + CoreInfo.BUILD).build(), HttpResponse.BodyHandlers.ofInputStream());
        if (res.statusCode() != 200) throw new IllegalStateException("HTTP " + res.statusCode() + " for " + asset.file());
        Path part = target.resolveSibling(target.getFileName() + ".part");
        Files.createDirectories(target.getParent());
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        long read = 0;
        try (InputStream in = res.body(); var out = Files.newOutputStream(part)) {
            byte[] buf = new byte[1 << 16];
            int n;
            while ((n = in.read(buf)) > 0) {
                out.write(buf, 0, n);
                digest.update(buf, 0, n);
                read += n;
                if (read > asset.size()) throw new SecurityException("The download is bigger than its manifest says");
                progress.accept(asset.size() == 0 ? 0 : (double) read / asset.size());
            }
        }
        String hash = HexFormat.of().formatHex(digest.digest());
        if (read != asset.size() || !hash.equals(asset.sha256())) {
            Files.deleteIfExists(part);
            throw new SecurityException("The download doesn't match its signed hash");
        }
        Files.move(part, target, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
    }

    private static byte[] bytes(String url) throws Exception {
        HttpResponse<byte[]> res = HTTP.send(HttpRequest.newBuilder(URI.create(url)).timeout(Duration.ofSeconds(20))
            .header("User-Agent", "Sky2M/" + CoreInfo.BUILD).build(), HttpResponse.BodyHandlers.ofByteArray());
        if (res.statusCode() != 200) throw new IllegalStateException("HTTP " + res.statusCode() + " for " + url);
        return res.body();
    }

    static String sha256(Path file) throws Exception {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        try (InputStream in = Files.newInputStream(file)) {
            byte[] buf = new byte[1 << 16];
            int n;
            while ((n = in.read(buf)) > 0) digest.update(buf, 0, n);
        }
        return HexFormat.of().formatHex(digest.digest());
    }

    /** The game is closing: if a new core was downloaded, start the helper that installs it once the game is gone. */
    public static void onExit() {
        Path staged = stagedCore;
        if (staged == null || !Files.isRegularFile(staged)) return;
        try {
            Path installed = FabricLoader.getInstance().getModContainer("sky2m").orElseThrow().getOrigin().getPaths().getFirst();
            if (!Files.isRegularFile(installed) || !installed.toString().endsWith(".jar")) return; // dev run
            Path helperDir = staged.resolveSibling("helper");
            Path cls = helperDir.resolve("com/epic60869/sky2m/core/update/CoreSwap.class");
            Files.createDirectories(cls.getParent());
            try (InputStream in = CoreSwap.class.getResourceAsStream("CoreSwap.class")) {
                Files.copy(in, cls, StandardCopyOption.REPLACE_EXISTING);
            }
            String java = ProcessHandle.current().info().command().orElse("java");
            new ProcessBuilder(java, "-cp", helperDir.toString(), CoreSwap.class.getName(),
                Long.toString(ProcessHandle.current().pid()), installed.toString(), staged.toString())
                .redirectErrorStream(true).redirectOutput(ProcessBuilder.Redirect.DISCARD).start();
            LOGGER.info("[Sky2M] Sky2M build {} will be installed once the game has closed", stagedBuild);
        } catch (Exception e) {
            LOGGER.error("[Sky2M] Couldn't start the core installer", e);
        }
    }
}
