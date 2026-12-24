/*
 * From Killer560's Mod (https://github.com/Killer560-OG/killer560s-mod), part of the Dungeon Sim. MIT License,
 * Copyright (c) 2026 Killer560.
 */
package com.epic60869.sky2m.sim.puzzlesolvers;

import com.epic60869.sky2m.sim.util.ModPaths;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.epic60869.sky2m.sim.util.ConfigJson;

import java.nio.file.Path;

/** Persisted Weirdos Solver settings - see {@link WeirdosSolverFeature}'s class doc for the real
 *  Odin-ported dialogue-matching logic this is built on. Ships disabled by default, same as every other
 *  new feature in this mod. */
public final class WeirdosSolverConfig {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH =
            ModPaths.config("sky2m-weirdossolver.json");

    private static WeirdosSolverConfig instance;

    private boolean enabled = false;
    private boolean showWrongChests = true;

    private WeirdosSolverConfig() {
    }

    public static WeirdosSolverConfig getInstance() {
        if (instance == null) {
            load();
        }
        return instance;
    }

    public static void load() {
        JsonObject obj = ConfigJson.readObject(CONFIG_PATH);
        WeirdosSolverConfig cfg = new WeirdosSolverConfig();
        if (obj != null) {
            cfg.enabled = ConfigJson.getBool(obj, "enabled", false);
            cfg.showWrongChests = ConfigJson.getBool(obj, "showWrongChests", true);
        }
        instance = cfg;
    }

    public void save() {
        ConfigJson.save(CONFIG_PATH, GSON, obj -> {
            obj.addProperty("enabled", enabled);
            obj.addProperty("showWrongChests", showWrongChests);
        });
    }

    public boolean isEnabled() {
        // Sky2M: only inside the Dungeon Sim, and only while Dungeons > Puzzle Solvers' own solver for this puzzle is
        // off - with it on, the mod's solver (which now runs in the sim too) draws it and this one would draw it twice.
        return com.epic60869.sky2m.sim.roomsim.SimState.isActive() && !com.epic60869.sky2m.sim.puzzlesolvers.PuzzleCoords.modSolverOn(p -> p.threeWeirdos);
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public boolean isShowWrongChests() {
        return showWrongChests;
    }

    public void setShowWrongChests(boolean showWrongChests) {
        this.showWrongChests = showWrongChests;
    }
}
