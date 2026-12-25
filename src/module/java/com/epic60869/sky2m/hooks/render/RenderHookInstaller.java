package com.epic60869.sky2m.hooks.render;

import com.epic60869.sky2m.core.hook.render.*;
import net.minecraft.client.renderer.block.FluidModel;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.world.level.material.Fluid;

import java.util.Map;

/** Puts the render mixins' feature code in their hook slots. */
public final class RenderHookInstaller {
    private RenderHookInstaller() {}

    public static void install() {
        Sky2MCarpetRetextureMixinHooks.SLOT.set(new Sky2MCarpetRetextureMixinHooksImpl());
        Sky2MCustomSkyMixinHooks.SLOT.set(new Sky2MCustomSkyMixinHooksImpl());
        Sky2MEntityGlowColourMixinHooks.SLOT.set(new Sky2MEntityGlowColourMixinHooksImpl());
        Sky2MEntityGlowMixinHooks.SLOT.set(new Sky2MEntityGlowMixinHooksImpl());
        Sky2MFluidModelMixinHooks.SLOT.set(new Sky2MFluidModelMixinHooksImpl());
        Sky2MHitColourRendererMixinHooks.SLOT.set(new Sky2MHitColourRendererMixinHooksImpl());
        Sky2MHitColourTextureMixinHooks.SLOT.set(new Sky2MHitColourTextureMixinHooksImpl());
        Sky2MLevelExtractorMixinHooks.SLOT.set(new Sky2MLevelExtractorMixinHooksImpl());
        Sky2MLevelGuideMixinHooks.SLOT.set(new Sky2MLevelGuideMixinHooksImpl());
        Sky2MLowFireMixinHooks.SLOT.set(new Sky2MLowFireMixinHooksImpl());
        Sky2MVisualTweaksHooksImpl visualTweaks = new Sky2MVisualTweaksHooksImpl();
        Sky2MVisualCloudMixinHooks.SLOT.set(visualTweaks);
        Sky2MVisualEntityFireMixinHooks.SLOT.set(visualTweaks);
        Sky2MVisualEntityMixinHooks.SLOT.set(visualTweaks);
        Sky2MVisualFireMixinHooks.SLOT.set(visualTweaks);
        Sky2MVisualFogMixinHooks.SLOT.set(visualTweaks);
        Sky2MVisualLightmapMixinHooks.SLOT.set(visualTweaks);
        Sky2MVisualParticleMixinHooks.SLOT.set(visualTweaks);

        // Made once (the overlay texture at startup, the fluid models on each resource reload): a module loaded after
        // that would otherwise never see them.
        DynamicTexture overlay = Sky2MHitColourTextureMixinHooks.Last.texture;
        if (overlay != null) Sky2MHitColourTextureMixinHooks.SLOT.get().init(overlay);
        Map<Fluid, FluidModel> fluids = Sky2MFluidModelMixinHooks.Last.models;
        if (fluids != null) Sky2MFluidModelMixinHooks.SLOT.get().onModelsBaked(fluids);
    }
}
