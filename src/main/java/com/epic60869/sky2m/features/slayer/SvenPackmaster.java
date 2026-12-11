package com.epic60869.sky2m.features.slayer;

import com.epic60869.sky2m.config.Sky2MConfig;
import com.epic60869.sky2m.features.core.EntityGlow;
import com.epic60869.sky2m.features.core.RepoPattern;
import com.epic60869.sky2m.features.core.Sky2MAlerts;
import com.epic60869.sky2m.features.core.Sky2MHuds;
import com.epic60869.sky2m.features.core.Sky2MLocation;
import com.epic60869.sky2m.features.core.Sky2MWorldRender;
import com.google.gson.annotations.Expose;
import io.github.notenoughupdates.moulconfig.annotations.ConfigEditorBoolean;
import io.github.notenoughupdates.moulconfig.annotations.ConfigEditorColour;
import io.github.notenoughupdates.moulconfig.annotations.ConfigEditorSlider;
import io.github.notenoughupdates.moulconfig.annotations.ConfigOption;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;

/**
 * Sven Packmaster tier V (the Packmaster Soul and its four Alpha Chiefs: Warrior, Ranger, Howling and Explosive Wolf).
 * <p>
 * The Soul turns invisible and possesses one Chief; only killing that one makes the boss vulnerable, and hitting the
 * others gives Spectrerush. The game doesn't say which one it is, so this collects evidence for each Chief while the
 * Soul is invisible and highlights the one with the most:
 * <ul>
 *   <li>a Chief that walks off on its own (over 0.4 blocks a tick without being hit) is being driven: +10, once;</li>
 *   <li>the Chiefs' own attack sounds: evoker fangs (Howling), three llama spits within 2s (Ranger) and an enderman
 *       teleport (Explosive); an explosion next to the Explosive Wolf without a teleport first rules it out;</li>
 *   <li>soul particles (two at a time) next to a Chief: +4; the trail the Soul leaves when it flies into a Chief, seen
 *       just before it turns invisible, counts as that Chief acting;</li>
 *   <li>the Soul's nametag right over a Chief: +1.5 a tick.</li>
 * </ul>
 * Evidence fades by 10% a tick, a Chief at 1 health or less is stunned (out of the running), and the pick only changes
 * when another Chief is 2 ahead. It's shown once the Chief has acted or has 8 evidence.
 * <p>
 * Also: the Bloodfrenzy stacks (the number before the timer on the boss's nametag) in a HUD, a "right click" alert at
 * a chosen number of stacks, and muting the Wolf Repellent's two sounds. Written for Sky2M from the signals SkyHanni's
 * WolfSlayerFeatures reads (SkyHanni PR #6707, LGPL-2.1).
 */
public final class SvenPackmaster {
    /** "☠ Packmaster Soul 48.2M❤". */
    private static final RepoPattern BOSS = RepoPattern.of("slayer.SvenPackmaster.BOSS", "^(?:☠ )?Packmaster Soul\\b");
    /** "☠ Ranger Wolf 1.2M❤". */
    private static final RepoPattern CHIEF = RepoPattern.of("slayer.SvenPackmaster.CHIEF", "^(?:☠ )?(?<type>Warrior|Ranger|Howling|Explosive) Wolf\\b");
    /** "Vulnerable (2s) 1 03:18", "Vulnerable (5s) Protected (80%) 03:49", "03:58": the number before the time is Bloodfrenzy. */
    private static final RepoPattern TIMER = RepoPattern.of("slayer.SvenPackmaster.TIMER", "^.*?(?:(?<count>\\d+) )?\\d{1,2}:\\d{2}$");

    private static final double SEARCH_RANGE = 30;
    private static final double ACTED = 10, PARTICLE = 4, NAMETAG = 1.5, DECAY = 0.9;
    private static final double PICK_MIN = 3, SWITCH_MARGIN = 2, SHOW_AT = 8;
    /** The Soul must have been invisible this many ticks before movement and sounds count (it just possessed someone). */
    private static final int SETTLE_TICKS = 7;
    /** Wolf Repellent's two sounds and their exact pitches. */
    private static final float REPELLENT_RIPTIDE = 1.7936507f, REPELLENT_FIZZ = 1.5873016f;

    private static LivingEntity boss;
    private static Entity bossLabel;
    /** Your Alpha Chiefs and their kind ("Ranger"). */
    private static final Map<LivingEntity, String> chiefs = new HashMap<>();
    private static final Map<LivingEntity, Vec3> lastPositions = new HashMap<>();
    private static final Map<LivingEntity, Double> evidence = new HashMap<>();
    private static final Set<LivingEntity> acted = new HashSet<>();
    private static final Set<LivingEntity> ruledOut = new HashSet<>();
    private static final Deque<Long> rangerSpits = new ArrayDeque<>();
    private static boolean explosiveTeleported;
    private static LivingEntity possessed;
    /** The Chief to show: {@link #possessed} once it's sure enough. */
    private static LivingEntity shown;
    private static LivingEntity trailChief;
    private static long trailAt;
    private static int hiddenTicks;
    private static Integer bloodfrenzy;
    private static boolean bloodfrenzyAlerted;

    private SvenPackmaster() {}

    public static final class Config {
        @Expose
        @ConfigOption(name = "Possessed Alpha Chief", desc = "Tier V: while the Packmaster Soul is invisible, work out which Alpha Chief it possessed (from how the wolves move, their attack sounds, the soul particles and where the Soul's nametag is) and highlight it with POSSESSED over it. Kill that one: hitting the others gives Spectrerush.")
        @ConfigEditorBoolean
        public boolean highlight = true;

        @Expose
        @ConfigOption(name = "Highlight Colour", desc = "The possessed Chief's outline and line colour.")
        @ConfigEditorColour
        public String highlightColour = "0:255:255:85:255";

        @Expose
        @ConfigOption(name = "Line To Possessed", desc = "A line from your crosshair to the possessed Chief.")
        @ConfigEditorBoolean
        public boolean line = true;

        @Expose
        @ConfigOption(name = "Line Width", desc = "How thick the line is.")
        @ConfigEditorSlider(minValue = 1, maxValue = 10, minStep = 1)
        public int lineWidth = 3;

        @Expose
        @ConfigOption(name = "Bloodfrenzy Display", desc = "Your boss's Bloodfrenzy stacks on a HUD (move it in /s2 gui). Each stack makes it hit harder; right click to remove them.")
        @ConfigEditorBoolean
        public boolean bloodfrenzyDisplay = true;

        @Expose
        @ConfigOption(name = "Bloodfrenzy Alert", desc = "A title and a chat line when your boss reaches the number of Bloodfrenzy stacks below, so you remember to right click them away.")
        @ConfigEditorBoolean
        public boolean bloodfrenzyAlert = true;

        @Expose
        @ConfigOption(name = "Alert At Stacks", desc = "How many Bloodfrenzy stacks the alert waits for.")
        @ConfigEditorSlider(minValue = 1, maxValue = 15, minStep = 1)
        public int bloodfrenzyAlertStacks = 5;

        @Expose
        @ConfigOption(name = "Mute Wolf Repellent", desc = "Mute the Wolf Repellent's two sounds (the riptide whoosh and the fizz).")
        @ConfigEditorBoolean
        public boolean muteWolfRepellent = false;
    }

    private static Config config() {
        Sky2MConfig c = Sky2MConfig.current();
        return c == null ? null : c.slayers.wolf;
    }

    private static boolean solving() {
        Config c = config();
        return c != null && (c.highlight || c.line || c.bloodfrenzyDisplay || c.bloodfrenzyAlert);
    }

    public static void init() {
        ClientTickEvents.END_CLIENT_TICK.register(SvenPackmaster::tick);
        ClientPlayConnectionEvents.JOIN.register((handler, sender, mc) -> {
            chiefs.clear();
            resetFight();
        });
        Sky2MWorldRender.register(SvenPackmaster::render);
        EntityGlow.register(entity -> {
            Config c = config();
            return c != null && c.highlight && entity == shown && shown != null ? rgb(c.highlightColour) : -1;
        });
        Sky2MHuds.setting("sven_bloodfrenzy", () -> config() != null && config().bloodfrenzyDisplay);
        Sky2MHuds.setSettingsSearch("sven_bloodfrenzy", "Bloodfrenzy Display");
        Sky2MHuds.register("sven_bloodfrenzy", "Bloodfrenzy", () -> config() != null && config().bloodfrenzyDisplay,
            SvenPackmaster::hudLines, List.of(bloodfrenzyLine(3)), 20, 140);
    }

    private static List<Component> hudLines() {
        return boss == null || bloodfrenzy == null ? List.of() : List.of(bloodfrenzyLine(bloodfrenzy));
    }

    private static Component bloodfrenzyLine(int stacks) {
        return Component.literal("Bloodfrenzy: ").withStyle(ChatFormatting.RED)
            .append(Component.literal(String.valueOf(stacks)).withStyle(ChatFormatting.DARK_RED, ChatFormatting.BOLD));
    }

    private static void resetFight() {
        boss = null;
        bossLabel = null;
        hiddenTicks = 0;
        lastPositions.clear();
        bloodfrenzy = null;
        bloodfrenzyAlerted = false;
        trailChief = null;
        clearPossession();
    }

    private static void clearPossession() {
        possessed = null;
        shown = null;
        evidence.clear();
        acted.clear();
        ruledOut.clear();
        rangerSpits.clear();
        explosiveTeleported = false;
    }

    // ------------------------------------------------------------------------------------------ finding the fight

    private static void tick(Minecraft mc) {
        if (mc.player == null || mc.level == null || !solving() || !Sky2MLocation.onSkyblock() || !SlayerFeatures.onSlayerQuest()) {
            if (boss != null || !chiefs.isEmpty()) {
                chiefs.clear();
                resetFight();
            }
            return;
        }
        scan(mc);
        if (boss == null) return;
        readBloodfrenzy(mc);
        checkBloodfrenzyAlert();
        if (!boss.isInvisible()) {
            hiddenTicks = 0;
            clearPossession();
            lastPositions.clear();
            return;
        }
        hiddenTicks++;
        checkMovement();
        evidence.replaceAll((chief, value) -> value * DECAY);
        if (trailChief != null && System.currentTimeMillis() - trailAt < 1_000L) markActed(trailChief);
        trailChief = null;
        if (bossLabel != null) {
            Vec3 tag = bossLabel.position();
            addEvidence(NAMETAG, 1.5, chief -> horizontal(chief.position(), tag));
        }
        possessed = pick(evidence, possessed, live());
        shown = possessed != null && (acted.contains(possessed) || evidence.getOrDefault(possessed, 0.0) >= SHOW_AT) ? possessed : null;
    }

    /** Finds your Packmaster Soul (the one with your "Spawned by" line) and the Alpha Chiefs that are yours. */
    private static void scan(Minecraft mc) {
        String self = mc.player.getGameProfile().name().toLowerCase(Locale.ROOT);
        AABB area = mc.player.getBoundingBox().inflate(SEARCH_RANGE);
        List<Entity> bossLabels = new ArrayList<>();
        Map<Entity, String> chiefLabels = new HashMap<>();
        List<Entity> owners = new ArrayList<>();
        List<Entity> ownOwners = new ArrayList<>();
        for (Entity entity : mc.level.getEntities((Entity) null, area, e -> SlayerFeatures.nametag(e) != null)) {
            String text = SlayerFeatures.nametag(entity).getString();
            for (String line : Sky2MLocation.strip(text).split("\n")) {
                String trimmed = line.trim();
                if (BOSS.matcher(trimmed).find()) bossLabels.add(entity);
                Matcher chief = CHIEF.matcher(trimmed);
                if (chief.find()) chiefLabels.put(entity, chief.group("type"));
            }
            if (text.contains("Spawned by")) {
                owners.add(entity);
                if (SlayerFeatures.isOwnerTag(text, self)) ownOwners.add(entity);
            }
        }

        Entity label = null;
        for (Entity candidate : bossLabels) {
            if (nearOneOf(candidate, ownOwners)) {
                label = candidate;
                break;
            }
        }
        if (label == null) {
            if (boss != null) resetFight();
            chiefs.clear();
            return;
        }
        LivingEntity mob = SlayerFeatures.bossUnder(label);
        if (mob == null) return;
        if (mob != boss) {
            resetFight();
            boss = mob;
        }
        bossLabel = label;

        chiefs.keySet().removeIf(chief -> !chief.isAlive());
        for (Map.Entry<Entity, String> e : chiefLabels.entrySet()) {
            Entity chiefLabel = e.getKey();
            // Yours if your "Spawned by" line is on it; with no owner line near it, if it's nearer your boss than anyone's.
            boolean mine = nearOneOf(chiefLabel, ownOwners)
                || (!nearOneOf(chiefLabel, owners) && nearestBoss(chiefLabel, bossLabels) == label);
            if (!mine) continue;
            LivingEntity chief = SlayerFeatures.bossUnder(chiefLabel);
            if (chief != null && chief != boss) chiefs.put(chief, e.getValue());
        }
    }

    private static boolean nearOneOf(Entity label, List<Entity> others) {
        for (Entity other : others) {
            if (horizontal(label.position(), other.position()) <= 1.5 && Math.abs(label.getY() - other.getY()) <= 3.5) return true;
        }
        return false;
    }

    private static Entity nearestBoss(Entity label, List<Entity> bossLabels) {
        Entity best = null;
        double bestDistance = Double.MAX_VALUE;
        for (Entity bossTag : bossLabels) {
            double d = bossTag.distanceToSqr(label);
            if (d < bestDistance) {
                bestDistance = d;
                best = bossTag;
            }
        }
        return best;
    }

    /** The timer line by the boss's name: its first number is the Bloodfrenzy count (none shown: 0). */
    private static void readBloodfrenzy(Minecraft mc) {
        if (bossLabel == null) return;
        AABB near = bossLabel.getBoundingBox().inflate(1.2);
        for (Entity entity : mc.level.getEntities((Entity) null, near, e -> SlayerFeatures.nametag(e) != null)) {
            if (entity.distanceTo(bossLabel) > 1.2) continue;
            for (String line : Sky2MLocation.strip(SlayerFeatures.nametag(entity).getString()).split("\n")) {
                Integer stacks = bloodfrenzyOf(line.trim());
                if (stacks != null) {
                    bloodfrenzy = stacks;
                    return;
                }
            }
        }
    }

    /** "Vulnerable (2s) 1 03:18" -> 1, "03:58" -> 0, other lines -> null. */
    public static Integer bloodfrenzyOf(String line) {
        if (line.contains("❤") || line.startsWith("Spawned by")) return null;
        Matcher m = TIMER.matcher(line);
        if (!m.matches()) return null;
        String count = m.group("count");
        return count == null ? 0 : Integer.parseInt(count);
    }

    private static void checkBloodfrenzyAlert() {
        Config c = config();
        int stacks = bloodfrenzy == null ? 0 : bloodfrenzy;
        if (c == null || !c.bloodfrenzyAlert || stacks < c.bloodfrenzyAlertStacks) {
            bloodfrenzyAlerted = false;
            return;
        }
        if (bloodfrenzyAlerted) return;
        bloodfrenzyAlerted = true;
        Sky2MAlerts.title(Component.literal("RIGHT CLICK!").withStyle(ChatFormatting.RED, ChatFormatting.BOLD),
            Component.literal(stacks + " Bloodfrenzy").withStyle(ChatFormatting.GRAY), true);
        Sky2MAlerts.chat(Component.literal("Your Packmaster Soul has " + stacks + " Bloodfrenzy stacks: right click to remove them!")
            .withStyle(ChatFormatting.RED));
    }

    // ------------------------------------------------------------------------------------------ evidence

    private static List<LivingEntity> live() {
        List<LivingEntity> out = new ArrayList<>();
        for (LivingEntity chief : chiefs.keySet()) if (!stunned(chief) && !ruledOut.contains(chief)) out.add(chief);
        return out;
    }

    private static boolean stunned(LivingEntity chief) {
        return chief.getHealth() <= 1f;
    }

    private static void checkMovement() {
        for (LivingEntity chief : chiefs.keySet()) {
            Vec3 now = chief.position();
            Vec3 last = lastPositions.put(chief, now);
            if (last != null && hiddenTicks > SETTLE_TICKS && chief.hurtTime == 0 && horizontal(now, last) > 0.4) markActed(chief);
        }
    }

    private static void markActed(LivingEntity chief) {
        if (ruledOut.contains(chief) || !acted.add(chief)) return;
        evidence.merge(chief, ACTED, Double::sum);
    }

    private static void ruleOut(LivingEntity chief) {
        ruledOut.add(chief);
        evidence.remove(chief);
    }

    private static void addEvidence(double amount, double radius, java.util.function.ToDoubleFunction<LivingEntity> distance) {
        LivingEntity best = null;
        double bestDistance = Double.MAX_VALUE;
        for (LivingEntity chief : live()) {
            double d = distance.applyAsDouble(chief);
            if (d < bestDistance) {
                bestDistance = d;
                best = chief;
            }
        }
        if (best != null && bestDistance <= radius) evidence.merge(best, amount, Double::sum);
    }

    /**
     * The Chief to call possessed: the one with the most evidence (over 3), but the current pick stays unless another
     * is 2 ahead of it, so the highlight doesn't flicker between two close ones.
     */
    public static <T> T pick(Map<T, Double> evidence, T current, java.util.Collection<T> candidates) {
        T keep = current != null && candidates.contains(current) ? current : null;
        T best = null;
        double bestScore = Double.NEGATIVE_INFINITY;
        for (Map.Entry<T, Double> e : evidence.entrySet()) {
            if (!candidates.contains(e.getKey())) continue;
            if (e.getValue() > bestScore) {
                bestScore = e.getValue();
                best = e.getKey();
            }
        }
        if (best == null || bestScore <= PICK_MIN) return keep;
        if (keep != null && best != keep && bestScore < evidence.getOrDefault(keep, 0.0) + SWITCH_MARGIN) return keep;
        return best;
    }

    private static LivingEntity chief(String type) {
        for (Map.Entry<LivingEntity, String> e : chiefs.entrySet()) if (e.getValue().equals(type)) return e.getKey();
        return null;
    }

    /**
     * From the sound mixin. Reads the Chiefs' attack sounds while the Soul is hidden; true to mute the sound (Wolf
     * Repellent, when Mute Wolf Repellent is on).
     */
    public static boolean onSound(String name, float pitch, double x, double y, double z) {
        Config c = config();
        if (c == null) return false;
        if (c.muteWolfRepellent && Sky2MLocation.onSkyblock()
            && (("item.trident.riptide_1".equals(name) && pitch == REPELLENT_RIPTIDE)
                || ("entity.generic.extinguish_fire".equals(name) && pitch == REPELLENT_FIZZ))) {
            return true;
        }
        if (boss == null || hiddenTicks <= SETTLE_TICKS) return false;
        switch (name) {
            case "entity.evoker_fangs.attack" -> {
                LivingEntity howling = chief("Howling");
                if (howling != null) markActed(howling);
            }
            case "entity.llama.spit" -> {
                long now = System.currentTimeMillis();
                rangerSpits.addLast(now);
                while (!rangerSpits.isEmpty() && now - rangerSpits.peekFirst() > 2_000L) rangerSpits.removeFirst();
                LivingEntity ranger = chief("Ranger");
                if (rangerSpits.size() >= 3 && ranger != null) markActed(ranger);
            }
            case "entity.enderman.teleport" -> {
                LivingEntity explosive = chief("Explosive");
                if (explosive != null) {
                    explosiveTeleported = true;
                    markActed(explosive);
                }
            }
            case "entity.generic.explode" -> {
                LivingEntity explosive = chief("Explosive");
                if (explosive != null && !explosiveTeleported && explosive.position().distanceTo(new Vec3(x, y, z)) < 4) ruleOut(explosive);
            }
            default -> {}
        }
        return false;
    }

    /** From the particle mixin: soul particles, two at a time, near a Chief. Never hides them. */
    public static void onParticle(ClientboundLevelParticlesPacket packet) {
        if (boss == null || packet.getParticle().getType() != ParticleTypes.SOUL || packet.getCount() != 2) return;
        Vec3 at = new Vec3(packet.getX(), packet.getY(), packet.getZ());
        java.util.function.ToDoubleFunction<LivingEntity> distance = chief -> chief.position().add(0, 0.5, 0).distanceTo(at);
        if (boss.isInvisible()) {
            addEvidence(PARTICLE, 2.0, distance);
            return;
        }
        // Visible: the Soul's trail as it flies into a Chief. If it turns invisible within a second, that Chief acted.
        for (LivingEntity chief : chiefs.keySet()) {
            if (!stunned(chief) && distance.applyAsDouble(chief) <= 1.0) {
                trailChief = chief;
                trailAt = System.currentTimeMillis();
                return;
            }
        }
    }

    // ------------------------------------------------------------------------------------------ drawing

    private static void render(com.epic60869.sky2m.sb.utils.render.primitive.PrimitiveCollector collector) {
        Config c = config();
        Minecraft mc = Minecraft.getInstance();
        LivingEntity target = shown;
        if (c == null || target == null || mc.player == null || !target.isAlive() || target.distanceTo(mc.player) > SEARCH_RANGE) return;
        float partial = mc.getDeltaTracker().getGameTimeDeltaPartialTick(true);
        Vec3 pos = target.getPosition(partial);
        if (c.highlight) {
            collector.submitText(Component.literal("POSSESSED").withStyle(ChatFormatting.LIGHT_PURPLE, ChatFormatting.BOLD),
                pos.add(0, target.getBbHeight() + 0.5, 0), 1.0f, true);
        }
        if (c.line && mc.player.hasLineOfSight(target)) {
            collector.submitLineFromCursor(pos.add(0, target.getBbHeight() / 2, 0), colour(c.highlightColour), 1f, c.lineWidth);
        }
    }

    private static double horizontal(Vec3 a, Vec3 b) {
        double dx = a.x - b.x, dz = a.z - b.z;
        return Math.sqrt(dx * dx + dz * dz);
    }

    private static int rgb(String value) {
        try {
            return com.epic60869.sky2m.custom.util.ChromaColours.parse(value).getEffectiveColourRGB() & 0xFFFFFF;
        } catch (Exception e) {
            return 0xFF55FF;
        }
    }

    private static float[] colour(String value) {
        int rgb = rgb(value);
        return new float[]{((rgb >> 16) & 0xFF) / 255f, ((rgb >> 8) & 0xFF) / 255f, (rgb & 0xFF) / 255f};
    }
}
