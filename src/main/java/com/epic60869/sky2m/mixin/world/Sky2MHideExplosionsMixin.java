package com.epic60869.sky2m.mixin.world;

import com.epic60869.sky2m.core.hook.world.Sky2MHideExplosionsMixinHooks;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Misc > Random > Hide Explosions: drops explosion particles from explosion and particle packets. */
@Mixin(ClientPacketListener.class)
public abstract class Sky2MHideExplosionsMixin {
    @WrapWithCondition(method = "handleExplosion", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/ClientLevel;addParticle(Lnet/minecraft/core/particles/ParticleOptions;DDDDDD)V"))
    private boolean sky2m$explosionParticle(ClientLevel level, ParticleOptions particle, double x, double y, double z, double dx, double dy, double dz) {
        return !Sky2MHideExplosionsMixinHooks.SLOT.get().hide();
    }

    @WrapWithCondition(method = "handleExplosion", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/ClientLevel;trackExplosionEffects(Lnet/minecraft/world/phys/Vec3;FILnet/minecraft/util/random/WeightedList;)V"))
    private boolean sky2m$explosionBlockParticles(ClientLevel level, Vec3 center, float radius, int blockCount, WeightedList<?> particles) {
        return !Sky2MHideExplosionsMixinHooks.SLOT.get().hide();
    }

    @Inject(method = "handleParticleEvent", at = @At(value = "INVOKE", target = "Lnet/minecraft/network/protocol/PacketUtils;ensureRunningOnSameThread(Lnet/minecraft/network/protocol/Packet;Lnet/minecraft/network/PacketListener;Lnet/minecraft/network/PacketProcessor;)V", shift = At.Shift.AFTER), cancellable = true)
    private void sky2m$explosionParticlePacket(ClientboundLevelParticlesPacket packet, CallbackInfo ci) {
        if (!Sky2MHideExplosionsMixinHooks.SLOT.get().hide()) return;
        var type = packet.getParticle().getType();
        if (type == ParticleTypes.EXPLOSION || type == ParticleTypes.EXPLOSION_EMITTER) ci.cancel();
    }
}
