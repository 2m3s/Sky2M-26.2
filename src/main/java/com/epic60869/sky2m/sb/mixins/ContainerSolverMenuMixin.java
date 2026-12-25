// Mixins supporting Sky2M's port of Skyblocker's dungeon/experiment code (Skyblocker is LGPL-3.0).
package com.epic60869.sky2m.sb.mixins;

import java.util.List;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;

import com.epic60869.sky2m.core.hook.sb.ContainerSolverMenuMixinHooks;

/** Recomputes solver highlights when slot contents change, as in Skyblocker's AbstractContainerMenuMixin. */
@Mixin(AbstractContainerMenu.class)
public abstract class ContainerSolverMenuMixin {
	@Inject(method = "setItem", at = @At("RETURN"))
	private void sky2m$onSetItem(int slot, int revision, ItemStack stack, CallbackInfo ci) {
		ContainerSolverMenuMixinHooks.SLOT.get().onSetItem((AbstractContainerMenu) (Object) this, slot);
	}

	@Inject(method = "initializeContents", at = @At("RETURN"))
	private void sky2m$onInitializeContents(int stateId, List<ItemStack> items, ItemStack carried, CallbackInfo ci) {
		ContainerSolverMenuMixinHooks.SLOT.get().onInitializeContents((AbstractContainerMenu) (Object) this);
	}
}
