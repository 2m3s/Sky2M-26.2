package com.epic60869.sky2m.features.combat;

import com.epic60869.sky2m.config.Sky2MConfig;
import com.epic60869.sky2m.custom.util.Compat;
import com.epic60869.sky2m.features.FeatureConfigs;
import com.epic60869.sky2m.features.core.RepoPattern;
import com.epic60869.sky2m.features.core.Sky2MAlerts;
import com.epic60869.sky2m.features.core.Sky2MLocation;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.HashSet;
import java.util.Set;
import java.util.regex.Matcher;

/**
 * Combat > Damage Numbers > Rend Damage in Chat: when you left-click with a Rend bow, the damage numbers that pop up
 * around your target over the next moment are added up and said in chat ("Rend: 12.4M damage (8 hits)"), so you can
 * tell how much a rend did before the next one. Hypixel doesn't say it itself.
 */
public final class RendDamage {
    private static final RepoPattern DAMAGE = RepoPattern.of("combat.RendDamage.DAMAGE", "^([^\\w\\s]{0,2})([\\d,]{1,15})([^\\w\\s]{0,3})$");
    /** How long after the click damage numbers still count (ticks). */
    private static final int WINDOW_TICKS = 20;
    /** Damage numbers this close to the target (or to the spot you aimed at) count. */
    private static final double RADIUS = 5.0;

    private static final Set<Integer> seen = new HashSet<>();
    private static boolean attackWasDown;
    private static int ticksLeft;
    private static Vec3 centre;
    private static double total;
    private static int hits;
    private static boolean seededSeen;

    private RendDamage() {}

    private static FeatureConfigs.DamageNumbers config() {
        Sky2MConfig c = Sky2MConfig.current();
        return c == null ? null : c.combat.damageNumbers;
    }

    public static void init() {
        ClientPlayConnectionEvents.JOIN.register((handler, sender, mc) -> reset());
        ClientTickEvents.END_CLIENT_TICK.register(RendDamage::tick);
    }

    private static void reset() {
        seen.clear();
        ticksLeft = 0;
        total = 0;
        hits = 0;
        centre = null;
        attackWasDown = false;
    }

    /** True when the item has the Rend enchantment (ultimate_rend). Public for the game test. */
    public static boolean hasRend(ItemStack stack) {
        return stack != null && !stack.isEmpty()
            && Compat.customDataView(stack).getCompoundOrEmpty("enchantments").getIntOr("ultimate_rend", 0) > 0;
    }

    private static void tick(Minecraft mc) {
        FeatureConfigs.DamageNumbers c = config();
        if (c == null || !c.rendChat || mc.level == null || mc.player == null || !Sky2MLocation.onSkyblock()) {
            if (ticksLeft > 0) reset();
            return;
        }
        boolean down = mc.options.keyAttack.isDown() && mc.gui.screen() == null;
        boolean clicked = down && !attackWasDown;
        attackWasDown = down;

        if (clicked && ticksLeft == 0 && hasRend(mc.player.getMainHandItem())) {
            // Damage numbers already floating before the click aren't this rend's.
            seen.clear();
            seededSeen = false;
            centre = mc.hitResult instanceof EntityHitResult hit ? hit.getEntity().position()
                : mc.hitResult != null ? mc.hitResult.getLocation() : mc.player.position();
            total = 0;
            hits = 0;
            ticksLeft = WINDOW_TICKS;
        }
        if (ticksLeft <= 0) return;

        Iterable<Entity> nearby = mc.level.getEntities(mc.player, mc.player.getBoundingBox().inflate(40));
        if (!seededSeen) {
            for (Entity e : nearby) seen.add(e.getId());
            seededSeen = true;
            // The click's own numbers may already be here this tick only if the server was quicker than a tick: rare.
        } else {
            double radiusSq = RADIUS * RADIUS;
            for (Entity e : nearby) {
                if (!seen.add(e.getId())) continue;
                Component name = e instanceof ArmorStand stand && stand.hasCustomName() ? stand.getCustomName()
                    : e instanceof Display.TextDisplay display ? display.getEntityData().get(Display.TextDisplay.DATA_TEXT_ID) : null;
                if (name == null) continue;
                Matcher m = DAMAGE.matcher(Sky2MLocation.strip(name.getString()).trim());
                if (!m.matches()) continue;
                Vec3 pos = e.position();
                double dx = pos.x - centre.x, dz = pos.z - centre.z;
                if (dx * dx + dz * dz > radiusSq) continue;
                try {
                    total += Double.parseDouble(m.group(2).replace(",", ""));
                    hits++;
                } catch (NumberFormatException ignored) {
                }
            }
        }
        if (--ticksLeft == 0) {
            if (hits > 0) Sky2MAlerts.chat(message(total, hits));
            seen.clear();
            centre = null;
        }
    }

    /** The chat line for a rend. Public for the game test. */
    public static Component message(double damage, int count) {
        return Component.literal("Rend: ").withStyle(ChatFormatting.RED)
            .append(Component.literal(CombatFeatures.formatCoins(damage)).withStyle(ChatFormatting.GOLD))
            .append(Component.literal(" damage (" + count + (count == 1 ? " hit)" : " hits)")).withStyle(ChatFormatting.GRAY));
    }
}
