package com.epic60869.sky2m.features.mining;

import com.epic60869.sky2m.config.Sky2MConfig;
import com.epic60869.sky2m.features.FeatureConfigs;
import com.epic60869.sky2m.features.core.Sky2MLocation;
import com.epic60869.sky2m.features.core.Sky2MWorldRender;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Jungle Temple skip waypoints for Crystal Nucleus runs, after Mado's Nucleus Utilities' temple waypoints
 * (Madobrick/Mado-s-Nucleus-Utilities, CC0-1.0): once both Kalhuiki Door Guardians have loaded, three waypoints are
 * placed at fixed offsets from the feet of the guardian further east (higher X), the etherwarp spot and the two spots
 * of the route that skips the temple's parkour to the Amethyst Crystal. Per lobby.
 */
public final class JungleTempleSkip {
    /** Offsets from the higher-X Door Guardian's feet, in route order. */
    private static final int[][] OFFSETS = {{3, 8, 63}, {29, -32, 65}, {29, -32, 48}};
    private static final int COLOUR = 0xAA00AA;
    /** Etherwarp reaches this far: waypoints further away are drawn dimmer. */
    private static final double ETHERWARP_RANGE = 61;
    private static final List<BlockPos> WAYPOINTS = new ArrayList<>();
    private static int ticks;

    private JungleTempleSkip() {}

    private static boolean enabled() {
        Sky2MConfig c = Sky2MConfig.current();
        return c != null && c.mining.features.jungleTempleSkip && Sky2MLocation.inCrystalHollows();
    }

    public static void init() {
        ClientPlayConnectionEvents.JOIN.register((handler, sender, mc) -> WAYPOINTS.clear());
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            if (++ticks % 20 != 0 || !WAYPOINTS.isEmpty() || !enabled() || mc.level == null || mc.player == null) return;
            List<Vec3> guardians = new ArrayList<>();
            for (Entity entity : mc.level.entitiesForRendering()) {
                if (entity instanceof AbstractClientPlayer || !entity.hasCustomName()) continue;
                String name = Sky2MLocation.strip(entity.getCustomName().getString()).toLowerCase(Locale.ROOT);
                if (name.contains("door guardian")) guardians.add(entity.position());
            }
            BlockPos anchor = anchor(guardians);
            if (anchor != null) WAYPOINTS.addAll(waypoints(anchor));
        });
        Sky2MWorldRender.register(collector -> {
            if (WAYPOINTS.isEmpty() || !enabled()) return;
            Minecraft mc = Minecraft.getInstance();
            if (mc.player == null) return;
            Vec3 eyes = mc.player.getEyePosition();
            float[] rgb = {(COLOUR >> 16 & 255) / 255f, (COLOUR >> 8 & 255) / 255f, (COLOUR & 255) / 255f};
            Vec3[] route = new Vec3[WAYPOINTS.size()];
            for (int i = 0; i < WAYPOINTS.size(); i++) {
                BlockPos pos = WAYPOINTS.get(i);
                Vec3 centre = Vec3.atCenterOf(pos);
                route[i] = centre;
                double distance = eyes.distanceTo(centre);
                float alpha = distance > ETHERWARP_RANGE ? 0.25f : 0.5f;
                collector.submitFilledBox(pos, rgb, alpha, true);
                collector.submitOutlinedBox(pos, rgb, 3f, true);
                float scale = (float) Math.max(1, Math.min(4, distance / 16));
                Vec3 label = centre.add(0, 1 + scale * 0.3, 0);
                collector.submitText(Component.literal("Temple Skip " + (i + 1)).withColor(COLOUR), label, scale, true);
                collector.submitText(Component.literal(Math.round(distance) + "m").withStyle(distance > ETHERWARP_RANGE ? ChatFormatting.GRAY : ChatFormatting.YELLOW),
                    label.add(0, -0.3 * scale, 0), scale * 0.8f, true);
            }
            if (route.length > 1) collector.submitLinesFromPoints(route, rgb, 0.8f, 2f, true);
        });
    }

    /**
     * The feet of the Door Guardian further east, once both are loaded (nametags within 4 blocks of each other count
     * as one), or null. Public for the game tests.
     */
    public static BlockPos anchor(List<Vec3> guardians) {
        List<Vec3> found = new ArrayList<>();
        for (Vec3 p : guardians) {
            boolean same = false;
            for (Vec3 q : found) {
                double dx = p.x - q.x, dz = p.z - q.z;
                if (dx * dx + dz * dz < 16) same = true;
            }
            if (!same) found.add(p);
        }
        if (found.size() < 2) return null;
        Vec3 east = found.get(0);
        for (Vec3 p : found) if (p.x > east.x) east = p;
        return BlockPos.containing(east);
    }

    /** The three skip waypoints from the guardian's feet. Public for the game tests. */
    public static List<BlockPos> waypoints(BlockPos anchor) {
        List<BlockPos> out = new ArrayList<>();
        for (int[] o : OFFSETS) out.add(anchor.offset(o[0], o[1], o[2]));
        return out;
    }
}
