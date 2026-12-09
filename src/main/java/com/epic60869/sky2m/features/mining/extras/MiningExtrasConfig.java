package com.epic60869.sky2m.features.mining.extras;

import com.google.gson.annotations.Expose;
import io.github.notenoughupdates.moulconfig.annotations.ConfigEditorBoolean;
import io.github.notenoughupdates.moulconfig.annotations.ConfigEditorButton;
import io.github.notenoughupdates.moulconfig.annotations.ConfigOption;

/** Config for the Glacite Mineshaft helpers, the powder tracker and the fossil excavator helpers (Mining category). */
public final class MiningExtrasConfig {
    private MiningExtrasConfig() {}

    public static final class GlaciteMineshaft {
        @Expose
        @ConfigOption(name = "Corpse Finder", desc = "Mark Lapis, Tungsten, Umber and Vanguard corpses with a waypoint once you have seen them (not through walls), and turn the waypoint green when you loot them.")
        @ConfigEditorBoolean
        public boolean corpseFinder = false;

        @Expose
        @ConfigOption(name = "Corpse Profit", desc = "After looting a corpse, a chat message with its profit: the loot's value minus the key it used (Resourceful saves count). Hover for the items.")
        @ConfigEditorBoolean
        public boolean corpseProfit = false;

        @Expose
        @ConfigOption(name = "Entrance Waypoint", desc = "Mark the mineshaft entrance (where you arrived) so you can find the way out.")
        @ConfigEditorBoolean
        public boolean entranceWaypoint = false;

        @Expose
        @ConfigOption(name = "Ladder Waypoint", desc = "Mark the bottom of the ladder shaft, which is at a fixed spot from the entrance.")
        @ConfigEditorBoolean
        public boolean ladderWaypoint = false;

        @Expose
        @ConfigOption(name = "Cave-In Timer", desc = "HUD with the 60 second countdown until the mineshaft entrance caves in. Move it in /s2 gui.")
        @ConfigEditorBoolean
        public boolean caveInTimer = false;

        @Expose
        @ConfigOption(name = "Pity HUD", desc = "HUD with your Glacite Mineshaft pity counter (from the tab list's Pity widget), shown in the Dwarven Mines and Glacite Tunnels. Move it in /s2 gui.")
        @ConfigEditorBoolean
        public boolean pityHud = false;

        @Expose
        @ConfigOption(name = "Pity In Chat", desc = "When a mineshaft spawns, show in chat what your pity counter was.")
        @ConfigEditorBoolean
        public boolean pityChat = false;
    }

    public static final class MineshaftStats {
        @Expose
        @ConfigOption(name = "HUD", desc = "HUD with the time you have been in the current Glacite Mineshaft and the blocks you broke in it, with ore blocks (named *_ore) counted separately. Tungsten, Umber, Glacite and gemstones only count in the block total. Move it in /s2 gui.")
        @ConfigEditorBoolean
        public boolean hud = false;

        @Expose
        @ConfigOption(name = "Summary In Chat", desc = "When you leave a mineshaft, say in chat how long you were in it and how many blocks you broke.")
        @ConfigEditorBoolean
        public boolean chat = false;
    }

    public static final class PowderTracker {
        @Expose
        @ConfigOption(name = "Enabled", desc = "HUD with the Mithril, Gemstone and Glacite powder you gained this session and per hour, read from the sidebar, plus the treasure chests you opened, their loot and what it is worth. Only gains count, spending does not. Pauses when you stop gaining powder. Move it in /s2 gui.")
        @ConfigEditorBoolean
        public boolean enabled = false;

        @Expose
        @ConfigOption(name = "Only Show Gained Types", desc = "Hide the powder types you have not gained any of this session.")
        @ConfigEditorBoolean
        public boolean onlyGained = true;

        @Expose
        @ConfigOption(name = "Show Per Hour", desc = "Show the powder per hour next to each type.")
        @ConfigEditorBoolean
        public boolean perHour = true;

        @Expose
        @ConfigOption(name = "Show Chests", desc = "Show the treasure chests you lockpicked and per hour, and the Enchanted Hard Stone you compacted.")
        @ConfigEditorBoolean
        public boolean showChests = true;

        @Expose
        @ConfigOption(name = "Show Chest Loot", desc = "Show what the treasure chests gave: gemstones as Flawless-Fine-Flawed-Rough, Goblin Eggs, Robot Parts, essence and the rest.")
        @ConfigEditorBoolean
        public boolean showLoot = true;

        @Expose
        @ConfigOption(name = "Show Loot Value", desc = "Show what the chest loot sells for (bazaar, lowest BIN or NPC) and per hour.")
        @ConfigEditorBoolean
        public boolean showLootValue = true;

        @Expose
        @ConfigOption(name = "Show 2x Powder", desc = "Show when 2x Powder is running on your server and how long it has left.")
        @ConfigEditorBoolean
        public boolean showDoublePowder = true;

        @Expose
        @ConfigOption(name = "Only When Grinding", desc = "Only show the HUD while you are opening treasure chests (until a minute after the last one).")
        @ConfigEditorBoolean
        public boolean onlyWhenGrinding = false;

        @ConfigOption(name = "Reset Powder Tracker", desc = "Set the session's powder, chests and loot back to 0.")
        @ConfigEditorButton(buttonText = "Reset")
        public Runnable reset = com.epic60869.sky2m.features.mining.extras.PowderTrackerHud::reset;
    }

    public static final class PowderChests {
        @Expose
        @ConfigOption(name = "Enabled", desc = "In the Crystal Hollows, track the treasure chests you uncover (within 15 blocks) until they are opened or despawn after 60 seconds.")
        @ConfigEditorBoolean
        public boolean enabled = true;

        @Expose
        @ConfigOption(name = "Timer", desc = "Show the seconds each chest has left over it, green when new and red when about to despawn.")
        @ConfigEditorBoolean
        public boolean timer = true;

        @Expose
        @ConfigOption(name = "Timer HUD", desc = "A HUD with the time left on the chest that despawns first and how many of your chests are still unopened. Move it in /s2 huds.")
        @ConfigEditorBoolean
        public boolean hud = true;

        @Expose
        @ConfigOption(name = "Highlight Chests", desc = "Outline each chest in its timer colour, through walls.")
        @ConfigEditorBoolean
        public boolean highlight = true;

        @Expose
        @ConfigOption(name = "Line To Oldest", desc = "Draw a line from your crosshair to the chest that despawns first, so you open that one next.")
        @ConfigEditorBoolean
        public boolean lineToOldest = true;

        @Expose
        @ConfigOption(name = "Where To Look", desc = "Mark the lockpick spot (the particles Hypixel shows on the chest) with a green box, and point the line at it.")
        @ConfigEditorBoolean
        public boolean aimHelper = true;

        @Expose
        @ConfigOption(name = "Hide Other Loot", desc = "In the chest reward message, hide everything but the powder: gemstones, Goblin Eggs, essence, Treasurite, Robot Parts and the rest. Hover the reward line to see all of it.")
        @ConfigEditorBoolean
        public boolean hideLoot = true;

        @Expose
        @ConfigOption(name = "Keep Rare Loot", desc = "With Hide Other Loot, still show the rare rewards: Flawless gemstones, Pickonimbus 2000, Prehistoric Egg and Blue Goblin Egg.")
        @ConfigEditorBoolean
        public boolean keepRare = true;

        @Expose
        @ConfigOption(name = "Compact Powder", desc = "Squash the whole chest reward message into one line with the powder you really got (2x Powder and Sky Mall as they are now, HOTM, drill, pet and shard bonuses learned from how much your tab list's powder went up on earlier chests) next to the amount the message says.")
        @ConfigEditorBoolean
        public boolean compact = true;
    }

    public static final class PrehistoricEgg {
        @Expose
        @ConfigOption(name = "Step Tracker", desc = "Add the blocks a Prehistoric Egg has walked, and how many are left to its next Armadillo chance (4k Common, 10k Uncommon, 20k Rare, 40k Epic, 100k Legendary), to its tooltip.")
        @ConfigEditorBoolean
        public boolean tooltip = true;
    }

    public static final class FossilExcavator {
        @Expose
        @ConfigOption(name = "Solver", desc = "In the Fossil Excavator, highlight the best tile to chisel next and show its chance and which fossils are still possible.")
        @ConfigEditorBoolean
        public boolean solver = false;

        @Expose
        @ConfigOption(name = "Show Chance", desc = "Show the chance of the highlighted tile being part of the fossil on it.")
        @ConfigEditorBoolean
        public boolean showChance = true;

        @Expose
        @ConfigOption(name = "Profit Tracker", desc = "HUD with the loot of your fossil excavations in the Fossil Research Center, their value, and the profit after the Suspicious Scrap each one used. Move it in /s2 gui.")
        @ConfigEditorBoolean
        public boolean profitTracker = false;

        @ConfigOption(name = "Reset Excavation Profit", desc = "Set the excavation profit tracker back to 0.")
        @ConfigEditorButton(buttonText = "Reset")
        public Runnable reset = com.epic60869.sky2m.features.mining.extras.ExcavatorProfit::reset;
    }
}
