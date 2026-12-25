package com.epic60869.sky2m.core.hook.world;

import com.epic60869.sky2m.core.hook.HookSlot;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

public interface Sky2MMageBeamMixinHooks {
    HookSlot<Sky2MMageBeamMixinHooks> SLOT = HookSlot.of(new Sky2MMageBeamMixinHooks() {});

    default void mageBeam(ClientboundLevelParticlesPacket packet, CallbackInfo ci) {}
}
