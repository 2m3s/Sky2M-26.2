package com.epic60869.sky2m.hooks.world;

import com.epic60869.sky2m.core.hook.world.Sky2MFloor7PacketsMixinHooks;
import com.epic60869.sky2m.features.dungeons.F7Extras;
import com.epic60869.sky2m.features.dungeons.extras.DungeonExtras;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

public final class Sky2MFloor7PacketsMixinHooksImpl implements Sky2MFloor7PacketsMixinHooks {
    @Override
    public void f7Title(ClientboundSetTitleTextPacket packet, CallbackInfo ci) {
        if (F7Extras.onTitle(packet.text())) ci.cancel();
    }

    @Override
    public void f7Subtitle(ClientboundSetSubtitleTextPacket packet, CallbackInfo ci) {
        if (F7Extras.onSubtitle(packet.text())) ci.cancel();
    }

    @Override
    public void f7Sound(ClientboundSoundPacket packet, CallbackInfo ci) {
        String name = packet.getSound().value().location().getPath();
        // Dungeons > Dungeon Extras: Spring Boots charge sounds and Clean End's muted boss music.
        DungeonExtras.onSound(name, packet.getPitch());
        if (DungeonExtras.cancelSound(name)) ci.cancel();
        if (F7Extras.onSound(name, packet.getVolume(), packet.getPitch())) ci.cancel();
    }
}
