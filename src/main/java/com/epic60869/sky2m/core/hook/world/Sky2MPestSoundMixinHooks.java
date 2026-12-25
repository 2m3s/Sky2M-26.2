package com.epic60869.sky2m.core.hook.world;

import com.epic60869.sky2m.core.hook.HookSlot;
import net.minecraft.network.protocol.game.ClientboundSoundEntityPacket;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

public interface Sky2MPestSoundMixinHooks {
    HookSlot<Sky2MPestSoundMixinHooks> SLOT = HookSlot.of(new Sky2MPestSoundMixinHooks() {});

    default void onSound(ClientboundSoundPacket packet, CallbackInfo ci) {}

    default void onEntitySound(ClientboundSoundEntityPacket packet, CallbackInfo ci) {}
}
