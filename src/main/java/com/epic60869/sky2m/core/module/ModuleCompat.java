package com.epic60869.sky2m.core.module;

import com.mojang.logging.LogUtils;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;

import java.lang.reflect.Field;
import java.util.Map;

/** Registrations Fabric has no "unregister" for, undone so a reloaded module can register them again. */
public final class ModuleCompat {
    private static final Logger LOGGER = LogUtils.getLogger();

    private ModuleCompat() {}

    /** Forgets custom payload types when the module unloads (their codecs belong to the old module). */
    public static void unregisterOnUnload(PayloadTypeRegistry<?> registry, Identifier... ids) {
        ModuleLife.onUnload(() -> {
            try {
                for (String name : new String[]{"packetTypes", "maxPacketSizes"}) {
                    Field f = registry.getClass().getDeclaredField(name);
                    f.setAccessible(true);
                    Map<?, ?> map = (Map<?, ?>) f.get(registry);
                    for (Identifier id : ids) map.remove(id);
                }
            } catch (ReflectiveOperationException | RuntimeException e) {
                LOGGER.warn("[Sky2M] Couldn't unregister payload types {}", java.util.Arrays.toString(ids), e);
            }
        });
    }
}
