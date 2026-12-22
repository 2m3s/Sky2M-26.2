package com.epic60869.sky2m.features.combat.kuudra;

import com.epic60869.sky2m.custom.util.Compat;
import com.epic60869.sky2m.features.core.Sky2MChat;
import com.epic60869.sky2m.features.tracker.DungeonDropTracker;
import com.epic60869.sky2m.sb.mixins.accessors.AbstractContainerScreenAccessor;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemLore;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Every Kuudra Free or Paid chest you open, with what its loot was worth and what its key cost, saved to
 * config/sky2m-kuudra-chests.json so /s2 session can count Kuudra profit by day. A chest counts as opened when its
 * "Open Reward Chest" button is clicked and Hypixel doesn't refuse it in chat (as for dungeon chests in ChestHistory).
 * The worth is the Kuudra chest profit panel's (KuudraMenus), as it was when the chest was opened.
 */
public final class KuudraChestLog {
    /** Ticks to wait for Hypixel to refuse a click before the chest counts as opened. */
    private static final int CONFIRM_TICKS = 30;
    /** Chests older than this are dropped from the save: /s2 session keeps no days that old. */
    private static final long KEEP_MS = 400L * 24 * 3600 * 1000;
    private static final Gson GSON = new Gson();

    public static final class Item {
        public String name = "";
        public double value;
    }

    public static final class Chest {
        public long time;
        /** "Paid" or "Free". */
        public String type = "";
        public int tier;
        public double value, keyCost;
        public List<Item> items = new ArrayList<>();
    }

    private static final List<Chest> CHESTS = new ArrayList<>();
    private static Path file;
    private static Chest pending;
    private static int pendingTicks;
    private static int pendingMenu = -1, recordedMenu = -1;

    private KuudraChestLog() {}

    static void init(Path configDir) {
        file = configDir.resolve("sky2m-kuudra-chests.json");
        load();
        ScreenEvents.AFTER_INIT.register((client, screen, w, h) -> {
            if (!(screen instanceof AbstractContainerScreen<?> container)) return;
            String type = chestType(container);
            if (type == null) return;
            ScreenMouseEvents.allowMouseClick(screen).register((s, event) -> {
                if (Compat.isOnSkyblock()) onClick(container, type);
                return true;
            });
        });
        Sky2MChat.onChat(message -> onChat(message.text()));
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            if (pending != null && --pendingTicks <= 0) {
                record(pending);
                recordedMenu = pendingMenu;
                pending = null;
            }
        });
    }

    /** "Paid" or "Free" for a Kuudra reward chest menu, else null. */
    private static String chestType(AbstractContainerScreen<?> screen) {
        String title = ChatFormatting.stripFormatting(screen.getTitle().getString());
        if (title == null) return null;
        title = title.trim();
        return title.equals("Paid Chest") ? "Paid" : title.equals("Free Chest") ? "Free" : null;
    }

    private static void onClick(AbstractContainerScreen<?> screen, String type) {
        Slot clicked = ((AbstractContainerScreenAccessor) screen).getFocusedSlot();
        if (clicked == null || clicked.container instanceof Inventory) return;
        ItemStack button = clicked.getItem();
        if (button.isEmpty()) return;
        String name = ChatFormatting.stripFormatting(button.getHoverName().getString());
        int menu = screen.getMenu().containerId;
        if (name == null || !name.trim().equals("Open Reward Chest") || pending != null || recordedMenu == menu) return;
        if (KuudraMenus.config() == null || alreadyOpened(button)) return;
        KuudraMenus.Chest read = KuudraMenus.read(button);
        if (read == null) return;
        Chest chest = new Chest();
        chest.time = System.currentTimeMillis();
        chest.type = type;
        chest.tier = KuudraState.tier;
        chest.keyCost = type.equals("Free") ? 0 : read.keyCost();
        for (KuudraMenus.Entry entry : read.items()) {
            Item item = new Item();
            item.name = ChatFormatting.stripFormatting(entry.name().getString()).trim();
            item.value = entry.price();
            chest.items.add(item);
            chest.value += entry.price();
        }
        pending = chest;
        pendingTicks = CONFIRM_TICKS;
        pendingMenu = menu;
    }

    private static boolean alreadyOpened(ItemStack button) {
        ItemLore lore = button.get(DataComponents.LORE);
        if (lore == null) return false;
        for (var line : lore.lines()) {
            String text = ChatFormatting.stripFormatting(line.getString());
            if (text != null && (text.contains("Already opened!") || text.contains("Can't open another chest!"))) return true;
        }
        return false;
    }

    /** Hypixel refusing the purchase (no key, not enough coins, already opened). */
    private static void onChat(String raw) {
        if (pending == null) return;
        String text = raw.trim();
        if (text.contains(":")) return; // player chat
        String lower = text.toLowerCase(Locale.ROOT);
        if (lower.contains("don't have enough") || lower.contains("do not have enough") || lower.contains("you need")
            || lower.contains("you cannot") || lower.contains("you can't") || lower.contains("already")) {
            pending = null;
        }
    }

    private static synchronized void record(Chest chest) {
        CHESTS.add(chest);
        long oldest = System.currentTimeMillis() - KEEP_MS;
        CHESTS.removeIf(c -> c.time < oldest);
        save();
    }

    /** The chests opened on one local calendar day. */
    public static synchronized List<Chest> on(long epochDay) {
        long from = dayStart(epochDay), to = dayStart(epochDay + 1);
        List<Chest> out = new ArrayList<>();
        for (Chest c : CHESTS) if (c.time >= from && c.time < to) out.add(c);
        return out;
    }

    /** One day's Kuudra chests as drops (worth what they were when opened) and the keys they cost. */
    public static com.epic60869.sky2m.features.tracker.TrackerDrops.Day day(long epochDay) {
        List<DungeonDropTracker.Drop> drops = new ArrayList<>();
        double keys = 0;
        for (Chest c : on(epochDay)) {
            keys += c.keyCost;
            for (Item i : c.items) {
                DungeonDropTracker.Drop d = new DungeonDropTracker.Drop();
                d.time = c.time;
                d.floor = c.tier > 0 ? "T" + c.tier : "?";
                d.name = i.name;
                d.value = i.value;
                drops.add(d);
            }
        }
        return new com.epic60869.sky2m.features.tracker.TrackerDrops.Day("Kuudra", drops, 0, keys);
    }

    private static long dayStart(long epochDay) {
        return LocalDate.ofEpochDay(epochDay).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli();
    }

    private static synchronized void load() {
        try {
            if (file == null || !Files.exists(file)) return;
            List<Chest> saved = GSON.fromJson(Files.readString(file, StandardCharsets.UTF_8), new TypeToken<List<Chest>>() {}.getType());
            CHESTS.clear();
            if (saved != null) for (Chest c : saved) if (c != null) CHESTS.add(c);
        } catch (Exception e) {
            System.err.println("[Sky2M] Couldn't read the Kuudra chests: " + e.getMessage());
        }
    }

    private static synchronized void save() {
        if (file == null) return;
        try {
            Files.createDirectories(file.getParent());
            Files.writeString(file, GSON.toJson(CHESTS), StandardCharsets.UTF_8);
        } catch (Exception e) {
            System.err.println("[Sky2M] Couldn't save the Kuudra chests: " + e.getMessage());
        }
    }
}
