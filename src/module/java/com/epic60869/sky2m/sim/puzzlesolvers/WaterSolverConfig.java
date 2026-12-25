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

/** Persisted Water Board Solver settings - see {@link WaterSolverFeature}'s class doc for the real
 *  Odin-ported lever-timing database this is built on. Ships disabled by default, same as every other
 *  new feature in this mod. */
public final class WaterSolverConfig {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH =
            ModPaths.config("sky2m-watersolver.json");

    private static WaterSolverConfig instance;

    private boolean enabled = false;
    private boolean optimizedPath = false;
    private boolean showTracer = true;

    private WaterSolverConfig() {
    }

    public static WaterSolverConfig getInstance() {
        if (instance == null) {
            load();
        }
        return instance;
    }

    public static void load() {
        JsonObject obj = ConfigJson.readObject(CONFIG_PATH);
        WaterSolverConfig cfg = new WaterSolverConfig();
        if (obj != null) {
            cfg.enabled = ConfigJson.getBool(obj, "enabled", false);
            cfg.optimizedPath = ConfigJson.getBool(obj, "optimizedPath", false);
            cfg.showTracer = ConfigJson.getBool(obj, "showTracer", true);
        }
        instance = cfg;
    }

    public void save() {
        ConfigJson.save(CONFIG_PATH, GSON, obj -> {
            obj.addProperty("enabled", enabled);
            obj.addProperty("optimizedPath", optimizedPath);
            obj.addProperty("showTracer", showTracer);
        });
    }

    public boolean isEnabled() {
        // Sky2M: only inside the Dungeon Sim, and only while Dungeons > Puzzle Solvers' own solver for this puzzle is
        // off - with it on, the mod's solver (which now runs in the sim too) draws it and this one would draw it twice.
        return com.epic60869.sky2m.sim.roomsim.SimState.isActive() && !com.epic60869.sky2m.sim.puzzlesolvers.PuzzleCoords.modSolverOn(p -> p.waterBoard);
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    /** Odin's real "optimized" lever-timing set - a different, real, equally-valid solve than the
     *  default set, same style-not-correctness distinction as Ice Fill's "hard" path. */
    public boolean isOptimizedPath() {
        return optimizedPath;
    }

    public void setOptimizedPath(boolean optimizedPath) {
        this.optimizedPath = optimizedPath;
    }

    public boolean isShowTracer() {
        return showTracer;
    }

    public void setShowTracer(boolean showTracer) {
        this.showTracer = showTracer;
    }
}
