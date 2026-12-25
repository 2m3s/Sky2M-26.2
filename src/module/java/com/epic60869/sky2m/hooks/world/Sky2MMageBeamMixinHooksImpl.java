package com.epic60869.sky2m.hooks.world;

import com.epic60869.sky2m.core.hook.world.Sky2MMageBeamMixinHooks;
import com.epic60869.sky2m.features.dungeons.MageBeam;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

public final class Sky2MMageBeamMixinHooksImpl implements Sky2MMageBeamMixinHooks {
    @Override
    public void mageBeam(ClientboundLevelParticlesPacket packet, CallbackInfo ci) {
        if (MageBeam.onParticle(packet)) ci.cancel();
    }
}
