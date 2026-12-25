package com.epic60869.sky2m.mixin.world;

import com.epic60869.sky2m.core.hook.world.Sky2MEntityUseMixinHooks;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.HitResult;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Arrow Align's Block Wrong Clicks: cancels a right click on an entity before it's sent, like Odin's MinecraftMixin. */
@Mixin(Minecraft.class)
public abstract class Sky2MEntityUseMixin {
    @Shadow
    @Nullable
    public HitResult hitResult;

    @Shadow
    public abstract void startUseItem();

    @Inject(method = "startAttack", at = @At("HEAD"), cancellable = true)
    private void sky2m$leftClickLeap(CallbackInfoReturnable<Boolean> cir) {
        if (!Sky2MEntityUseMixinHooks.SLOT.get().leftClickLeap()) return;
        startUseItem();
        cir.setReturnValue(false);
    }

    @Inject(method = "startUseItem", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/MultiPlayerGameMode;interact(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/phys/EntityHitResult;Lnet/minecraft/world/InteractionHand;)Lnet/minecraft/world/InteractionResult;"), cancellable = true)
    private void sky2m$blockEntityUse(CallbackInfo ci) {
        Sky2MEntityUseMixinHooks.SLOT.get().blockEntityUse(hitResult, ci);
    }
}
