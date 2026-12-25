package com.epic60869.sky2m.features.misc.tools;

import com.epic60869.sky2m.config.Sky2MConfig;
import com.epic60869.sky2m.features.core.RepoPattern;
import com.epic60869.sky2m.features.core.Sky2MAlerts;
import com.epic60869.sky2m.features.core.Sky2MChat;
import com.epic60869.sky2m.features.core.Sky2MLocation;
import com.epic60869.sky2m.features.misc.items.Sky2MStorageSearch;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Experimental Table > Ready Reminder: each Superpairs claim uses one of the Experimentation Table's charges, and the
 * wiki says a charge comes back 24 hours after it was used. Sky2M remembers when you claimed (per profile, kept across
 * restarts) and shows a title once a used charge is back, as soon as you're on SkyBlock. Written for Sky2M.
 */
public final class ExperimentTableReminder {
    /** "You claimed the Superpairs rewards! (Claim)". */
    private static final RepoPattern CLAIMED = RepoPattern.of("misc.tools.ExperimentTableReminder.CLAIMED", "^You claimed the Superpairs rewards!.*$");
    public static final long CHARGE_MS = 24L * 60 * 60 * 1000;
    private static final Gson GSON = new Gson();

    /** Profile id -> when each charge not yet reported back was used (millis). */
    private static final Map<String, List<Long>> USED = new HashMap<>();
    private static Path file;
    private static int ticks;

    private ExperimentTableReminder() {}

    private static boolean on() {
        Sky2MConfig c = Sky2MConfig.current();
        return c != null && c.inventory.experimentalTable.readyReminder;
    }

    public static void init(Path configDir) {
        file = configDir.resolve("sky2m").resolve("experiments.json");
        load();
        Sky2MChat.onChat(message -> {
            if (!CLAIMED.matcher(message.text()).matches()) return;
            String profile = Sky2MStorageSearch.currentProfile();
            if (profile.isEmpty()) return;
            USED.computeIfAbsent(profile, k -> new ArrayList<>()).add(System.currentTimeMillis());
            save();
        });
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            if (++ticks % 40 != 0 || mc.player == null || !Sky2MLocation.onSkyblock() || !on()) return;
            String profile = Sky2MStorageSearch.currentProfile();
            List<Long> used = USED.get(profile);
            if (profile.isEmpty() || used == null || used.isEmpty()) return;
            int back = takeReturned(used, System.currentTimeMillis());
            if (back == 0) return;
            save();
            String charges = back == 1 ? "A charge is back" : back + " charges are back";
            Sky2MAlerts.title(Component.literal("Experimentation Table Ready!").withStyle(ChatFormatting.LIGHT_PURPLE, ChatFormatting.BOLD),
                Component.literal(charges + ": time for Superpairs").withStyle(ChatFormatting.GRAY));
            Sky2MAlerts.chat(Component.literal("Experimentation Table: " + charges.toLowerCase(java.util.Locale.ROOT) + ", your experiments are ready.")
                .withStyle(ChatFormatting.LIGHT_PURPLE));
        });
    }

    /** Removes the uses whose charge is back by {@code now} and returns how many there were. Public for the game test. */
    public static int takeReturned(List<Long> used, long now) {
        int before = used.size();
        used.removeIf(t -> now - t >= CHARGE_MS);
        return before - used.size();
    }

    private static void load() {
        try {
            if (file == null || !Files.exists(file)) return;
            Map<String, List<Long>> saved = GSON.fromJson(Files.readString(file, StandardCharsets.UTF_8),
                new TypeToken<Map<String, List<Long>>>() {}.getType());
            if (saved != null) saved.forEach((k, v) -> USED.put(k, new ArrayList<>(v)));
        } catch (Exception e) {
            System.err.println("[Sky2M] Failed to load experiments.json: " + e.getMessage());
        }
    }

    private static void save() {
        try {
            if (file == null) return;
            Files.createDirectories(file.getParent());
            Files.writeString(file, GSON.toJson(USED), StandardCharsets.UTF_8);
        } catch (Exception e) {
            System.err.println("[Sky2M] Failed to save experiments.json: " + e.getMessage());
        }
    }
}
