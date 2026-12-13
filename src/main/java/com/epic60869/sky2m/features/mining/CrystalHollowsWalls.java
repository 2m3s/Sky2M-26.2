// Ported from SkyHanni (https://github.com/hannibal002/SkyHanni), CrystalHollowsWalls, licensed under LGPL-2.1.
package com.epic60869.sky2m.features.mining;

import com.epic60869.sky2m.config.Sky2MConfig;
import com.epic60869.sky2m.features.core.Sky2MLocation;
import com.epic60869.sky2m.features.core.Sky2MWorldRender;
import com.epic60869.sky2m.sb.utils.render.primitive.PrimitiveCollector;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Mining > Area Walls: see-through walls between the Crystal Hollows' zones, like SkyHanni's. The Hollows is a 1024 x
 * 1024 square cut into four quarters at x = 513 and z = 513 (Jungle, Mithril Deposits, Goblin Holdout, Precursor
 * Remnants) around the Nucleus in the middle, with the Magma Fields below y = 65 (heat starts at 64).
 * <p>
 * Only the walls of the zone you're in are drawn: the two walls to the neighbouring quarters in their colours, the
 * Nucleus' sides in white and the heat line as a red floor. Each one only shows when you're near it: it fades in from
 * {@link #RANGE} blocks away and is at full strength within {@link #FULL}, so the rest of the Hollows stays clear. Below the heat line the floor is drawn from underneath in
 * each quarter's colour, and in the Nucleus (when turned on) its sides are drawn from the inside.
 */
public final class CrystalHollowsWalls {
    private enum Area {
        MITHRIL(0x55FF55), PRECURSOR(0x5555FF), JUNGLE(0xFF55FF), GOBLIN(0xFFAA00), HEAT(0xFF5555), NUCLEUS(0xFFFFFF);

        final float[] rgb;

        Area(int colour) {
            rgb = new float[]{(colour >> 16 & 0xFF) / 255f, (colour >> 8 & 0xFF) / 255f, (colour & 0xFF) / 255f};
        }
    }

    private static final float ALPHA = 60 / 255f;
    /** A wall shows from this many blocks away, at full strength from {@link #FULL} in. */
    private static final double RANGE = 24, FULL = 6;
    /** Walls are cut to this many blocks around you (well past {@link #RANGE}, so the cut is never seen). */
    private static final double CLIP = 64;
    /** Where you are this frame, for each wall's distance. */
    private static Vec3 viewer = Vec3.ZERO;
    /** Walls are pushed this far out of the zone you're in, so they don't flicker against each other. */
    private static final double SHIFT = 0.02;
    /** Heat is on at y 64 and below; the line is drawn one above, the top of the Magma Fields. */
    private static final double HEAT_HEIGHT = 65, MAX_HEIGHT = 190;
    private static final double MIN = 0, MIDDLE = 513, MAX = 1024;
    /** Hypixel's Nucleus isn't quite centred. */
    private static final AABB NUCLEUS = new AABB(463, HEAT_HEIGHT, 460, 560, MAX_HEIGHT, 563);
    private static final AABB NUCLEUS_OUT = NUCLEUS.inflate(SHIFT);

    private CrystalHollowsWalls() {}

    public static void init() {
        Sky2MWorldRender.register(CrystalHollowsWalls::render);
    }

    /** The zone at a position, as the walls see it: "heat", "nucleus", "jungle", "mithril", "goblin" or "precursor". */
    public static String zone(double x, double y, double z) {
        if (y < HEAT_HEIGHT) return "heat";
        if (NUCLEUS.contains(x, y, z)) return "nucleus";
        if (x > MIDDLE) return z > MIDDLE ? "precursor" : "mithril";
        return z > MIDDLE ? "goblin" : "jungle";
    }

    private static void render(PrimitiveCollector collector) {
        Sky2MConfig c = Sky2MConfig.current();
        Minecraft mc = Minecraft.getInstance();
        if (c == null || !c.mining.features.areaWalls || mc.player == null || !Sky2MLocation.inCrystalHollows()) return;
        Vec3 at = mc.player.position();
        viewer = mc.player.getEyePosition();
        switch (zone(at.x, at.y, at.z)) {
            case "heat" -> drawHeat(collector);
            case "nucleus" -> {
                if (c.mining.features.areaWallsInNucleus) drawNucleus(collector);
            }
            case "precursor" -> drawArea(collector, false, false, Area.MITHRIL, Area.GOBLIN);
            case "mithril" -> drawArea(collector, false, true, Area.PRECURSOR, Area.JUNGLE);
            case "goblin" -> drawArea(collector, true, false, Area.JUNGLE, Area.PRECURSOR);
            default -> drawArea(collector, true, true, Area.GOBLIN, Area.MITHRIL);
        }
    }

    /**
     * A quarter's walls. {@code minX}/{@code minZ}: which side of the middle lines the quarter is on. {@code alongX} is
     * the colour of the quarter across the z = 513 wall, {@code alongZ} the one across the x = 513 wall.
     */
    private static void drawArea(PrimitiveCollector out, boolean minX, boolean minZ, Area alongX, Area alongZ) {
        double nucleusX = minX ? NUCLEUS_OUT.minX : NUCLEUS_OUT.maxX;
        double middleX = minX ? MIDDLE - SHIFT : MIDDLE + SHIFT;
        double x = minX ? MIN : MAX;
        double nucleusZ = minZ ? NUCLEUS_OUT.minZ : NUCLEUS_OUT.maxZ;
        double middleZ = minZ ? MIDDLE - SHIFT : MIDDLE + SHIFT;
        double z = minZ ? MIN : MAX;
        double heat = HEAT_HEIGHT + SHIFT;

        drawHeatFloor(out, Area.HEAT, heat, nucleusX, middleX, x, nucleusZ, middleZ, z);
        Vec3 nucleusCorner = new Vec3(nucleusX, heat, nucleusZ);
        Vec3 xSide = new Vec3(nucleusX, heat, middleZ);
        Vec3 zSide = new Vec3(middleX, heat, nucleusZ);
        quad(out, xSide, new Vec3(nucleusX, MAX_HEIGHT, middleZ), new Vec3(x, heat, middleZ), alongX);
        quad(out, zSide, new Vec3(middleX, MAX_HEIGHT, nucleusZ), new Vec3(middleX, heat, z), alongZ);
        quad(out, xSide, nucleusCorner, new Vec3(nucleusX, MAX_HEIGHT, middleZ), Area.NUCLEUS);
        quad(out, zSide, nucleusCorner, new Vec3(middleX, MAX_HEIGHT, nucleusZ), Area.NUCLEUS);
    }

    /** Below the heat line: the ceiling over each quarter in its colour, and over the Nucleus in white. */
    private static void drawHeat(PrimitiveCollector out) {
        double heat = HEAT_HEIGHT - SHIFT;
        quad(out, new Vec3(NUCLEUS.minX, heat, NUCLEUS.minZ), new Vec3(NUCLEUS.maxX, heat, NUCLEUS.minZ),
            new Vec3(NUCLEUS.minX, heat, NUCLEUS.maxZ), Area.NUCLEUS);
        heatQuarter(out, false, false, Area.PRECURSOR, heat);
        heatQuarter(out, false, true, Area.MITHRIL, heat);
        heatQuarter(out, true, false, Area.GOBLIN, heat);
        heatQuarter(out, true, true, Area.JUNGLE, heat);
    }

    private static void heatQuarter(PrimitiveCollector out, boolean minX, boolean minZ, Area area, double heat) {
        drawHeatFloor(out, area, heat, minX ? NUCLEUS.minX : NUCLEUS.maxX, MIDDLE, minX ? MIN : MAX,
            minZ ? NUCLEUS.minZ : NUCLEUS.maxZ, MIDDLE, minZ ? MIN : MAX);
    }

    /** The flat part of a quarter at the heat line, as three pieces around the Nucleus' corner. */
    private static void drawHeatFloor(PrimitiveCollector out, Area area, double heat, double nucleusX, double middleX,
                                      double x, double nucleusZ, double middleZ, double z) {
        Vec3 corner = new Vec3(nucleusX, heat, nucleusZ);
        quad(out, corner, new Vec3(nucleusX, heat, z), new Vec3(middleX, heat, nucleusZ), area);
        quad(out, corner, new Vec3(x, heat, nucleusZ), new Vec3(nucleusX, heat, middleZ), area);
        quad(out, corner, new Vec3(x, heat, nucleusZ), new Vec3(nucleusX, heat, z), area);
    }

    /** Inside the Nucleus: its floor in red and each side, up to the middle lines, in the colour of the quarter behind it. */
    private static void drawNucleus(PrimitiveCollector out) {
        AABB box = NUCLEUS.inflate(-SHIFT);
        double lo = box.minY, hi = box.maxY;
        Vec3 jungle = new Vec3(box.minX, lo, box.minZ), goblin = new Vec3(box.minX, lo, box.maxZ);
        Vec3 precursor = new Vec3(box.maxX, lo, box.maxZ), mithril = new Vec3(box.maxX, lo, box.minZ);
        quad(out, jungle, goblin, mithril, Area.HEAT);
        side(out, jungle, hi, new Vec3(box.minX, lo, MIDDLE), new Vec3(MIDDLE, lo, box.minZ), Area.JUNGLE);
        side(out, precursor, hi, new Vec3(box.maxX, lo, MIDDLE), new Vec3(MIDDLE, lo, box.maxZ), Area.PRECURSOR);
        side(out, goblin, hi, new Vec3(box.minX, lo, MIDDLE), new Vec3(MIDDLE, lo, box.maxZ), Area.GOBLIN);
        side(out, mithril, hi, new Vec3(box.maxX, lo, MIDDLE), new Vec3(MIDDLE, lo, box.minZ), Area.MITHRIL);
    }

    private static void side(PrimitiveCollector out, Vec3 corner, double top, Vec3 alongX, Vec3 alongZ, Area area) {
        Vec3 up = new Vec3(corner.x, top, corner.z);
        quad(out, corner, up, alongX, area);
        quad(out, corner, up, alongZ, area);
    }

    /**
     * The rectangle with corners a, b, c and b + c - a, drawn from both sides when you're near it. Every wall here is
     * flat along one axis, so it's cut down to the part within {@link #CLIP} blocks of you: a quad hundreds of blocks
     * long gets clipped badly against the camera and seems to slide as you turn. It's drawn with depth, so blocks in
     * front of it hide it, like SkyHanni's, which is what keeps it looking fixed in place.
     */
    private static void quad(PrimitiveCollector out, Vec3 a, Vec3 b, Vec3 c, Area area) {
        Vec3 d = b.add(c).subtract(a);
        float alpha = (float) (ALPHA * fade(distance(viewer, a, b, c, d)));
        if (alpha <= 0) return;
        double minX = Math.max(min(a.x, b.x, c.x, d.x), viewer.x - CLIP), maxX = Math.min(max(a.x, b.x, c.x, d.x), viewer.x + CLIP);
        double minY = Math.max(min(a.y, b.y, c.y, d.y), viewer.y - CLIP), maxY = Math.min(max(a.y, b.y, c.y, d.y), viewer.y + CLIP);
        double minZ = Math.max(min(a.z, b.z, c.z, d.z), viewer.z - CLIP), maxZ = Math.min(max(a.z, b.z, c.z, d.z), viewer.z + CLIP);
        if (minX > maxX || minY > maxY || minZ > maxZ) return;
        Vec3[] rect;
        if (maxX - minX < 1e-6) {
            rect = new Vec3[]{new Vec3(minX, minY, minZ), new Vec3(minX, maxY, minZ), new Vec3(minX, maxY, maxZ), new Vec3(minX, minY, maxZ)};
        } else if (maxZ - minZ < 1e-6) {
            rect = new Vec3[]{new Vec3(minX, minY, minZ), new Vec3(minX, maxY, minZ), new Vec3(maxX, maxY, minZ), new Vec3(maxX, minY, minZ)};
        } else {
            rect = new Vec3[]{new Vec3(minX, minY, minZ), new Vec3(maxX, minY, minZ), new Vec3(maxX, minY, maxZ), new Vec3(minX, minY, maxZ)};
        }
        out.submitQuad(rect, area.rgb, alpha, false);
        out.submitQuad(new Vec3[]{rect[0], rect[3], rect[2], rect[1]}, area.rgb, alpha, false);
    }

    private static double min(double a, double b, double c, double d) {
        return Math.min(Math.min(a, b), Math.min(c, d));
    }

    private static double max(double a, double b, double c, double d) {
        return Math.max(Math.max(a, b), Math.max(c, d));
    }

    /** 1 within {@link #FULL} blocks, 0 from {@link #RANGE}, in between linearly. Public for the game test. */
    public static double fade(double distance) {
        return Math.max(0, Math.min(1, (RANGE - distance) / (RANGE - FULL)));
    }

    /** How far {@code p} is from a wall: every wall here is flat along an axis, so its box is the wall itself. */
    private static double distance(Vec3 p, Vec3 a, Vec3 b, Vec3 c, Vec3 d) {
        double minX = Math.min(Math.min(a.x, b.x), Math.min(c.x, d.x)), maxX = Math.max(Math.max(a.x, b.x), Math.max(c.x, d.x));
        double minY = Math.min(Math.min(a.y, b.y), Math.min(c.y, d.y)), maxY = Math.max(Math.max(a.y, b.y), Math.max(c.y, d.y));
        double minZ = Math.min(Math.min(a.z, b.z), Math.min(c.z, d.z)), maxZ = Math.max(Math.max(a.z, b.z), Math.max(c.z, d.z));
        double dx = Math.max(0, Math.max(minX - p.x, p.x - maxX));
        double dy = Math.max(0, Math.max(minY - p.y, p.y - maxY));
        double dz = Math.max(0, Math.max(minZ - p.z, p.z - maxZ));
        return Math.sqrt(dx * dx + dy * dy + dz * dz);
    }
}
