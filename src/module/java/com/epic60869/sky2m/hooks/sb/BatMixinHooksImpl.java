// Moved out of the sb mixins (ported from Skyblocker, LGPL-3.0) so the feature module can be reloaded.
package com.epic60869.sky2m.hooks.sb;

import com.epic60869.sky2m.core.hook.sb.BatMixinHooks;
import com.epic60869.sky2m.sb.skyblock.dungeon.secrets.DungeonManager;
import net.minecraft.world.entity.ambient.Bat;

public class BatMixinHooksImpl implements BatMixinHooks {
	@Override
	public void onClientRemoval(Bat bat) {
		if (bat.getHealth() <= 0) {
			DungeonManager.onBatRemoved(bat);
		}
	}
}
