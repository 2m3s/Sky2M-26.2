package com.epic60869.sky2m.core.hook.world;

import com.epic60869.sky2m.core.hook.HookSlot;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

public interface Sky2MSlayerPacketsMixinHooks {
    HookSlot<Sky2MSlayerPacketsMixinHooks> SLOT = HookSlot.of(new Sky2MSlayerPacketsMixinHooks() {});

    default void slayerParticles(ClientboundLevelParticlesPacket packet, CallbackInfo ci) {}

    default void slayerTitle(ClientboundSetTitleTextPacket packet, CallbackInfo ci) {}
}
