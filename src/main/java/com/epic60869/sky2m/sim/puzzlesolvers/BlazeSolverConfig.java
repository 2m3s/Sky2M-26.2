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

/** Persisted Blaze Solver settings - see {@link BlazeSolverFeature}'s class doc for the real
 *  Odin-ported HP-order logic this is built on. Ships disabled by default, same as every other new
 *  feature in this mod. */
public final class BlazeSolverConfig {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH =
            ModPaths.config("sky2m-blazesolver.json");

    private static BlazeSolverConfig instance;

    private boolean enabled = false;
    private boolean showLines = true;
    private boolean fillBox = false;

    private BlazeSolverConfig() {
    }

    public static BlazeSolverConfig getInstance() {
        if (instance == null) {
            load();
        }
        return instance;
    }

    public static void load() {
        JsonObject obj = ConfigJson.readObject(CONFIG_PATH);
        BlazeSolverConfig cfg = new BlazeSolverConfig();
        if (obj != null) {
            cfg.enabled = ConfigJson.getBool(obj, "enabled", false);
            cfg.showLines = ConfigJson.getBool(obj, "showLines", true);
            cfg.fillBox = ConfigJson.getBool(obj, "fillBox", false);
        }
        instance = cfg;
    }

    public void save() {
        ConfigJson.save(CONFIG_PATH, GSON, obj -> {
            obj.addProperty("enabled", enabled);
            obj.addProperty("showLines", showLines);
            obj.addProperty("fillBox", fillBox);
        });
    }

    public boolean isEnabled() {
        // Sky2M: only inside the Dungeon Sim, and only while Dungeons > Puzzle Solvers' own solver for this puzzle is
        // off - with it on, the mod's solver (which now runs in the sim too) draws it and this one would draw it twice.
        return com.epic60869.sky2m.sim.roomsim.SimState.isActive() && !com.epic60869.sky2m.sim.puzzlesolvers.PuzzleCoords.modSolverOn(p -> p.blaze);
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public boolean isShowLines() {
        return showLines;
    }

    public void setShowLines(boolean showLines) {
        this.showLines = showLines;
    }

    /** killer560, 2026-09-20: "add a fill-box option". OFF (default) keeps the existing outline look. */
    public boolean isFillBox() {
        return fillBox;
    }

    public void setFillBox(boolean fillBox) {
        this.fillBox = fillBox;
    }
}
