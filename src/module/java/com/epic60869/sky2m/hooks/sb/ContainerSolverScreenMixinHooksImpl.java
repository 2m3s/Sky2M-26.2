// Moved out of the sb mixins (ported from Skyblocker, LGPL-3.0) so the feature module can be reloaded.
package com.epic60869.sky2m.hooks.sb;

import com.epic60869.sky2m.core.hook.sb.ContainerSolverScreenMixinHooks;
import com.epic60869.sky2m.sb.utils.container.ContainerSolver;
import com.epic60869.sky2m.sb.utils.container.ContainerSolverManager;
import com.epic60869.sky2m.sb.utils.container.StackDisplayModifier;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

public class ContainerSolverScreenMixinHooksImpl implements ContainerSolverScreenMixinHooks {
	@Override
	public void drawSolverHighlights(GuiGraphicsExtractor graphics, AbstractContainerScreen<?> screen) {
		com.epic60869.sky2m.features.foraging.ForagingBeaconSolver.renderPanel(graphics);
		if (com.epic60869.sky2m.features.dungeons.OdinTerminals.active()) {
			com.epic60869.sky2m.features.dungeons.OdinTerminals.render(graphics, screen);
			return;
		}
		ContainerSolverManager.onExtract(graphics, screen, screen.getMenu().slots);
	}

	@Override
	public void onSlotClicked(AbstractContainerScreen<?> screen, Slot slot, int slotId, int button, ContainerInput input, CallbackInfo ci) {
		// Sky2M: locked slots and slot binds.
		if (com.epic60869.sky2m.features.misc.items.SlotLocking.onSlotClicked(screen, slot, button, input)) {
			ci.cancel();
			return;
		}
		// Sky2M: Croesus's Worth A Key notes which run is being opened; Reroll Protection stops rerolling a valuable chest.
		com.epic60869.sky2m.features.dungeons.extras.CroesusOverlay.onSlotClicked(screen, slot);
		if (com.epic60869.sky2m.features.dungeons.DungeonChestProfit.onSlotClicked(screen, slot)) {
			ci.cancel();
			return;
		}
		// Sky2M: Auction Price Guard stops listing far too cheap or buying far too dear until you click again.
		if (com.epic60869.sky2m.features.misc.items.AuctionGuard.onSlotClicked(screen, slot)) {
			ci.cancel();
			return;
		}
		// Sky2M: Hunting > Prevent Huntrap Misclick.
		if (com.epic60869.sky2m.features.hunting.HuntingFeatures.onSlotClicked(screen, slot)) {
			ci.cancel();
			return;
		}
		// Sky2M: Moonglade Beacon solver (middle click, over-click prevention).
		if (com.epic60869.sky2m.features.foraging.ForagingBeaconSolver.onSlotClicked(screen, slot, input, button)) {
			ci.cancel();
			return;
		}
		com.epic60869.sky2m.features.misc.items.PricePaid.onSlotClicked(screen, slot);
		// Sky2M: Party Finder Stats remembers the floor of the group you join or create.
		com.epic60869.sky2m.features.dungeons.PartyFinderStats.onSlotClicked(screen, slot);
		// Sky2M: visitor reward warning (blocked offer buttons) and the Supercraft button.
		if (com.epic60869.sky2m.features.garden.visitor.GardenVisitors.onSlotClicked(screen, slot, input)) {
			ci.cancel();
			return;
		}
		// Sky2M: Jacob's Contest > Zorro's Cape Protection blocks claiming rewards without the cape.
		if (com.epic60869.sky2m.features.garden.skyhanni.JacobContest.onSlotClicked(screen, slot)) {
			ci.cancel();
			return;
		}
		// Sky2M: Odin's terminal solver takes every click in a terminal (misclick and first-click protection).
		if (com.epic60869.sky2m.features.dungeons.OdinTerminals.active()) {
			if (com.epic60869.sky2m.features.dungeons.OdinTerminals.onSlotClicked(slot == null ? slotId : slot.index, button)) ci.cancel();
			return;
		}
		if (slot == null || ContainerSolverManager.getCurrentSolver() == null) return;
		if (ContainerSolverManager.onSlotClick(slotId, slot.getItem(), button)) ci.cancel();
	}

	@Override
	public ItemStack displayStack(AbstractContainerScreen<?> screen, Slot slot, ItemStack stack) {
		ContainerSolver solver = ContainerSolverManager.getCurrentSolver();
		if (solver instanceof StackDisplayModifier modifier && solver.isSolverSlot(slot, screen)) {
			return modifier.modifyDisplayStack(slot.getContainerSlot(), stack);
		}
		return stack;
	}
}
