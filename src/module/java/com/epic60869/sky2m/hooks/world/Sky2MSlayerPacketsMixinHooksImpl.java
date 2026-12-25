package com.epic60869.sky2m.hooks.world;

import com.epic60869.sky2m.core.hook.world.Sky2MSlayerPacketsMixinHooks;
import com.epic60869.sky2m.features.combat.DianaBurrows;
import com.epic60869.sky2m.features.combat.DianaRareMobs;
import com.epic60869.sky2m.features.fishing.FishingHotspotRadar;
import com.epic60869.sky2m.features.hunting.HuntingFeatures;
import com.epic60869.sky2m.features.mining.WishingCompassSolver;
import com.epic60869.sky2m.features.mining.dwarven.PrecisionMining;
import com.epic60869.sky2m.features.mining.extras.PowderChestHelper;
import com.epic60869.sky2m.features.slayer.BlazeSlayer;
import com.epic60869.sky2m.features.slayer.EndermanSlayer;
import com.epic60869.sky2m.features.slayer.SvenPackmaster;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Slayers > Enderman and Blaze: hides particles around Voidgloom bosses (Hide Particles) and near Inferno Demonlords
 * (Clear View), and reads Hypixel's dagger attunement titles (Blaze Daggers), hiding them while the dagger HUD shows.
 */
public final class Sky2MSlayerPacketsMixinHooksImpl implements Sky2MSlayerPacketsMixinHooks {
    @Override
    public void slayerParticles(ClientboundLevelParticlesPacket packet, CallbackInfo ci) {
        // Mayors > Diana > Burrows reads burrow, arrow and spade particles (never hides them).
        DianaBurrows.onParticle(packet);
        DianaRareMobs.onParticle(packet);
        FishingHotspotRadar.onParticle(packet);
        // Mining > Precision Mining Highlight reads the aim-spot particles (never hides them).
        PrecisionMining.onParticle(packet);
        // Mining > Powder Chests reads the lockpick spot particles on treasure chests (never hides them).
        PowderChestHelper.onParticle(packet);
        // Mining > Wishing Compass Solver reads the compass trail particles (never hides them).
        WishingCompassSolver.onParticle(packet);
        // Hunting > Galatea Mob Highlights > Invisibugs are found by their crit particles.
        HuntingFeatures.onParticle(packet);
        // Slayers > Wolf reads the Packmaster Soul's soul particles (never hides them).
        SvenPackmaster.onParticle(packet);
        if (BlazeSlayer.hideParticle() || EndermanSlayer.hideParticle(packet)) ci.cancel();
    }

    @Override
    public void slayerTitle(ClientboundSetTitleTextPacket packet, CallbackInfo ci) {
        if (BlazeSlayer.onTitle(packet.text())) ci.cancel();
    }
}
