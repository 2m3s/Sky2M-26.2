package com.epic60869.sky2m.core.pack;

import com.epic60869.sky2m.core.module.ModuleManager;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.FilePackResources;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackSelectionConfig;
import net.minecraft.server.packs.PathPackResources;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackCompatibility;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.server.packs.repository.RepositorySource;
import net.minecraft.world.flag.FeatureFlagSet;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

/**
 * Serves the feature module's assets (textures, lang, sounds, fonts, shaders) as a built-in resource pack that is
 * always on, like a mod's own resources. It points at whichever module is loaded, so after a module swap a resource
 * reload brings in the new assets. Placed just above the vanilla assets so player resource packs still win.
 */
public final class ModulePackSource implements RepositorySource {
    public static final String ID = "sky2m_module";
    private static final PackSource SOURCE = PackSource.create(PackSource.NO_DECORATION, true);

    @Override
    public void loadPacks(Consumer<Pack> consumer) {
        List<Path> roots = ModuleManager.resourceRoots();
        for (int i = 0; i < roots.size(); i++) {
            Path root = roots.get(i);
            String id = i == 0 ? ID : ID + "_" + i;
            Pack.ResourcesSupplier supplier = Files.isDirectory(root)
                ? new PathPackResources.PathResourcesSupplier(root)
                : new FilePackResources.FileResourcesSupplier(root);
            PackLocationInfo location = new PackLocationInfo(id, Component.literal("Sky2M"), SOURCE, Optional.empty());
            Pack.Metadata metadata = new Pack.Metadata(Component.literal("Sky2M build " + ModuleManager.build()),
                PackCompatibility.COMPATIBLE, FeatureFlagSet.of(), List.of());
            consumer.accept(new Pack(location, supplier, metadata, new PackSelectionConfig(true, Pack.Position.BOTTOM, false)));
        }
    }
}
