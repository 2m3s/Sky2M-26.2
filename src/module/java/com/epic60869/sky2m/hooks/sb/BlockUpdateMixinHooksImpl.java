// Moved out of the sb mixins (ported from Skyblocker, LGPL-3.0) so the feature module can be reloaded.
package com.epic60869.sky2m.hooks.sb;

import com.epic60869.sky2m.core.hook.sb.BlockUpdateMixinHooks;
import com.epic60869.sky2m.sb.events.WorldEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

public class BlockUpdateMixinHooksImpl implements BlockUpdateMixinHooks {
	@Override
	public void onBlockStateUpdate(BlockPos pos, BlockState oldState, BlockState newState) {
		WorldEvents.BLOCK_STATE_UPDATE.invoker().onBlockStateUpdate(pos, oldState, newState);
	}
}
