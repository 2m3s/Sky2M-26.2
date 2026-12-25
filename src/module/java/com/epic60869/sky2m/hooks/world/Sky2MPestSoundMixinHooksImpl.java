package com.epic60869.sky2m.hooks.world;

import com.epic60869.sky2m.core.hook.world.Sky2MPestSoundMixinHooks;
import com.epic60869.sky2m.features.foraging.ForagingBeaconSolver;
import com.epic60869.sky2m.features.foraging.ForagingExtras;
import com.epic60869.sky2m.features.garden.OverflowDropSound;
import com.epic60869.sky2m.features.garden.PestTimer;
import com.epic60869.sky2m.features.garden.helpers.GreenhouseHelpers;
import com.epic60869.sky2m.features.slayer.SvenPackmaster;
import net.minecraft.client.Minecraft;
import net.minecraft.network.protocol.game.ClientboundSoundEntityPacket;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Lets the Pest Spawn Sound setting keep, mute or replace Hypixel's pest spawn sound (SkyHanni's PestSpawnSound), and
 * mutes the nether portal sound of OVERFLOW! drops. Slayers > Wolf reads the Alpha Chiefs' sounds and can mute the Wolf Repellent.
 */
public final class Sky2MPestSoundMixinHooksImpl implements Sky2MPestSoundMixinHooks {
    @Override
    public void onSound(ClientboundSoundPacket packet, CallbackInfo ci) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        String name = packet.getSound().value().location().getPath();
        ForagingBeaconSolver.onSound(name, packet.getPitch());
        GreenhouseHelpers.onSound(name, packet.getVolume(), packet.getPitch());
        double distance = Math.sqrt(mc.player.distanceToSqr(packet.getX(), packet.getY(), packet.getZ()));
        if (SvenPackmaster.onSound(name, packet.getPitch(), packet.getX(), packet.getY(), packet.getZ())) ci.cancel();
        else if (PestTimer.onPlaySound(name, packet.getVolume(), packet.getPitch(), distance)) ci.cancel();
        else if (OverflowDropSound.onPlaySound(name)) ci.cancel();
        else if (ForagingExtras.muteSound(name)) ci.cancel();
    }

    /** Sounds played on an entity (you) rather than at a position. */
    @Override
    public void onEntitySound(ClientboundSoundEntityPacket packet, CallbackInfo ci) {
        String name = packet.getSound().value().location().getPath();
        ForagingBeaconSolver.onSound(name, packet.getPitch());
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null && SvenPackmaster.onSound(name, packet.getPitch(), mc.player.getX(), mc.player.getY(), mc.player.getZ())) ci.cancel();
        else if (OverflowDropSound.onPlaySound(name)) ci.cancel();
    }
}
