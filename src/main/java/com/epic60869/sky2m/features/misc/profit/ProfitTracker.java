package com.epic60869.sky2m.features.misc.profit;

import com.epic60869.sky2m.features.core.RepoPattern;

import com.epic60869.sky2m.config.Sky2MConfig;
import com.epic60869.sky2m.price.Sky2MCraftHelper;
import com.epic60869.sky2m.price.Sky2MPriceTooltip;
import com.epic60869.sky2m.custom.RepoItems;
import com.epic60869.sky2m.custom.util.Compat;
import com.epic60869.sky2m.features.FeatureConfigs;
import com.epic60869.sky2m.features.core.Sky2MChat;
import com.epic60869.sky2m.features.core.Sky2MHuds;
import com.epic60869.sky2m.features.core.Sky2MLocation;
import com.epic60869.sky2m.features.fishing.FishingData;
import com.epic60869.sky2m.features.garden.Crops;
import com.epic60869.sky2m.features.slayer.SlayerArea;
import com.epic60869.sky2m.features.slayer.SlayerBossProfit;
import com.epic60869.sky2m.features.slayer.SlayerQuestCost;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.annotations.Expose;
import com.google.gson.reflect.TypeToken;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents;
import net.fabricmc.fabric.api.event.client.player.ClientPlayerBlockBreakEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Profit Trackers, ported from Skysoft's Profit Tracker (https://github.com/Akinsoft/Skysoft, features/profit/,
 * config/ProfitTrackerConfig.kt and data/profit_tracker_presets.json, LGPL-3.0). What Fishing, Foraging and the
 * Mythological Ritual count follows SkyHanni instead (FishingProfitTracker with SkyHanni-REPO's FishingProfitItems and
 * coins from catch messages, ForagingTracker's logs and TreeGiftBonusDrops, DianaProfitTracker's drops); Farming and
 * Mining stay Skysoft's. One tracker per activity: Farming,
 * Fishing, Foraging, Mining, the Mythological Ritual and the six slayers, each shown while you're doing it (where the
 * preset's islands and areas say, with a fishing rod cast or a spade in your hotbar).
 * The six slayer trackers follow SkyHanni's SlayerProfitTracker (https://github.com/hannibal002/SkyHanni, LGPL-2.1)
 * instead: they count and show only while you have that slayer's quest and are in one of its areas (SkyHanni's
 * island graph areas, {@link SlayerArea}), count only that slayer's drops (SkyHanni's SlayerProfitTrackerItems),
 * mob kill coins (purse gains with no menu open for 2 seconds), the spawn cost actually paid (or taken from the bank
 * by auto-slayer) and a boss for each "SLAYER QUEST COMPLETE!".
 * Items count when they come into your inventory (not from a chest or menu) or your sacks, if the preset tracks them;
 * crops Replenish takes back are taken off again, and items a compactor (or supercrafting) turns into enchanted or
 * compacted ones move over to what they became, down every one-input recipe in the NEU repo. Coins (Bountiful,
 * mob kills), quest costs, Kernels, the activity's actions (pests vacuumed, catches, burrows dug, bosses killed),
 * profit per hour and uptime (paused when you stop) are kept for this session, today and in total. The HUD is drawn
 * by {@link ProfitTrackerHud}.
 */
public final class ProfitTracker {
    public enum Period {
        SESSION("Session"), TODAY("Today"), TOTAL("Total");

        public final String label;

        Period(String label) {
            this.label = label;
        }

        @Override
        public String toString() {
            return label;
        }
    }

    public enum Preset {
        ZOMBIE("Zombie Slayer", "Mob Kill Coins", "Bosses Killed", true),
        SPIDER("Spider Slayer", "Mob Kill Coins", "Bosses Killed", true),
        WOLF("Wolf Slayer", "Mob Kill Coins", "Bosses Killed", true),
        ENDERMAN("Enderman Slayer", "Mob Kill Coins", "Bosses Killed", true),
        BLAZE("Blaze Slayer", "Mob Kill Coins", "Bosses Killed", true),
        VAMPIRE("Vampire Slayer", "Mob Kill Coins", "Bosses Killed", true),
        FARMING("Farming", "Bountiful Coins", "Pests Vacuumed", false),
        FISHING("Fishing", "Fished Coins", "Catches", true),
        FORAGING("Foraging", "Mob Kill Coins", "Bosses Killed", false),
        MINING("Mining", "Mob Kill Coins", "Bosses Killed", false),
        MYTHOLOGICAL_RITUAL("Mythological Ritual", "Coins", "Burrows Dug", true);

        public final String displayName;
        public final String coinLabel;
        public final String actionLabel;
        final boolean requiresPreference;

        Preset(String displayName, String coinLabel, String actionLabel, boolean requiresPreference) {
            this.displayName = displayName;
            this.coinLabel = coinLabel;
            this.actionLabel = actionLabel;
            this.requiresPreference = requiresPreference;
        }

        boolean slayer() {
            return ordinal() <= VAMPIRE.ordinal();
        }

        /** The slayer's name in SkyHanni's drop lists and areas ("Revenant Horror"...), or null. */
        String slayerName() {
            return switch (this) {
                case ZOMBIE -> "Revenant Horror";
                case SPIDER -> "Tarantula Broodfather";
                case WOLF -> "Sven Packmaster";
                case ENDERMAN -> "Voidgloom Seraph";
                case BLAZE -> "Inferno Demonlord";
                case VAMPIRE -> "Riftstalker Bloodfiend";
                default -> null;
            };
        }
    }

    /** One period's numbers. */
    static final class Stats {
        @Expose Map<String, Long> items = new LinkedHashMap<>();
        @Expose double coins;
        @Expose long kernels;
        @Expose long actions;
        @Expose Map<String, Long> pestKills = new LinkedHashMap<>();
        @Expose long activeMs;
        @Expose long costs;
    }

    static final class Saved {
        @Expose Stats total = new Stats();
        @Expose Stats today = new Stats();
        /** The day {@link #today} is for (epoch day), so it starts again at midnight. */
        @Expose long day;
    }

    private record PresetData(boolean anyIsland, Set<String> islands, Set<String> areas, Map<String, Set<String>> islandAreas, Set<String> items) {}

    /** Crafting an item from one kind of item, e.g. 160 Wheat -> 1 Enchanted Wheat. */
    private record Conversion(String input, int inputCount, int outputCount) {}

    private static final RepoPattern PEST_KILL = RepoPattern.of("misc.profit.ProfitTracker.PEST_KILL", "^You received (\\d+)x (.+) for killing an? (.+)!$");
    private static final String KERNEL_DONATION = "[NPC] Feast Chef Ted: Thanks for the donation! I've added a Kernel to your purse.";
    private static final RepoPattern TREASURE_CATCH = RepoPattern.of("misc.profit.ProfitTracker.TREASURE_CATCH", "^. (?:GOOD|GREAT|OUTSTANDING|MUSICAL) CATCH!|^. (?:GOOD|GREAT|OUTSTANDING) JUNK CATCH!|^. TROPHY (?:FISH|FROG)!");
    private static final RepoPattern FISHED_COINS = RepoPattern.of("misc.profit.ProfitTracker.FISHED_COINS", "CATCH! You caught ([\\d,]+) Coins!");
    private static final long BOUNTIFUL_WINDOW_MS = 2_000L;
    private static final long COMPACTION_WINDOW_MS = 60_000L;
    private static final long SACK_WINDOW_MS = 60_000L;
    private static final Gson GSON = new GsonBuilder().excludeFieldsWithoutExposeAnnotation().setPrettyPrinting().create();

    private static final Map<Preset, PresetData> PRESETS = new EnumMap<>(Preset.class);
    private static final Map<Preset, Saved> SAVED = new EnumMap<>(Preset.class);
    private static final Map<Preset, Stats> SESSION = new EnumMap<>(Preset.class);
    private static final Map<Preset, Long> lastActivity = new EnumMap<>(Preset.class);
    /** Item quantities that just changed: "PRESET:ITEM" -> when. */
    static final Map<String, Long> HIGHLIGHTS = new ConcurrentHashMap<>();
    private static final Map<String, Conversion> conversions = new ConcurrentHashMap<>();
    /** Every item a preset's list names, the bottom of the compaction chains. */
    private static final Set<String> PRESET_ITEMS = new HashSet<>();
    /** Items whose recipe was looked up to see if they're compacted from a tracked item: id -> lookup finished. */
    private static final Map<String, Boolean> lookups = new ConcurrentHashMap<>();
    /** An item that came in before its recipe was known (maybe a compactor's Enchanted Moonflower), waiting for it. */
    private record Pending(Preset preset, String id, long amount, long at) {}
    private static final List<Pending> pendingGains = new ArrayList<>();
    private static final Map<String, Integer> replenishCosts = new HashMap<>();
    private static final Map<String, long[]> removals = new HashMap<>();

    private static Path file;
    private static boolean dirty;
    private static int ticks;
    private static long lastTick;
    private static Map<String, Integer> lastInventory;
    /** The inventory before the open menu, to see what it used up. */
    private static Map<String, Integer> beforeScreen;
    /** When a crafting menu ("Craft Item" or an item's recipe, where you supercraft) was last open. */
    private static long lastCraftingAt;
    /** When a menu was last open, and a Sack menu: SkyHanni ignores purse gains for 2s after a menu, sack changes for 10s after a Sack. */
    private static long lastScreenAt, lastSackMenuAt;

    /**
     * Bought items (Auction House, Bazaar) aren't profit. The item can come in a moment before or after the chat
     * message, so gains are kept for a few seconds ({@link #recentGains}) to take back, and gains just after a
     * purchase aren't counted.
     */
    private static final Pattern BOUGHT = Pattern.compile(
        "^(?:You purchased|You claimed|\\[Bazaar] Bought|\\[Bazaar] Claimed) (?:(\\d[\\d,]*)x )?(.+?) (?:for|from|worth) .*");
    private static final long BOUGHT_WINDOW_MS = 3_000L;
    private static long boughtAt;
    private record Gain(Preset preset, String id, long amount, long at) {}
    private static final List<Gain> recentGains = new ArrayList<>();

    /** "Moved 64 Mithril from your Sacks to your inventory." (/gfs): those coming into your inventory aren't new. */
    private static final RepoPattern FROM_SACKS = RepoPattern.of("misc.profit.ProfitTracker.FROM_SACKS", "^Moved ([0-9,]+) (.+?) from your Sacks to your inventory\\.?$");
    /** How long items moved out of (or back into) your sacks or inventory are kept from counting as new when they arrive. */
    private static final long MOVED_WINDOW_MS = 60_000L;
    /** Items taken out of your sacks (/gfs, a negative [Sacks] change): id -> {amount, until}. Inventory gains use them up. */
    private static final Map<String, long[]> outOfSacks = new HashMap<>();
    /**
     * Items that left your inventory by being dropped, put in a sack or moved in your own inventory screen: id ->
     * {amount, until}. Picking them up again (into your inventory or your sacks) uses them up.
     */
    private static final Map<String, long[]> putAway = new HashMap<>();
    /** Items another tab of /s2 session counts (a Crystal Nucleus bundle): id -> {amount, until}. */
    private static final Map<String, long[]> elsewhere = new HashMap<>();
    /** When the drop key was last held, and whether a menu other than your inventory or a sack was open since the last check. */
    private static long lastDropKeyAt;
    private static boolean otherMenuSeen;
    private static double lastPurse = -1;
    private static long lastFarmed;
    private static Preset shownPreset;
    /** The preset counting before the current one, and when you left it: sack drops arrive a while later. */
    private static Preset previousPreset;
    private static Preset lastCounting;
    private static long previousPresetLeftAt;
    private static boolean conversionsRequested;

    private ProfitTracker() {}

    static FeatureConfigs.ProfitTrackerSettings config(Preset preset) {
        Sky2MConfig c = Sky2MConfig.current();
        if (c == null) return null;
        FeatureConfigs.ProfitTrackers t = c.misc.profitTrackers;
        return switch (preset) {
            case FARMING -> t.farming;
            case FISHING -> t.fishing;
            case FORAGING -> t.foraging;
            case MINING -> t.mining;
            case MYTHOLOGICAL_RITUAL -> t.mythologicalRitual;
            case ZOMBIE -> t.zombie;
            case SPIDER -> t.spider;
            case WOLF -> t.wolf;
            case ENDERMAN -> t.enderman;
            case BLAZE -> t.blaze;
            case VAMPIRE -> t.vampire;
        };
    }

    static boolean enabled(Preset preset) {
        FeatureConfigs.ProfitTrackerSettings c = config(preset);
        return c != null && c.enabled;
    }

    /** Counting this preset: its tracker is on, or the Session Tracker wants it (Diana, Mining and Farming). */
    static boolean counting(Preset preset) {
        return enabled(preset) || SessionTracker.tracks(preset);
    }

    private static boolean anyEnabled() {
        for (Preset preset : Preset.values()) if (counting(preset)) return true;
        return false;
    }

    public static void init(Path configDir) {
        file = configDir.resolve("sky2m").resolve("profit-trackers.json");
        ProfitItemPrices.init(configDir);
        loadPresets();
        loadSkyHanniItems();
        SlayerArea.init();
        SlayerQuestCost.init();
        SlayerQuestCost.onCharge(ProfitTracker::onQuestCharge);
        for (Preset preset : Preset.values()) {
            SAVED.put(preset, new Saved());
            SESSION.put(preset, new Stats());
        }
        load(configDir);
        renamePyroclasm();
        ClientTickEvents.END_CLIENT_TICK.register(ProfitTracker::tick);
        Sky2MChat.onChat(message -> onChat(message.component(), message.text().trim()));
        ClientPlayerBlockBreakEvents.AFTER.register((level, player, pos, state) -> onBreak(state.getBlock(), level.getGameTime()));
        ProfitTrackerHud.init();
    }

    // ------------------------------------------------------------------------------------------------ presets

    private static void loadPresets() {
        try (var stream = ProfitTracker.class.getResourceAsStream("/assets/sky2m/data/profit_tracker_presets.json")) {
            if (stream == null) return;
            JsonObject root = JsonParser.parseReader(new InputStreamReader(stream, StandardCharsets.UTF_8)).getAsJsonObject();
            for (Preset preset : Preset.values()) {
                JsonObject data = switch (preset) {
                    case FARMING -> root.getAsJsonObject("farming");
                    case FISHING -> root.getAsJsonObject("fishing");
                    case FORAGING -> root.getAsJsonObject("foraging");
                    case MINING -> root.getAsJsonObject("mining");
                    case MYTHOLOGICAL_RITUAL -> root.getAsJsonObject("mythologicalRitual");
                    default -> root.getAsJsonObject("slayer").getAsJsonObject(preset.name());
                };
                if (data == null) continue;
                Map<String, Set<String>> islandAreas = new HashMap<>();
                if (data.has("islandAreas")) {
                    for (Map.Entry<String, JsonElement> e : data.getAsJsonObject("islandAreas").entrySet()) islandAreas.put(e.getKey(), strings(e.getValue().getAsJsonArray()));
                }
                Set<String> items = new LinkedHashSet<>();
                if (data.has("items")) for (String item : strings(data.getAsJsonArray("items"))) items.add(item.replace('-', ':'));
                PRESET_ITEMS.addAll(items);
                Set<String> matched = new HashSet<>();
                for (String item : items) addKeys(matched, item);
                PRESETS.put(preset, new PresetData(data.has("anyIsland") && data.get("anyIsland").getAsBoolean(),
                    data.has("islands") ? strings(data.getAsJsonArray("islands")) : Set.of(),
                    data.has("areas") ? strings(data.getAsJsonArray("areas")) : Set.of(), islandAreas, matched));
            }
        } catch (Exception e) {
            System.err.println("[Sky2M] Couldn't read the profit tracker presets: " + e.getMessage());
        }
    }

    /** SkyHanni-REPO's FishingProfitItems (every category) and foraging/TreeGiftBonusDrops item lists. */
    private static final Set<String> SKYHANNI_FISHING = new HashSet<>(), SKYHANNI_FORAGING = new HashSet<>();

    private static void loadSkyHanniItems() {
        try (var fishing = ProfitTracker.class.getResourceAsStream("/assets/sky2m/skyhanni/FishingProfitItems.json");
             var foraging = ProfitTracker.class.getResourceAsStream("/assets/sky2m/skyhanni/foraging/TreeGiftBonusDrops.json")) {
            if (fishing != null) {
                JsonObject root = JsonParser.parseReader(new InputStreamReader(fishing, StandardCharsets.UTF_8)).getAsJsonObject();
                for (Map.Entry<String, JsonElement> e : root.getAsJsonObject("categories").entrySet()) {
                    for (String item : strings(e.getValue().getAsJsonArray())) addKeys(SKYHANNI_FISHING, item.replace('-', ':'));
                }
            }
            if (foraging != null) {
                JsonObject root = JsonParser.parseReader(new InputStreamReader(foraging, StandardCharsets.UTF_8)).getAsJsonObject();
                for (String key : List.of("uncommon_drops", "enchanted_books", "boosters", "shards", "runes", "misc_drops")) {
                    if (root.has(key)) for (String item : strings(root.getAsJsonArray(key))) addKeys(SKYHANNI_FORAGING, item);
                }
            }
        } catch (Exception e) {
            System.err.println("[Sky2M] Couldn't read SkyHanni's profit tracker items: " + e.getMessage());
        }
    }

    /**
     * The ids a listed item (NEU's ids, as the lists use) has in your inventory: "MAGMARIZER;6" is the book
     * ENCHANTMENT_MAGMARIZER_6, "AXE_FADING_WHITE_RUNE;1" the rune AXE_FADING_WHITE_RUNE_1, "GUARDIAN;4" a Guardian
     * pet (any level, "PET:GUARDIAN"), "ATTRIBUTE_SHARD_CHOP;1" also ATTRIBUTE_SHARD_CHOP.
     */
    static void addKeys(Set<String> out, String neuId) {
        out.add(neuId);
        int semi = neuId.indexOf(';');
        if (semi <= 0 || semi == neuId.length() - 1) return;
        String base = neuId.substring(0, semi), level = neuId.substring(semi + 1);
        out.add("ENCHANTMENT_" + base + "_" + level);
        out.add(base + "_" + level);
        out.add("PET:" + base);
        if (base.startsWith("ATTRIBUTE_SHARD_")) out.add(base);
    }

    private static final Pattern PET_KEY = Pattern.compile("^LVL_\\d+_[A-Z]+_(.+)$");

    /** For game tests: whether {@code preset}'s tracker counts the inventory id {@code id}. */
    public static boolean testTracks(String preset, String id) {
        return tracked(Preset.valueOf(preset), id);
    }

    /**
     * Pyroclasm is Hypixel's name for the Magmarizer enchantment (its id is still MAGMARIZER): books added by hand as
     * ENCHANTMENT_PYROCLASM_n had no price, so they move to ENCHANTMENT_MAGMARIZER_n.
     */
    private static void renamePyroclasm() {
        for (Preset preset : Preset.values()) {
            List<Stats> all = new ArrayList<>();
            for (Period period : Period.values()) all.add(stats(preset, period));
            all.add(SessionTracker.stats(preset));
            for (Stats stats : all) {
                if (stats == null) continue;
                for (String id : List.copyOf(stats.items.keySet())) {
                    if (!id.startsWith("ENCHANTMENT_PYROCLASM_")) continue;
                    long amount = stats.items.remove(id);
                    stats.items.merge(id.replace("PYROCLASM", "MAGMARIZER"), amount, Long::sum);
                    dirty = true;
                    SessionTracker.markDirty();
                }
            }
        }
    }

    /** Whether a list (of {@link #addKeys} ids) has this inventory id; pets match whatever their level. */
    private static boolean listed(Set<String> list, String id) {
        if (list.contains(id)) return true;
        Matcher pet = PET_KEY.matcher(id);
        return pet.matches() && list.contains("PET:" + pet.group(1));
    }

    private static Set<String> strings(JsonArray array) {
        Set<String> out = new LinkedHashSet<>();
        for (JsonElement e : array) if (!e.getAsString().isBlank()) out.add(e.getAsString());
        return out;
    }

    /** Skysoft's ProfitTrackerPresets.forLocation: the preset for this island and area, preferring {@code preferred}. */
    private static Preset forLocation(String island, String area, Preset preferred) {
        if (island == null || island.isEmpty()) return null;
        List<Preset> matches = new ArrayList<>();
        for (Map.Entry<Preset, PresetData> e : PRESETS.entrySet()) {
            Preset type = e.getKey();
            PresetData data = e.getValue();
            if (type == Preset.FISHING && island.equals("Garden")) continue;
            // Slayers count by SkyHanni's rule instead ({@link #slayerInCorrectArea}), never by location alone.
            if (type.slayer()) continue;
            if (type.requiresPreference && preferred != type) continue;
            if (!data.anyIsland() && !data.islands().contains(island)) continue;
            if (!data.areas().isEmpty() && !data.areas().contains(area)) continue;
            Set<String> islandAreas = data.islandAreas().get(island);
            if (islandAreas != null && !islandAreas.contains(area)) continue;
            matches.add(type);
        }
        if (preferred != null && matches.contains(preferred)) return preferred;
        return matches.size() == 1 ? matches.getFirst() : null;
    }

    /** The slayer quest, as a preset ({@link SlayerArea#questSlayer} reads it, shared with the per-kill profit line). */
    private static Preset slayerQuest() {
        return slayerPreset(SlayerArea.questSlayer());
    }

    /** "Revenant Horror" -> ZOMBIE..., or null. */
    private static Preset slayerPreset(String slayerName) {
        if (slayerName == null) return null;
        for (Preset preset : Preset.values()) if (preset.slayer() && slayerName.equals(preset.slayerName())) return preset;
        return null;
    }

    /** What decided the slayer tracker last, logged when it changes, so a test's log shows why it did or didn't count. */
    private static String slayerState = "";

    private static void logSlayerState() {
        Preset quest = slayerQuest();
        String state = quest == null ? "no slayer quest"
            : "quest " + quest + ", island '" + Sky2MLocation.area() + "', area '" + SlayerArea.debugArea() + "' -> "
                + (quest.slayerName().equals(SlayerArea.slayerHere()) ? (counting(quest) ? "counting" : "tracker off") : "not this slayer's area");
        if (state.equals(slayerState)) return;
        slayerState = state;
        if (com.epic60869.sky2m.features.core.debug.Sky2MDebug.roomDebug()) System.out.println("[Sky2M] Slayer profit tracker: " + state);
    }

    /**
     * SkyHanni's SlayerApi.isInCorrectArea: your slayer quest, while you're in an area for that slayer
     * ({@link SlayerArea}). Only then does a slayer tracker count drops and coins, and show.
     */
    private static Preset slayerInCorrectArea() {
        Preset quest = slayerQuest();
        return quest != null && quest.slayerName().equals(SlayerArea.slayerHere()) ? quest : null;
    }

    private static boolean spadeInHotbar(Minecraft mc) {
        for (int i = 0; i < 9; i++) if (mc.player.getInventory().getItem(i).getHoverName().getString().contains("Spade")) return true;
        return false;
    }

    /**
     * Fishing, by the Sea Creature Tracker's rule: a rod in your hand, your bobber out, or a catch in the last 3
     * minutes. Otherwise the Fishing tracker doesn't follow you to Kuudra, the End or the Rift.
     */
    private static boolean fishingNow(Minecraft mc) {
        if (mc.player.fishing != null || mc.player.getMainHandItem().getItem() instanceof net.minecraft.world.item.FishingRodItem) return true;
        Long last = lastActivity.get(Preset.FISHING);
        return last != null && System.currentTimeMillis() - last < 3 * 60_000L;
    }

    /** What you're doing, if it has a tracker that's turned on. */
    static Preset currentPreset() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || !Sky2MLocation.onSkyblock()) return null;
        String island = Sky2MLocation.area(), area = Sky2MLocation.location();
        Preset slayer = slayerInCorrectArea();
        if (slayer != null && counting(slayer)) return slayer;
        Preset preferred = null;
        if (counting(Preset.MYTHOLOGICAL_RITUAL) && island.equals("Hub") && spadeInHotbar(mc)) preferred = Preset.MYTHOLOGICAL_RITUAL;
        if (preferred == null && counting(Preset.FISHING) && fishingNow(mc)) {
            preferred = Preset.FISHING;
        }
        Preset preset = forLocation(island, area, preferred);
        return preset != null && counting(preset) ? preset : null;
    }

    /** Where this preset's tracker is shown (and counts), as Skysoft's isInPresetArea. */
    static boolean inPresetArea(Preset preset) {
        return enabled(preset) && currentPreset() == preset;
    }

    /** The tracker to show now: the current activity's, or the last one shown while you're still there. */
    private static Preset shownCached;
    private static long shownCachedTick = Long.MIN_VALUE;

    /** Once per client tick: the HUD asks every frame for each of its 11 trackers. */
    static Preset shownPreset() {
        long tick = ticks;
        if (tick != shownCachedTick) {
            shownCached = computeShownPreset();
            shownCachedTick = tick;
        }
        return shownCached;
    }

    private static Preset computeShownPreset() {
        Preset current = currentPreset();
        if (current != null) shownPreset = current;
        return shownPreset != null && inPresetArea(shownPreset) ? shownPreset : null;
    }

    static Set<String> trackedItems(Preset preset) {
        PresetData data = PRESETS.get(preset);
        return data == null ? Set.of() : data.items();
    }

    /**
     * Fishing bait (Spooky Bait, Glowy Chum Bait...) is something you use, not profit: taking it out of your sacks
     * or bait bag isn't a drop, so no tracker counts it.
     */
    static boolean isBait(String id) {
        return id != null && id.endsWith("_BAIT");
    }

    /** Whether the Fishing tracker counts this item, for the game test. */
    public static boolean isFishingDrop(String id) {
        return tracked(Preset.FISHING, id);
    }

    private static boolean tracked(Preset preset, String id) {
        if (id == null || isBait(id)) return false;
        // SkyHanni's SlayerProfitTracker.isAllowedItem: only that slayer's own drop list counts.
        if (preset.slayer()) return SlayerBossProfit.isDropOf(preset.slayerName(), id);
        // SkyHanni's trackers for everything but Farming (and Mining, which SkyHanni has no profit tracker for).
        switch (preset) {
            case FISHING -> {
                // FishingProfitTracker.isAllowedItem: only items in one of SkyHanni-REPO's FishingProfitItems categories.
                return listed(SKYHANNI_FISHING, id);
            }
            case FORAGING -> {
                // ForagingTracker: logs (its "(ENCHANTED_)<TREE>_LOG" pattern) and the tree gift bonus drops.
                return id.endsWith("_LOG") || listed(SKYHANNI_FORAGING, id);
            }
            case MYTHOLOGICAL_RITUAL -> {
                // DianaProfitTracker: SkyHanni-REPO's Diana drops.
                return com.epic60869.sky2m.features.combat.DianaProfitTracker.isDrop(id);
            }
            default -> { }
        }
        return listed(trackedItems(preset), id) || compactedFrom(preset, id);
    }

    /**
     * Whether {@code id} is crafted from one of the preset's items, down a chain of one-input recipes: Enchanted
     * Moonflower from Moonflower, Compacted Moonflower from that, Box of Seeds from Enchanted Seeds from Seeds.
     */
    private static boolean compactedFrom(Preset preset, String id) {
        Set<String> items = trackedItems(preset);
        Conversion conversion = conversions.get(id);
        for (int depth = 0; conversion != null && depth < 6; depth++) {
            if (items.contains(conversion.input())) return true;
            conversion = conversions.get(conversion.input());
        }
        return false;
    }

    /** The presets that count the items their list names (and what those compact into); the rest follow SkyHanni's lists. */
    private static boolean usesItemList(Preset preset) {
        return preset == Preset.FARMING || preset == Preset.MINING;
    }

    // ------------------------------------------------------------------------------------------------ stats

    private static Stats today(Preset preset) {
        Saved saved = SAVED.get(preset);
        long day = LocalDate.now().toEpochDay();
        if (saved.day != day) {
            saved.day = day;
            saved.today = new Stats();
        }
        return saved.today;
    }

    /** The profit tracker's own periods, if it's turned on. */
    private static List<Stats> profitTargets(Preset preset) {
        if (!enabled(preset)) return List.of();
        return List.of(SESSION.get(preset), today(preset), SAVED.get(preset).total);
    }

    /** Everything a drop, coin or action counts towards: the profit tracker's periods and the Session Tracker's. */
    private static List<Stats> targets(Preset preset) {
        Stats session = SessionTracker.stats(preset);
        if (session == null) return profitTargets(preset);
        List<Stats> out = new ArrayList<>(profitTargets(preset));
        out.add(session);
        return out;
    }

    static Stats stats(Preset preset, Period period) {
        return switch (period) {
            case SESSION -> SESSION.get(preset);
            case TODAY -> today(preset);
            case TOTAL -> SAVED.get(preset).total;
        };
    }

    /** A copy of what a tracker has counted today, for /s2 tracker's Today tab. */
    public record DayNumbers(Map<String, Long> items, double coins, long costs) {}

    public static DayNumbers todayNumbers(Preset preset) {
        if (SAVED.get(preset) == null) return new DayNumbers(Map.of(), 0, 0);
        Stats stats = today(preset);
        return new DayNumbers(new LinkedHashMap<>(stats.items), stats.coins, stats.costs);
    }

    /** Every period of one preset back to 0 (/s2 trackers). */
    public static void resetAll(Preset preset) {
        SESSION.put(preset, new Stats());
        Saved saved = SAVED.get(preset);
        if (saved != null) {
            saved.today = new Stats();
            saved.total = new Stats();
        }
        dirty = true;
    }

    static void reset(Preset preset, Period period) {
        switch (period) {
            case SESSION -> SESSION.put(preset, new Stats());
            case TODAY -> SAVED.get(preset).today = new Stats();
            case TOTAL -> SAVED.get(preset).total = new Stats();
        }
        dirty = true;
    }

    private static void activity(Preset preset) {
        lastActivity.put(preset, System.currentTimeMillis());
        SessionTracker.active(preset);
    }

    static boolean paused(Preset preset, long now) {
        FeatureConfigs.ProfitTrackerSettings c = config(preset);
        if (c == null || !c.settings.pauseAfter) return false;
        Long last = lastActivity.get(preset);
        return last == null || now - last > Math.clamp(c.settings.pauseAfterSeconds, 15, 900) * 1000L;
    }

    private static void addItem(Preset preset, String id, long amount) {
        if (amount == 0) return;
        for (Stats stats : targets(preset)) {
            long updated = Math.max(0, stats.items.getOrDefault(id, 0L) + amount);
            if (updated == 0) stats.items.remove(id);
            else stats.items.put(id, updated);
        }
        if (amount > 0) HIGHLIGHTS.put(preset.name() + ":" + id, System.currentTimeMillis());
        activity(preset);
        dirty = true;
    }

    /**
     * Crafting: {@code consumed} of {@code input} became {@code produced} of {@code output}. Only inputs the tracker
     * counted turn into the output (per period), so crafting with items from before adds nothing. Only whole
     * recipes' worth move over: inputs counted short of one more output (a stack you had before the tracker started)
     * stay as they are rather than vanishing.
     */
    private static void convert(Preset preset, String input, long consumed, String output, long produced) {
        if (consumed <= 0 || produced <= 0) return;
        for (Stats stats : targets(preset)) {
            long had = stats.items.getOrDefault(input, 0L);
            long made = produced * Math.min(had, consumed) / consumed;
            if (made <= 0) continue;
            long used = Math.min(had, (made * consumed + produced - 1) / produced);
            if (used == had) stats.items.remove(input);
            else stats.items.put(input, had - used);
            stats.items.merge(output, made, Long::sum);
        }
        HIGHLIGHTS.put(preset.name() + ":" + output, System.currentTimeMillis());
        activity(preset);
        dirty = true;
    }

    /**
     * How much of {@code amount} {@code output} crafting explains: its recipe's input taken out of your sacks in the
     * same message ({@code taken}), gone from your inventory lately (a compactor, or supercrafting), or crafted from
     * its own input the same way (supercrafting goes down the chain). Converts what it finds and returns how much of
     * the output that made.
     */
    private static long crafted(Preset preset, String output, long amount, Map<String, Long> taken, int depth) {
        Conversion conversion = conversions.get(output);
        if (conversion == null || depth > 4 || amount <= 0) return 0;
        String input = conversion.input();
        long required = (long) conversion.inputCount() * amount / conversion.outputCount();
        if (required <= 0) return 0;
        long found = Math.min(taken.getOrDefault(input, 0L), required);
        if (found > 0) taken.merge(input, -found, Long::sum);
        long[] r = removals.get(input);
        if (r != null && found < required) {
            long used = Math.min(r[0], required - found);
            r[0] -= used;
            if (r[0] <= 0) removals.remove(input);
            found += used;
        }
        if (found < required) found += crafted(preset, input, required - found, taken, depth + 1);
        if (found <= 0) return 0;
        // Short of the full recipe: the rest came in and was compacted at once, never seen (a compactor turns the
        // 160th Moonflower into an Enchanted Moonflower in the same tick), so it still counts as one.
        long made = found >= required ? amount : Math.max(1, (amount * found + required - 1) / required);
        convert(preset, input, found, output, made);
        return made;
    }

    /** Maybe a crafted item's input: remember it for a minute (Skysoft's ProfitCraftingReconciliation). */
    private static void removed(String id, long amount, long now) {
        long[] r = removals.computeIfAbsent(id, k -> new long[2]);
        r[0] += amount;
        r[1] = now + COMPACTION_WINDOW_MS;
    }

    /** Whether you were in a crafting menu lately: crafted items that come in then aren't new. */
    private static boolean craftedLately(long now) {
        return now - lastCraftingAt < COMPACTION_WINDOW_MS;
    }

    // ------------------------------------------------------------------------------------------------ events

    private static void onBreak(Block block, long gameTime) {
        if (currentPreset() != Preset.FARMING || !Crops.isCrop(block)) return;
        long now = System.currentTimeMillis();
        activity(Preset.FARMING);
        lastFarmed = now;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        CompoundTag data = Compat.getCustomData(mc.player.getMainHandItem());
        if (!data.getCompoundOrEmpty("enchantments").contains("replenish")) return;
        String crop = replenishCrop(block, gameTime);
        if (crop != null) replenishCosts.merge(crop, 1, Integer::sum);
    }

    private static void onChat(Component component, String text) {
        if (onBought(text, System.currentTimeMillis())) return;
        if (onFromSacks(text, System.currentTimeMillis())) return;
        if (!anyEnabled() || !Sky2MLocation.onSkyblock()) return;
        Preset current = currentPreset();
        if (current == Preset.FARMING) {
            if (text.equals(KERNEL_DONATION)) {
                for (Stats stats : targets(current)) stats.kernels++;
                activity(current);
                dirty = true;
                return;
            }
            Matcher pest = PEST_KILL.matcher(text);
            if (pest.matches()) {
                String item = pest.group(2), name = pest.group(3);
                // One message per drop: count the kill once (Skysoft's ParsedGardenPestKill).
                boolean kill = switch (name) {
                    case "Field Mouse" -> item.equals("Dung");
                    case "Lunar Moth" -> item.equals("Enchanted Sunflower");
                    default -> !item.equals("Overclocker 3000");
                };
                if (kill) {
                    for (Stats stats : targets(current)) {
                        stats.actions++;
                        stats.pestKills.merge(name, 1L, Long::sum);
                    }
                    activity(current);
                    dirty = true;
                }
                return;
            }
        }
        if (enabled(Preset.FISHING) && (TREASURE_CATCH.matcher(text).find() || isSeaCreatureCatch(text))) {
            // A catch means you're fishing, wherever you are.
            activity(Preset.FISHING);
            if (currentPreset() == Preset.FISHING) {
                // SkyHanni's FishingProfitTracker: fished coins come from "GOOD CATCH! You caught 36,064 Coins!".
                Matcher coins = FISHED_COINS.matcher(text);
                double fished = coins.find() ? Double.parseDouble(coins.group(1).replace(",", "")) : 0;
                for (Stats stats : targets(Preset.FISHING)) {
                    stats.actions++;
                    stats.coins += fished;
                }
                dirty = true;
            }
            return;
        }
        if (current == Preset.MYTHOLOGICAL_RITUAL && (text.startsWith("You dug out a Griffin Burrow!") || text.startsWith("You finished the Griffin burrow chain!"))) {
            for (Stats stats : targets(current)) stats.actions++;
            activity(current);
            dirty = true;
            return;
        }
        if (text.equals("SLAYER QUEST COMPLETE!")) {
            // SkyHanni counts the boss for your quest's tracker wherever you are when it completes.
            Preset slayer = slayerQuest();
            if (slayer != null && counting(slayer)) {
                for (Stats stats : targets(slayer)) stats.actions++;
                activity(slayer);
                dirty = true;
            }
            return;
        }
        if (text.startsWith("[Sacks]")) {
            // SkyHanni's ItemAddManager: what changes while (or just after) a Sack menu is open is you moving items.
            if (System.currentTimeMillis() - lastSackMenuAt < 10_000L) return;
            Preset target = current != null ? current
                : previousPreset != null && System.currentTimeMillis() - previousPresetLeftAt < SACK_WINDOW_MS && counting(previousPreset) ? previousPreset : null;
            if (target == null) return;
            Map<String, Long> changes = new LinkedHashMap<>();
            for (Map.Entry<String, Long> e : SlayerBossProfit.sackGains(component).entrySet()) {
                String id = normalise(RepoItems.idByLooseName(e.getKey()));
                if (id != null) changes.merge(id, e.getValue(), Long::sum);
            }
            countSacks(target, changes, System.currentTimeMillis());
        }
    }

    /**
     * "You purchased Burnt Texts for 75,000,000 coins!", "You claimed X from Y's auction!", "[Bazaar] Bought 64x X
     * for ...", "[Bazaar] Claimed 64x X worth ...": the next few seconds' gains aren't counted, and that item counted
     * in the last few seconds is taken back.
     */
    /** Whether you bought something on the Auction House or Bazaar in the last few seconds. */
    public static boolean boughtLately(long now) {
        return now - boughtAt < BOUGHT_WINDOW_MS;
    }

    public static boolean onBought(String text, long now) {
        Matcher m = BOUGHT.matcher(text);
        if (!m.matches()) return false;
        boughtAt = now;
        String id = normalise(RepoItems.idByLooseName(m.group(2)));
        long left = m.group(1) == null ? Long.MAX_VALUE : Long.parseLong(m.group(1).replace(",", ""));
        for (var it = recentGains.iterator(); it.hasNext() && left > 0; ) {
            Gain g = it.next();
            if (now - g.at() > BOUGHT_WINDOW_MS || id == null || !id.equals(g.id())) continue;
            long back = Math.min(left, g.amount());
            addItem(g.preset(), g.id(), -back);
            if (left != Long.MAX_VALUE) left -= back;
            it.remove();
        }
        return true;
    }

    /**
     * /gfs moved items out of your sacks: what of them was just counted as coming into your inventory is taken back,
     * and the rest won't count when it arrives.
     */
    private static boolean onFromSacks(String text, long now) {
        Matcher m = FROM_SACKS.matcher(text);
        if (!m.matches()) return false;
        String id = normalise(RepoItems.idByLooseName(m.group(2)));
        if (id == null) return true;
        long left;
        try {
            left = Long.parseLong(m.group(1).replace(",", ""));
        } catch (NumberFormatException e) {
            return true;
        }
        for (var it = recentGains.iterator(); it.hasNext() && left > 0; ) {
            Gain g = it.next();
            if (now - g.at() > BOUGHT_WINDOW_MS || !id.equals(g.id())) continue;
            long back = Math.min(left, g.amount());
            addItem(g.preset(), g.id(), -back);
            left -= back;
            it.remove();
        }
        // A /gfs can also show up as a negative [Sacks] change: don't add them up (as in GemstoneTracker).
        if (left > 0) remember(outOfSacks, id, left, now, true);
        return true;
    }

    /** {@code amount} of {@code id} about to come in is counted somewhere else: don't count it as this preset's. */
    public static void expectElsewhere(String id, long amount) {
        String key = normalise(id);
        if (key == null || amount <= 0) return;
        long now = System.currentTimeMillis();
        long[] old = elsewhere.get(key);
        long keep = old == null || old[1] < now ? 0 : old[0];
        elsewhere.put(key, new long[]{keep + amount, now + 3 * 60_000L});
    }

    /** Remembers {@code amount} of {@code id} in a moved-items map for MOVED_WINDOW_MS; {@code max} keeps the larger amount instead of adding. */
    private static void remember(Map<String, long[]> map, String id, long amount, long now, boolean max) {
        if (id == null || amount <= 0) return;
        long[] old = map.get(id);
        long keep = old == null || old[1] < now ? 0 : old[0];
        map.put(id, new long[]{max ? Math.max(keep, amount) : keep + amount, now + MOVED_WINDOW_MS});
    }

    /** Takes up to {@code amount} of {@code id} from a moved-items map; returns how much it took. */
    private static long useUp(Map<String, long[]> map, String id, long amount, long now) {
        long[] entry = map.get(id);
        if (entry == null || amount <= 0) return 0;
        if (entry[1] < now) {
            map.remove(id);
            return 0;
        }
        long used = Math.min(entry[0], amount);
        entry[0] -= used;
        if (entry[0] <= 0) map.remove(id);
        return used;
    }

    /** A "[Sacks]" message's changes, by item id (+ added, - taken out). */
    private static void countSacks(Preset target, Map<String, Long> changes, long now) {
        Map<String, Long> gains = new LinkedHashMap<>();
        Map<String, Long> taken = new HashMap<>();
        boolean crafting = craftedLately(now);
        for (Map.Entry<String, Long> e : changes.entrySet()) {
            String id = e.getKey();
            // Taken out (not by supercrafting): won't count again when it reaches your inventory.
            if (e.getValue() < 0 && !crafting) remember(outOfSacks, id, -e.getValue(), now, true);
            // Put back after you dropped it or moved it out of your inventory: not new.
            if (e.getValue() > 0) {
                long back = useUp(putAway, id, e.getValue(), now);
                back += useUp(elsewhere, id, e.getValue() - back, now);
                if (back >= e.getValue()) continue;
                e.setValue(e.getValue() - back);
            }
            if (!tracked(target, id)) {
                // Maybe compacted from a tracked item (a compactor's Enchanted Moonflower): find out, then count it.
                if (e.getValue() > 0) awaitRecipe(target, id, e.getValue(), now);
                continue;
            }
            if (e.getValue() > 0) gains.merge(id, e.getValue(), Long::sum);
            else if (e.getValue() < 0) taken.merge(id, -e.getValue(), Long::sum);
        }
        // Supercrafting takes the inputs out of your sacks and puts what it made in: that's the same profit.
        for (Map.Entry<String, Long> e : gains.entrySet()) gained(target, e.getKey(), e.getValue(), taken, now);
        // Inputs taken out that nothing here explains: what they were compacted into may come in later.
        for (Map.Entry<String, Long> e : taken.entrySet()) if (e.getValue() > 0) removed(e.getKey(), e.getValue(), now);
    }

    /**
     * {@code amount} of {@code id} came in: what crafting (a compactor, supercrafting) made from items counted
     * before moves them over, the rest is new, unless it's crafted and you were in a crafting menu lately.
     */
    private static void gained(Preset preset, String id, long amount, Map<String, Long> taken, long now) {
        long rest = amount - crafted(preset, id, amount, taken, 0);
        if (rest > 0 && !(craftedLately(now) && conversions.containsKey(id))) addItem(preset, id, rest);
    }

    /**
     * An item the preset doesn't track (yet) came in: look up its recipe (once), and if it's compacted from a tracked
     * item, count it when the lookup is done. Removed inputs are remembered for a minute, so the compaction still
     * finds them.
     */
    private static void awaitRecipe(Preset preset, String id, long amount, long now) {
        if (!usesItemList(preset) || id == null || isBait(id) || Boolean.TRUE.equals(lookups.get(id))) return;
        if (lookups.putIfAbsent(id, false) == null) {
            RepoItems.runAsync(() -> {
                try {
                    discover(id, 0);
                } catch (Exception ignored) {
                } finally {
                    lookups.put(id, true);
                }
            });
        }
        if (pendingGains.size() < 200) pendingGains.add(new Pending(preset, id, amount, now));
    }

    /** Items that waited for their recipe: count those that turned out to be compacted from a tracked item. */
    private static void countPending(long now) {
        if (pendingGains.isEmpty()) return;
        for (var it = pendingGains.iterator(); it.hasNext(); ) {
            Pending p = it.next();
            if (now - p.at() > COMPACTION_WINDOW_MS) {
                it.remove();
                continue;
            }
            if (!Boolean.TRUE.equals(lookups.get(p.id()))) continue;
            it.remove();
            if (tracked(p.preset(), p.id()) && counting(p.preset())) gained(p.preset(), p.id(), p.amount(), new HashMap<>(), now);
        }
    }

    private static boolean isSeaCreatureCatch(String text) {
        for (FishingData.SeaCreature creature : FishingData.creatures()) if (creature.pattern().matcher(text).find()) return true;
        return false;
    }

    private static void tick(Minecraft mc) {
        ticks++;
        long now = System.currentTimeMillis();
        long delta = lastTick == 0 ? 0 : Math.min(1_000L, now - lastTick);
        lastTick = now;
        HIGHLIGHTS.values().removeIf(at -> now - at > 1_500L);
        if (!anyEnabled() || mc.player == null) {
            lastInventory = null;
            lastPurse = -1;
            return;
        }
        if (!conversionsRequested && RepoItems.itemsLoaded()) {
            conversionsRequested = true;
            RepoItems.runAsync(ProfitTracker::loadConversions);
        }
        logSlayerState();
        Preset current = currentPreset();
        // A cast line keeps the fishing time going (Skysoft refreshes Fishing's activity while the hook is out).
        if (current == Preset.FISHING && mc.player.fishing != null) activity(Preset.FISHING);
        if (current != lastCounting) {
            if (lastCounting != null) {
                previousPreset = lastCounting;
                previousPresetLeftAt = now;
            }
            lastCounting = current;
        }
        if (current != null && mc.isWindowActive() && !paused(current, now)) {
            for (Stats stats : profitTargets(current)) stats.activeMs += delta;
        }
        countPending(now);
        removals.values().removeIf(r -> r[1] < now);
        trackPurse(mc, current, now);
        recentGains.removeIf(g -> now - g.at() > BOUGHT_WINDOW_MS);
        // Chat open isn't a menu: items that come in then (clicking "pick them up" for your stash) still count.
        boolean menuOpen = mc.gui.screen() != null && !(mc.gui.screen() instanceof net.minecraft.client.gui.screens.ChatScreen);
        if (mc.options.keyDrop.isDown()) lastDropKeyAt = now;
        outOfSacks.values().removeIf(r -> r[1] < now);
        putAway.values().removeIf(r -> r[1] < now);
        if (menuOpen) {
            String title = mc.gui.screen().getTitle().getString();
            if (title.equals("Craft Item") || title.endsWith(" Recipe")) lastCraftingAt = now;
            if (title.contains("Sack")) lastSackMenuAt = now;
            else if (!(mc.gui.screen() instanceof net.minecraft.client.gui.screens.inventory.InventoryScreen)) otherMenuSeen = true;
            lastScreenAt = now;
        }
        if (menuOpen || current == null) {
            if (current == null) {
                beforeScreen = null;
                otherMenuSeen = false;
            } else if (lastInventory != null) beforeScreen = lastInventory;
            lastInventory = null;
        } else {
            Map<String, Integer> inventory = inventory(mc);
            if (beforeScreen != null) {
                // What a menu used up (supercrafting from your inventory) can be a crafted item's input.
                for (Map.Entry<String, Integer> e : beforeScreen.entrySet()) {
                    long change = inventory.getOrDefault(e.getKey(), 0) - e.getValue();
                    if (change < 0 && tracked(current, e.getKey())) removed(e.getKey(), -change, now);
                    // Only your inventory or a sack was open: what left was dropped or put in a sack, not sold or used.
                    if (change < 0 && !otherMenuSeen) remember(putAway, e.getKey(), -change, now, false);
                }
                beforeScreen = null;
            }
            otherMenuSeen = false;
            if (lastInventory != null) countInventory(current, inventory, now);
            lastInventory = inventory;
        }
        if (ticks == 200) renamePyroclasm(); // again once the Session Tracker has loaded today's session
        if (ticks % 200 == 0 && current != null) dirty = true;
        if (dirty && ticks % 100 == 0) save();
    }


    private static void countInventory(Preset preset, Map<String, Integer> current, long now) {
        Map<String, Long> changes = new HashMap<>();
        Set<String> ids = new HashSet<>(current.keySet());
        ids.addAll(lastInventory.keySet());
        for (String id : ids) {
            long change = current.getOrDefault(id, 0) - lastInventory.getOrDefault(id, 0);
            if (!tracked(preset, id)) {
                // Maybe compacted from a tracked item (a compactor's Enchanted Moonflower): find out, then count it.
                if (change > 0) awaitRecipe(preset, id, change, now);
                continue;
            }
            if (change > 0) {
                // Taken out of your sacks, or picked up again after you dropped it: not new.
                change -= useUp(outOfSacks, id, change, now);
                change -= useUp(putAway, id, change, now);
                change -= useUp(elsewhere, id, change, now);
                // Gear crafted from the preset's items (an Ember Ash Chestplate from Hard Stone) is something you
                // made or took off, not loot.
                if (change > 0 && !craftedGear(preset, id)) changes.put(id, change);
            } else if (change < 0) {
                removed(id, -change, now);
                if (now - lastDropKeyAt < 1_000L) remember(putAway, id, -change, now, false);
            }
        }
        if (changes.isEmpty()) return;
        Map<String, Long> counted = new HashMap<>(changes);
        boolean crafting = craftedLately(now);
        for (Map.Entry<String, Long> e : changes.entrySet()) {
            Conversion conversion = conversions.get(e.getKey());
            if (conversion == null || e.getValue() % conversion.outputCount() != 0) continue;
            long rest = e.getValue() - crafted(preset, e.getKey(), e.getValue(), new HashMap<>(), 0);
            counted.put(e.getKey(), crafting ? 0 : rest);
        }
        if (preset == Preset.FARMING) {
            // Replenish took some of those crops back to replant (Skysoft's ProfitReplenishCosts).
            for (Map.Entry<String, Integer> cost : new ArrayList<>(replenishCosts.entrySet())) {
                String harvest = cost.getKey().equals("SEEDS") ? "WHEAT" : cost.getKey();
                if (changes.getOrDefault(harvest, 0L) <= 0) continue;
                counted.merge(cost.getKey(), (long) -cost.getValue(), Long::sum);
                replenishCosts.remove(cost.getKey());
            }
        }
        boolean bought = boughtLately(now);
        for (Map.Entry<String, Long> e : counted.entrySet()) {
            if (e.getValue() > 0 && bought) continue;
            addItem(preset, e.getKey(), e.getValue());
            if (e.getValue() > 0 && recentGains.size() < 100) recentGains.add(new Gain(preset, e.getKey(), e.getValue(), now));
        }
    }

    /**
     * Coins from the scoreboard's purse (Skysoft's coinTrackingTargets): with no menu open, gains between 1 and 100k,
     * for slayers, fishing and the Mythological Ritual, and Bountiful coins while farming.
     */
    private static void trackPurse(Minecraft mc, Preset preset, long now) {
        double purse = SlayerQuestCost.purse();
        double previous = lastPurse;
        lastPurse = purse;
        if (preset == null || purse < 0 || previous < 0 || mc.gui.screen() != null) return;
        double gained = purse - previous;
        if (gained <= 1 || gained >= 100_000) return;
        // SkyHanni's PurseApi: a gain within 2 seconds of closing a menu is a sale or similar, not a mob kill.
        if (preset.slayer() && now - lastScreenAt < 2_000L) return;
        // Fishing's coins come from its catch messages instead (SkyHanni), so sea creature kill coins don't count.
        boolean counts = preset.slayer() || preset == Preset.MYTHOLOGICAL_RITUAL;
        if (preset == Preset.FARMING) {
            String modifier = Compat.getCustomData(mc.player.getMainHandItem()).getStringOr("modifier", "");
            counts = Sky2MLocation.inGarden() && now - lastFarmed <= BOUNTIFUL_WINDOW_MS && modifier.equals("bountiful");
        }
        if (!counts) return;
        for (Stats stats : targets(preset)) stats.coins += gained;
        activity(preset);
        dirty = true;
    }

    /**
     * A quest's spawn cost, worked out once by {@link SlayerQuestCost} (shared with the per-kill profit line): the
     * purse fee counts with the quest's activity, auto-slayer's bank charge on its own, as SkyHanni's tracker.
     */
    private static void onQuestCharge(SlayerQuestCost.Charge charge) {
        if (!anyEnabled() || !Sky2MLocation.onSkyblock()) return;
        Preset preset = slayerPreset(charge.slayer());
        if (preset == null || !counting(preset)) return;
        for (Stats stats : targets(preset)) stats.costs += charge.coins();
        if (!charge.bank()) activity(preset);
        dirty = true;
    }

    /** Items seen in your inventory that don't stack (armor, tools, weapons), by id. */
    private static final Set<String> gear = new HashSet<>();

    /**
     * Your inventory, armor and offhand by item id: swapping a piece of armor on (right-clicking it in your hotbar puts
     * the old one there) isn't something coming in.
     */
    private static Map<String, Integer> inventory(Minecraft mc) {
        Map<String, Integer> counts = new HashMap<>();
        Inventory inventory = mc.player.getInventory();
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            ItemStack stack = inventory.getItem(i);
            if (stack.isEmpty()) continue;
            String id = Sky2MPriceTooltip.marketId(stack);
            if (id.isEmpty()) continue;
            counts.merge(id, stack.getCount(), Integer::sum);
            if (stack.getMaxStackSize() == 1 && gear.size() < 2_000) gear.add(id);
        }
        return counts;
    }

    /** Gear (it doesn't stack) a Farming or Mining tracker only counts as crafted from its items: what you made or wore. */
    private static boolean craftedGear(Preset preset, String id) {
        return usesItemList(preset) && gear.contains(id) && !listed(trackedItems(preset), id);
    }

    private static String normalise(String id) {
        return id == null ? null : id.replace('-', ':');
    }

    /**
     * Crafting recipes with one kind of input down to items a preset tracks, from the NEU repo, with the steps between
     * (Compacted Moonflower needs Enchanted Moonflower, which needs Moonflower). Blocking.
     */
    private static void loadConversions() {
        for (String output : PRESET_ITEMS) {
            try {
                discover(output, 0);
            } catch (Exception ignored) {}
        }
    }

    /**
     * Whether {@code id} is a preset's item or crafted from one through one-input crafting recipes (the NEU repo's,
     * which is how compactors and supercrafting compact). Adds the conversions found on the way. Blocking.
     */
    private static boolean discover(String id, int depth) {
        if (conversions.containsKey(id)) return true;
        if (depth > 5) return false;
        Sky2MCraftHelper.Recipe recipe = Sky2MCraftHelper.recipeOf(id);
        if (recipe == null || !recipe.type().equals("crafting") || recipe.inputs().size() != 1) return false;
        Sky2MCraftHelper.Input input = recipe.inputs().getFirst();
        String inputId = normalise(input.id());
        if (inputId == null || inputId.equals(id) || input.amount() <= 0) return false;
        if (!PRESET_ITEMS.contains(inputId) && !discover(inputId, depth + 1)) return false;
        conversions.put(id, new Conversion(inputId, input.amount(), recipe.outputCount()));
        return true;
    }

    /** What Replenish takes back to replant a crop, or null if it doesn't. */
    private static String replenishCrop(Block block, long gameTime) {
        if (block == Blocks.WHEAT) return "SEEDS";
        if (block == Blocks.CARROTS) return "CARROT_ITEM";
        if (block == Blocks.POTATOES) return "POTATO_ITEM";
        if (block == Blocks.NETHER_WART) return "NETHER_STALK";
        if (block == Blocks.COCOA) return "INK_SACK:3";
        if (block == Blocks.ROSE_BUSH) return "WILD_ROSE";
        if (block == Blocks.SUNFLOWER) return Crops.sunflower(gameTime);
        return null;
    }

    // ------------------------------------------------------------------------------------------------ saving

    private static void load(Path configDir) {
        try {
            if (Files.exists(file)) {
                Map<String, Saved> loaded = GSON.fromJson(Files.readString(file, StandardCharsets.UTF_8), new TypeToken<Map<String, Saved>>() {}.getType());
                if (loaded != null) {
                    for (Map.Entry<String, Saved> e : loaded.entrySet()) {
                        try {
                            put(Preset.valueOf(e.getKey()), e.getValue());
                        } catch (IllegalArgumentException ignored) {}
                    }
                }
                return;
            }
            // The Farming tracker kept its own file before the other presets.
            Path farming = configDir.resolve("sky2m").resolve("farming-profit.json");
            if (Files.exists(farming)) {
                JsonObject old = JsonParser.parseString(Files.readString(farming, StandardCharsets.UTF_8)).getAsJsonObject();
                for (String period : new String[]{"total", "today"}) {
                    if (!old.has(period)) continue;
                    JsonObject stats = old.getAsJsonObject(period);
                    if (stats.has("pests")) stats.add("actions", stats.get("pests"));
                }
                put(Preset.FARMING, GSON.fromJson(old, Saved.class));
                dirty = true;
            }
        } catch (Exception e) {
            System.err.println("[Sky2M] Couldn't read the profit trackers: " + e.getMessage());
        }
    }

    private static void put(Preset preset, Saved saved) {
        if (saved == null) return;
        if (saved.total == null) saved.total = new Stats();
        if (saved.today == null) saved.today = new Stats();
        for (Stats stats : List.of(saved.total, saved.today)) {
            if (stats.items == null) stats.items = new LinkedHashMap<>();
            if (stats.pestKills == null) stats.pestKills = new LinkedHashMap<>();
            // Bait counted by older versions comes out of the totals.
            if (stats.items.keySet().removeIf(ProfitTracker::isBait)) dirty = true;
        }
        SAVED.put(preset, saved);
    }

    private static void save() {
        dirty = false;
        try {
            Map<String, Saved> out = new LinkedHashMap<>();
            for (Map.Entry<Preset, Saved> e : SAVED.entrySet()) out.put(e.getKey().name(), e.getValue());
            Files.createDirectories(file.getParent());
            Files.writeString(file, GSON.toJson(out), StandardCharsets.UTF_8);
        } catch (Exception e) {
            System.err.println("[Sky2M] Couldn't save the profit trackers: " + e.getMessage());
        }
    }

    static int tickCount() {
        return ticks;
    }

    /**
     * Game test: the Farming tracker (on a scratch copy, with the Moonflower recipes in place of the NEU repo's) sees
     * the inventory go through {@code inventories} with no menu open, then each "[Sacks]" message's changes in
     * {@code sacks}.
     * Returns the session's items. The real stats, recipes and inventory are put back after.
     */
    public static Map<String, Long> testFarmingInventory(List<Map<String, Integer>> inventories, List<Map<String, Long>> sacks) {
        Preset preset = Preset.FARMING;
        FeatureConfigs.ProfitTrackerSettings c = config(preset);
        if (c == null) return Map.of();
        boolean wasEnabled = c.enabled;
        Stats session = SESSION.get(preset);
        Saved saved = SAVED.get(preset);
        Map<String, Integer> inventory = lastInventory;
        Map<String, long[]> oldRemovals = new HashMap<>(removals);
        Map<String, Conversion> oldConversions = new HashMap<>(conversions);
        long craftingAt = lastCraftingAt;
        boolean wasDirty = dirty;
        try {
            c.enabled = true;
            SESSION.put(preset, new Stats());
            SAVED.put(preset, new Saved());
            removals.clear();
            lastCraftingAt = 0;
            conversions.put("ENCHANTED_MOONFLOWER", new Conversion("MOONFLOWER", 160, 1));
            conversions.put("COMPACTED_MOONFLOWER", new Conversion("ENCHANTED_MOONFLOWER", 160, 1));
            long now = System.currentTimeMillis();
            lastInventory = null;
            for (Map<String, Integer> next : inventories) {
                if (lastInventory != null) countInventory(preset, next, now);
                lastInventory = next;
            }
            for (Map<String, Long> message : sacks) countSacks(preset, message, now);
            return new LinkedHashMap<>(SESSION.get(preset).items);
        } finally {
            c.enabled = wasEnabled;
            SESSION.put(preset, session);
            SAVED.put(preset, saved);
            lastInventory = inventory;
            removals.clear();
            removals.putAll(oldRemovals);
            conversions.clear();
            conversions.putAll(oldConversions);
            lastCraftingAt = craftingAt;
            dirty = wasDirty;
        }
    }

    static void markDirty() {
        dirty = true;
    }

    /** For the HUD: whether the inventory screen is a container (the tracker's controls work there). */
    static boolean containerOpen() {
        return Minecraft.getInstance().gui.screen() instanceof AbstractContainerScreen<?>;
    }

    static void registerScreenHooks() {
        ScreenEvents.AFTER_INIT.register((client, screen, w, h) -> {
            if (!(screen instanceof AbstractContainerScreen<?>)) return;
            ScreenEvents.afterExtract(screen).register((s, graphics, mouseX, mouseY, delta) -> ProfitTrackerHud.renderInScreen(graphics, mouseX, mouseY));
            ScreenMouseEvents.allowMouseClick(screen).register((s, event) -> !ProfitTrackerHud.click(event.x(), event.y(), event.button()));
            ScreenMouseEvents.allowMouseScroll(screen).register((s, mouseX, mouseY, horizontal, vertical) -> !ProfitTrackerHud.scroll(mouseX, mouseY, vertical));
        });
    }

    /** Placement key of the profit tracker HUD in /s2 gui. */
    static String hudId(Preset preset) {
        return HUD_ID;
    }

    /** All the profit trackers share one HUD (one position in /s2 gui); it shows the one for what you're doing. */
    static final String HUD_ID = "profit_tracker";

    /** Each tracker's own HUD before they were shared, for the shared one's first position. */
    static String oldHudId(Preset preset) {
        return "profit_tracker_" + preset.name().toLowerCase();
    }

    static Sky2MHuds.Placement placement(Preset preset) {
        return Sky2MHuds.placement(hudId(preset));
    }
}
