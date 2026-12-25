package com.epic60869.sky2m.core.hook.world;

import com.epic60869.sky2m.core.hook.HookSlot;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

public interface Sky2MFloor7PacketsMixinHooks {
    HookSlot<Sky2MFloor7PacketsMixinHooks> SLOT = HookSlot.of(new Sky2MFloor7PacketsMixinHooks() {});

    default void f7Title(ClientboundSetTitleTextPacket packet, CallbackInfo ci) {}

    default void f7Subtitle(ClientboundSetSubtitleTextPacket packet, CallbackInfo ci) {}

    default void f7Sound(ClientboundSoundPacket packet, CallbackInfo ci) {}
}
