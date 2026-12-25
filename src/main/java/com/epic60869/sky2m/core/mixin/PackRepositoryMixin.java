package com.epic60869.sky2m.core.mixin;

import com.epic60869.sky2m.core.pack.ModulePackSource;
import net.minecraft.client.resources.ClientPackSource;
import net.minecraft.server.packs.repository.PackRepository;
import net.minecraft.server.packs.repository.RepositorySource;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.LinkedHashSet;
import java.util.Set;

/** Adds the feature module's assets to the client's resource packs (not to world data packs). */
@Mixin(PackRepository.class)
public abstract class PackRepositoryMixin {
    @Shadow @Final @Mutable private Set<RepositorySource> sources;

    @Inject(method = "<init>", at = @At("TAIL"))
    private void sky2m$addModulePack(RepositorySource[] given, CallbackInfo ci) {
        boolean client = false;
        for (RepositorySource s : sources) if (s instanceof ClientPackSource) client = true;
        if (!client) return;
        Set<RepositorySource> next = new LinkedHashSet<>(sources);
        next.add(new ModulePackSource());
        sources = next;
    }
}
