package com.epic60869.sky2m.hooks.world;

import com.epic60869.sky2m.core.hook.world.Sky2MHideFireballsMixinHooks;
import com.epic60869.sky2m.features.dungeons.DungeonLividFinder;
import com.epic60869.sky2m.features.dungeons.StarredMobs;
import com.epic60869.sky2m.features.dungeons.extras.DungeonExtras;
import com.epic60869.sky2m.features.fishing.FishingHookTimer;
import com.epic60869.sky2m.features.fishing.FishingVisuals;
import com.epic60869.sky2m.features.foraging.ForagingExtras;
import com.epic60869.sky2m.features.hunting.SafariFeatures;
import com.epic60869.sky2m.features.slayer.BlazeSlayer;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.entity.projectile.hurtingprojectile.Fireball;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Slayers > Blaze > Clear View: fireballs aren't drawn near an Inferno Demonlord (and other hidden entities below). */
public final class Sky2MHideFireballsMixinHooksImpl implements Sky2MHideFireballsMixinHooks {
    @Override
    public void hideEntity(Entity entity, CallbackInfoReturnable<Boolean> cir) {
        if (entity instanceof Fireball && BlazeSlayer.hideFireballs()) cir.setReturnValue(false);
        // Fishing > Hook & Bobber: Hypixel's timer stand over the bobber, while the Fishing Hook Display shows it.
        if (entity instanceof ArmorStand && FishingHookTimer.hideStand(entity)) cir.setReturnValue(false);
        // Fishing > Visuals > Hide Other Bobbers.
        if (entity instanceof FishingHook && FishingVisuals.hideBobber(entity)) cir.setReturnValue(false);
        // Foraging > Foraging Extras > Clean Tree View.
        if (entity instanceof Display.BlockDisplay && ForagingExtras.hideEntity(entity)) cir.setReturnValue(false);
        // Dungeons > Livid Finder > Hide Wrong Livids.
        if (DungeonLividFinder.hide(entity)) cir.setReturnValue(false);
        // Dungeons > Dungeon Extras > Hide Dungeon Clutter and Clean End.
        if (DungeonExtras.hide(entity)) cir.setReturnValue(false);
        // Dungeons > Mobs > Hide Non-Starred Nametags.
        if (StarredMobs.hideTag(entity)) cir.setReturnValue(false);
        // Hunting > Safari > Critter Capsules.
        if (SafariFeatures.hide(entity)) cir.setReturnValue(false);
    }
}
