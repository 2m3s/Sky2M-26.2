package com.epic60869.sky2m.core.hook.world;

import com.epic60869.sky2m.core.hook.HookSlot;
import net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket;
import net.minecraft.network.protocol.game.ClientboundSectionBlocksUpdatePacket;

public interface Sky2MMiningBlocksMixinHooks {
    HookSlot<Sky2MMiningBlocksMixinHooks> SLOT = HookSlot.of(new Sky2MMiningBlocksMixinHooks() {});

    default void miningBlock(ClientboundBlockUpdatePacket packet) {}

    default void miningBlocks(ClientboundSectionBlocksUpdatePacket packet) {}
}
