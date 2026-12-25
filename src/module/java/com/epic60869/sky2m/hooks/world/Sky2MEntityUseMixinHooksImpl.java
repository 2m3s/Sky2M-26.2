package com.epic60869.sky2m.hooks.world;

import com.epic60869.sky2m.config.Sky2MConfig;
import com.epic60869.sky2m.core.hook.world.Sky2MEntityUseMixinHooks;
import com.epic60869.sky2m.features.core.Sky2MLocation;
import com.epic60869.sky2m.features.dungeons.OdinDevices;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Arrow Align's Block Wrong Clicks: cancels a right click on an entity before it's sent, like Odin's MinecraftMixin. */
public final class Sky2MEntityUseMixinHooksImpl implements Sky2MEntityUseMixinHooks {
    @Override
    public boolean leftClickLeap() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || !Sky2MLocation.inDungeon()) return false;
        Sky2MConfig config = Sky2MConfig.current();
        if (config == null || !config.dungeons.leapMenu.enabled) return false;
        ItemStack held = mc.player.getMainHandItem();
        String name = net.minecraft.ChatFormatting.stripFormatting(held.getHoverName().getString());
        if (name == null) return false;
        String normalized = name.toLowerCase(java.util.Locale.ROOT);
        return normalized.contains("spirit leap") || normalized.contains("infinileap");
    }

    @Override
    public void blockEntityUse(HitResult hitResult, CallbackInfo ci) {
        if (hitResult instanceof EntityHitResult entityHit && OdinDevices.onUseEntity(entityHit.getEntity())) ci.cancel();
    }
}
