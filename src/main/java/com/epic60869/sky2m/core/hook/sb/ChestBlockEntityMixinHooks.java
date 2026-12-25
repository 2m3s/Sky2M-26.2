package com.epic60869.sky2m.core.hook.sb;

import com.epic60869.sky2m.core.hook.HookSlot;
import net.minecraft.core.BlockPos;

public interface ChestBlockEntityMixinHooks {
    HookSlot<ChestBlockEntityMixinHooks> SLOT = HookSlot.of(new ChestBlockEntityMixinHooks() {});

    /** A chest's block event ({@code triggerEvent}) at {@code pos}. */
    default void onSyncedBlockEvent(BlockPos pos, int type, int data) {}
}
