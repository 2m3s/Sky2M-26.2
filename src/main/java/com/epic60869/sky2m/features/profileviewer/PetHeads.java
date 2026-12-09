package com.epic60869.sky2m.features.profileviewer;

import com.epic60869.sky2m.custom.util.Compat;
import com.epic60869.sky2m.features.core.RepoPattern;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;

/**
 * Pet heads learned in game, for pets the NEU repo doesn't have yet (0.28's Gold Golem): whenever a container is open
 * (your /pets menu, or any inventory holding a pet item), each pet's head texture is remembered by its type and saved
 * to config/sky2m/pet_heads.json. The Profile Viewer uses it when it has no other picture of the pet.
 */
public final class PetHeads {
    private static final RepoPattern TYPE = RepoPattern.of("profileviewer.PetHeads.TYPE", "\"type\"\\s*:\\s*\"([A-Z0-9_]+)\"");
    private static final RepoPattern SKIN = RepoPattern.of("profileviewer.PetHeads.SKIN", "\"skin\"\\s*:\\s*\"[^\"]+\"");
    private static final Gson GSON = new Gson();
    private static final Map<String, String> heads = new HashMap<>();
    private static Path file;
    private static int ticks;

    private PetHeads() {}

    public static void init(Path configDir) {
        file = configDir.resolve("sky2m").resolve("pet_heads.json");
        load();
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            if (++ticks % 20 == 0) scan(mc);
        });
    }

    /** The head of a pet type seen in game, or null when it hasn't been seen yet. */
    public static ItemStack head(String type) {
        String texture = type == null ? null : heads.get(type);
        return texture == null ? null : Compat.createSkull(texture);
    }

    /** The pet type in a pet item's data ("GOLD_GOLEM"), or null for anything else. Public for the game test. */
    public static String petType(String id, String petInfo) {
        if (!"PET".equals(id) || petInfo == null) return null;
        Matcher m = TYPE.matcher(petInfo);
        return m.find() ? m.group(1) : null;
    }

    private static void scan(Minecraft mc) {
        if (!(mc.gui.screen() instanceof AbstractContainerScreen<?> screen)) return;
        boolean changed = false;
        for (Slot slot : screen.getMenu().slots) {
            ItemStack stack = slot.getItem();
            if (stack.isEmpty()) continue;
            var data = Compat.customDataView(stack);
            String type = petType(data.getStringOr("id", ""), data.getStringOr("petInfo", null));
            if (type == null) continue;
            String texture = Compat.getHeadTexture(stack);
            if (texture.isEmpty() || texture.equals(heads.get(type))) continue;
            // A pet wearing a skin shows the skin: only use it until the plain pet has been seen.
            if (SKIN.matcher(data.getStringOr("petInfo", "")).find() && heads.containsKey(type)) continue;
            heads.put(type, texture);
            changed = true;
        }
        if (changed) save();
    }

    private static void load() {
        try {
            if (!Files.exists(file)) return;
            Map<String, String> read = GSON.fromJson(Files.readString(file, StandardCharsets.UTF_8),
                new TypeToken<Map<String, String>>() {}.getType());
            if (read != null) heads.putAll(read);
        } catch (Exception ignored) {}
    }

    private static void save() {
        try {
            Files.createDirectories(file.getParent());
            Files.writeString(file, GSON.toJson(heads), StandardCharsets.UTF_8);
        } catch (Exception ignored) {}
    }
}
