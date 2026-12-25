// Moved out of the sb mixins (ported from Skyblocker, LGPL-3.0) so the feature module can be reloaded.
package com.epic60869.sky2m.hooks.sb;

import com.epic60869.sky2m.core.hook.sb.ContainerSolverMenuMixinHooks;
import com.epic60869.sky2m.sb.utils.container.ContainerSolverManager;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;

public class ContainerSolverMenuMixinHooksImpl implements ContainerSolverMenuMixinHooks {
	@Override
	public void onSetItem(AbstractContainerMenu menu, int slot) {
		ContainerSolverManager.markHighlightsDirty();
		com.epic60869.sky2m.features.dungeons.OdinTerminals.onSetItem(menu, slot);
		// On the client, slot listeners (used by the Chronomatron solver) only fire from broadcastChanges.
		if (menu instanceof ChestMenu) menu.broadcastChanges();
	}

	@Override
	public void onInitializeContents(AbstractContainerMenu menu) {
		ContainerSolverManager.markHighlightsDirty();
		com.epic60869.sky2m.features.dungeons.OdinTerminals.onContents(menu);
		if (menu instanceof ChestMenu) menu.broadcastChanges();
	}
}
