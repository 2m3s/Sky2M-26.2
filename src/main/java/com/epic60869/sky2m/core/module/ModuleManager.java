package com.epic60869.sky2m.core.module;

import com.epic60869.sky2m.core.CoreInfo;
import com.epic60869.sky2m.core.hook.HookSlot;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.logging.LogUtils;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import net.fabricmc.loader.api.metadata.CustomValue;
import net.minecraft.client.Minecraft;
import org.slf4j.Logger;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.Reader;
import java.lang.ref.WeakReference;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileSystem;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

/**
 * Finds, loads, unloads and swaps the feature module.
 *
 * <p>Where the module comes from, in order: {@code -Dsky2m.module.inline=true} (dev and game tests: the module's
 * classes are already on the game's class path, no reloading); {@code -Dsky2m.module=<dir or jar>[;...]} (dev: a fresh
 * class loader over the build output, so {@code /s2core reload} picks up a rebuilt module); otherwise the newest module
 * jar in {@code config/sky2m/module} that was built for this core, or the copy bundled in the core jar.
 *
 * <p>Add-on mods (only the ones in {@link #ADDON_MODS}) can ship feature code that uses Sky2M's features: a jar inside
 * the add-on, named in its fabric.mod.json by {@code "custom": {"sky2m:module": {"jar": "<path in the add-on>",
 * "entry": "<Sky2MModule class>"}}}. It is loaded in its own class loader on top of the module's, started after the
 * module and stopped before it, so every swap reloads it too and the tracker takes back what it registered.
 */
public final class ModuleManager {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final String ENTRY = "com.epic60869.sky2m.Sky2MMod";
    private static final String MANIFEST = "sky2m-module.json";
    private static final String ADDON_KEY = "sky2m:module";
    /** Mod ids whose add-on module may load with the feature module: only the private Sky2M Personal add-on. */
    public static final Set<String> ADDON_MODS = Set.of("sky2m-personal");

    /** An add-on's module jar (copied out of the add-on) and its entry class. */
    private record AddonSource(String modId, Path jar, String entry) {}

    /** One module build on disk (a jar, or the dev output folders). */
    public record Source(List<Path> paths, int build, String coreHash) {
        public Path primary() {
            return paths.getFirst();
        }

        public boolean isJar() {
            return paths.size() == 1 && Files.isRegularFile(paths.getFirst());
        }
    }

    private static final List<WeakReference<ModuleClassLoader>> OLD = new ArrayList<>();
    private static boolean inline;
    private static volatile boolean loading;
    private static Source source;
    private static ModuleClassLoader loader;
    private static Sky2MModule module;
    private static String lastError = "";
    /** Found once at startup: an add-on's jar can't change while the game runs. */
    private static List<AddonSource> addonSources = List.of();
    private static ModuleClassLoader addonLoader;
    private static final List<Sky2MModule> ADDONS = new ArrayList<>();

    private ModuleManager() {}

    public static Path dir() {
        return FabricLoader.getInstance().getConfigDir().resolve("sky2m").resolve("module");
    }

    /** True while the module's load() runs: registrations made now belong to it. */
    public static boolean loading() {
        return loading;
    }

    public static boolean canReload() {
        return !inline && module != null;
    }

    public static Source source() {
        return source;
    }

    public static int build() {
        return source != null ? source.build() : CoreInfo.BUILD;
    }

    public static String lastError() {
        return lastError;
    }

    /** Where the module's assets are served from (the resource pack), or null. */
    public static List<Path> resourceRoots() {
        if (inline) {
            String res = System.getProperty("sky2m.module.resources");
            return res == null ? List.of() : Stream.of(res.split(File.pathSeparator)).map(Path::of).filter(Files::isDirectory).toList();
        }
        if (source == null) return List.of();
        if (source.isJar()) return List.of(source.primary());
        return source.paths().stream().filter(p -> Files.isDirectory(p.resolve("assets"))).toList();
    }

    private static FileSystem jarFs;

    /**
     * A file inside the running module (e.g. "assets/sky2m/CHANGELOG.md"), the module's version of Fabric's
     * {@code ModContainer.findPath}: the core jar no longer holds the features' files.
     */
    public static synchronized java.util.Optional<Path> findPath(String path) {
        try {
            for (Path root : resourceRoots()) {
                Path base = root;
                if (Files.isRegularFile(root)) {
                    if (jarFs == null) jarFs = FileSystems.newFileSystem(root);
                    base = jarFs.getPath("/");
                }
                Path p = base.resolve(path);
                if (Files.exists(p)) return java.util.Optional.of(p);
            }
            if (source != null) {
                for (Path root : source.paths()) {
                    if (!Files.isDirectory(root)) continue;
                    Path p = root.resolve(path);
                    if (Files.exists(p)) return java.util.Optional.of(p);
                }
            }
        } catch (IOException e) {
            LOGGER.warn("[Sky2M] Couldn't open the module's {}: {}", path, e.toString());
        }
        return FabricLoader.getInstance().getModContainer("sky2m").flatMap(c -> c.findPath(path));
    }

    private static synchronized void closeJarFs() {
        if (jarFs == null) return;
        try {
            jarFs.close();
        } catch (IOException ignored) {}
        jarFs = null;
    }

    // ---- startup

    /** Pre-launch: picks the module and creates it (config migrations run here). */
    public static void prepare() {
        try {
            addonSources = findAddons();
            if (Boolean.getBoolean("sky2m.module.inline")) {
                inline = true;
                module = (Sky2MModule) Class.forName(ENTRY, true, ModuleManager.class.getClassLoader()).getDeclaredConstructor().newInstance();
                source = new Source(List.of(), CoreInfo.BUILD, CoreInfo.CORE_HASH);
                createAddons(ModuleManager.class.getClassLoader(), CoreInfo.BUILD);
            } else {
                Source chosen = choose();
                create(chosen);
            }
            module.preLaunch();
            for (Sky2MModule addon : List.copyOf(ADDONS)) {
                try {
                    withLoader(addonLoader, addon::preLaunch);
                } catch (Throwable t) {
                    LOGGER.error("[Sky2M] An add-on module failed before launch", t);
                }
            }
        } catch (Throwable t) {
            lastError = t.toString();
            LOGGER.error("[Sky2M] Couldn't prepare the feature module", t);
            module = null;
        }
    }

    /** Client init: starts the module chosen in {@link #prepare()}. */
    public static void start() {
        if (module == null) {
            LOGGER.error("[Sky2M] No feature module to start: Sky2M's features are off ({})", lastError);
            return;
        }
        try {
            CrashGuard.starting(source);
            runLoad(false);
        } catch (Throwable t) {
            lastError = t.toString();
            LOGGER.error("[Sky2M] The feature module failed to start", t);
        }
    }

    private static Source choose() throws IOException {
        String dev = System.getProperty("sky2m.module");
        if (dev != null && !dev.isBlank()) {
            List<Path> paths = Stream.of(dev.split(File.pathSeparator)).filter(s -> !s.isBlank()).map(Path::of).toList();
            return new Source(paths, CoreInfo.BUILD, CoreInfo.CORE_HASH);
        }
        Files.createDirectories(dir());
        Source bundled = extractBundled();
        Set<Integer> bad = CrashGuard.badBuilds();
        Source best = bundled;
        for (Source s : installed()) {
            if (!s.coreHash().equals(CoreInfo.CORE_HASH) || bad.contains(s.build())) continue;
            if (best == null || s.build() > best.build()) best = s;
        }
        if (best == null) throw new IOException("No feature module for this core (" + CoreInfo.CORE_HASH + ")");
        cleanUp(best, bundled);
        return best;
    }

    /** The module jar inside the core jar, copied out to config/sky2m/module (once per build). */
    private static Source extractBundled() throws IOException {
        URL url = ModuleManager.class.getResource("/sky2m/module.jar");
        if (url == null) return null;
        Path target = dir().resolve("sky2m-module-" + CoreInfo.BUILD + ".jar");
        Source existing = Files.isRegularFile(target) ? read(target) : null;
        if (existing == null || !existing.coreHash().equals(CoreInfo.CORE_HASH)) {
            Path part = target.resolveSibling(target.getFileName() + ".part");
            try (InputStream in = url.openStream()) {
                Files.copy(in, part, StandardCopyOption.REPLACE_EXISTING);
            }
            Files.move(part, target, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            existing = read(target);
        }
        return existing;
    }

    /** Every module jar in config/sky2m/module with a readable manifest. */
    public static List<Source> installed() {
        List<Source> out = new ArrayList<>();
        try (Stream<Path> files = Files.list(dir())) {
            for (Path p : files.filter(f -> f.getFileName().toString().matches("sky2m-module-\\d+\\.jar")).toList()) {
                Source s = read(p);
                if (s != null) out.add(s);
            }
        } catch (IOException ignored) {}
        out.sort(Comparator.comparingInt(Source::build));
        return out;
    }

    /** Keeps the chosen module, the bundled one and the newest other one for this core; deletes the rest. */
    private static void cleanUp(Source keep, Source bundled) {
        Set<Path> keepPaths = new HashSet<>();
        keepPaths.add(keep.primary());
        if (bundled != null) keepPaths.add(bundled.primary());
        List<Source> all = installed();
        for (int i = all.size() - 1; i >= 0; i--) {
            if (all.get(i).coreHash().equals(CoreInfo.CORE_HASH) && !keepPaths.contains(all.get(i).primary())) {
                keepPaths.add(all.get(i).primary());
                break;
            }
        }
        for (Source s : all) {
            if (keepPaths.contains(s.primary())) continue;
            try {
                Files.deleteIfExists(s.primary());
            } catch (IOException ignored) {}
        }
    }

    /** Reads a module jar's manifest, or null if it isn't a module jar. */
    public static Source read(Path jar) {
        try (FileSystem fs = FileSystems.newFileSystem(jar)) {
            Path manifest = fs.getPath(MANIFEST);
            if (!Files.isRegularFile(manifest)) return null;
            try (Reader r = Files.newBufferedReader(manifest, StandardCharsets.UTF_8)) {
                JsonObject json = JsonParser.parseReader(r).getAsJsonObject();
                return new Source(List.of(jar), json.get("build").getAsInt(), json.get("coreHash").getAsString());
            }
        } catch (Exception e) {
            LOGGER.warn("[Sky2M] {} isn't a readable module jar: {}", jar.getFileName(), e.toString());
            return null;
        }
    }

    // ---- load / unload

    private static void create(Source s) throws ReflectiveOperationException, IOException {
        URL[] urls = new URL[s.paths().size()];
        for (int i = 0; i < urls.length; i++) urls[i] = s.paths().get(i).toUri().toURL();
        ModuleClassLoader next = new ModuleClassLoader(urls, ModuleManager.class.getClassLoader(), s.build());
        Thread thread = Thread.currentThread();
        ClassLoader before = thread.getContextClassLoader();
        thread.setContextClassLoader(next);
        try {
            module = (Sky2MModule) Class.forName(ENTRY, true, next).getDeclaredConstructor().newInstance();
        } finally {
            thread.setContextClassLoader(before);
        }
        loader = next;
        source = s;
        createAddons(next, s.build());
    }

    // ---- add-on modules

    /** The add-on modules of the installed mods, copied out to config/sky2m/module/addons. */
    private static List<AddonSource> findAddons() {
        List<AddonSource> out = new ArrayList<>();
        for (ModContainer mod : FabricLoader.getInstance().getAllMods()) {
            CustomValue value = mod.getMetadata().getCustomValue(ADDON_KEY);
            if (value == null) continue;
            String id = mod.getMetadata().getId();
            if (!ADDON_MODS.contains(id)) {
                LOGGER.warn("[Sky2M] Ignoring the add-on module of {}: only {} can load with Sky2M's features", id, ADDON_MODS);
                continue;
            }
            try {
                CustomValue.CvObject obj = value.getAsObject();
                String jar = obj.get("jar").getAsString();
                String entry = obj.get("entry").getAsString();
                Path inside = mod.findPath(jar).orElseThrow(() -> new IOException(jar + " is missing"));
                out.add(new AddonSource(id, extractAddon(id, inside), entry));
            } catch (Exception e) {
                LOGGER.error("[Sky2M] Couldn't read the add-on module of {}", id, e);
            }
        }
        return List.copyOf(out);
    }

    /** Copies an add-on's module jar out of the add-on (a class loader can't read a jar in a jar), named by its hash. */
    private static Path extractAddon(String modId, Path inside) throws Exception {
        byte[] bytes = Files.readAllBytes(inside);
        StringBuilder hash = new StringBuilder();
        for (byte b : MessageDigest.getInstance("SHA-256").digest(bytes)) hash.append(String.format("%02x", b));
        Path dir = dir().resolve("addons");
        Files.createDirectories(dir);
        String name = modId + "-" + hash.substring(0, 16) + ".jar";
        Path target = dir.resolve(name);
        if (!Files.isRegularFile(target) || Files.size(target) != bytes.length) {
            Path part = dir.resolve(name + ".part");
            Files.write(part, bytes);
            Files.move(part, target, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        }
        // Copies from older versions of this add-on.
        try (Stream<Path> files = Files.list(dir)) {
            for (Path p : files.toList()) {
                String f = p.getFileName().toString();
                if (f.startsWith(modId + "-") && f.endsWith(".jar") && !f.equals(name)) {
                    try {
                        Files.deleteIfExists(p);
                    } catch (IOException ignored) {}
                }
            }
        }
        return target;
    }

    /** Creates the add-on modules in a class loader on top of {@code parent} (the module's, or the game's when inline). */
    private static void createAddons(ClassLoader parent, int build) {
        ADDONS.clear();
        addonLoader = null;
        if (addonSources.isEmpty()) return;
        try {
            URL[] urls = new URL[addonSources.size()];
            for (int i = 0; i < urls.length; i++) urls[i] = addonSources.get(i).jar().toUri().toURL();
            addonLoader = new ModuleClassLoader(urls, parent, build);
        } catch (IOException e) {
            LOGGER.error("[Sky2M] Couldn't open the add-on modules", e);
            return;
        }
        ModuleClassLoader cl = addonLoader;
        for (AddonSource a : addonSources) {
            try {
                withLoader(cl, () -> {
                    try {
                        ADDONS.add((Sky2MModule) Class.forName(a.entry(), true, cl).getDeclaredConstructor().newInstance());
                    } catch (ReflectiveOperationException e) {
                        throw new IllegalStateException(e);
                    }
                });
            } catch (Throwable t) {
                LOGGER.error("[Sky2M] Couldn't create the add-on module of {}", a.modId(), t);
            }
        }
    }

    private static void withLoader(ClassLoader cl, Runnable task) {
        Thread thread = Thread.currentThread();
        ClassLoader before = thread.getContextClassLoader();
        if (cl != null) thread.setContextClassLoader(cl);
        try {
            task.run();
        } finally {
            thread.setContextClassLoader(before);
        }
    }

    /** How many add-on modules are running. */
    public static int addonCount() {
        return ADDONS.size();
    }

    private static void runLoad(boolean reload) {
        Thread thread = Thread.currentThread();
        ClassLoader before = thread.getContextClassLoader();
        if (loader != null) thread.setContextClassLoader(loader);
        loading = true;
        try {
            module.load(reload);
            // An add-on that fails to start doesn't stop Sky2M's own features; what it registered is still tracked.
            for (Sky2MModule addon : List.copyOf(ADDONS)) {
                try {
                    withLoader(addonLoader, () -> addon.load(reload));
                } catch (Throwable t) {
                    LOGGER.error("[Sky2M] An add-on module failed to start", t);
                }
            }
        } finally {
            loading = false;
            thread.setContextClassLoader(before);
        }
        if (reload) ModuleTracker.replayClientStarted(Minecraft.getInstance());
        LOGGER.info("[Sky2M] Feature module build {} loaded ({} of {} hooks)", build(), HookSlot.installedCount(), HookSlot.count());
    }

    /** Saves, stops and drops the running module. Render thread, no world loaded. */
    private static void unloadCurrent() {
        Minecraft mc = Minecraft.getInstance();
        if (module == null) return;
        // A screen of the old module (its settings, say) would keep running old code: close it while that module still
        // works, so it saves what it holds, and show the main menu instead.
        if (ModuleTracker.fromModule(mc.gui.screen())) mc.gui.setScreen(new net.minecraft.client.gui.screens.TitleScreen());
        ModuleTracker.runClientStopping(mc);
        for (int i = ADDONS.size() - 1; i >= 0; i--) {
            Sky2MModule addon = ADDONS.get(i);
            try {
                withLoader(addonLoader, addon::unload);
            } catch (Throwable t) {
                LOGGER.error("[Sky2M] An add-on module failed to unload cleanly", t);
            }
        }
        ADDONS.clear();
        try {
            module.unload();
        } catch (Throwable t) {
            LOGGER.error("[Sky2M] The feature module failed to unload cleanly", t);
        }
        ModuleLife.runAll();
        ModuleTracker.removeAll(mc);
        HookSlot.resetAll();
        closeJarFs();
        module = null;
        if (addonLoader != null) {
            releaseThreads(addonLoader);
            OLD.add(new WeakReference<>(addonLoader));
            addonLoader = null;
        }
        if (loader != null) releaseThreads(loader);
        if (loader != null) {
            // Not closed: a task the old module queued just before (a network reply, a scheduled tick) may still load
            // one of its classes, and a closed loader would crash the game there. The garbage collector frees it, and
            // its jar, once nothing uses the old module any more.
            OLD.add(new WeakReference<>(loader));
            loader = null;
        }
    }

    /**
     * Replaces the running module with {@code next} while the game stays open. Render thread, on the title screen.
     * If the new module fails to start, the previous one is loaded again. Returns null on success, else the reason.
     */
    public static String swap(Source next) {
        Minecraft mc = Minecraft.getInstance();
        if (inline) return "This game loads Sky2M's features directly (dev or test mode), so they can't be reloaded.";
        if (mc.level != null) return "Leave the world or server first.";
        if (!next.coreHash().equals(CoreInfo.CORE_HASH)) return "That build needs a newer Sky2M core: it installs when the game next starts.";
        Source previous = source;
        unloadCurrent();
        try {
            create(next);
            CrashGuard.starting(next);
            runLoad(true);
            lastError = "";
            return null;
        } catch (Throwable t) {
            lastError = t.toString();
            LOGGER.error("[Sky2M] Feature module build {} failed to start, going back to build {}", next.build(),
                previous == null ? "?" : previous.build(), t);
            CrashGuard.markBad(next.build());
            unloadCurrent();
            if (previous != null) {
                try {
                    create(previous);
                    runLoad(true);
                } catch (Throwable again) {
                    LOGGER.error("[Sky2M] The previous feature module failed to start again", again);
                }
            }
            return "Build " + next.build() + " failed to start (" + t + "), so Sky2M kept build " + (previous == null ? "?" : previous.build()) + ".";
        }
    }

    /** The game is closing normally: the running module didn't crash it. */
    public static void onExit() {
        CrashGuard.clean();
    }

    /** Dev and testing: loads the current source again in a fresh class loader. */
    public static String reloadSame() {
        if (source == null) return "No module is loaded.";
        return swap(source);
    }

    /**
     * Threads started while the module loaded (an HttpClient's selector, a pool) inherit its class loader as their
     * context loader and would keep the whole old module in memory: hand them the core's loader instead.
     */
    private static void releaseThreads(ClassLoader old) {
        ClassLoader core = ModuleManager.class.getClassLoader();
        int n = 0;
        for (Thread t : Thread.getAllStackTraces().keySet()) {
            try {
                if (t.getContextClassLoader() == old) {
                    t.setContextClassLoader(core);
                    n++;
                }
            } catch (SecurityException ignored) {}
        }
        if (n > 0) LOGGER.info("[Sky2M] Released {} threads from the old module", n);
    }

    /** What still uses an old module (live threads of its classes), for the stress test's leak report. */
    public static List<String> leakReport() {
        System.gc();
        List<String> out = new ArrayList<>();
        for (var ref : OLD) {
            ClassLoader old = ref.get();
            if (old == null) continue;
            for (Thread t : Thread.getAllStackTraces().keySet()) {
                if (t.getContextClassLoader() == old) out.add("context loader of thread " + t.getName());
                else if (t.getClass().getClassLoader() == old) out.add("thread " + t.getName() + " (" + t.getClass().getName() + ")");
            }
        }
        return out;
    }

    /** How many replaced modules are still in memory after a garbage collection (0 means no leak). */
    public static int leakedModules() {
        System.gc();
        OLD.removeIf(ref -> ref.get() == null);
        return OLD.size();
    }
}
