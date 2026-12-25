package com.epic60869.sky2m.core.hook.sim;

import com.epic60869.sky2m.core.hook.HookSlot;
import net.minecraft.network.protocol.Packet;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

public interface SimHypixelPacketMixinHooks {
    HookSlot<SimHypixelPacketMixinHooks> SLOT = HookSlot.of(new SimHypixelPacketMixinHooks() {});

    /** Keeps Hypixel Mod API packets off a Dungeon Sim party connection (cancels the send). */
    default void dropHypixelPackets(Packet<?> packet, CallbackInfo ci) {}
}
