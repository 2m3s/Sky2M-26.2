package com.epic60869.sky2m.features.combat;

import com.epic60869.sky2m.features.core.RepoTable;

import com.epic60869.sky2m.features.core.RepoPattern;

import com.epic60869.sky2m.price.ItemPriceResolver;
import com.epic60869.sky2m.config.Sky2MConfig;
import com.epic60869.sky2m.features.FeatureConfigs;
import com.epic60869.sky2m.features.core.Sky2MAlerts;
import com.epic60869.sky2m.features.core.Sky2MChat;
import com.epic60869.sky2m.features.core.Sky2MHuds;
import com.epic60869.sky2m.features.core.Sky2MLocation;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemLore;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Arrow counter, legion display, cocoon alert and rare drop copy/animation. */
public final class CombatFeatures {
    // Quiver patterns from SkyHanni's repo (MIT).
    private static final RepoPattern ACTIVE_ARROW = RepoPattern.of("combat.CombatFeatures.ACTIVE_ARROW", "Active Arrow: (?<type>.*) \\((?<amount>[\\d,]+)\\)");
    private static final RepoPattern ARROWS_REMAINING = RepoPattern.of("combat.CombatFeatures.ARROWS_REMAINING", "Arrows Remaining: (?<amount>[\\d,]+)");
    private static final RepoPattern ARROW_ADDED = RepoPattern.of("combat.CombatFeatures.ARROW_ADDED", "You've added (?<type>.*) x(?<amount>[\\d,]+) to your quiver!");
    private static final RepoPattern ARROW_SELECT = RepoPattern.of("combat.CombatFeatures.ARROW_SELECT", "You set your selected arrow type to (?<arrow>.*)!");
    private static final RepoPattern ARROW_RAN_OUT = RepoPattern.of("combat.CombatFeatures.ARROW_RAN_OUT", "QUIVER! You have run out of (?<type>.*)s!");
    /** Any name, apostrophes included ("Arachne's Keeper"), with or without "a"/"an"/"the" before it. */
    private static final RepoPattern COCOON = RepoPattern.of("combat.CombatFeatures.COCOON", "CAUGHT! You cocooned (?:an? |the )?(?<name>.+?)!");
    private static final RepoPattern COCOON_BOSS = RepoPattern.of("combat.CombatFeatures.COCOON_BOSS", "^\\s*YOU COCOONED YOUR SLAYER BOSS");
    /**
     * Every rare drop line: RARE / VERY RARE / CRAZY RARE / INSANE / PRAY TO RNGESUS / PET / RNG METER drops, the
     * Garden's RARE CROP lines, RARE REWARD and OUTSTANDING CATCH, with or without spaces before them.
     */
    private static final Pattern RARE_DROP = Pattern.compile(
        "^\\s*(?<type>(?:(?:VERY |CRAZY |INSANE |INCREDIBLY )?RARE|PRAY TO RNGESUS|INSANE|PET|RNG METER|LEGENDARY) (?:DROP|CROP|REWARD)!|OUTSTANDING CATCH!)"
            // The "(+241% ✯ Magic Find)" or "(+100 ☘ Farming Fortune)" after the item isn't part of its name.
            + "\\s+(?:\\((?<wrapped>[^()]+)\\)|(?<item>.+?))(?:\\s+x(?<amount>[\\d,]+))?(?:\\s+\\(\\+[\\d,.]+%? ?[^)]*\\))?\\s*$");
    /** "You dug out a Minos Relic!", "You found a Recombobulator 3000!": just the item. */
    private static final RepoPattern DROP_WORDS = RepoPattern.of("combat.CombatFeatures.DROP_WORDS", "^(?:You (?:dug out|found|caught|got)(?: an?)? )?(?<item>.+?)!?$");
    /** "WOW! You found a Mythological Dye #123!" or "WOW! [MVP+] Name found a Pure Black Dye #4!". */
    private static final RepoPattern DYE_DROP = RepoPattern.of("combat.CombatFeatures.DYE_DROP", "^\\s*WOW! (?:\\[[^]]+] )?(?<name>\\w+) found an? (?<item>.+? Dye)(?: #[\\d,]+)?!?\\s*$");
    private static final double LEGION_RANGE = 30;

    private static String arrowType;
    private static long arrowAmount = -1;
    private static int legionCount;
    private static int ticks;

    private CombatFeatures() {}

    private static FeatureConfigs.Combat config() {
        Sky2MConfig c = Sky2MConfig.current();
        return c == null ? null : c.combat;
    }

    public static void init() {
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            if (++ticks % 10 == 0) tick(mc);
        });
        Sky2MChat.onChat(CombatFeatures::onChat);

        com.epic60869.sky2m.features.core.Sky2MHuds.setting("arrows", () -> config() != null && config().arrowCounter);
        Sky2MHuds.register("arrows", "Arrow Counter",
            () -> config() != null && config().arrowCounter && Sky2MLocation.onSkyblock() && (!config().arrowCounterBowOnly || holdingBow()),
            CombatFeatures::arrowLines,
            List.of(line("Arrows: ", "Flint Arrow ", ChatFormatting.WHITE).append(Component.literal("x1,234").withStyle(ChatFormatting.GREEN))),
            8, 120);
        com.epic60869.sky2m.features.core.Sky2MHuds.setting("legion", () -> config() != null && config().legionDisplay);
        Sky2MHuds.register("legion", "Legion Display",
            () -> config() != null && config().legionDisplay && Sky2MLocation.onSkyblock(),
            () -> List.of(line("Legion: ", legionCount + (legionCount == 1 ? " player" : " players"), ChatFormatting.AQUA)),
            List.of(line("Legion: ", "4 players", ChatFormatting.AQUA)),
            8, 134);
    }

    private static Component header(String text) {
        return Component.literal(text).withStyle(ChatFormatting.GRAY);
    }

    private static net.minecraft.network.chat.MutableComponent line(String label, String value, ChatFormatting color) {
        return Component.literal(label).withStyle(ChatFormatting.GRAY).append(Component.literal(value).withStyle(color));
    }

    /** A bow or crossbow in your main hand (SkyBlock bows, shortbows included, are vanilla bows underneath). */
    private static boolean holdingBow() {
        Player player = Minecraft.getInstance().player;
        if (player == null) return false;
        ItemStack held = player.getMainHandItem();
        return held.getItem() instanceof net.minecraft.world.item.BowItem || held.getItem() instanceof net.minecraft.world.item.CrossbowItem;
    }

    private static List<Component> arrowLines() {
        if (arrowType == null) return List.of();
        var value = Component.literal(arrowType + " ").withStyle(ChatFormatting.WHITE);
        if (arrowAmount >= 0) {
            value.append(Component.literal("x" + String.format(Locale.US, "%,d", arrowAmount))
                .withStyle(arrowAmount < 128 ? ChatFormatting.RED : ChatFormatting.GREEN));
        }
        return List.of(header("Arrows: ").copy().append(value));
    }

    private static void tick(Minecraft mc) {
        if (mc.player == null || mc.level == null) return;

        // The quiver's active arrow is shown in two ways (SkyHanni's QuiverApi): an "Active Arrow: X (N)" lore
        // line, or a preview arrow item named after the arrow with "Arrows Remaining: N" in its lore.
        for (int i = 0; i < mc.player.getInventory().getContainerSize(); i++) {
            if (readArrowItem(mc.player.getInventory().getItem(i))) break;
        }
        // While the Quiver menu is open, count the arrows in it.
        if (mc.gui.screen() instanceof net.minecraft.client.gui.screens.inventory.AbstractContainerScreen<?> screen
            && screen.getTitle().getString().contains("Quiver") && arrowType != null) {
            long total = 0;
            var slots = screen.getMenu().slots;
            for (var slot : slots) {
                if (slot.container == mc.player.getInventory()) continue;
                ItemStack stack = slot.getItem();
                if (!stack.isEmpty() && Sky2MLocation.strip(com.epic60869.sky2m.custom.util.Compat.realName(stack).getString()).trim().equals(arrowType)) total += stack.getCount();
            }
            if (total > 0) arrowAmount = total;
        }

        FeatureConfigs.Combat config = config();
        if (config != null && config.legionDisplay) {
            int count = 0;
            for (Player player : mc.level.players()) {
                if (player == mc.player || player.getUUID().version() != 4) continue; // NPCs use v2 UUIDs
                if (player.distanceTo(mc.player) <= LEGION_RANGE) count++;
            }
            legionCount = count;
        }
    }

    private static boolean readArrowItem(ItemStack stack) {
        ItemLore lore = stack.get(DataComponents.LORE);
        if (lore == null) return false;
        for (Component loreLine : lore.lines()) {
            String line = Sky2MLocation.strip(loreLine.getString());
            Matcher m = ACTIVE_ARROW.matcher(line);
            if (m.find()) {
                arrowType = m.group("type").trim();
                arrowAmount = Long.parseLong(m.group("amount").replace(",", ""));
                return true;
            }
            m = ARROWS_REMAINING.matcher(line);
            if (m.find()) {
                arrowType = Sky2MLocation.strip(com.epic60869.sky2m.custom.util.Compat.realName(stack).getString()).trim();
                arrowAmount = Long.parseLong(m.group("amount").replace(",", ""));
                return true;
            }
        }
        return false;
    }

    private static void onChat(Sky2MChat.Message message) {
        FeatureConfigs.Combat config = config();
        if (config == null) return;
        String text = message.text();

        Matcher m = ARROW_SELECT.matcher(text);
        if (m.find()) {
            arrowType = m.group("arrow").trim();
            arrowAmount = -1;
        } else if ((m = ARROW_RAN_OUT.matcher(text)).find()) {
            arrowType = m.group("type").trim();
            arrowAmount = 0;
        } else if ((m = ARROW_ADDED.matcher(text)).find()) {
            if (arrowType == null) arrowType = m.group("type").trim();
            if (arrowType.equals(m.group("type").trim()) && arrowAmount >= 0) arrowAmount += Long.parseLong(m.group("amount").replace(",", ""));
        } else if (text.contains("Cleared your quiver!") || text.contains("Your quiver is now completely empty!")) {
            arrowAmount = 0;
        }

        String cocooned = null;
        if ((m = COCOON.matcher(text)).find()) cocooned = m.group("name").trim();
        else if (COCOON_BOSS.matcher(text).find()) cocooned = "Slayer Boss";
        if (cocooned != null) {
            // Every cocoon gets its label; the title is only for the mobs the alert is set to.
            CocoonTracker.onCocoon(cocooned);
            String mob = cocooned;
            if (config.cocoonAlert.enabled && (!config.cocoonAlert.onlyImportant || mob.equals("Slayer Boss") || important(mob))) {
                Sky2MAlerts.title(Component.literal("COCOONED!").withStyle(ChatFormatting.LIGHT_PURPLE, ChatFormatting.BOLD),
                    Component.literal(mob).withStyle(ChatFormatting.WHITE));
            }
        }

        boolean rareDropLine = false;
        if ((m = RARE_DROP.matcher(text)).find() && !someoneElsesDrop(text)) {
            rareDropLine = true;
            String raw = m.group("wrapped") != null ? m.group("wrapped") : m.group("item");
            Matcher words = DROP_WORDS.matcher(raw.trim());
            String item = words.matches() ? words.group("item").trim() : raw.trim();
            int amount = m.group("amount") == null ? 1 : Integer.parseInt(m.group("amount").replace(",", ""));
            // "2x Item" as well as "Item x2".
            Matcher prefixed = AMOUNT_FIRST.matcher(item);
            if (prefixed.matches()) {
                amount = Integer.parseInt(prefixed.group("amount"));
                item = prefixed.group("item").trim();
            }
            String type = m.group("type").trim();
            boolean rng = RareDropTotem.isRngDrop(type, item);
            boolean slayer = com.epic60869.sky2m.features.slayer.SlayerBossProfit.isSlayerDrop(item);
            // RARE CROP lines, and anything else that drops in the Garden (pest drops).
            boolean garden = type.contains("CROP") || Sky2MLocation.inGarden();
            // Dyes and the Ray of Helios from the Garden show on the RNG HUD even when no price is found.
            boolean gardenSpecial = garden && RareDropTotem.isGardenSpecial(item);
            String dropText = text.trim(), dropItem = item, dropType = m.group("type").trim();
            int dropAmount = amount;
            {
                // First and on its own, so a problem in the other drop features can't stop it reaching the RNG HUD.
                try {
                    com.epic60869.sky2m.features.misc.tools.RngHud.get().onRareDrop(message.component(), dropItem, dropAmount,
                        rng || gardenSpecial || dropType.startsWith("CRAZY RARE") || dropType.startsWith("INSANE") || dropType.startsWith("INCREDIBLY RARE"));
                } catch (Exception e) {
                    System.err.println("[Sky2M] RNG HUD: " + e);
                }
                onRareDrop(config.rareDrops, dropText, dropItem, dropAmount, rng, slayer, garden,
                    com.epic60869.sky2m.features.misc.chat.PetDropRarity.label(message.component(), dropItem));
                RareDropTotem.onDrop(dropType, dropItem);
            }
        }

        if ((m = DYE_DROP.matcher(text)).find()) {
            String name = m.group("name");
            Minecraft mc = Minecraft.getInstance();
            if (mc.player != null && ("You".equalsIgnoreCase(name) || name.equalsIgnoreCase(mc.player.getGameProfile().name()))) {
                RareDropTotem.onDrop("RNG DYE DROP!", m.group("item"));
            }
        }

        // Special Garden drops (farming dyes, Ray of Helios) in any Garden drop line, also ones the patterns above
        // don't read: the totem animation (Rare Drop Totem > Garden Drops) and, if not counted above, the RNG HUD.
        if (Sky2MLocation.inGarden()) {
            String special = RareDropTotem.gardenSpecialDrop(text);
            if (special != null && !someoneElsesDrop(text)) {
                if (!rareDropLine) {
                    try {
                        com.epic60869.sky2m.features.misc.tools.RngHud.get().onRareDrop(message.component(), special, 1, true);
                    } catch (Exception e) {
                        System.err.println("[Sky2M] RNG HUD: " + e);
                    }
                }
                RareDropTotem.onGardenDrop(special);
            }
        }
    }

    private static final RepoPattern AMOUNT_FIRST = RepoPattern.of("combat.CombatFeatures.AMOUNT_FIRST", "^(?<amount>\\d+)\\s*x\\s+(?<item>.+)$", Pattern.CASE_INSENSITIVE);
    /** "[MVP+] Name has obtained X" / "Name found X" anywhere in the line: a player's drop announced to the lobby. */
    private static final RepoPattern NAMED_DROP = RepoPattern.of("combat.CombatFeatures.NAMED_DROP", "(?:\\[[^\\]]+]\\s*)?\\b(?<name>[A-Za-z0-9_]{1,16})\\s+(?:has obtained|has found|has dropped|obtained|found|got|dropped)\\b");
    /** A Hypixel rank before a name ("[MVP++] Name"): only other players' drops are announced with one. */
    private static final RepoPattern RANKED_NAME = RepoPattern.of("combat.CombatFeatures.RANKED_NAME", "\\[(?:VIP|MVP|YOUTUBE|ADMIN|GM|MOD|HELPER|OWNER|PIG|INNIT|MOJANG|EVENTS|BUILD TEAM|STAFF)[+]*]\\s*(?<name>[A-Za-z0-9_]{1,16})");

    /**
     * Whether a rare drop line is someone else's (the Dungeon Hub announces other players' drops), so it isn't copied
     * or counted: a ranked name, "Name has obtained/found...", or a player from the tab list who isn't you.
     */
    private static boolean someoneElsesDrop(String line) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || line == null) return false;
        String own = mc.player.getGameProfile().name();
        Matcher ranked = RANKED_NAME.matcher(line);
        while (ranked.find()) if (!ranked.group("name").equalsIgnoreCase(own)) return true;
        Matcher named = NAMED_DROP.matcher(line);
        while (named.find()) {
            String name = named.group("name");
            if (name.equalsIgnoreCase("You") || name.equalsIgnoreCase("you")) continue;
            if (!name.equalsIgnoreCase(own)) return true;
        }
        if (mc.getConnection() == null) return false;
        String padded = " " + line.replaceAll("[^A-Za-z0-9_]", " ") + " ";
        for (var info : mc.getConnection().getOnlinePlayers()) {
            String name = info.getProfile().name();
            if (name == null || name.length() < 3 || name.equalsIgnoreCase(own) || info.getProfile().id().version() != 4) continue;
            if (padded.contains(" " + name + " ")) return true;
        }
        return false;
    }

    /** Mobs worth a cocoon alert: slayer bosses and minibosses, elusive mobs and important bosses. */
    private static final List<String> IMPORTANT_MOBS = RepoTable.list("combat.CombatFeatures.IMPORTANT_MOBS", List.of(
        // Slayer bosses
        "Revenant Horror", "Atoned Horror", "Tarantula Broodfather", "Conjoined Brood", "Sven Packmaster", "Packmaster Soul",
        "Voidgloom Seraph", "Inferno Demonlord", "Riftstalker Bloodfiend",
        // Slayer minibosses
        "Revenant Sycophant", "Revenant Champion", "Deformed Revenant", "Atoned Champion", "Atoned Revenant",
        "Tarantula Vermin", "Tarantula Beast", "Mutant Tarantula", "Primordial Jockey", "Primordial Viscount",
        "Pack Enforcer", "Sven Follower", "Sven Alpha",
        "Voidling Devotee", "Voidling Radical", "Voidcrazed Maniac",
        "Flare Demon", "Kindleheart Demon", "Burningsoul Demon",
        // Elusive and rare mobs
        "Special Zealot", "Voidling Extremist", "Soul of the Alpha", "Old Wolf", "Arachne's Keeper", "Scatha",
        "Golden Goblin", "Diamond Goblin", "Star Sentry", "Mimic", "Corleone",
        // Diana
        "Minos Inquisitor", "Minos Champion", "King Minos", "Manticore", "Sphinx", "Vanquisher",
        "Thunder", "Lord Jawbus", "Water Hydra", "Sea Emperor", "The Loch Emperor", "Great White Shark", "Phantom Fisher",
        "Grim Reaper", "Yeti", "Reindrake", "Plhlegblast", "Ragnarok", "Wiki Tiki", "Titanoboa", "Abyssal Miner",
        "Fire Mage", "Elusive",
        // Important bosses
        "Magma Boss", "Arachne", "Bladesoul", "Mage Outlaw", "Barbarian Duke", "Ashfang", "Endstone Protector",
        "Dragon", "Bal", "Kuudra", "Leech Supreme", "Bacte", "Headless Horseman", "Dreadlord"));

    private static boolean important(String mob) {
        String lower = mob.toLowerCase(Locale.ROOT);
        for (String name : IMPORTANT_MOBS) {
            String n = name.toLowerCase(Locale.ROOT);
            // Short names must match a whole word so "Bal" does not match "Ball".
            if (n.length() <= 5 ? (" " + lower + " ").contains(" " + n + " ") : lower.contains(n)) return true;
        }
        return false;
    }

    /** Drops copied within this long of the last one go in the same copy (a mob that drops several at once). */
    private static final long DROP_BATCH_MS = 2_000L;
    private static final StringBuilder dropBatch = new StringBuilder();
    private static long lastDropCopyAt;

    /** What to copy for this drop: it alone, or added on a new line to the drops copied just before it. */
    public static String batchDrop(String text, long now) {
        if (now - lastDropCopyAt > DROP_BATCH_MS) dropBatch.setLength(0);
        if (!dropBatch.isEmpty()) dropBatch.append('\n');
        dropBatch.append(text);
        lastDropCopyAt = now;
        return dropBatch.toString();
    }

    private static void onRareDrop(FeatureConfigs.RareDrops config, String text, String item, int amount,
                                   boolean rng, boolean slayer, boolean garden, Component petLabel) {
        Minecraft mc = Minecraft.getInstance();
        // Garden drops (rare crops, pest drops) only with Copy Garden Drops, so that toggle really turns them off;
        // Copy Rare Drops and Copy RNG Drops cover everything else.
        boolean copy = garden ? config.copyGarden : config.copy || (config.copyRng && rng) || (config.copySlayer && slayer);
        if (copy) {
            mc.execute(() -> {
                String copied = batchDrop(text, System.currentTimeMillis());
                mc.keyboardHandler.setClipboard(copied);
                int lines = copied.split("\n").length;
                // The preview shows the drop just added, not the whole copy again (cut off after the first drop).
                com.epic60869.sky2m.features.misc.chat.CopyChat.showPreview(lines > 1 ? lines + " drops copied, added" : "Drop copied", text);
            });
        }
        if (config.dropMessage) {
            int count = Math.max(1, amount);
            ItemPriceResolver.valueByNameAsync(item).thenAccept(value -> {
                boolean priced = value != null && value > 0;
                String worth = priced ? formatCoins(value * count) : null;
                Sky2MAlerts.chat(Component.literal("+Drop: ").withStyle(ChatFormatting.GREEN)
                    // A pet as "Epic Slug" in its rarity colour (Chat > Pet Rarity).
                    .append(petLabel != null ? petLabel.copy().append(count > 1 ? " x" + count : "")
                        : Component.literal(item + (count > 1 ? " x" + count : "")).withStyle(ChatFormatting.AQUA))
                    .append(priced ? Component.literal(" (" + worth + ")").withStyle(ChatFormatting.GOLD) : Component.empty()));
            });
        }
    }

    public static String formatCoins(double value) {
        if (value >= 1_000_000_000) return String.format(Locale.US, "%.2fB", value / 1_000_000_000);
        if (value >= 1_000_000) return String.format(Locale.US, "%.2fM", value / 1_000_000);
        if (value >= 1_000) return String.format(Locale.US, "%.1fk", value / 1_000);
        return String.format(Locale.US, "%.0f", value);
    }

    static List<Component> list(Component... lines) {
        return new ArrayList<>(Arrays.asList(lines));
    }
}
