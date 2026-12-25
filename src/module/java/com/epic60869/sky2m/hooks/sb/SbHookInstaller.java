package com.epic60869.sky2m.hooks.sb;

import com.epic60869.sky2m.core.hook.sb.BatMixinHooks;
import com.epic60869.sky2m.core.hook.sb.BlockUpdateMixinHooks;
import com.epic60869.sky2m.core.hook.sb.ChestBlockEntityMixinHooks;
import com.epic60869.sky2m.core.hook.sb.ClientPacketListenerMixinHooks;
import com.epic60869.sky2m.core.hook.sb.ContainerSolverMenuMixinHooks;
import com.epic60869.sky2m.core.hook.sb.ContainerSolverScreenMixinHooks;
import com.epic60869.sky2m.core.hook.sb.ServerTickMixinHooks;

/** Puts the dungeon/solver feature code into the {@code sb} mixins' hook slots. */
public final class SbHookInstaller {
	private SbHookInstaller() {}

	public static void install() {
		BatMixinHooks.SLOT.set(new BatMixinHooksImpl());
		BlockUpdateMixinHooks.SLOT.set(new BlockUpdateMixinHooksImpl());
		ChestBlockEntityMixinHooks.SLOT.set(new ChestBlockEntityMixinHooksImpl());
		ClientPacketListenerMixinHooks.SLOT.set(new ClientPacketListenerMixinHooksImpl());
		ContainerSolverMenuMixinHooks.SLOT.set(new ContainerSolverMenuMixinHooksImpl());
		ContainerSolverScreenMixinHooks.SLOT.set(new ContainerSolverScreenMixinHooksImpl());
		ServerTickMixinHooks.SLOT.set(new ServerTickMixinHooksImpl());
	}
}
