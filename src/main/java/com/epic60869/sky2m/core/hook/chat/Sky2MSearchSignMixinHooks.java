package com.epic60869.sky2m.core.hook.chat;

import com.epic60869.sky2m.core.hook.HookSlot;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

public interface Sky2MSearchSignMixinHooks {
    HookSlot<Sky2MSearchSignMixinHooks> SLOT = HookSlot.of(new Sky2MSearchSignMixinHooks() {});

    /** Bazaar / Auction House search sign: opens Sky2M's search box instead (cancels the sign screen). */
    default void searchOverlay(SignBlockEntity sign, boolean front, CallbackInfo ci) {}
}
