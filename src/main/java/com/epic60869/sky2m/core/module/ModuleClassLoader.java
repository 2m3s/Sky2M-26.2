package com.epic60869.sky2m.core.module;

import java.io.IOException;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Enumeration;
import java.util.List;

/**
 * Loads one version of the feature module. Sky2M's own classes and every resource are looked up in the module first
 * (child first), so a new module's classes and assets replace the old ones; everything else (Minecraft, Fabric, the
 * core, libraries) comes from the game's class loader. Dropping the loader drops that whole version of the module.
 */
public final class ModuleClassLoader extends URLClassLoader {
    private static final String OWN = "com.epic60869.sky2m.";
    private final int build;

    static {
        registerAsParallelCapable();
    }

    public ModuleClassLoader(URL[] urls, ClassLoader parent, int build) {
        super("sky2m-module-" + build, urls, parent);
        this.build = build;
    }

    public int build() {
        return build;
    }

    @Override
    protected Class<?> loadClass(String name, boolean resolve) throws ClassNotFoundException {
        if (!name.startsWith(OWN)) return super.loadClass(name, resolve);
        synchronized (getClassLoadingLock(name)) {
            Class<?> c = findLoadedClass(name);
            if (c == null) {
                try {
                    c = findClass(name);
                } catch (ClassNotFoundException e) {
                    // Not in the module: one of the core's classes (mixins, hooks, the loader).
                    c = getParent().loadClass(name);
                }
            }
            if (resolve) resolveClass(c);
            return c;
        }
    }

    @Override
    public URL getResource(String name) {
        URL url = findResource(name);
        return url != null ? url : super.getResource(name);
    }

    @Override
    public Enumeration<URL> getResources(String name) throws IOException {
        List<URL> out = new ArrayList<>(Collections.list(findResources(name)));
        Enumeration<URL> parent = getParent().getResources(name);
        while (parent.hasMoreElements()) {
            URL url = parent.nextElement();
            if (!out.contains(url)) out.add(url);
        }
        return Collections.enumeration(out);
    }
}
