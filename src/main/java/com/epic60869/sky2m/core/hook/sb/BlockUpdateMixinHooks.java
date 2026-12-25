package com.epic60869.sky2m.core.hook.sb;

import com.epic60869.sky2m.core.hook.HookSlot;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

public interface BlockUpdateMixinHooks {
    HookSlot<BlockUpdateMixinHooks> SLOT = HookSlot.of(new BlockUpdateMixinHooks() {});

    /** The server changed a block. */
    default void onBlockStateUpdate(BlockPos pos, BlockState oldState, BlockState newState) {}
}
