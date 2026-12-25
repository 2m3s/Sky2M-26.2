package com.epic60869.sky2m.core.hook.sb;

import com.epic60869.sky2m.core.hook.HookSlot;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.game.ClientboundMapItemDataPacket;
import net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

public interface ClientPacketListenerMixinHooks {
    HookSlot<ClientPacketListenerMixinHooks> SLOT = HookSlot.of(new ClientPacketListenerMixinHooks() {});

    /** The server moved you; {@code beforeTeleport} is your block position before the packet (null without a player). */
    default void onTeleport(ClientboundPlayerPositionPacket packet, BlockPos beforeTeleport) {}

    default void onItemPickup(ItemEntity itemEntity) {}

    /** An entity's death event. */
    default void onEntityDeath(Entity entity) {}

    default void onMapItemData(ClientboundMapItemDataPacket packet) {}

    /** A sound from the server; cancelling {@code ci} keeps it from playing. */
    default void onSound(ClientboundSoundPacket packet, CallbackInfo ci) {}
}
