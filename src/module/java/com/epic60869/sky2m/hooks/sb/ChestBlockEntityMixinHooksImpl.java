// Moved out of the sb mixins (ported from Skyblocker, LGPL-3.0) so the feature module can be reloaded.
package com.epic60869.sky2m.hooks.sb;

import com.epic60869.sky2m.core.hook.sb.ChestBlockEntityMixinHooks;
import com.epic60869.sky2m.sb.skyblock.dungeon.secrets.DungeonManager;
import net.minecraft.core.BlockPos;

public class ChestBlockEntityMixinHooksImpl implements ChestBlockEntityMixinHooks {
	@Override
	public void onSyncedBlockEvent(BlockPos pos, int type, int data) {
		if (type != 1 || data <= 0) return; // should open lid
		DungeonManager.onChestOpened(pos);
	}
}
