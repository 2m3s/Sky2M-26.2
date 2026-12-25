/*
 * Copyright 2026 TerminalMC
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *    http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 *
 * Modified for Sky2M: repackaged under com.epic60869.sky2m.commandkeys and integrated as /s2 keys.
 */

package com.epic60869.sky2m.commandkeys.mixin.macro;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.platform.InputConstants;
import com.epic60869.sky2m.core.hook.commandkeys.MouseHandlerMixinHooks;
import net.minecraft.client.MouseHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(MouseHandler.class)
public abstract class MouseHandlerMixin {

    /**
     * Passes mouse button click to {@code KeybindUtil.handleKey} (through the hook slot) and allows it to be canceled
     * before being passed to the Minecraft callback.
     *
     * @see KeyboardHandlerMixin#wrapSet
     */
    @WrapOperation(
            method = "onButton",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/KeyMapping;click(Lcom/mojang/blaze3d/platform/InputConstants$Key;)V"
            )
    )
    @SuppressWarnings("JavadocReference")
    private void wrapClick(InputConstants.Key key, Operation<Void> original) {
        MouseHandlerMixinHooks.SLOT.get().wrapClick(key, original);
    }
}
