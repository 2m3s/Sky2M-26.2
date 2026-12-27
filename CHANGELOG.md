# Changelog

All notable changes to Sky2M are listed here, newest first.

## Unreleased

### Added
- Add a Sea Creature Cap HUD (Fishing > Sea Creature Cap, on by default): while you fish on any island it shows how many of your own sea creatures are alive (red at the personal cap of 10) and how many are nearby out of the lobby cap (60, 30 on Galatea), with a timer for how long your oldest one has been out (red from Barn Alert Seconds, with the "Fishing Time Limit!" title on every island), and a title when Hypixel says there is no space for another sea creature.
- Add Year of the Seal Beach Ball helpers (Events > Year of the Seal, on by default), after SkyHanni's: in the Hub, a line along your thrown Bouncy Beach Ball's path and where it's heading, a box at head height under it (green when you're under it) with the bounce count and its rating, and a Beach Ball Tracker HUD with the balls used, Fishy Treats earned, treats per ball and per hour (`/s2 resetbeachballtracker`, also in `/s2 trackers`).
- Add Swap Use Key (Misc > Swap Use Key): press its Toggle Key to move Use Item/Place Block onto another key (Left Click by default, which swaps it with Attack) and press it again to move it back, for trophy fishing. Minecraft's own key settings stay as they are.
- Add live updates: when a new Sky2M build is out, leave the server and click Update Sky2M in the main menu's bottom-left corner (green when a build is waiting, red when there's none: click it to check again), and it installs while the game stays open (a short resource reload, no restart). Sky2M screens still open (like its settings) are closed and saved first. Updates are only installed when signed with Sky2M's release key. A build that changes Sky2M's core downloads by itself and installs the next time you start the game. `/s2core` shows the running build.
- Add test builds: every push to the testing branch is released on GitHub as a pre-release for testers. Clicking Update Sky2M on the main menu lets you pick Main or Testing: the newer build is green, the other red.
- Add Auto Rejoin (Misc > Hypixel & Commands, off by default): when your party leader disbands the party and invites you back (someone's !reinv or /rp), accept the invite for you after Auto Rejoin Time (5 seconds by default, 0-55).
- Add the !reinv party command (Party Commands > !reinv, on by default): checks /p list, disbands the party and invites everyone back in one /p message, while you lead. Anyone who invites you after the disband isn't reinvited, so you aren't pulled into their party. Your own !reinv and !missing wait for Hypixel's chat gap before /p list, so they no longer get "Woah slow down".
- Add Jungle Temple Skip Waypoints for Crystal Nucleus runs (Mining > Crystal Hollows Waypoints, on by default): once both Kalhuiki Door Guardians have loaded, Temple Skip 1-3 mark the etherwarp spot and the route that skips the Jungle Temple's parkour to the Amethyst Crystal, joined by a line and dimmer past etherwarp range. After Mado's Nucleus Utilities.
- Add /s2 prep: type an activity (Nucleus Runs, Kuudra tiers, mineshaft corpses, dragons, Arachne, slayers, sprays and more, with autofill) or any item (Skeleton Key) and an amount, and see everything you need, broken down like the Craft Helper against what's in your inventory, storage and sacks, with what the missing items cost to buy or to craft and the coins the runs cost. Track an item in the Craft Helper from there.
- Show Divan's Alloy, Quick Claw, Jaderalds and Divan Fragments from a Crystal Nucleus bundle on the RNG HUD like a RARE DROP! as soon as the Loot Bundle message appears in chat, in their rarity colour with their price (Mining > Crystal Nucleus > Rare Loot on RNG HUD, on by default).
- Add a Crystal Nucleus button to /s2 tracker's Mining tab with every Crystal Nucleus bundle's loot you picked up and how many runs; All shows it with the rest of Mining.
- Add a Nucleus tab to /s2 session with the day's Crystal Nucleus runs, loot (rarest first) and profit, counted apart from Mining.
- Let Sky2M Personal show scanner waypoints on the Crystal Hollows map.
- Add a Cards menu style (GUI > Menu Style, on by default; Classic is the old look): /s2 session, /s2 tracker, /s2 portfolio, /s2 hour and /s2 chesthistory are drawn with a top bar, tabs, stat tiles, a smooth donut chart of where the profit or value came from, and cards for the lists. Their Copy button copies a picture of the menu to paste into Discord (Shift-click in /s2 session copies it as text).
- Add an Experimentation Table Ready Reminder (Inventory > Experimental Table, on by default): Sky2M remembers when you claim Superpairs, and once that charge is back 24 hours later it shows a title that your experiments are ready, also when you join SkyBlock after it came back. Kept per profile.
- Add a Craft Helper button (⚒) to crafting and Forge recipes in the Item List: click it to track that item in the Craft Helper (Recipe HUD), like /s2 recipe, and again to stop. It turns green while the item is tracked.
- Add Maniac Miner help to the Pickaxe Ability HUD (Inventory > Cooldowns, on by default): with Maniac Miner as your pickaxe ability the HUD always shows your mana and how many blocks it pays for (20 mana each), and a title warns when Maniac Miner is running and you're out of mana.
- Show how long a timed pickaxe ability has left on the Pickaxe Ability HUD (Mining Speed Boost, Maniac Miner, Tunnel Vision, Gemstone Infusion, Sheer Force), with its cooldown next to it. It learns how long yours lasts the first time it expires.
- Add Hide From Action Bar to the Drill Fuel HUD (Mining, on by default): while the HUD is on, the drill fuel part of the action bar is taken out.
- Add a Gradient style to Item Rarity backgrounds (Inventory > Items & Tooltips > Item Rarity > Style): the whole slot, with the rarity colour rising from the bottom.
- Add Line to Waypoint for Diana burrows and guesses (Events > Diana > Burrows): a line from your crosshair to the nearest waypoint or to all of them, in the waypoint's colour. Off by default.
- Show how to get items that have no recipe in the Item List's Where to get it box: the mob to hunt and what fuses into each shard, the Fire Sale, bundle or event a skin came from, trophy fish catch conditions, enchanted book sources per level, potion brewing steps and more, for over 3,300 items from the SkyBlock wiki, plus shard fusion recipes (every Chameleon fusion and the cheapest ID and Special fusions, with how many combinations there are). Long lines now wrap instead of being cut off.
- Add /s2 trackers: every tracker (slayer, Diana, mining, combat, fishing, foraging, farming, hunting, events, the profit tracker presets and the Drop Tracker) in one list grouped by activity, each with a Reset button, plus Reset all. Every reset asks first.
- Add /sho list: your saved ordered-waypoint routes in chat, each with a [Load] button.
- Add a Sven Packmaster tier V solver (Slayers > Wolf, on by default): while the Packmaster Soul is invisible, Sky2M works out which Alpha Chief it possessed (from how the wolves move, their attack sounds, the soul particles and where the Soul nametag is), outlines it, writes POSSESSED over it and draws a line to it. Also a Bloodfrenzy HUD, a "right click" alert at a chosen number of stacks, and an option to mute the Wolf Repellent. It guesses from evidence, so it can be wrong when the Chiefs give little away.
- Add mob variants to Play as Mob in /s2 cosmetics: clicking a mob that has them (axolotl, cat, wolf, frog, sheep, horse, parrot, fox, rabbit, llama, pig, cow, chicken, mooshroom, villager, salmon, tropical fish) opens a list to pick its colour or variant. Other Sky2M players see the variant too (older Sky2M versions show the mob's default).
- Add Progress to Max Level to pet tooltips (Pets, on by default): how far the pet is to level 100 (200 for a Golden Dragon) at its rarity, and once maxed below Legendary, how far its XP is to Legendary level 100.
- Add a Powder Chest Timer HUD: the time left on the chest that despawns first and how many of your powder chests are still unopened, like SkyHanni's.
- Add Crystal Hollows Area Walls (Mining > Area Walls, on by default): see-through coloured walls between the zones that fade in as you get within 24 blocks of them, Jungle (pink), Mithril Deposits (green), Goblin Holdout (gold), Precursor Remnants (blue) and the Nucleus (white), and a red line where the Magma Fields' heat starts. The walls stay fixed in place and blocks in front of them hide them. Area Walls In Nucleus also shows them inside the Nucleus. After SkyHanni's Area Walls.
- Add a Prehistoric Egg step tracker (Mining > Prehistoric Egg, on by default): the egg's tooltip shows the blocks it has walked and how many more to its next Armadillo roll (4k Common, 10k Uncommon, 20k Rare, 40k Epic, 100k Legendary).
- Add Hide Other Loot and Compact Powder to Mining > Powder Chests (on by default): the treasure chest reward message becomes one line with just the powder (none for a chest without powder or rare loot), the real amount you got in brackets, straight away (2x Powder and Sky Mall as they are now, HOTM, drill, pet and shard bonuses learned from your tab list on earlier chests) next to the amount Hypixel writes, and only rare loot (Flawless gemstones, Pickonimbus 2000, Prehistoric Egg, Blue Goblin Egg). Hover the line to see all the loot. With Compact Powder off, the message is kept but the other loot is hidden. After SkyHanni's Powder Mining filter and Actual Gemstone Powder.
- Add the Wishing Compass Solver (Mining > Crystal Hollows Waypoints, on by default): use a Wishing Compass in the Crystal Hollows, walk 8+ blocks and use it again in the same zone, and where the two trails cross becomes a waypoint for Odawa or the Jungle Temple (its door, when you carry a Jungle Key), King Yolkar or the Goblin Queen's Den (with King's Scent), Mines of Divan, Lost Precursor City or Khazad-dûm. Uses that would waste a compass (in the Nucleus, too close to the first use, while the trail is still coming) are cancelled with a message. After Skyblocker's Wishing Compass Solver.
- Add Powder Chests (Mining > Powder Chests, on by default): in the Crystal Hollows, each treasure chest you uncover shows the seconds it has left before it despawns (green to red) and an outline, a line from your crosshair goes to the chest that despawns first, and the lockpick spot on the chest is marked with a green box that the line points at. Chests disappear from it once opened. After SkyHanni's Powder Chest Timer.
- Expand the Powder Tracker (Mining > Powder Tracker): besides powder it now shows the treasure chests you lockpicked and per hour, Enchanted Hard Stone compacted, what the chests gave (gemstones as Flawless-Fine-Flawed-Rough per type, Goblin Eggs, Robot Parts and their total, essence and every other reward), and a 2x Powder line with the time left while it runs on your server. New options: Show Chests, Show Chest Loot, Show 2x Powder and Only When Grinding. After SkyHanni's Powder Tracker.
- Add Custom Skies (QoL > Visual Tweaks, off by default): skies from your resource packs in the OptiFine/MCPatcher format (`optifine/sky/world0/sky1.properties` ...) are drawn over the sky colour and under the sun, moon and stars, fading in and out with the time of day, with their blend mode, rotation and weather. Biomes, heights and days settings aren't supported yet; packs without a custom sky keep the normal sky.
- Add an Islands setting to each Command Key (`/s2 keys`, under the key's name): list islands like `garden, hub` (or `dungeon`, `mining`, `f7`...) and the key only works there. Elsewhere it does nothing and the key is left to Minecraft. Unknown words show red.
- Add Highlight Completed (Mining > Mining Commissions, on by default): in the Commissions menu, commissions that are done and ready to hand in are highlighted green. The colour can be changed.
- Add Rend Damage in Chat (Combat > Damage Numbers, on by default): after you left-click with a Rend bow, chat says how much damage the rend did, like `Rend: 12.40M damage (8 hits)`, adding up the damage numbers around your target for a second.
- Add Catches Since Last Drop (Fishing > Rare Drops, on by default): when a fishing rare drop drops, Sky2M says how many sea creatures you caught since your last one and how long ago that was ("Took 7 catches, 45d 23h since last"), and adds it to the party message when sharing is on. It starts counting from your first drop of each item.
- Add [+ Add Item] to profit trackers (over a menu): pick a drop the tracker missed from your inventory, then set how many. It counts as the item it is, so it gets its normal price.
- Add "If Not in a Party" to Sea Creature sharing: when you're not in a party, a shared sea creature can go to all chat or Sky2M Global Chat instead.
- Sky2M-REPO now covers most of the Hypixel text the mod reads: about 700 chat, menu, lore, tab list and scoreboard patterns and 68 data tables (drop lists, NPC, mob and area names, Fetchur's and the Sphinx's answers, warps, fishing and garden lists, slayer areas) can be fixed from the repo without a new version. A broken fix is ignored and the mod keeps working as before.
- Sky2M-REPO (https://github.com/2m3s/Sky2M-REPO): Hypixel wording and values the mod relies on can now be fixed without a new version. The mod downloads them (checked every 12 hours) and falls back to the copy in the jar. Carnival goals, game start and end lines, Fruit Digging hints and fruit values, and Quick Start's NPCs come from it first.
- Fruit Digging helper (Events > Carnival > Fruit Digging, off by default): during a game it shows each dig's hint above its cell (bombs nearby, Treasure and Anchor fruit), the fruit found, a HUD of the fruit, bombs and rum still hidden, and the best cell to dig next with which shovel mode and its bomb chance. Move the HUDs in `/s2 gui`.
- Carnival Quick Start (Events > Carnival, off by default): click a game NPC again while its options are in chat to start the game straight away.
- Zombie Shootout lamp timer (Events > Carnival > Zombie Shootout, on with Zombie Shootout): a HUD with how long a lit Redstone Lamp stays lit, the lamp highlighted in red, and an optional line to it.

### Changed
- Load the Sky2M Personal add-on's features together with Sky2M's features, so a live update reloads them too, and let add-ons hide markers on the Crystal Hollows map.
- Split Sky2M into a small core and a feature module inside the same jar, so features can be reloaded without restarting the game. It is still one mod and one jar.
- Check for new builds every 10 minutes instead of every minute, and right away when you join a server or the Sky2M server announces one, so the check stays under GitHub's rate limit.
- Save what each run's score was made of in Run History (secrets, rooms, skill, speed, crypts, Mimic, Prince, Bats, Paul, deaths, puzzles), and write it to the game log when Sky2M's score differs from Hypixel's, so a wrong score shows which part was off.
- Centre the Item Pickup Log's lines, like the RNG HUD's (Inventory > Item Pickup Log > Centre Lines, on by default; turn it off for the old left-aligned log).
- Rename the ordered waypoints command /sho to /s2o, so it no longer clashes with SkyHanni (/shordered is gone too; /s2 sho still works).
- Make Crystal Hollows waypoints stand out: a wide coloured column over each one, a thick outline, names and distances that grow with distance so they stay readable from far away, the one under your crosshair getting bigger and showing its coordinates, and an optional line to the nearest waypoint (Line To Nearest Waypoint).
- Make the Crystal Hollows map easier to read: a bigger map with darker zones and zone names, bigger markers, names on a dark backing that no longer print over each other, and an arrow showing which way you face.
- Tidy up duplicated code (no change to features).
- Count Crystal Nucleus loot only once you pick the bundle up, so the tracker no longer spoils what's in it.
- Speed up the slowest HUDs: the Profit Tracker no longer re-reads its text and rebuilds every item icon each frame, the Craft Helper finds item names straight away instead of searching the whole item list for every line each tick and keeps its lines until the recipe changes, and Skill Progress, Skill ETA, the Crystal Hollows Map and HUDs with a HUD theme reuse their text between frames.
- Replace the Custom Stats Health, Defense and Mana HUDs with a Movable Action Bar (GUI > Custom Stats, off by default): the whole action bar becomes one HUD you can move anywhere in /s2 gui instead of sitting above the hotbar. Speed stays as it was.
- The Crystal Nucleus Run Tracker also counts the Mithril or Gemstone Powder you get instead of HOTM Exp at Heart of the Mountain Tier 10, shows loot in its rarity colour with the rarest at the top, five items at a time (scroll over the HUD with chat or your inventory open for the rest), and has the run count at the bottom.
- The Sack Display panel shows 7 items at a time and scrolls for the rest, one row per scroll notch, instead of growing to the height of the screen. Visible Rows (Inventory > Sack Display) sets how many.
- Replace GUI > Status Bars with Custom Stats: Health, Defense and Mana each put that stat on its own HUD you can move anywhere in /s2 gui, and take it out of the action bar while it's on (Mana takes overflow mana with it). Speed (the old Speed Number) stays as it was. Health, Defense and Mana start off.
- Redesign the Inventory HUD: a dark rounded panel with flat slots and your character, wearing your armor, on the left. Show Hotbar (off by default) adds your hotbar under it with the held slot outlined, Show Character turns the character off, and Background Opacity fades the panel and slots. The old Dark and Vanilla styles and the Vertical layout are gone.
- Timers write their time like the profit trackers, in hours, minutes and seconds ("1h 27m 49s" instead of "87:49"), and uptime lines use the profit trackers' colours (grey label, aqua time, red "(paused)"): Powder Tracker (its Time line is now Uptime and shows when it's paused), Gemstone Tracker, Zealot Counter, Diana Playtime, Mineshaft Stats, the Mineshaft timer and freeze time, the Glacite Mineshaft cave-in, mining event times, /s2 timer and the private chat timer.
- The Craft Helper (Recipe HUD) lists the recipe's own ingredients first, with what each one is crafted from under it, instead of only the base items ("0/160 Enchanted Diamond" with "0/25,600 Diamond" under it). The lines under an ingredient count what you own of it in those items too, so each Enchanted Diamond counts as 160 Diamonds. Clicking an ingredient no longer does anything, and the title line has a ✖: click it with a menu open to stop tracking the recipe and hide the HUD.
- Make the Metal Detector Solver quicker and steadier: every reading narrows down the spots the earlier ones left, all spots that fit stay shown (with a line to the nearest), and readings taken mid-step are skipped instead of giving "No chests found".
- The Crystal Hollows map shows every structure and NPC found this lobby in its own colour, including Wishing Compass finds, chat coordinates and NPCs from the Crystal Hollows waypoints.
- Replace version numbers with build numbers: every update is a numbered build ("Build 1185"), released as soon as it's made. Update Notifications, /s2 log and /s2 whatsnew use them, and the new Update Channel setting (General) picks Every Build or only builds marked Stable.
- Make the three waypoint managers tabs of one screen: /s2 wp now has Area Waypoints, Groups (the /s2 waypoints editor, which gets an Area Waypoints button back) and Ordered Routes (/sho list).
- Move Value Breakdown (Panel, Tooltip, Screen) into Inventory > Item Price Tooltip, next to Estimated Item Value.
- Move Croesus Overlay into Dungeons > Chest Profit, next to Croesus Solver (they draw the same list).
- Move Terminal Timers and Team Melody into Dungeons > F7/M7, next to Terminal Progress.
- Move Death Recap into Dungeons > Death Tracker, the Run Summary card into Dungeons > Timers and Alerts > Run History (as Summary Card), and Boss Phase Notes into Dungeons > Boss Phases. The Run Recap page is gone.
- Put Mouse Reset and Mouse Lock together in one Inventory > Mouse section.
- Move Low Health & Mana next to Status Bars in Gui, Party Shortcuts next to Party Commands in Misc, Calendar Time to Real Time next to the Event Calendar, and Shopping List next to the Recipe HUD.
- Replace Enchant Parsing's five "Use Advanced <tier> Color?" switches with one Use Advanced Colours switch. Tiers you hadn't switched keep their colour.
- Replace Tooltip Scroll's Use Left Shift with the Horizontal Movement Key: if it was on, that key is now Left Shift.
- Merge Item Cooldowns, Ability Timers, the Pickaxe Ability HUD and Ready Alert (now Ready Title), Class Cooldowns and the Rag Axe timers into one Inventory > Cooldowns section, with one Ready Sound for item cooldowns, ability timers and the pickaxe ability. Your settings carry over.
- Merge Chat Filters into Spam Filters as one Chat > Chat Filters section. Lobby Joins, Ads, Watchdog & Announcements, Warping, Mystery Boxes and Ability Spam are now Show / Hide / Side Chat like the rest, and Your Own Filters and Ad Words came along. Filters you had on stay hidden.
- Split the Chat settings into Chat Window (current chat, history, scrolling, tabs, Side Chat, Copy Chat), Filters & Compacting, and Chat Tweaks.
- Move the fishing Rare Drops alerts and the Diana Rare Drop Announcer into Combat > Rare Drops (as Fishing Drops and Diana Drops), next to copying drops and the RNG totem animation.
- Merge Chat Waypoints, Auto Chat Waypoints, Area Waypoints and Ordered Waypoints into one Misc > Waypoints section.
- Merge Foraging's Highlight Birries and Highlight Hideonleaf into Hunting > Mob Highlights, which already highlights them (and Hideonsun and Invisibug). If you had them on, they stay on with your colour.
- Merge Farming pest settings into one Farming > Pests section: Spawn Timer, Spawn Alerts, Pest Finder, Pest Highlight, and Traps, Profit and Spray. Saved settings move with them.
- Merge every "level as stack size" setting into Gui > Slot Labels: Skill Level (was Skills > Skill Level As Stack Size), HOTM and HOTF Perk Level (were in Mining), and Party Finder Floor (was Floor As Stack Size).
- Simplify Skill Progress: the seven Overflow toggles are now one Overflow Levels setting and the six Custom Goal toggles one Custom Goals setting, used everywhere. The progress bar has one Width and Height instead of separate Textured Bar and Regular Bar sizes.
- Move Speed Display into Status Bars as Speed Number. It still works without Status Bars turned on.
- Move Diana achievements into Misc > Sky2M Achievements as its Diana section.
- Sky2M chat mentions now use the Chat > Mentions sound (Play Sound, Sound, Volume) instead of their own Mention Sound and Mention Volume.
- Move Chat Emotes into the Chat > Emojis section with the other emoji settings.
- Merge the Pets menu Show Pet Level setting into Gui > Slot Labels > Pet Level (now on by default). The two Overflow Pet Levels settings are now one, under Pets, used by the Pets menu, the pet HUD and tooltips.
- Merge Longer Chat History and Unlimited Chat History into one Chat History slider (100 to 10,000 lines; all the way right keeps every line).
- Merge Misc > Random into QoL > Visual Tweaks: Low Fire, Fire Offset, Hide Explosions and Hide Block Break Particles moved there. Remove All Fog is now Visual Tweaks > Remove Fog, which also clears water, lava, powder snow, darkness and blindness fog.
- Sack Display: hovering an item in the sack menu highlights its row in the panel green, and scrolls the panel to it when it's out of view. Hovering a row in the panel highlights that item in the sack menu.
- Add the cost of the next 10 levels (what Shift-click upgrades) to the HOTM Powder Cost Tooltip.
- Compress the Gemstones Sack in the Sack Display to one row per gemstone: its Flawless-Fine-Flawed-Rough counts and what they're all worth, instead of a row per quality plus a total row that counted the gems twice.
- Compact Powder takes your powder bonus from the Heart of the Mountain item in /hotm ("+29% more powder"), which fixes the true powder coming out too low (+10% for a +29% bonus). It is saved with the current Sky Mall buff, so it stays right after a relaunch without reopening /hotm.
- Get ready for SkyBlock 0.27.4 / 0.28 (Tier 5 Wolf Slayer, Fishing Outpost, Mining Remastered): Tier 5 Sven Packmaster (and its Packmaster Soul phase) is known to slayer times, PBs, leaderboards, RNG meter, boss profit (100k quest cost) and cocoon alerts; the new Restless Cave counts as a Sven area; the Water Hydra is now a Mythic sea creature; the Epic Bait and Legendary Bait renames are hidden by the GOOD CATCH spam filter; the Golemforge counts as a mining island for the Pickaxe Ability HUD, Precision Mining and Command Keys (`golemforge`).
- The `mining` Command Keys condition now also covers the Gold Mine, Deep Caverns and the Golemforge.
- `/s2 rng`: the Pet drop note says Beastmaster Crests give Pet Growth instead of Pet Luck after the Pet Luck revamp; the formula is unchanged.
- Copy Rare Drops copies drops that come together (a mob dropping several items) as one copy, one drop per line, instead of each replacing the last. The chat preview names each drop as it is added.
- Sack Display: the panel now sits left of the sack menu (Panel Side to put it back on the right), and Panel Background turns its background off. The hovered item's Estimated Item Value moves to the other side when the panel is in its way.
- Updated for the Magic Find Rework (SkyBlock 0.27.3). `/s2 rng` now applies Magic Find to every mob drop (not just drops under 5%), caps it at 500, and shows the average number of drops when your chance goes over 100% (like x1.50 each). Looting and Luck are part of Magic Find now, so their boxes are gone; enter your total Magic Find.
- RARE DROP messages with Magic Find written without a % or with a decimal (like `(+212.5 ✯ Magic Find)`) are still read by the Diana tracker, Fishing rare drops and the Ghost tracker.
- The Diana achievement for Looting V on a Daedalus Axe also counts Looting VI and VII.
- `/s2 greenhouse paste` shows the SkyMutations layout on your greenhouse plot instead of a screen, like Skyblocker's: each spot still to plant gets a box in the crop's colour with its name, a wrong crop a red box and a mutation spot a green outline, and spots planted right show nothing. `/s2 greenhouse rotate left|right`, `mirror` and `clear`; `/s2 greenhouse` still opens the grid. Turn off Greenhouse Paste In World (Garden) for the screen as before.

### Removed
- Remove the place list under the Crystal Hollows map.
- Remove the status bars (the health, mana, defense, XP and speed bars, Bar Width, Show Numbers and Hide Action Bar Stats); Custom Stats replaces them.
- Remove Recipe HUD Click To Get From Sacks (clicking a Craft Helper ingredient ran /gfs).
- Remove the Metal Detector Solver's "You found the treasure in N seconds" message and its Show Time Taken setting.
- Remove Revert Master Stars and Pack Disabler. Its item table still provides profile viewer icons for new items.
- Remove Rival Alerts and the Weekly Rival Recap. The Rival HUD stays.
- Remove the Translator (Click to Translate and the Translate Button).
- Remove the DVD Screensaver and the Trail.

### Fixed
- Fix the Sea Creature Cap and Barn Fishing Timer counting other players' sea creatures and ones you already killed as yours, which showed the personal cap reached with only one or two of yours alive: a sea creature now counts as yours when it appears at your bobber, until it dies or despawns.
- Fix the Barn Fishing Timer using a 60 sea creature lobby cap on Galatea (30 there) and counting a Double Hook as one sea creature toward your personal cap.
- Fix emptied Ender Chest pages and backpacks still showing their old items in the storage overlay when they were opened and closed quickly.
- Fix Discord Rich Presence getting stuck on Windows when Discord doesn't answer: Sky2M now gives up after 10 seconds and tries again later.
- Fix the Fishing Profit Tracker missing the new Hub fishing drops (Walker Scute, Soggy Skull, Leech Sucker, Ink Splat, Glistening Scale, Hydra Heart and the rest of SkyHanni's current fishing list), and the Sea Creature Tracker missing the Outpost Protector, the Deep Sea Protector's new name; its old counts are kept.
- Fix /pa saying there was no party invite to accept: Hypixel's invite message starts with a line of dashes, which Sky2M didn't read past.
- Fix RNG HUD drops showing left of where you placed the HUD: a drop is now centred on the spot the HUD's preview was centred on in the HUD editor, however long its name is.
- Fix Item Protection stopping you from putting a protected weapon into a Huntaxe (Sharpened Huntaxe and the rest).
- Fix Crystal Hollows waypoint names being unreadable up close (and when you look at them): the waypoint's wide column now starts above the name and only shows from more than 24 blocks away.
- Fix rare Crystal Nucleus loot (Jaderald, Divan Fragments, Divan's Alloy, Quick Claw) being easy to miss on the RNG HUD: it now shows as soon as the Loot Bundle message appears in chat instead of when the gemstones' [Sacks] message arrives, and stays for 8 seconds.
- Fix the Crystal Nucleus Tracker HUD costing several milliseconds a frame (it looked up every item's rarity on each frame).
- Fix the Sea Creature Tracker still showing or counting when turned off: off now turns off its HUD, its copy over menus, its clickable lines and its counting (its description no longer promises catches per hour).
- Fix the profit trackers counting items again when you take them out of your sacks (/gfs) or put them back (dropping them, a sack menu), and counting armor you swap or gear you craft (like an Ember Ash Chestplate on the Mining tracker) as drops.
- Fix /s2 session leaving out Kuudra profit: Free and Paid chests you open are now saved with their loot and key cost, and show in a Kuudra tab and in the day's total.
- Fix /s2 log and /s2 whatsnew showing an older build than the one installed: each release now lists its own changes under its own build number.
- Fix the game crashing on start with the Sky2M Personal add-on in build 1516.
- Fix Hub Guardian not being alerted or highlighted: Guardian Defender is now the LEGENDARY Hub Guardian, which counts as a rare sea creature and is on by default in Sea Creatures to Alert On, the party share list and Sea Creatures to Highlight (added once to lists you saved before).
- Fix the Crystal Nucleus Run Tracker missing or misnaming Loot Bundle items: the item icons Hypixel now puts in front of each line are left out of the names, and lines are read whatever their indent.
- Fix Craft Helper gemstone counts by reading each grade separately from the Gemstones Sack.
- Fix scrolling the Sack Display panel: with Item List Favourites on, the favourites took every scroll on that side of the screen, so the panel never moved.
- Fix Custom Stats not finding your health, defense and mana: Hypixel draws their icons with its own characters now, so the stats are matched by their numbers and words. The HUDs show them with the same icons and colours as the action bar.
- Fix the Pickaxe Ability HUD jumping and stalling between tab list updates: it now counts down smoothly and only takes the tab list's time when that changes to a different number.
- Fix the Craft Helper (Recipe HUD) not counting what's in your sacks: sack contents now count as owned, next to your inventory and storage, and the HUD updates as soon as you open a sack or a [Sacks] message comes in.
- Fix the Powder Tracker counting your whole powder balance as gained when a sidebar line like "Tasty Mithril: 271" (Mithril Gourmand) or a commission line showed up: only the real powder lines are read now.
- Fix Mining > Powder Chests (Compact Powder, Hide Other Loot) and the Powder Mining chat filter hiding mining event messages and their rewards: only treasure chest messages are changed now.
- Fix the Mines of Divan Tools Alert only going off for your first set of four tools: it goes off again for each new set once you've put the old one away.
- Fix the location reading as "Mines of §yDivan" (Hypixel puts odd codes inside sidebar names), which kept the Metal Detector Solver off, made Powder Chests count the Metal Detector's chest and left structures off the Crystal Hollows map.
- Fix Powder Chests marking the Metal Detector's treasure chest in the Mines of Divan as a powder chest.
- The Metal Detector Solver now says in chat when it's off because you carry all four Scavenged tools, instead of doing nothing.
- Fix the Sky2M server telling builds "SkyBalls is now Sky2M" and offering Sky2M 1.0 as an update.
- Fix the Metal Detector Solver doing nothing in the Mines of Divan since the sidebar started showing the island above the zone.
- Fix all text sometimes turning into boxes after leaving a server, until the next server join or restart.
- Fix the Metal Detector Solver doing nothing in most of the Mines of Divan: it now finds the middle from the Keepers anywhere in the Mines, tells you when it can't, knows three more chest spots, and finds the right middle near the Jade Crystal.
- Fix the delete (red X) buttons in /s2 keys showing blank.
- Fix the game crashing when a pet lands in your hotbar (a pet drop) with Slot Labels' pet level on.
- Fix Custom Skies crashing the game on 26.3 (or turning itself off) the first time a sky texture loaded.
- Fix Custom Skies showing a pack's night sky all day: a layer with an end of fade out but no start (most packs' stars) now fades out like in OptiFine, Replace layers no longer pop in at full strength when their fade starts, packs without an axis turn the right way, and the cube's edges no longer show lines.
- Fix Item List recipes 0.28 changed that the NEU repo still has the old way: every Fishing Sack (now Raw Cod and Lily Pads), Sea Creature Talisman and Ring (Enchanted Sponge) and Stereo Pants (Enchanted Sponge and a Jukebox).
- Fix /pv showing too much Available and Total powder: the Mithril, Gemstone and Glacite Powder spent on Core of the Mountain (which can't be refunded) now comes off both, so Available matches the game.
- Fix the /pv Wardrobe: every set sat one slot to the right (the first slot empty, the 9th set on a page of its own), and the set being worn was missing. It now shows in its slot, like the in-game wardrobe.
- Fix the Powder Tracker and Mining Events HUD still showing 2x Powder for a minute or two after it ended: the "2X POWDER ENDED!" message now ends it straight away.
- Fix the Visitor Reward Warning's grey box and outline showing on top of item tooltips in a visitor's menu.
- Fix a new visitor ("NEW!" in the tab list) being announced again when you open its menu, and showing "?" for its items in the visitors HUD.
- Fix the NPC Sell Price on a sack item showing the price of one instead of everything stored, like the Bazaar lines.
- Fix 2x Powder being missed on some chests (Compact Powder, Powder Tracker) while the boss bar showed other text between the event.
- Fix Compact Bestiary dropping the first digit of a two-digit milestone ("BESTIARY MILESTONE 6➡27" instead of 26➡27).
- Fix the Item Pickup Log showing Prehistoric Eggs, hatched Armadillos and other items that change rarity in the wrong colour (eggs in Legendary gold): items use the rarity in their own lore, found anywhere in an egg's lore, and a hatching egg and its Armadillo the rarity from the hatch message.
- Fix Compact Powder showing every rare reward in Epic purple: a Common Prehistoric Egg (and the rest) now keeps the rarity colour from the chest message.
- Fix the Powder Tracker counting chat lines that weren't chest loot (like recipes): only the chest's own reward message counts now.
- Fix pets the NEU repo doesn't have yet (like the Gold Golem) showing as a bone in the Profile Viewer: a pet missing at its rarity uses its head from another rarity, and the heads of your pets are learned when you open /pets (or see a pet item), so they show from then on.
- Fix the Item List showing the old pet drops from before 0.28: Bal, Enderman, Flying Fish, Ghoul, Magma Cube, Megalodon, Scatha, Slug, Squid and Tarantula pets now drop as Common (e.g. Scatha 0.75%, Loch Emperor 5%, Magma Boss 2.5%, Great White Shark 2.5%, Inkling 0.5%), the missing Common / Uncommon / Rare pets are in the Item List, and every pet's Kat upgrades up to Legendary use the new costs (Hound too). The Scatha Tracker counts Common pet drops and shows the older Rare / Epic / Legendary counts only when you have any.
- Fix Click to Translate (Chat > Translator) doing nothing: clicking a player's message text now translates it even where Hypixel put its own click on the whole line (the name still opens their profile), the click no longer breaks on symbols in the message, public chat with a symbol after the name (♲) can be translated, MyMemory is tried when Google Translate fails, and a failed translation now says so in chat. The [T] button after each message (Translate Button) is now off, also for existing settings.
- Fix Powder Chests sometimes missing a treasure chest: a chest on the block you just mined was dropped before Minecraft showed it, and right after "You uncovered a treasure chest!" the blocks around you are now checked for the new chest too.
- Fix the game slowly filling its memory and stuttering more and more the longer it runs: with Revert Master Stars on, every item name seen was kept in memory.
- Fix protected items being blocked in the Loadouts Reclaim menu and in the Wardrobe or Equipment opened from a Loadout: a menu whose Go Back arrow leads to Loadouts, the Wardrobe or another item menu now counts as safe.
- Fix the Command Keys profile you switch to going back to the default after a restart: a profile you pick becomes the default for multiplayer (or singleplayer, in a world) and is used on this server from then on.
- Fix Slayer Items on Ground labels showing all in white: the amount, the name in its rarity colour and the price in gold now show, bigger, on a dark backing, and growing a little with distance.
- Fix the game crashing when you open an item in /s2 portfolio that has no repo icon (enchanted books, shards, runes, pets), and give every portfolio item its icon (pet skins and runes too, from the NEU repo).
- Fix enchanted books on profit trackers showing as "Enchanted Book" or their id: they now show the enchant and level ("Pyroclasm 6"), with Magmarizer under its current name, Pyroclasm.
- Fix profit trackers missing enchanted books, runes and pets on their drop lists (Pyroclasm, Fire Protection, Charm, Guardian and Squid pets, foraging books and runes, and the farming and mining lists). Pyroclasm books added by hand before now show their price.
- Fix the Dragon tracker never counting Ender Dragon pets or dragon shards.
- Fix the Gemstone, Diana, Ender Node and Dragon trackers missing items you pick up from your stash by clicking the chat message.
- Fix Glacite Mineshaft corpse loot leaving out enchanted books and shards (no price), and the Ender Node tracker giving Magical Runes no value.
- Fix Sky2M adding to Mojang's login limit (status 429, which stops you joining servers): the profile viewer no longer signs in at every launch and keeps its sign-in for 23 hours across restarts, and after a refused Mojang login it waits (1 minute, up to 10) before trying again.
- Fix profit trackers counting items you buy on the Auction House or Bazaar, and missing items you pick up from your stash by clicking the chat message.
- Fix lines through bold text with the Inter font (HUD titles, sea creature names).
- Fix dyed leather armour showing as plain brown in the Item List, recipes and profit trackers.
- Fix the skill average on your nametag and in the profile viewer: it now matches Hypixel's Your Skills menu (whole levels, Hunting included), and Taming is capped by the pet types you've sacrificed.
- Sack Display no longer covers the hovered item's tooltip.
- Missing Accessories (`/s2 mp`) and the accessory tooltip read the new Accessory Bag again (0.27.3 titles it "(1/6) Accessory Bag"), and read your total from "Accessory Power", Hypixel's new name for Magical Power. SPECIAL accessories now count as 0, as on Hypixel, and the Rift Prism is listed as an accessory to own instead of being skipped. `/s2 mp` says Accessory Power (AP) instead of Magical Power (MP).
- Item List: the Catacombs Gobbler's recipe (14 Wither Catalysts and a Devourer) now shows. Sky2M-REPO can now add a recipe to an item NotEnoughUpdates has without one.
- Item List: the new Personal Compactors for each skill (Farming, Mining, Combat, Foraging, Fishing and Husbandry) now show, with their recipes and the collection that unlocks them. Items Hypixel adds before NotEnoughUpdates has them can now be added from Sky2M-REPO.
- Fix the location being empty when Hypixel's sidebar shows its new pin icon instead of ⏣ (as at the Carnival), which hid location-based features like Carnival Goals. The location line is now a Sky2M-REPO pattern, so a new icon can be fixed without an update.
- Fix the location (the sidebar's ⏣ line) sometimes being empty when Hypixel sends more than one SKYBLOCK scoreboard, which hid location-based HUDs like Carnival Goals. `/s2 debug` now lists the scoreboard objectives.
- Fix Carnival Goals never updating from the Carnival Goals menu: goals are now found by their wording anywhere in an item's description, whatever its icon, and an unrecognised menu is written to the game log.

## 1.0.5

### Added
- Adaptive Routes (Dungeons > Secrets and Routes > Waypoints & Routes, off by default): learns from how you clear rooms on your own. Each clear counts towards the route you followed, a new secret order is saved as a learned route, and the room shows the route you're usually fastest on. Learned routes have your secrets, levers and walked line, but not your pearls, warps or superbooms. A HUD shows the route and your usual time; `/s2 route adaptive` lists a room's numbers and `/s2 route adaptive reset` forgets them. Needs Room Personal Bests.
- Copy Chat colours: hold Left Ctrl and press the Copy Message Key to copy a message with its colours as `&c` codes. Codes in a Sky2M chat message (`/s2c`) now show as colours, for anyone on this version or newer.
- Timer (`/s2 timer`): a countdown or stopwatch with its own GUI. Type a time or press a preset and Start. A HUD shows it only while it's on, and a countdown ends with a title, a ding and a chat line. Pause and Stop are in the GUI, and you can move the HUD in `/s2 gui`. A running timer isn't kept when the game closes.
- Dungeon profit in `/s2 session`: a Dungeons tab with each day's chests from `/s2 tracker` (loot worth less chest costs, first chest, run time, profit per hour and the loot), also counted in the day's total, the All Days chart, Copy and the recaps. Needs Drop Tracker and Chest History on; run time comes from Run History. `/s2 tracker reset` also clears it.
- Voice Callouts (General, off by default): speaks Sky2M's title alerts aloud with your computer's text to speech, at most one every 3 seconds. Voice Callout Words limits it to alerts with those words. The game's Narrator setting isn't touched and chat isn't read out.
- `/s2 perf start [seconds]` (10 by default, `/s2 perf stop` ends it early): measures for that long, then says in chat which features cost the most, in ms per frame or tick, with your average FPS. Includes the tick features that have a safety guard; `/s2 perf` still opens the live table.
- HUD Layouts Per Area (General, off by default): dungeons, the garden and the mining islands can each have their own HUD positions. `/s2 gui` edits the layout of the area you're in and says which one; a HUD you haven't moved there stays at its default position.
- Smart command keys: start a line of a macro with a condition to send it only there, like `[dungeon] /gfs spirit_leap`, `[garden,hub] /warp x`, `[f7] ...` or `[tank] ...`. The key press skips lines that don't match. Hover Commands/Messages in `/s2 keys` for the words.
- Reroll Advisor (Dungeons > Chest Profit > Chest Value, on by default): the Reroll Chest's tooltip compares this chest's profit with your own average for that floor and chest type, less a Kismet Feather. It's your average of the chests you opened, not real odds, and needs 5 chests saved.
- Best Floor (`/s2 bestfloor`): your chest profit per hour on each floor, best first, with how many runs each is based on.
- Chest Luck (Dungeons > Chest Profit > Chest Value, on by default): under Dungeon Chest Value, what this chest is worth against your own average, like `+24% vs your M6 Bedrock average`. Needs 3 chests saved.
- Next Catacombs level: `/s2 catacalc` shows the runs and time to your next level at your recent pace, and `/s2 catacalc next [floor]` says it in chat.
- RNG Meter Cost Forecast (Slayers > Slayer RNG Meter, on by default): the HUD and `/s2 rngadvice` show the bosses, quest fee coins and time to your selected drop.
- Slayer Times (`/s2 slayertimes`): a chart of your kill times this session for each boss and tier, with the count, average, best and spread.
- Upgrade Advisor (`/s2 upgrades`): what your worn armour and held weapon are missing and what it costs: potato books, The Art of War and Peace, Recombobulator and stars. Upgrades with a known stat gain are ranked by coins per stat point, the rest by cost. Reforges, enchantments and gemstones aren't covered.
- Item Origin (Inventory > Items & Tooltips, off by default): items with a SkyBlock UUID say when and where you got them, like `Got 6 Nov, M6 chest`. Items you already have say nothing.
- Score Loss (Dungeons > Score > What's Stopping 300, on by default, needs Score Display): the score HUD says what's stopping 300, in score points, like `To 300: -6 secrets, -2 crypts, -1 death`.
- Run Review (Dungeons > Timers > Run History, on by default, needs Run History): after a run, chat says which splits lost or gained time against your best finished run on that floor and which rooms were slower than your room best. Hover for the times.
- Room Ghost (Dungeons > Secrets and Routes > Room Clear Alert, on by default): in a room you have a best for, a thin line shows the path you walked in that best. Walls hide it. A best set before this has no path until you beat it.
- Missed Secrets Nudge (Dungeons > Secrets and Routes > Room Clear Alert, off by default): a short line when you leave a room you got a secret in that still has some left, like `Left Raccoon with 2 secrets`.
- Puzzle Bests (Dungeons > Puzzle HUD, on by default): your fastest time for each puzzle, from walking in to its green checkmark or your `PUZZLE SOLVED!` line. New bests are said in chat and `/s2 puzzles` lists them.
- Death Map (Dungeons > Death Tracker, on by default): counts your own deaths per room and per boss. `/s2 deathmap` lists the worst.
- Teammate History (Dungeons > Team Secrets, on by default, needs Team Secrets): each player's average secrets, rooms and deaths across your runs, shown by Played Before and `/s2 pfhistory <name>`.
- Practice your slow rooms (`/s2 practice`): lists the rooms you lose the most time in, by your recent times against your best, or your slowest per secret until you have some. Click one to load it in the Dungeon Sim.
- Reroll Protection (Dungeons > Chest Profit, 5M by default): stops you rerolling a reward chest worth at least that much. Hold Ctrl to reroll anyway, and 0 turns it off.
- Worth A Key (Dungeons > Dungeon Extras > Croesus, on by default): after you've looked inside a run, Croesus marks it `KEY` if a Dungeon Chest Key would pay off, and Hide Claimed Runs keeps it showing.
- Pace vs PB (Dungeons > Timers, on by default): the split HUD shows how far ahead or behind your best run on that floor you are, like `vs PB: -4.2s`.
- Live Room Splits (Dungeons > Secrets, on by default): a HUD in the room you're clearing with secrets found and how far ahead or behind your room best you are at each one. Move it in /s2 gui.
- Command keys top up a stack: a key set to `/gfs ender_pearl` with no amount only gets what a full stack is missing, and does nothing when it's full. `/gfs ender_pearl 16` and typing it in chat work as before.
- Sadan Interest Timer (Dungeons > Floors 4-6, on by default): in the F6/M6 boss, a HUD with the time left on Sadan's Interest Meter, two minutes less a second for each Terracotta killed, until the Giants wake. Move it in /s2 gui.
- Fairy Door Highlight (Dungeons > Secrets and Routes > Doors & Keys, on by default): the door into the Fairy room is highlighted in pink, once your dungeon map has revealed the room, until anyone has been in the room. Walls hide the highlight.
- Route Packs (`/s2 route pack`): share routes as a text through the clipboard. `/s2 route pack export` copies all your routes, `export room` copies this room's, and `/s2 route pack import <name>` adds what's on your clipboard as a new pack in the route folder without replacing anything. `list`, `on <name>` and `off <name>` manage them. Also in the Route Editor menu.
- Route Editor (`/s2 route edit`, off until you turn it on): change routes in game. Right click a block to add a waypoint or remove the one there, sneak right click to label it, `/s2 route edit type <type>` picks what you add. `/s2 route edit menu` lists each step's waypoints with nudge, label, move and delete, and adds and deletes steps and routes. While it's on, your right clicks on blocks in the room don't reach the server; it turns off when you change server. Changing a bundled route makes a copy of your own.
- Pearl Angle Lines (Dungeons > Secrets and Routes > Waypoints & Routes, on by default): a route's pearl steps draw a line at the angle the pearl was thrown, from eye height. It only draws. Newly recorded routes and SecretRoutes files have angles; routes recorded before don't.
- Several routes per room: the route that starts closest to you shows, until you get its first secret. `/s2 route switch` changes it for this visit and `/s2 route delete` deletes the one showing. `/s2 route start` and `/s2 route import` now add a route next to what you have instead of replacing it; `/s2 route clear` still deletes all of yours in the room. Old route files keep working as they are.
- Room Personal Bests (Dungeons > Secrets and Routes > Room Clear Alert, on by default): your fastest time for each room on the Room Secret Time clock, shown on the same chat line ("New best! (was 45.1s)"), with the time per secret when you hover the time. `/s2 route best`, `/s2 route bests` and `/s2 route best reset`. Personal Bests Solo Only (on by default) leaves out times with a teammate in the room. Saved in `config/sky2m/room-bests.json`.
- Puzzle HUD (Dungeons > Puzzle HUD, on by default), like Odin's: each puzzle in the run, remaining, done or failed, who solved or failed it, and who went into it first, so a skipped puzzle shows who, until the boss. Move it in /s2 gui.
- Architect's Draft Alert (Dungeons > Architect's Draft Alert, Tell Me and Tell Party on by default): when a puzzle fails, a title and chat line say who failed it and to get an Architect's First Draft, and party chat is told too. It only tells you; it doesn't get one.
- Dungeon Breaker Charges HUD (Dungeons > Dungeon Breaker Charges, on by default), like Odin's: the charges left on the Dungeon Breaker in your inventory, shown once it isn't full (Show When Full, off by default). Move it in /s2 gui.
- Boss Bar Health (Dungeons > Boss Bar Health, on by default), like NoammAddons': The Watcher, Thorn, Maxor, Storm, Goldor and Necron's boss bars show their health as a number. Other dungeon boss bars, such as Sadan's and his Giants', show a percentage (Percent On Other Bosses, on by default).
- Hide Non-Starred Nametags (Dungeons > Mobs > Starred Mobs, on by default), like Skytils': while clearing, plain dungeon mobs without a star don't draw their nametags. The mobs still show.
- Secrets For S+ (Dungeons > Score > Score Display, on by default): the Score Display HUD shows secrets found against how many are enough for 300 score if the rest of the run is perfect, counting your bonus score and deaths.
- Hide Claimed Runs (Dungeons > Dungeon Extras > Croesus, on by default), like Odin's: runs you've already opened a chest of disappear from Croesus's list, but their empty-looking slots can still be hovered and clicked, to use a Dungeon Chest Key. Keep Runs With A Key Left (off by default) keeps the ones you could still use a Dungeon Chest Key on.
- Leap Menu Tint Dead Players and Show Last Door Opener (Dungeons > Leap Menu, both on by default), like NoammAddons': dead teammates' boxes turn dark red, and the menu says who opened the last door, until the boss.
- Predict Unopened Rooms (Dungeons > Dungeon Map, on by default): a faint tint on grey rooms that are probably a puzzle, trap or miniboss, in every map style. It's only a guess from what Hypixel's map shows, so a guessed room can turn out to be a normal one.
- Room Secret Time (Dungeons > Secrets > Room Clear Alert, on by default): when the room you're in goes green, chat says how long it took to get all its secrets, from the first secret found while you're in the room, like "Melon: 7/7 secrets in 42.3s". Running through on a blood rush doesn't count, and rooms with one secret aren't timed.
- Team Secrets Rooms Done (Dungeons > Team Secrets, on by default), like NoammAddons: the end of run list also says roughly how many rooms each teammate cleared. "3-5 rooms" means 3 alone and 2 more with someone else in the room; hover it for the rooms.
- Drop Tracker Today tab (/s2 tracker): your profit for the day so far, across dungeon chests, slayer, fishing, Diana, mining, farming and foraging, with each activity's profit on the left and what you got today in the list. Hover the profit for the breakdown.
- Slayer XP HUD (Slayers > Slayer XP HUD, on by default): this session's bosses per hour and Slayer XP per hour, counting only the time you're actually doing quests, the XP to your next slayer level from Hypixel's line after each quest, and about how many bosses and how long until you reach it. Move it in /s2 gui.
- Bonzo Tick Timer (Dungeons > Floors 1-6, renamed from Floors 4-6; F1/M1, on by default): a HUD, like the Livid one, with the server ticks until Bonzo can be damaged, from his opening line to his first phase (276 ticks) and from "Oh I'm dead!" to his second life (104 ticks). Move it in /s2 gui. The tick counts were measured from an M1 run.
- Leave Class In Chat (Dungeons > Auto Requeue, on by default): in a dungeon, Hypixel's party leave, kick and disconnect lines get the class that player was playing, in the class colour, like "[VIP+] Name has left the party. (Tank)". Works with Auto Requeue off.
- Dungeon Sim Redstone Warriors: the Redstone Warrior room has two from Floor II, with a flame burst around them and golden apples to heal when low.
- Dungeon Sim Sadan's Sleeping Golems: they stand in his hall, wake when hit and chase you, with Sadan's lines for each one waking.
- Dungeon Sim F7/M7 lines: Storm's lightning, pillar and "Not a single intact pillar remains!" lines, Goldor's lines when hit at terminals, when a gate goes down and when someone runs ahead of the gates, the Wither King's Defeat lines, and each wither's lines when the whole party dies.
- Drop Tracker (/s2 tracker, Misc > Profit Trackers, on by default): your RNG drops in tabs for Dungeons, Slayer, Fishing, Diana, Mining, Farming and Foraging, most expensive first, with a search bar and an RNG only / Everything switch. Dungeons counts the loot of every dungeon chest you open from when it's on, priced when you claimed it, with how many chests each floor took, what they cost and your profit; the other tabs come from Sky2M's own trackers. /s2 tracker reset clears the Dungeons tab after you confirm in chat.
- Dungeon Profit per Hour (/s2 hour, Misc > Profit Trackers, on by default): your profit per hour on a floor at your run speed, from Chest History and Run History, with and without the RNG meter, and how many runs and how long a boss collection target takes. /s2 hour 1:20 m1 says it in chat.
- RNG Drop List (/s2 rnglist, Misc > Profit Trackers, on by default): every slayer, Catacombs, Master Mode, Diana, fishing and other RNG drop, crossed off by itself when you get one (from drop messages and bought reward chests) or ticked by hand. /s2 rnglist test checks it against every drop message.
- Team Secrets (Dungeons > Team Secrets, on by default), like Odin's Secrets Counter and NoammAddons': when a run ends, chat shows how many secrets each teammate found, their name in its rank colour and their class in its colour. Uses live secret counts, so it's right straight after the run; anyone still on 0 is checked again 30 seconds later.
- Auto Requeue Leave Title (Dungeons > Auto Requeue, on by default): when a party member leaves, is kicked or disconnects, a title shows their name in its rank colour and their dungeon class in the class colour, like "Name Tank" with Tank in green.
- Sky2M Mining Weight and Farming Weight, Sky2M's own weight systems: shown in the header of the Profile Viewer's Mining & Foraging and Farming & Garden pages (hover for the breakdown) and with /s2 weight [player]. Mining counts mining collections and all-time powder, Farming counts crop collections, Farming XP and Jacob's Contest brackets.
- Price History Graph (/s2 pricegraph [item], or the Price History Graph key over an item in a menu, unbound in Controls): an item's price over the last day, week or month from Coflnet, the average and lowest sale for auction items and buy and sell for Bazaar items, with a hover readout.
- Recipe HUD Click To Get From Sacks (Misc > Recipe, on by default): with a menu open, click a missing ingredient in the Recipe HUD to take what you still need from your sacks.
- Blood Rush Path (Dungeons > Dungeon Map, off by default): a red line on the Classic map along the fewest doors from your room to Blood. It only uses what Hypixel's own map shows, so it appears once Blood or its door is on the map.
- Commission Waypoints and Emissary Waypoints (Mining > Commissions, off by default): in the Dwarven Mines, a beam on where each unfinished commission is done, and on the nearest Emissary once one is DONE.
- Slayer Quest Warning (Slayers, on by default): a title and chat line when you hit slayer mobs in a slayer area with no slayer quest, or with a quest for a different slayer.
- Minister In Calendar (Events > Mayor, on by default): in Hypixel's Calendar menu the minister's head sits next to the mayor, and hovering it shows the minister's perk laid out like the mayor's.
- Start any F7/M7 phase in the Dungeon Sim: /boss maxor, /boss storm, /boss goldor, /boss necron and (Master Mode) /boss witherking. /boss necron now starts at Necron; /boss alone still runs the whole fight from Maxor.
- Dungeon Sim lava bounce, like SkyBlock: touching lava throws you up, higher the more you look up.
- Dungeon Sim party guests who are staff (/s2 stafflogin) can use /fly, /summon, /simrevive and /simstats: they act on the guest alone (their own flight, a mob at their feet, their own revive and stats).
- Join Sim Party button on the title screen: paste a friend's party code (or LAN address) to join their Dungeon Sim party without opening a world first.
- Terminal Waypoints (Dungeons > F7 > Extras, on by default): a beacon beam and an "Inactive Terminal" label on each inactive terminal of your P3 section, through walls. Works on Hypixel and in the Dungeon Sim.
- Dungeon Sim class presets from Mort's menu: pick Archer, Berserk, Healer, Mage or Tank in Mort's menu (Hypixel's class icons) before the run starts and that class's preset loads - its weapons and tools on the hotbar, its armour and equipment builds in wardrobe slots (Mage's LCM and RCM sets, Tank's boss and terminals sets), its pets and Pet Rules. /simpreset <class> does the same (party leader only).
- Dungeon Sim items from the class setups (/simitem): Last Breath, Death Bow, Halberd of the Shredded, Dark Claymore, Soul Whip, Flaming Flay, Ragnarock, Sword of Bad Health, Rogue Sword, Wither Cloak Sword, Soul Esoward, Gloomlock Grimoire, Bonzo's Staff, Jerry-chine Gun, Ice Spray Wand, Gyrokinetic Wand and Weirder Tuba with Hypixel's abilities, mana costs and cooldowns; Spring Boots, the Empowered Mender Crown, the Blazetekk Ham Radio (channels, with the Bluertooth Ring bonus), Alert and SOS Flares and the Jalapeno Book; Flint, Bouncy, Armorshred and Nansorb Arrows, Twilight and Toxic Arrow Poison (not while wearing a Skeleton Master Chestplate, as on Hypixel) and an infinite Twilight Arrow Poison.
- Dungeon Sim weapon enchantments in Hypixel's damage order: Sharpness, Power, Smite, Ender Slayer, Gravity, Snipe, First and Triple Strike, Giant Killer, Prosecute, Execute, Titan Killer, Swarm and One For All in the additive bucket, then Thunderlord, Duplex (twice without Piercing), Fabled, Overload's mega crits, Loving and Soul Eater; Venomous stacks, Fire Aspect and Flame burns, Lethality, Life Steal, Fatal Tempo Ferocity, Chimera's pet stats, and Piercing (Terminator arrows now pierce; Nansorb Arrows replace its 25% cut). Damage rounds down and Ferocity doesn't work on the M7 dragons.
- Dungeon Sim item builds: every armour piece, equipment piece and weapon has its own build - dungeon stars and Master Stars (Crimson Isle stars on the Ragnarock and Implosion Belt, +2% each), reforge, gemstones, Hot/Fuming Potato Books, Recombobulator, fragged, the Skeleton Master's floor and quality, enchantments and a power scroll - and its stats are worked out like Hypixel's: Catacombs bonus (up to +485% at 50), +10% a star, +5% a Master Star in Master Mode and the General's Medallion, never on Crit Chance, Attack Speed or Ability Damage. The tooltips show the result, and the Diamond and Golden Necron Heads double on Floor VII and M7.
- Dungeon Sim wardrobe slots like Hypixel's: up to 9 per class, each with its own armour pieces (mix them - Diamond Necron Head, Skeleton Master Chestplate, Necron's Leggings, Maxor's Boots) and its own equipment. Click a slot's number or press 1-9 in /simwardrobe, use /simwardrobe <slot>, or bind "Dungeon Sim: Swap Wardrobe Slot" to cycle slots mid-run. Click a piece to change its item, stars, reforge, Recombobulator, fragged, books and gems. Party guests' slots come with them.
- Dungeon Sim equipment: Bone Necklace, Balloon Snake, Shadow Assassin Cloak, Vanquished Ghast Cloak, Adaptive Belt, Implosion Belt, Black Belt and Soulweaver Gloves with their real stats, the Blended, Brilliant, Waxed, Bloodshot and Fortified reforges, and their abilities: Gladiator's Will (+3 Defense per nearby enemy), the Adaptive Belt's class bonus, the Black Belt's -6% damage taken and Soulweaver skulls (approximate).
- Dungeon Sim pets: Black Cat, Jellyfish, Phoenix, Blaze, Mythic Spider and Blue Whale join the pets menu, the Golden Dragon is level 200, and pets hold pet items (Unalloyed Speed, Antique and Hephaestus Remedies, Gold Claws, Hephaestus Relic, Serrated Claws, Crochet Tiger and Hephaestus Plushies). Stat perks count: Shining Scales, Dragon's Greed, Superior, Archimedes, Bulk, Ingest, Web Battlefield and Fusion-Style Potato.
- Dungeon Sim Pet Rules: cast any fishing rod (or the Pet Rules Rod from /simitem) to swap your pet by your class's rule - swap to a pet, or toggle between two such as Golden Dragon and Black Cat - with Hypixel's Autopet chat line and 0.1 s cooldown. Set it on the Pets page of /simwardrobe; it works for party guests too.
- Always-on talismans for every Dungeon Sim player (no items needed, shown on the stats screen): Book of Progression (+5% damage), Master Skull - Tier 7 (+10% Health and Strength in Master Mode), General's Medallion (+5% dungeon item stats), Speed Relic (+1 Attack Speed), Draconic Artifact (+3 Health, +5% damage to the M7 dragons), Reaper Orb (+2 Strength per kill in the last 5 seconds) and Infinipot. The Bluetooth Ring stays off, since it needs 6 players or the Blazetekk Ham Radio.
- Dungeon Sim keys like Hypixel's: a generated floor now builds its wither doors on the way to Blood, and each Wither Key and the Blood Key drops in the room right before its door the moment every starred mob in that room is dead (a room with no starred mobs passes its key back to the nearest one towards the Entrance that has some; with none on the way the key lies in the room). Picking it up says "<name> has obtained Wither Key!" to the party, the sidebar's Keys line counts it, and a wither or blood door needs its key ("You do not have the key for this door!"). Key Alerts, Door Highlight and the wither-door helpers react to it. /simkeys shows the keys, /simkeys free lets doors open without one for practice, and /simkeys give wither|blood hands the team a key.
- Dungeon Sim blessings: secret chests, item secrets and puzzle reward chests can hold a Blessing of Power, Wisdom, Life, Stone or Time ("DUNGEON BUFF! <name> found a Blessing of Power II!"), the team's blessings are listed under Dungeon Buffs in the tab list so Blessing Display shows them, and they raise everyone's stats the way Hypixel's do (+20% from Floor III). The odds are an approximation.
- Dungeon Sim party guests now get the host's floor: the Dungeon Map, secret waypoints, routes and room checkmarks work for them too.
- The Dungeon Sim now sends Hypixel's end-of-run block ("Team Score: N (S+)", "> EXTRA STATS <"), "The BLOOD DOOR has been opened!", the Spirit Mask's "Second Wind Activated!" line, the gate-destroyed subtitle, Oruo's quiz lines from the server and the Mage beam's firework particles, so Run History, Croesus run list, Class Counters, Key Alerts, mask timers, Terminal Progress, the Trivia solvers and Mage Beam work there.
- Dungeon Sim parties (/simparty open|close|list|invite|uninvite|join): invited friends with Sky2M join your sim world over your network or, from anywhere, through the Sky2M relay with a party code and no port forwarding (like Essential). Strictly invite-only: anyone not invited is refused before they spawn. Each player has their own class, stats, wardrobe, health and mana, cooldowns, deaths and ghosts; teammates revive you with a Revive Stone or a crouching Healer, Tank Diversion protects teammates, and guests can work puzzles and levers. The tab list and sidebar show the party (classes, health, DEAD) with Hypixel's party and death lines, and /pc is party chat.
- Spirit Leap and Infinileap in the Dungeon Sim: Hypixel's leap menu of your teammates and "You have teleported to <name>!", so the Leap Menu works on them.
- Mort and Hypixel's ready-up in the Dungeon Sim: right-click Mort by the entrance gate, ready up, and the run counts down from 5 and starts when the whole party is ready (/start still starts it straight away). The run starts with Hypixel's lines ("Starting in 1 second.", Mort's lines), so Run History, splits, Score Calculator and Dungeon Score track sim runs.
- Dungeon Sim terminal drill (/simterms, /simterms leave): Goldor's four P3 sections with real terminal menus (all six kinds), levers, Simon Says, the lights device, Arrow Align and Sharp Shooter, gates and the core, timed per section. It is built at Hypixel's real coordinates and prints Hypixel's progress lines, so the terminal and device features work on it.
- Boss Arena Recorder (/s2 bossrecord start|status|mark|stop|cancel): records a Hypixel boss room from what your game has loaded (it only reads, nothing is sent) into config/sky2m-boss-arenas, and the Dungeon Sim uses a recorded room ahead of its built-in one. Works with the Dungeon Sim switched off.
- Dungeon Sim on/off (Dungeons > Dungeon Sim > Enabled, on by default): when it's off none of the Dungeon Sim loads, so it uses no memory or time. Takes effect after a restart; the dungeon map, puzzle solvers and other dungeon features on Hypixel work either way.
- Dungeon Sim Blood works like Hypixel's: The Watcher floats over the middle of Blood (with his boss bar counting the blood mobs left) and throws skulls that fly across the room and turn into blood mobs where they land, the first wave with his greeting and the rest in waves after "Let's see how you can handle this.", until the floor's total is out (about 12 + the floor number in Master Mode, 8 + the floor number on Normal floors, 6 on the Entrance). Blood mobs have a health pool for the floor. The Watcher and his skulls look like Hypixel's, so the Blood Camp helper's landing boxes, spawn countdowns, Watcher Bar and move timer work in the sim.
- Dungeon Sim deaths like Hypixel: when your health runs out (and no Phoenix pet, Bonzo's Mask or Spirit Mask saves you) you become a ghost - invisible, flying, unhurt, unable to hit or use abilities - with Hypixel's "☠ You were killed by ... and became a ghost." line, so Death Tracker and Death Recap count it. Come back with a Revive Stone (/simitem revive_stone; it takes 5 seconds and brings you back on 20% health, quicker and more for a Healer) or /simrevive. /simrevive mode teleport (or Deaths on the Player Stats screen) goes back to being sent to the middle of the room instead. Bonzo's Mask and the Spirit Mask are new sim items you wear in the helmet slot.
- Dungeon Sim score like Hypixel's: /simscore shows Skill (rooms, -10 per unsolved or failed puzzle, -2 per death or -1 for the first with a Spirit pet), Explore (rooms and secrets against the floor's requirement, 100% in Master Mode), Speed (the floor's time limit) and Bonus (crypts, mimic, prince, Paul) and the total and grade, the same numbers the Score Calculator works out in the sim. The sidebar shows Cleared % and the score, deaths now count, puzzle rooms, Blood, the Entrance, the Fairy room and rooms without starred mobs clear like on Hypixel, and S (270) and S+ (300) are announced in chat.
- Every Dungeon Sim room has mobs now: rooms that had none recorded get zombies, skeletons and the odd Fel on their floor (a handful in a 1x1, more in bigger rooms, a few more in Master Mode, most of them starred), and the miniboss rooms get their miniboss (King Midas, Shadow Assassin, or a Lost/Frozen Adventurer or Angry Archaeologist). The same map always gets the same mobs. Puzzle, Blood, Entrance and Fairy rooms stay empty.
- Master Mode floors (M1-M7) in the Dungeon Sim's map designer, the same sizes as the Normal floors; the designer starts on M7, and a generated floor you play now runs as the floor you picked (mob health, Blood, score, boss).
- Dungeon Sim classes: all five classes now play differently, picked with /simclass, on the stats screen, on Class & Loadouts or by a preset. A Dungeon Orb in your last hotbar slot casts your class ability on right-click and your Ultimate on left-click; the drop key casts the Ultimate with any item, as in a Hypixel dungeon. Archer: Explosive Shot and Rapid Fire, with Doubleshot, Bone Plating and Bouncy Arrows. Berserk: Throwing Axe and Ragnarok (a big Strength and melee boost; it doesn't summon allies yet), with Bloodlust and Lust for Blood. Healer: Healing Circle and Wish (heals everyone to full and adds absorption, shown in gold on the action bar), with Healing Aura. Mage: Guided Sheep and Thunderstorm, with Efficient Spells (shorter cooldowns) and lower mana costs; the left-click Mage beam is now the Mage's only, and the other classes hit with their weapon. Tank: Seismic Wave and Castle of Stone (cuts damage taken for 5 seconds), with Protective Barrier and Taunt. The effects scale with that class's level, the abilities hit mobs, minibosses and bosses with damage numbers, and Hypixel's "Used Thunderstorm!" and cooldown lines show. The numbers are approximations of Hypixel's.
- Dungeon Sim wardrobe and pets (/simwardrobe, /simpets, or Wardrobe & Pets on the sim menu): each class wears its own armour set (Necron's, Storm's, Goldor's, Maxor's, Shadow Assassin, Wise Dragon, Superior Dragon or Adaptive) and pet (Golden Dragon, Ender Dragon, Spirit, Black Cat, Baby Yeti, Sheep, Wither Skeleton or Phoenix). The set is put on as dyed armour with its Hypixel name and stats, and the armour and pet stats add on top of your base stats. The Sheep makes abilities cost 20% less mana and the Phoenix saves you from a lethal hit once a minute. The stats screen now shows your base stats and what your gear adds separately.
- Dungeon Sim loadout presets (/simloadout, or Class & Loadouts on the sim menu): save your class, armour set, pet, hotbar and stats as a named preset, then load, rename or delete it; loading one puts it all on and makes it the hotbar for the next dungeon. Five default presets come with it, one per class (for example "Mage - Hyperion/Storm/Sheep" and "Berserk - Terminator/Necron/Golden Dragon"), and Default presets brings back any you deleted. /simloadout preset list, save, load and delete work from chat, and /simloadout show prints the saved hotbar. /simloadout now only exists inside the sim.
- Dungeon Sim player stats (/simstats, or Player Stats on the sim menu): set your Health, Defense, Strength, Crit Chance, Crit Damage, Intelligence, Ferocity, Ability Damage, Bonus Attack Speed, a Damage Bonus % for your weapon's enchants and multipliers, Speed, your Catacombs level, your five class levels and your selected class. The defaults are a typical M7-ready player's base stats, without the armour and pet the wardrobe adds (a profile saved before the wardrobe keeps its numbers and starts with no armour or pet). Inside the sim they get the dungeon boost from your Catacombs level (bigger in Master Mode) and your selected class's bonuses, and the screen shows what they come to on the current floor and what your Terminator arrow and Wither Impact hit for. Import levels from my profile fills in your real Catacombs and class levels and selected class from the API (stats can't be imported). /simstats show, reset and import work from chat. The dungeon boost, class bonuses and weapon stats are approximations of Hypixel's.
- Dungeon Sim damage works like Hypixel's: the Terminator, Hyperion, AOTV, Spirit Sceptre and the other sim weapons have their Hypixel stats, and melee and arrow hits use (5 + Damage) x (1 + Strength/100), your damage bonus, a crit roll (the Terminator divides Crit Chance by 4, Salvation always crits) and Ferocity's extra strikes. Wither Impact, the Guided Bat and the Mage beam are magic damage scaled by Intelligence and Ability Damage, with Hypixel's "Your Implosion hit 3 enemies for ... damage." line. Every hit shows a floating damage number, grey or a white-to-red ✧1,234,567✧ for a crit. Puzzle blazes and other mobs without a health bar still die to one hit.
- Dungeon Sim health and mana: you have a Hypixel-sized health and mana pool (100 + Intelligence) that regenerates over time, with your hearts showing how full it is. The action bar shows them as Hypixel does (health ❤, Defense ❈, the room's Secrets, mana ✎), so Status Bars and Low Stats work in the sim. Mob hits scale with the floor and are reduced by your Defense, so an M7 mob hurts but you survive several hits; when your health runs out you die the Hypixel way (see Dungeon Sim deaths). Bonzo's health now grows with the floor too (10M a life on M1).
- Dungeon Sim mana costs and cooldowns: Instant Transmission (23), Etherwarp (90), Wither Impact (150) and the Spirit Sceptre (100) cost mana (Hypixel's costs with Ultimate Wise), Tactical Insertion has a 20 second cooldown, and an ability you can't afford says "You do not have enough mana to do this!" or "This ability is on cooldown for 3s." and does nothing. The action bar shows "-150 Mana (Wither Impact)" after a cast. Mana costs can be turned off on the stats screen. The item tooltips show the new costs.
- /simdummy [health] [defense] in the Dungeon Sim: a training dummy in front of you (10M health by default, k/m/b work) that shows every hit's damage and your DPS over the last 5 seconds, fills back up when emptied and says how long it took. /simdummy clear removes them.
- Dungeon Sim rooms spawn their recorded mobs again: the zombies, skeletons and Fels captured in a room appear when you get close, turned with the room and standing on its floor, most of them starred. Killing every starred mob in a room clears it, and rebuilding the floor removes them.
- Dungeon Sim mobs fight back, Master Mode style: zombies, skeletons, Fels, crypt undead and the mimic now walk at you and attack (skeletons with bows) instead of standing still with one health. They have health for the floor, from the Entrance and Floor 1 (a hit or two) up to millions on M7, with starred mobs tougher than regular ones; it shows live on their name tag (" ✯ Zombie 1.2M❤") and the tag follows them. They stay in their own room, never despawn or burn, and only your hits hurt them. Their damage goes up with the floor. Five minibosses with their own fights: Lost Adventurer (heavy armour, heals back up once when low), Frozen Adventurer (hits slow you, and it winds up an ice spray in front of it), Shadow Assassin (vanishes and reappears behind you to strike), Angry Archaeologist (fast, swings a diamond sword, heals itself with three quick splash potions) and King Midas (gold armour, hits hard, slams the ground when you're close, dies in a burst of gold). /summon miniboss <name> places one. The minibosses are no longer player entities made for the removed Mob ESP. The health numbers are an approximation of Hypixel's, not exact.
- Dungeon Sim boss rooms for every floor: when Blood is cleared, "You have proven yourself. You may pass." and a portal pad appears in the middle of Blood. Step on it (or use /boss, /boss <bonzo|scarf|professor|thorn|livid|sadan|necron>) to go to the floor's boss room, built from the real boss rooms. The fight starts when you walk in, with a boss bar, Hypixel's boss lines (so Boss Phases, splits, Blood Camp and the score react as they do on Hypixel) and "☠ Defeated ... in 00m 00s" at the end; the run timer stops on the kill and the boss and run times are shown. Each boss is harder on its Master Mode floor. On the Entrance, clearing Blood ends the run. /boss leave goes back. Health, damage and timings are approximations of Hypixel's.
- !missing now sends /p list and checks everyone in the party: a member's class comes from their Party Finder join or the dungeon tab list, else their selected class from the API (all looked up at once, about a second; anyone slower counts as unknown). The API can be a minute behind a class picked just now.
- !dt and !missing party commands (Misc > Party Commands, on by default): !dt stops Auto Requeue after this run, or cancels the requeue that's waiting, and says so in party chat. !missing says which dungeon classes nobody in the party plays, from Party Finder joins and the dungeon tab list; anyone who left or was kicked doesn't count, so kicking your Healer makes it say Healer.
- Portfolio: set a row's quantity yourself with the Qty box instead of it being counted (leave it empty and Set qty to count again), and enter copies bought at different prices as "2x1.5m + 1x1.2m" in the buy box; profit uses their average.

### Changed
- Party command `!kick` also works as `!k`, and `!k` or `!kick` with no name kicks the player who sent it (never you).
- Auto Kick's requirements have their own screen, like `/s2 hour`: open it with the Requirements button in the Party Finder Stats settings or `/s2 autokick [floor]` (`/s2 pfreq` still works). Click through the Default and F1-F7 / M1-M7, and type the slowest S+ as a time like `1:25`, the minimum Catacombs, secrets (`15k`) and magical power. Typing in a floor's boxes gives it its own requirements; floors without their own use the Default, which also picks the floor whose S+ it checks. Your old slider settings become the Default, and the sliders and Per-Floor Requirements setting are gone.
- Fabric Language Kotlin is no longer bundled inside Sky2M, so install it as its own mod (Sky2M won't start without it and the loader says so). The jar is about half the size (31 MB to 16 MB): dungeon room data is stored more compactly and the mod's code leaves out debugger-only data. Nothing else changes.
- Storage Value Breakdown (Storage Overlay settings, off by default) prices items like the Estimated Item Value, upgrades included, and looks like its panel, with no background. In the storage overlay each page's title shows its value, and a panel left of the overlay shows the page under your mouse (or the open one), or with neither, your most valuable pages and the total of everything loaded.
- The Estimated Item Value panel has no background: its text has a shadow instead.
- Dungeon Sim Goldor walks down the middle of the terminal corridors at one height and waits at closed gates, instead of flying straight at the nearest player.
- Say the time in chat every time you finish a puzzle with Puzzle Bests on, not only for a new best, including when you leave before the map goes green or aren't alone (those don't count as a best).
- Time rooms with one secret, from walking in to that secret, in Room Secret Time and Room Personal Bests.
- Enchanted Book Labels: one-word Ultimate enchantments now show their first four letters (Chim for Chimera, Comb for Combo) instead of U plus one letter, so they no longer share a label.
- /r on its own now takes you out of Sky2M chat (/s2c), like switching channel with /chat, so you're in Hypixel's private conversation it opens. /r with a message still just replies.
- RNG Drop List: new Crimson Isle, The End, Mining, Foraging and Winter lists with each area's rare drops (Cyclamen Dye, Ragnarock and the Crimson Isle staffs; Pearlescent Dye and Tier Boost Core; Blue Goblin Egg and the glacite corpse rarities; Mango Dye and the Fading runes; Holly Dye, Krampus Helmet and Winter Island), plus Cretan Urn for Diana and Bone Dye for fishing. Every drop is in one list only.
- RNG Drop List: more rare drops, each listed once. Diana adds the Mythological Dye, Braided Griffin Feather and Hilt of Revelations. Fishing adds Flash I, the Aquamarine, Iceberg, Carmine, Treasure and Midnight Dyes, Burnt Texts, Chain of the End Times, Brimstone Handle, Scuttler Shell, Snake Eyes, Troubled Bubble, Calcified Heart, Helixis, Octopus Tendril and Severed Pincer, and lists Littlefoot Fluff instead of the Pocket-sized Igloo crafted from it. Garden Pests is now Garden, adding the Wild Strawberry and Dung Dyes, Ray of Helios, and the rare visitor rewards Copper Dye and Dedication IV.
- RNG Drop List (/s2 rnglist) shows each drop's base chance next to it until you get it: the floor boss's chest chance (Master Mode's on Master floors), the highest slayer tier's chance with the tier, the best chance and which creature for Diana, fishing and pests, and the Infernal paid chest for Kuudra. Chances need the Item List's data, so with the Item List off only Kuudra's show.
- RNG Drop List: Kuudra's list is up to date. The Enrager is gone (Hypixel took it out of Kuudra's loot in June 2025), and the Tormentor, Hellstorm Wand, Ananke Feather (Infernal) and Kuudra Mandible (Burning and up) are added.
- Item List: clicking an item shows where to get it above its recipes: the Catacombs and Master Mode floors, slayer bosses, Kuudra, Diana and fishing it's an RNG drop from, who sells it, who drops it, and the collection or slayer level crafting it needs. An item with no recipe but a known source (like Necron's Handle) opens too.
- Sky2M's screens have new dark buttons instead of the light grey ones: a box a shade above the panel that brightens with a purple border when hovered, light labels that keep their colours (Smart Disconnect's red Disconnect), purple for a chosen option and grey when disabled. Covers the Dungeon Sim, Smart Disconnect, /s2 hour, the leaderboard and the other Sky2M screens.
- Item Protect's chat lines ("★ Protected ... from dropping.", "Removed drop protection from ...") show the item's name in its rarity colour, stars included, instead of white.
- The Profile Viewer's Wardrobe (/pv) shows the Equipment Wardrobe too: each set's necklace, cloak, belt and gloves sit under its armour, nine sets a page.
- /s2 hour only counts your run time: the Between runs box and the time between runs are gone from the screen, the chat estimate and the boss collection time.
- Dungeon Sim terminals work like Hypixel's: each P3 section deals its terminals from the six types with no repeats and at most one Melody, and a terminal keeps its type for the run. Several players can open the same terminal, each on their own board; the first to finish completes it and the others' menus close. Walking away closes a terminal, and pressing Melody's button at the wrong time freezes the pane for 2 seconds.
- Dungeon Sim minibosses spawn in Hypixel's rooms and floors: King Midas in his room and the Shadow Assassin in his from Floor III, the Frozen Adventurer from Floor IV, and the Lost Adventurer and Angry Archaeologist on every floor. The Shadow Assassin waits invisible until you come near, the Frozen Adventurer shows its full name, and Fels in rooms start at Floor V.
- Dungeon Sim hurt immunity like Hypixel's: one mob or attack can hit you at most once every half second, and overlapping boss hits landing at the same moment count once.
- Dungeon Sim Thorn: his Spirit Wolves deal 3.5x damage to Tanks, the Spirit Bear heals slowly and shoots its Spirit Bow, and M4 Thorn takes 6 hits.
- Dungeon Sim Livids have Hypixel's 100 Defense, and Frog Livid's poison deals a small hit each second.
- Dungeon Sim Sadan: all four Giants close in and hit you, the Diamond Giant throws his sword at a marked spot, and Sadan hits with his own damage.
- Dungeon Sim Professor's Rogue Guardians have Hypixel's health and damage on F3 and M3, and he says "Revive, (name)!".
- Dungeon Sim F7/M7 withers only take damage in their windows, as on Hypixel: Maxor while the Energy Laser stuns him (the first stun can only take him to 25%, so the laser is charged twice), Storm for 10 seconds after each crush (the first down to about 45%, so he's crushed twice), and Necron down to his 80% and 5% frenzies, which make him immune for a moment once the ring closes.
- Dungeon Sim Storm's crushers work like Hypixel's: stand on the purple, green or yellow pad (red stays broken) and the crusher drops on Storm about a second after he drifts over it, with "Ouch, that hurt!" and "⚠ Storm is enraged! ⚠"; none work before his first Giga Lightning.
- Dungeon Sim P3 gates go down two seconds after a section is done, with "The gate has been destroyed!" and Goldor's "I will replace that gate with a stronger one!" as they drop, and Sharp Shooter (i4) can be done from section 1, counting in that section like on Hypixel.
- Dungeon Sim Wither King dragons spawn one at a time in a random order, with a shorter spawn marker and the next one soon after a kill.
- Dungeon Sim M7 damage from Hypixel runs: Maxor's Frenzy, Storm's Static Field, Withermancer skulls and Goldor's Frenzy; F7 is scaled down from them.
- Dungeon Sim F7/M7 lines match M7 runs: Maxor's stun lines in order, Necron's "Let's make some space!" into the Wither King, and Goldor's "YOUR END IS NEAR!!".
- Dungeon Sim Goldor slows down for a moment when hit in the terminal sections, and Maxor's first wave of adds is the big one.
- Dungeon Sim screens use Sky2M's dark buttons, with purple marking the chosen option, and the loading screen uses the same frame as the other sim screens.
- /s2 catacalc opens a Catacombs Calculator screen (also Dungeons > Catacombs Calculator > Open): pick a floor, and your target level, XP per run (from your last run of it) and run time (from Run History) fill in for you to change. It shows your level, the XP and runs to the target and how long they take, and the runs to each level on the way. After Runs: type how many runs of the floor and it says the Catacombs level you'll be, the XP they give and how long they take. /s2 catacalc 50 m7 still answers in chat.
- Chroma enchants now flow as one smooth, softer rainbow across the whole tooltip instead of a full rainbow squeezed into each enchant name.
- /boss in the Dungeon Sim switches the floor to the boss's (keeping Master Mode), so /boss storm on an F1 map shows F7 on the scoreboard.
- Dungeon Sim items no longer lose durability (fishing rods, weapons and armour).
- Storm's crusher pads in the Dungeon Sim only drop when you stand on the pad, like Hypixel, not when you jump, fly or walk past near them.
- The Dungeon Sim's F7/M7 boss room is now Stradivarius Violin's M7 Practice Map (MIT License): it has the real west side of P3 section 3 (its terminals and the Arrow Align wall) instead of a rebuilt approximation.
- Water and lava no longer flow in the Dungeon Sim, so breaking a block beside them does not pour them into the room.
- Dungeon Sim class presets come with a stack of arrows.
- Your own explosions (Superboom, Explosive Shot) no longer hurt you in the Dungeon Sim.
- Dungeon Sim bosses say Hypixel's dialogue: the Watcher's per-floor welcome, Livid's full speech and real-Livid lines, the Professor's guardian lines, Bonzo's phase-two lines, and the Wither Lords' and Wither King's intros, random lines and death lines. Maxor's made-up "HAH! MISSED ME!" and Storm's "Lure me under a pillar" are gone.
- The Terminator always crits in the Dungeon Sim.
- Dungeon Sim minibosses follow Hypixel's floors: King Midas (only in his room) and the Shadow Assassin from F3, the Frozen Adventurer from F4, the Lost Adventurer on every floor.
- A new Dungeon Sim floor now starts with an empty inventory (only the class orb) instead of keeping the last sim's items. Worn armour stays, and Mort's class presets fill the hotbar again.
- Dungeon Sim death barriers and borders: falling below a floor (into the void under a room or out of a gap) or walking off the map puts you back where you last stood, instead of dying.
- Terracotta Timer (F6/M6) counts 10 seconds on both floors, the wiki's respawn time (it counted 15 on F6 and 12 on M6).
- Dungeon Sim bosses reworked to Hypixel's mechanics (checked against the wiki; numbers the wiki doesn't give are approximations), with Hypixel's lines word for word:
- Dungeon Sim F7/M7 P3: a left click on a terminal (its stand or command block), a lever or a device button works like a right click, as on Hypixel.
- Dungeon Sim terminals have a command block beside each "Inactive Terminal" stand, as on Hypixel, and right-clicking the command block opens the terminal too (in the terminal drill and the F7/M7 boss room).
- Terminals follow Hypixel's Minister update (0.27.2): Click in Order has 10 numbers instead of 14 and Melody has 3 rows instead of 4, in the Dungeon Sim and in Termism.
- Dungeon Sim items come maxed, with nothing to put on by hand: /simitem, a new wardrobe item, the default wardrobe and Mort's class presets give every weapon, armour piece and equipment piece 10 stars (5 + 5 Master Stars, or 10 Crimson stars), the Recombobulator, 10 Hot and 5 Fuming Potato Books, perfect gems in every slot, a fitting reforge (Ancient armour, Giant on Goldor's, Withered swords, Spiritual bows, Blended/Waxed/Bloodshot equipment) and full enchantments, fragged where a fragged version exists (worn items only). The class presets keep their own reforges, enchantments, gem types and power scrolls, and every pet comes with its pet item (Golden Dragon Antique Remedies, Ender Dragon Gold Claws, Black Cat Unalloyed Speed, Blue Whale Crochet Tiger Plushie, Hephaestus Relic for the rest). Wardrobes saved before keep their pieces; load a class preset to get the maxed ones.
- Dungeon Sim blessings follow Hypixel's sources: the Blessing of Time comes only from the Quiz puzzle's chest on Floor IV and up (it could come out of any secret chest), secret bats can hold a blessing (level I or II, like other secrets), and a room's last starred mob can drop one (level V).
- Dungeon Sim: Bonzo's Mask and the Spirit Mask save you the way Hypixel's do (Bonzo's cooldown shortens with Catacombs level), Wither Impact has its Wither Shield, 0.15 s cooldown and Ultimate Wise mana costs, Spirit Leap and InfiniLeap have their cooldowns and short immunity after a leap, the Dungeonbreaker no longer works on doors, crypts or most boss rooms, and teleporting arms the Shadow Assassin Cloak's next hit.
- Dungeon Sim stats: your base stats are no longer dungeon-boosted once you wear gear (Hypixel boosts items, not skills); Legion, Superior Blood and the Ender Dragon's Superior add up together; Maxor's and Skeleton Master pieces add +5% arrow damage each; the Wither sets take 10% per piece off withers' hits; and Crit Chance past 100 is kept for Overload. The stats screen lists the worn slot's pieces, equipment and pet.
- The Phoenix pet's Rekindle now saves you from any lethal hit as Hypixel intends: you live on 1 Health, immune with +20 Strength for 4 seconds (level 100), then a 60-second cooldown.
- /simwardrobe and /simpets work for Dungeon Sim party guests too: your wardrobe, equipment and pet go to the host with you.
- Dungeon Sim parties: only the party leader (the host) can use sim commands. Guests get "Only the party leader can use sim commands.", and the host refuses item, revive and start requests from guests. /speed, /pc, /simparty, /simscore and /simwhere still work for guests, as do class abilities, the Mage beam, the Terminator, items, Mort's Ready toggle and the leap menu. Guests' class, wardrobe and pet still come with them, but they play with the default stats.
- Dungeon Sim: /simstats (and the Player Stats screen), /fly, /simrevive and /summon are now staff only (log in with /s2 stafflogin). Everyone else plays with the default stats plus their own class, gear and pet, even if they saved custom stats before.
- Dungeon Sim mobs and bosses now have Hypixel's real health and damage on every floor (Entrance, F1-F7, M1-M7), from the official wiki: room mobs, Fels, the Mimic, crypt undead, blood mobs, the five minibosses (the Lost Adventurer and Frozen Adventurer take half of every hit, from their 100 Defense), and every boss and its adds - Bonzo and his Undead, Scarf and his four Undead, The Professor and his Guardians (his Guardian form now fights on with his last quarter of health), Thorn's spirit animals and Spirit Bear, Livid, Sadan with his Terracottas and Giants (Mutant Giants on M6), Maxor, Storm, Goldor, Necron and the M7 dragons. Starred mobs have the same stats as unstarred ones, as on Hypixel. Your Defense reduces their hits, and Storm's big storm, Necron's beam and Goldor's death tick deal true damage that ignores it. Attacks the wiki gives no number for use the attacker's base damage.
- Dungeon Sim armour, pets and weapons now use Hypixel's real stats: each armour piece's and weapon's base stats come from Hypixel's item data (or the NEU item repo), and each pet's stats at level 100 (Golden Dragon 200) from the NEU repo's pet table. Stat-based set and pet bonuses count too (Superior Dragon +5%, Adaptive's class bonuses, Wise Dragon's cheaper abilities, the Ender Dragon's +10%, the Sheep's Mana Saver and extra dungeon mana), and only dungeon gear gets the dungeon boost (not the Aspect of the Void). Offline, the old approximate numbers are used until the data loads.
- The Dungeon Sim now shows your Dungeon Map (Dungeons > Dungeon Map, in your chosen style) by the same rules as a run: only while it's on, from the start of the run, and hidden in the boss room.
- Dungeon features now work in the Dungeon Sim: the puzzle solvers (sim puzzle rooms now match their room data, and the sim's built-in solver for a puzzle steps aside while yours is on), room checkmarks and Room Clear Alert (and green rooms once every secret is found), the score calculator (the sim's tab list now has Hypixel's rows), Door Highlight, Spirit Bear and the class shown in the tab list when playing alone.
- Dungeon Sim runs no longer count towards achievements, carries or Best Friends runs, and Auto Requeue doesn't fire in the sim.
- The Dungeon Sim's screens (menu, map designer, filters, sim items, loading screen) now use the /s2 settings' colours instead of black and amber, with dark buttons and text fields (purple marks the chosen or focused one).
- The Dungeon Sim sidebar is now Hypixel's dungeon sidebar (date, SkyBlock time, location, Keys, Time Elapsed, Cleared, teammates), and the Custom Scoreboard reads it like Hypixel's.
- /s2 portfolio: clicking an item opens its own page instead of the bar at the bottom. Each purchase is its own line with its amount and price each (and its profit/loss now), "+ Add purchase" adds another copy bought at a different price, and Save prices sets the item's buy price to their average. Extra, Qty, Log sale and Remove are on the page too.
- Livid Finder points to the real Livid straight away: it's picked the moment the wool changes or she spawns (it used to check once a second), and shown while you're blind too.

### Removed
- Remove the Dungeon Sim's M6 Terracottas that kept rising during Sadan's Giants phase.
- Remove the Dungeon Sim's Angry Archaeologist's Harming potions (Hypixel's has none).
- Remove the Dungeon Sim's own dungeon map (its HUD map, peek key and Interactive Map settings): the sim uses the mod's Dungeon Map.

### Fixed
- Fix the profile viewer showing newer items as a barrier (Dead Plant in Sacks) or blank paper (Umber Key in Inventory): items the item lists can't draw now use Pack Disabler's item table, with Hypixel's model when its pack is loaded.
- Fix HUDs drawn in a menu (Storage Value, Profit Tracker, Composter, Anita shop and others) missing from /s2 gui's On screen list: any HUD on your screen when you press the Edit HUDs key, or open /s2 gui, is there to move.
- Fix Bazaar Order Colours not colouring enchanted book orders (like Legion I), and orders seen before the bazaar prices loaded staying uncoloured until the menu was reopened.
- Team Secrets no longer sends "Team secrets (updated)" or "Team secrets last run (updated)", during the next run, after you've left the dungeon or anywhere else: each run gets one list when it ends. The later lookups still happen and quietly correct Teammate History and the next run's count.
- Fix Slug Boots being counted as a Slug Pet on the RNG HUD. They now show like any other drop, when worth 5M or more.
- Fix Team Secrets showing 0 or ? for everyone, or nothing at all: it now keeps looking for up to 4 minutes after the run, even once you've left the dungeon, for Teammate History. A total that arrives late no longer adds to the next run's count.
- Fix Live Room Splits showing more secrets than a room has (like 7/6), and the room time stopping a secret early, when one secret was counted twice, most often a bat.
- Fix Room Secret Time and Room Personal Bests missing rooms: more secret items are recognised (such as Health Potion and Revive Stone), a secret found while a room is still being recognised counts, a room that fails to be recognised is retried after 0.5s instead of 2.5s, and a room a teammate had cleared of mobs now gets a time.
- Fix room times starting late and saving impossible bests like 0.0s when a secret wasn't seen: the action bar's count is now always read, and the last room's count is ignored as you walk in.
- Fix no room time when you warp out right after the last secret: the time ends when you left, if the room goes green within 5 seconds.
- Fix `/s2 hour`, `/s2 hour collec` and the Run Time box in `/s2 catacalc` averaging your oldest 20 runs of a floor instead of your newest 20, for run time and score.
- Fix Room Secret Time and Room Personal Bests skipping a room when you got all its secrets and left before it went green. The time now stops at your last secret, not when the map shows green, so it no longer includes the map's delay.
- Fix Team Secrets showing 0 rooms for everyone, and Fairy Door Highlight not showing, while Dungeon Map is off.
- Fix Door Highlight showing the wrong colour when a player with an emblem before their name picks up a key or opens a door.
- Fix Key & Door Alerts missing keys and doors from players with an emblem before their name, like "🐟 2m3s opened a WITHER door!".
- Fix the Mimic not being detected when it's killed very fast with a Terminator: its "Mimic 0❤" nametag now counts, for the Mimic Message, score and Kill Titles.
- Fix the Bat Message spamming "Bat dead!" and adding to the score when many bats vanish near you at once, such as at the start of a run: more than 3 going within a second no longer count as your kills.
- Fix the Bat Message and score missing bats killed with a Hyperion or other Wither blade: a bat dying near you just after you use the blade now says "Bat dead!" and counts +1, for each bat, unless Hypixel or a teammate already announced it.
- Fix Team Secrets losing the run's message and logging an error when you requeued or changed world while it was loading everyone's secrets.
- Fix the Mimic not being detected when it dies the moment it spawns, such as a bow shot as the chest opens: the Mimic Message, score and Kill Titles now count it.
- Fix the dungeon score reading 2-3 too low: every Bat killed now counts +1 (from Hypixel's message or a teammate's party line), and the Score Display shows Bats and Paul +10.
- Fix the dungeon score reading about 7 too high when a room was skipped.
- Fix Paul's +10 never being added to the dungeon map's score and its 270/300 messages, and retry the election data after 30 seconds, not 10 minutes, if it fails to load.
- Fix dropped pets in the profit trackers (like a Hound from Sven) showing as "LVL 1 EPIC HOUND" with no icon: they show the pet's head and "[Lvl 1] Hound" in the pet's rarity colour.
- Fix real slayer kills under a second (a one-shot Tier IV Sven) being thrown away as "too fast to be real": a short time is only ignored now when the boss was never seen alive and the sidebar didn't show when it spawned, and a saved sub-second PB is no longer deleted at startup.
- Fix the Score Calculator's Spirit pet rule: the first death always cost 1 point, as if every player had a Spirit pet, so runs read a point high (a 299 could show as 300). It now costs 1 only when the first player to die has a Legendary Spirit pet in their pets menu (out or not), looked up from their profile, with teammates looked up ahead of time; until the answer is in it costs 2. Sky2M's other dungeon score had the opposite bug (its lookup never worked, so it always cost 2) and uses the same check now. In the Dungeon Sim, a Legendary Spirit pet counts as your active pet or one of your Pet Rules pets, not only the one that's out.
- Fix the Dungeon Sim sometimes leaving you in the void after generating a floor: the build now moves everyone in the sim into the Entrance whether or not it can find you through the client, and anyone still at the build's waiting spot afterwards is moved there too.
- Fix the Dungeon Sim not putting your wardrobe armour on when a session or floor starts, so your gear counted for nothing and low floors hit far too hard.
- Fix the Dungeon Sim giving no armour or pet to players who had used it before (an older stats file), so they played with no gear.
- Fix single rooms and map codes in the Dungeon Sim using the previous map's floor for mob damage (often F7's); a map with no floor picked plays as F7.
- Fix Wither armour not reducing damage from Maxor, Storm, Goldor and Necron in the Dungeon Sim.
- Fix unknown hits in the Dungeon Sim (explosions and the like) hitting for many times a mob's damage: they're capped at three mob hits.
- Fix Dungeon Sim Bonzo's Balloon Barrage and Scarf's Skull and Arrow Barrages hitting you several times per wave.
- Fix the Dungeon Sim's Shadow Assassin hitting twice with one backstab.
- Fix the Dungeon Sim's F7 being able to start at, or reach, the Wither King phase.
- Fix the terminal-complete sound and Team Melody not reacting to Hypixel's "activated a terminal!" line.
- Fix the Croesus "Chests: n/60" overlay not matching "Unclaimed chests" in the tab list: chests opened at the end of a run or with a Dungeon Chest Key only reached it once you opened Croesus, so it could still count a run you'd opened. It now shows Hypixel's own count from the tab whenever it's there (plus any runs finished since), and its own list only until then.
- Fix Profile Icons In Chat never showing: an ironman (♲), Bingo or Stranded player's icon from the tab list wasn't added to their chat messages, because SkyBlock's tab rows were read by their placeholder names instead of the player's. Chat lines with emblems and extra tags before the name ("[318] ✭ [✌] [MVP++] Name") now get the icon too.
- Fix slayer kill times not reaching the /s2 leaderboard: a boss first seen as it died could save an impossible time (a 0.03s Sven) as your PB, and no real kill could ever beat it to be sent. Kills are now timed from Hypixel's "Slay the boss!" sidebar line, impossibly fast times aren't saved, and the impossible PBs you already have are removed so your real times are sent again.
- Fix Dungeon Sim party guests being left in invisible ghost blocks when the host generates a new map: everyone now waits in the holding area and lands in the new map together.
- Fix starting the Dungeon Sim below full health: you join, and go through the gate at the start of a run, at full health and mana in your gear.
- Fix Mort being pulled around by fishing rods in the Dungeon Sim.
- Fix Storm staying at 1 HP and the fight never moving on to Goldor when his killing crush landed after he'd already been beaten down.
- Fix /boss softlocking on Floors 1-5 in the Dungeon Sim: you started behind the closed boss door; you now start just past it.
- Fix Dungeon Sim ghosts damaging bosses and mobs with arrows and abilities.
- Fix /boss into another boss room leaving you in ghost blocks or the old room's walls: the current boss room is left first, and the new one is cleared and resent.
- Fix Dungeon Sim skull items showing as a Steve or wither skeleton skull: masks, Wither Goggles, the Necron heads, the Mender Crown, the Revive Stone, equipment and pets wear Hypixel's own head textures (from the item repo).
- Fix the Dungeon Sim Mage beam: it now does damage at range (it stopped on mobs' invisible name tags and damage numbers), is a melee hit scaled by Intelligence as on Hypixel (30% + 0.09% per Intelligence, with Strength, crits and Crit Damage), and no longer hits twice in melee reach.
- Fix the Aspect of the Void and Aspect of the End teleporting in Dungeon Sim boss rooms: Instant and Ether Transmission don't work there, as on Hypixel.
- Fix Dungeon Sim bows showing their ultimate enchant as "Reiterate": it is Duplex, in the ultimate enchants' bold purple, as on Hypixel.
- Fix the Gyrokinetic Wand's Gravity Storm pulling mobs into the floor.
- Fix the Ragnarock Axe's Ragnarock only counting the axe's base Strength: it now gives 1.5x the axe's whole Strength (reforge, potato books, The Art of War, gems, and your pet's Strength through Chimera), as on Hypixel.
- Fix Dungeon Sim Energy Crystals spawning on a pillar: they now spawn on Maxor's two top platforms, and the laser only stuns him when he is lured into it.
- Fix Storm's crusher pads in the Dungeon Sim: stepping on a pad drops its crusher, crushing Storm if he is under it.
- Fix the Dungeonbreaker refusing to break the Storm room's coal as if it were a door.
- Fix losing your helmet, chestplate and boots after dying in the Dungeon Sim: party members can no longer hurt each other (no friendly fire, like Hypixel), and worn armour no longer wears out or breaks.
- Fix Dungeon Sim wither and blood doors not opening on a right click while holding an item with an ability (AOTV, Hyperion, Dungeonbreaker...): a door now opens whatever you hold, like on Hypixel.
- Fix Dungeon Sim parties closing with "Relay off: Log in first" when someone was invited right after /simparty open.
- Fix being kicked from a Dungeon Sim party with "Failed to decode packet ... hypixel:party_info" when joining straight from Hypixel.
- Fix /s2 sim getting stuck on the loading screen with "The process cannot access the file because another process has locked a portion of the file" when you were already in the sim world (opened from the Singleplayer list) or in another singleplayer world. The sim world opened from the list now works as the sim, a floor is built into it in place, another world is closed first, and if the save really is in use the loading screen closes and says so.
- Fix Dungeon Sim blood mobs falling out of Blood into the void when you entered it in mid-air.
- Fix Mort not appearing at the start of a Dungeon Sim run: he was placed before you arrived, at a spot worked out from an entrance gate height that was off by the whole floor's shift, so no floor was ever found. He now appears beside the entrance gate on every floor (F1-F7, M1-M7) once you're there.
- Fix Terminal Boxes (Dungeons > F7 > Extras) never showing a box, on Hypixel and in the Dungeon Sim: a terminal's stand was only matched when it stood within about a block of its spot, and Hypixel's name stands are markers with no hitbox to draw. Terminals are now matched by their column and the box is drawn on the terminal itself. Terminal Boxes is on by default for new installs.
- Fix the Click in Order solver's numbers starting at 5 since Hypixel's Minister update cut the terminal to 10 numbers (it assumed 14).
- Fix the Dungeon Sim's F7/M7 section 3 in the real boss room: three of its terminals stood in the air outside the room and Arrow Align's frames had no wall behind them, so the device could not be done. The room's missing west side is now rebuilt for P3.
- Fix Dungeon Sim mobs leaving their room: a mob near a doorway chased you into the next room (and a key carrier could drop its key there). Mobs now stay in their own room, don't chase you out of it, and a recorded mob that stood in another room's part of an L-shaped room's capture is no longer placed.
- Fix a Dungeon Sim secret bat counting as found when you walked away from it, and the last floor's bats counting on the next.
- Fix the Dungeon Sim's Bonzo's Mask and Spirit Mask giving extra saves while on cooldown.
- Fix Soulweaver Gloves and Flaming Flay getting no stats from Hypixel's item data in the Dungeon Sim.
- Fix every room feature (waypoints, routes, puzzle solvers, map labels) staying off on the next Dungeon Sim floor after a boss, until you rejoined the world.
- Fix the SkyHanni settings import listing Party Finder's Mark Low Class Level, a number setting it can't import.
- Fix the Custom Scoreboard showing the Dungeon Sim's footer under Other.
- Fix Dungeon Chest Profit and Chest Spending History leaving out shards in reward chests: shards ("Grove Shard", "Grove Shard x3") are priced at their Bazaar price, in the chest value, the chest profit colours and the saved chest history.
- Fix the blood camp timers only working on some floors: blood mob heads and the Watcher are recognised by their skin, so floors where Hypixel signed the same skins again are tracked too. If the Watcher still isn't recognised, heads are found around you once blood opens, and any first Watcher line counts as blood opening.
- Fix the Duplicate Class Warning and !missing remembering teammates' classes after they're gone: leaving the party (or its disbanding, being kicked, joining another party) no longer lets the dungeon tab list teach the old teammates' classes again, and members kicked for being offline or who left when the party was transferred are forgotten too. Everything is forgotten when you disconnect.
- Fix the Leap Menu swapping teammates' boxes around: each teammate keeps their corner for the whole run, and dead players keep their class colour and corner instead of jumping to the bottom right, so revives, duplicate classes and tab list reshuffles no longer move anyone.

## 1.0.4

### Added
  - Bonzo (F1/M1): balloon volleys that mark the ground under you before they blow up, Undead adds, a revive into a second life with a pounce; M1 adds faster balloons with less warning, balloon rain, more and tougher Undead and a bigger second life.
  - Scarf (F2/M2): his four Undead guardians first (Warrior, Priest who heals and revives the others, Mage, Archer), then Scarf with teleports, fire bolts, ground slams and a second wave at half health.
  - The Professor (F3/M3): four Guardians with telegraphed beams (Healthy, Reinforced, Chaos, Laser), then The Professor, then his giant Guardian form; M3 adds a shockwave.
  - Thorn (F4/M4): kill spirit animals to light the ring, kill the Spirit Bear for the Spirit Bow and shoot Thorn with it (4 lives, 5 on M4); M4 adds roots.
  - Livid (F5/M5): nine coloured Livids, only the real one (shown by the wool and ceiling glass) takes damage, fakes hit back, Livid Dagger and shadow shuffles; blindness on M5. Livid Finder works on it.
  - Sadan (F6/M6): respawning Terracottas (with flower pots for the Terracotta Timer), the four Giants (Bigfoot's stomp, L.A.S.R.'s laser, Jolly Pink Giant's bombs, the Diamond Giant's swing), then Sadan himself.
  - F7/M7: Maxor's energy crystals and laser, Storm's pillars and lightning, Goldor's terminals, levers, devices, gates and core, Necron, and on M7 the Wither King's five dragons and relics. This room is built at Hypixel's real coordinates, so the F7 features (crystal timers, terminal and device solvers, dragon alerts and splits, boss phases) work in it.
- Party Finder helper (Dungeons > Party Finder): groups you can't join get a dark red slot and groups missing your class a green one (both on by default), with optional red for paid carries, purple for non-PUGs and yellow when a member's class level is at or below a set level. Each group's tooltip lists the missing classes (yours in green) and shows member lines in colour, and the floor (F7, M5, E) is written on groups and on the Catacombs Gate and Select Floor menus. SkyHanni's Party Finder settings can be imported.
- Accepted / Refused Glow (Garden > Visitors, on by default): a visitor glows green after you accept its offer and red after you refuse it, while it walks off.
- Clip sharing (Clips): the "Clip saved" message gets an [Upload] button like screenshots. It uploads the clip and gives you the link with [Send in /s2c], [Copy Link] and [Watch]. Clip links in /s2c show as [Watch], which plays the clip in game in a menu with sound (with Sky2M Clipping 1.0.1 or newer), or in your browser without it.
- Missing Accessories (/s2 mp): a screen listing the accessories you don't have yet, cheapest Magical Power first (coins per MP), with upgrades for families you own a lower tier of (priced after selling the tier you have, or by crafting), Pulse Ring rarity upgrades (Thunder in a Bottle), and Recombobulate rows for your accessories that aren't recombobulated yet, all sorted together, with the MP each adds, its price and where to get it (AH, Bazaar, craft, forge or NPC). Accessories that can't be obtained (Artifact of Space, Eternal Crystal and the rest of the item repo's ignored list) are never listed. Click a row to search for it. Soulbound, untradeable and unpriced ones are listed at the bottom. The first /s2 mp loads your accessories from your profile, then the list keeps itself up to date in the background and as soon as a new accessory reaches your inventory or bag. Sort by coins per MP, price or MP gain, hide upgrades, and search. Settings in Inventory > Items & Tooltips.
- Sack Display (Inventory > Sacks & Item Tracking, on by default): while a sack is open, a panel beside it lists each item with its icon, amount (and capacity), price and value, and the sack's total. Each sack keeps its own price source: NPC Sell, Bazaar Insta-Sell, Sell Offer, Insta-Buy or Lowest BIN. Click Price on the panel to change it for that sack, or [Default] to use the default again. Sort by value, amount or name, and empty items are hidden.
- Import settings from other mods in a screen: /s2 import [mod], the Import From Other Mods button in General settings, or the overlapping-mods chat notice. It lists every Sky2M setting the other mod also has, with both values and On / Off / Skip for each. It works with SkyHanni, Skyblocker, Devonian, NoFrills, NoammAddons, Odin, SkyOcean, SBO, Custom Scoreboard, SkyblockAddons, RFU, Stella, SkyblockExtras and NoPo (525 settings). Only SkyBlock mods are listed, and only those with at least one setting Sky2M has. For other SkyBlock mods, settings whose names match are offered as guesses that start on Skip.
- Click to Open Bazaar (Visitor Shopping List, on by default): while a menu is open, click an item in the shopping list to search the Bazaar for it; the item is highlighted green in the results.
- Pest Plot Borders (Garden > Pest Finder, on by default): a red see-through wall around every plot that has pests, visible from a distance and through blocks.
- Support the October 27 Garden update: the Visitor Timer handles Max Occupancy queues of up to 10 visitors (it learns the size when the queue is full, or set Max Occupancy 0-5) and shows "7/10 visitors"; the visitor cooldown is learned from the tab list, so Better Advertising is picked up by itself. Ghost Visitors' mutation requests are listed even when the item list doesn't know them, Drops Statistics counts Ectoplasm, Taylor shows as SPECIAL, and the four bonus Spooky Festivals (Oct 28-31) are in the event calendar.
- Item Icons for the Visitor Shopping List (on by default): each item shows as its icon with the amount (and price and sack count when those are on) instead of its name.
- Garden Drops (Combat > Rare Drops, off by default): farming dyes and the Ray of Helios in the Garden play the RNG Drop Totem animation and show on the RNG HUD. This replaces the Garden's separate Special Drop Animation (its setting carries over).
- Harvest Feast Crop Rotation (Events > Harvest Feast, on by default): a HUD in the Garden with the crops in season during the Harvest Feast (or Grand Feast), how long until they rotate, and which crops come in season next and when. This month's rotation is fetched from eliteskyblock.com (Fetch Feast Data, on), and opening Feast Chef Ted's All Crops menu updates it. Show Outside Garden shows it everywhere. Move it in /s2 gui.
- Show Session XP (Skill Progress > Display, off by default): the Skill Progress display shows how much XP you've gained in the shown skill this session ("Session: +12,345"), since you started the game or switched profile.
- Chat Emotes (Chat > Chat Tweaks, on by default): Hypixel's MVP++ chat emotes for everyone. o/, <3, :shrug:, :tableflip:, :yes:, :star:, :dab: and the rest turn into the emote when you send them in chat or with /pc, /gc, /ac, /msg and the other chat commands, so everyone sees it. A message that would get too long is sent as typed.
- Longer Chat History (Chat > Chat Tweaks, on by default): the chat never deletes old lines (Unlimited Chat History, on by default), so you can scroll back to the start of the session instead of Minecraft's last 100. With Unlimited off, Chat History Lines sets how many it keeps (100 to 10000).
- Garden Custom Keybinds (Garden > Custom Keybinds, off by default): while you hold a farming tool in the Garden with no menu open, attack, use, the movement keys, jump and sneak follow the keys you set here. Keys left as NONE work as normal.
- Add-ons (bottom of /s2): shows the features of an approved Sky2M add-on when one is installed. Without one the category isn't there.
- Resource pack fonts (Misc > Fonts): font resource packs in config/sky2m/fonts or your resourcepacks folder show in the Font dropdown next to Default and Inter, and draw all text without turning the pack on. Packs that only replace the font texture (font overlays) work too; spaces and Hypixel's symbols keep Minecraft's look.
- Guess Hotspot Radar (Fishing > Extras, on by default): right-click a Hotspot Radar and the flame trail it shows is followed to the hotspot, marked with a HOTSPOT label, its distance and (Line to Hotspot, on) a line from your crosshair; it clears when you get within 10 blocks.
- Value Breakdown Panel (Inventory > Economy, on by default): hovering an item in a menu or your inventory shows a coloured panel (item icon, labels coloured by type, green + gold prices) beside it listing what its Estimated Item Value is made of (base item, stars, recombobulator, enchantments, gemstones, scrolls and other upgrades) with the total: single upgrades first, then Rod Parts, Enchantments (the five most expensive, the rest summed) and Gemstones under their own headings. Fishing rod parts (hook, line, sinker) now count towards the value. While it is on, the Estimated Item Value line is no longer in the Price Tooltip.
- Command Tab Complete (Chat > Command Autofill): Tab suggests player names and subcommands for /p, /f, /g, /msg, /w, /visit, /pv, /invite, /ah, /boop and /trade (players on your island, your party, friends from /f list and, if turned on, guild members from /g online), /warp destinations, your sack items for /gfs, the slots for /show and the VIP islands for /visit.
- Custom Wardrobe (Inventory, on by default): the Wardrobe as cards showing you in each armour set, with page tabs, favourite stars, an Only Favourites button and hover tooltips for each piece; click a card to equip it. Pick a theme (Sky2M, Midnight, Forest, Sunset, Ocean, Crimson, Candy, Light, Glass) or make your own with Custom's colours; the Theme button in the wardrobe cycles them.
- Edit HUDs Key (GUI > HUDs): a keybind that opens /s2 gui, also while a menu is open, so HUDs that only show in a menu (like the Chocolate Factory Stats) can be moved with the menu behind them.
- Chocolate Factory Stats (Events > Chocolate Factory, on by default): while the Chocolate Factory is open, a HUD with stats in Sky2M's own compact layout: your chocolate, all-time and this prestige, time and chocolate to prestige, production per second, minute, hour and day, multiplier, barn, Time Tower charges and when they are full, leaderboard position and time until the best upgrade.
- Skill Level As Stack Size (Skill Progress, on by default): in the Your Skills menu each skill's level shows on its icon like a stack size (Combat 58 shows 58), and past the max the overflow level (70) with Overflow > Skill Menu Stack Size.
- Items on Ground (Slayers > Loot & Profit, on by default): while you have a slayer quest in that slayer's area, items on the ground within 15 blocks show their name in its rarity colour, amount and price, drawn through blocks; ones worth less than the Minimum Price (50k) aren't labelled.
- Fonts (Misc > Fonts): draw all text in Inter or any .ttf you put in config/sky2m/fonts, picked from the Font dropdown (Default goes back to Minecraft's font). Inter is built in and drawn sharp at any size. Size and Height adjust it; Sharpness is for .ttf fonts. Only letters, digits and punctuation change: symbols like Hypixel's stat icons (❤ ❈ ✦ ☠ ⚔) keep their look.
- Cocoon Label (Combat > Cocoon Alert, on by default): every mob you cocoon is named over its cocoon with the time until it hatches (once Sky2M has seen one hatch), even when the alert title is off or only for important mobs.
- Highlight Auctions (Inventory, on by default): in Manage Auctions your sold auctions are green and expired ones red; "Highlight Underbid BINs" (off) also marks BINs priced above the item's value.
- Pet Rarity (Chat > Chat Tweaks, on by default): pet drop lines say the pet's rarity in its colour, "PET DROP! Epic Slug" in purple or "Legendary Slug" in gold. Also for pets in RARE DROP! and fishing catch lines and Sky2M's +Drop message; hover and click parts of the message are kept.
- Profit Trackers: pick each item's price — right-click an item to cycle NPC Sell, Insta-Sell, Sell Order, Auction or Custom (only sources with a price), or left-click it to set the source and a custom value next to its amount. Totals and profit per hour use it, in every tracker and /s2 session.
- Compact Bestiary (Chat > Chat Tweaks, on by default): Hypixel's BESTIARY level-up block becomes one line; hover it for the rewards, click it to open the Bestiary. Milestones get their own line.
- SkyBlock XP in Chat (Chat > Chat Tweaks, on by default): the "+5 SkyBlock XP (Accessories) (35/100)" from the action bar is also sent to chat.
- "Sky Mall & Lottery: Everywhere" (Chat > Spam Filters): hide or move the Sky Mall and Lottery buff messages on the mining and foraging islands too.

### Changed
  - Bonzo: phase 1 is Undead summons and wither skulls; after "Oh I'm dead!" ... "Sike!" phase 2 brings melee, aimed balloons and the Balloon Barrage from the centre (hide behind the pillars). M1: more summons, faster skulls, lobbed balloons.
  - Scarf: sits behind his barrier while the Warrior (charge), Archer (Arrow Barrage, teleports), Mage (skulls, Magma Pit, Tsunami) and Priest (heals) fight; phase 2 revives them all and Scarf joins with Skull Barrage and Soul Sand Blizzard. M2: two of each, and Scarf is immune until 4 are dead.
  - The Professor: Guardians revive 10s after dying until all four are down; Healthy's interruptible Giga Heal, Reinforced's Rogue Guardians and TNT Rain, Chaos's Anger lightning, Laser's Focus Beam, Body Slam; Prismarine Blizzard in phase 2; phase 3's lasers, Rogues, TNT Rain, Giga Heal and the flood.
  - Thorn: Spirit Bull charges, Rabbits launch you, Chickens call lightning and become mines, Sheep explode, Spirit Bats in the stands, healing and fire circles, animals grow each wave; a bow hit stuns Thorn 5s.
  - Livid: each clone has its own attack (Vendetta, Crossed, Hockey, Doctor, Frog, Smile, Scream, Purple, Arcade); killing a clone resets it and heals the others; 1s of blindness at the split.
  - Sadan: phase 1's 2-minute Interest Meter (a Terracotta kill takes 1s off), Terracottas rising again 10s after they die on F6 and M6 (the wiki's time), M6 Mutant Giants use two Giant attacks at once and come back with Sadan, the continuous L.A.S.R. beam, and the phase 3 hole.
  - F7/M7: Maxor's first laser can take him to 25%, crystals on the ledges, Wither Miners and Guards; Storm's purple/green/yellow crushers (red is broken), 10s stun, lightning fireballs and pad guards; Goldor's section blow-ups, Greatsword throws, TNT traps and core swords; Necron's frenzy explosion ring, rotating beam, swords, skulls, lightning and M7 shield; M7 dragons spawn every 30s with their own abilities (five alive fails the run), wrong-cauldron fails, and the Wither King. Faster phase changes as in Hypixel's Minister update.
  - Removed the sim's own extra attacks (Bonzo's pounce, Scarf's teleport and slam, the Professor's knock beam and shockwave, Thorn's spikes and roots, Livid's daggers and shuffle, Necron's charge).
- Inventory HUD: Rarity Background (on by default) puts each SkyBlock item on its rarity colour, in the shape and opacity set under Item Rarity, even with Item Rarity off.
- Profile viewer Overflow Levels now covers pets: a maxed pet keeps levelling past 100 (or 200), each level taking the XP of its last one, shown in purple on the Pets page and the main page's active pet, with progress to the next level in the tooltip.
- Custom Wardrobe: a Toggle button under the Wardrobe (below Close and Favourites in the custom one, below the chest in the regular one; green when the custom wardrobe is on, red when off) switches the custom wardrobe on ("Toggle Custom Wardrobe" in the regular Wardrobe) or off ("Toggle Off Custom Wardrobe" in the custom one).
- `/s2 featuresearch [text]` opens the feature search (same as `/s2 find`), and you can describe what a feature does instead of knowing its name: filler words are skipped, word endings don't matter ("pests" finds "pest"), and features matching most of the words are listed after exact matches.
- Garden plot borders (Sprayonator and the plot border key) are a see-through yellow wall 3 blocks tall at your height instead of a tall blue box with lines across the sky.
- Sack menus no longer show the Estimated Item Value: not in the Value Breakdown Panel, the Shift breakdown or the Price Tooltip.
- The old chat-only SkyHanni / Skyblocker import (3 settings) is replaced by the import screen.
- Visitor Timer: "Sixth Visitor Estimate" is now "Next Visitor When Full" and "Sixth Visitor Warning" is "Next Visitor Ready Warning", for any queue size ("Queue Full, next in 2m 3s"). The count no longer adds a phantom extra visitor, the warning title shows once per estimate, and New Visitor Ping no longer pings while the queue is full. Your old choices carry over.
- Rename "SkyHanni Farming" to "Farming Features".
- Move the Safari Ticket Reminder from Garden to Foraging (your setting carries over).
- Remove other mods' and people's names from setting names, descriptions and dropdowns. Some options were renamed: Terminal Solver styles Overlay and Centred Panel, Alternate Device Solvers, Map Styles Classic, Detailed and Minimal, Safari Checklist style Compact, Rare SC party message style Surfaced and Croesus Alternate Colours.
- The same item dropping twice within 3 seconds plays the RNG Drop Totem animation once.
- Game tests are kept local and no longer pushed to GitHub; the build skips them when the folder is missing.
- Tidy the source layout: the loose classes, mixins and miscellaneous features are sorted into clearer folders. Nothing changes in game, and the /s2 menu looks the same.
- Command Tab Complete learns your friends from Hypixel's "Friend > Name joined/left" messages too, so /pv and the other commands suggest them without running /f list first.
- Sky2M's screens fit better on GUI scale Auto: while one is open, the GUI is one step smaller (1080p: 3 instead of 4), so text and buttons aren't cut off. Other GUI scales, the HUD editor and menus Sky2M draws over are unchanged.
- Buttons in Sky2M's own screens look like the settings' buttons, so every screen matches /s2.
- Fishing Profit only shows while you're fishing (a rod in your hand, your bobber out, or a catch in the last 3 minutes), like the Sea Creature Tracker, instead of following you to Kuudra, the End or the Rift.
- The slayer tracker, RNG HUD and loadout lines are only written to the log while /s2 debug is on.
- Settings missing from a saved config now get the same default a new install gets.
- /s2 calc also takes x (or ×) for multiply, like 5x3 or 2.5m x 4.
- /pv's Armour & Equipment page shows only its slots: four armour pieces on top and four equipment pieces below, instead of two rows of nine.
- Right-clicking an item in the Item List or on a recipe shows the recipes it is used in (Item List > Right Click is now Show Usages by default, also for settings on Wiki or Recipes).
- The Farming RNG HUD is now the RNG HUD, in Misc instead of Farming (your settings move with it), with each line centred.
- RNG HUD names drops in the item's own rarity colour from the item list first; the chat message's colour is only a fallback.
- Cocoon Alert is on by default. Its title is still only for slayer bosses, elusive mobs and important bosses; turn off "Only Important Mobs" to get it for every mob you cocoon (like "CAUGHT! You cocooned a Alligator!").
- Profile Icons In Chat (Ironman ♲, Bingo Ⓑ, Stranded ☀) is now on by default, also for settings saved before.
- Item Pickup Log works: item names in their rarity colour (sacks, shards, pets and enchanted books too), the coin value line on top, what you buy or move while a menu is open shows once it closes, nothing is logged for 2 seconds after a world change, each item's + and - lines expire together, and Alignment is now Top, Center or Bottom (which way the log grows).
- Spam Filters' Empty Lines also catches lines of only spaces or colour codes.
- GitHub releases and their download are named "Sky2M Mod" instead of "SkyBalls Mod".

### Removed
- Remove the Cross-Mod Bridge (Dungeons): Sky2M no longer connects to Odin's, NoammAddons' or Devonian's party sockets, and no longer signs in to them. Teammates' Melody progress still comes from their Sky2M or from party chat, and the dungeon map no longer shows rooms and doors other mods' users reported.
- Remove THIRD_PARTY_NOTICES.md and the links to it from the README and source file headers.
- Remove the built-in Generic Man model from Play as Mob.
- Remove the Inquisitor Gamble (the on-screen shot when an Inquisitor dies, and /s2 inqgamble): Chimera drops, their chat line and achievement popups now show straight away.
- Remove the slayer Phase Timer (its "Boss phases" chat line, HUD and phase titles) and the T5 Phase Times and T5 Phase Summary options: they split fights into many false phases.
- Remove the RNG Drop Title option: RNG drops show on the RNG HUD only.
- Remove the Big Drop Animation (the rainbow item name for drops worth over 5M) and its "is worth X coins!" chat line.

### Fixed
- Fix protected items (/s2 protect) being blocked in menus you put items into: the Wardrobe when Hypixel titles it "(1/2) Armor Sets", Kat's Pet Sitter, the Composter, the Fossil Excavator, the Gemstone Grinder, the Runic Pedestal, shard and attribute fusion, the Hunting Box, Personal Compactor and Deletor, island furnaces and brewing stands, and rod parts. NPC shops, the Bazaar, auction creation and player trades still block them.
- Fix the Item Pickup Log showing armor you swap in the Wardrobe as +1 and -1 lines: worn armor is counted apart from your inventory, so swapping sets or putting armor on logs nothing.
- Fix dungeon map player heads stacking on top of another teammate or not showing, in all three map styles: a teammate out of render distance could be given a nearby teammate's map marker. Nearby teammates now claim their own marker first.
- Fix the Minimal dungeon map drawing player heads away from the room they're in (further off towards the map's edges).
- Fix protected items (/s2 protect) being blocked in the Farming and Hunting Toolkits and the Abiphone, so protected tools couldn't be swapped.
- Fix Keep Terrain Loaded never turning on when the scoreboard is too full to show the server line (the Garden during Jacob's Contest): it reads the server from the tab list instead.
- Fix Shard Level Up Highlight and the shard tracker missing Hypixel's new "Syphon 2 more to level up!" lore, so shards you had enough of weren't highlighted.
- Fix the Skill ETA display showing a maxed skill as 60➜61 (Farming at overflow level 73) while timing the overflow level: it shows the overflow level it counts towards (73➜74), also with ETA overflow off.
- Fix Mouse Lock letting the camera turn for a split second after closing a menu while holding a farming tool.
- Fix /s2 mp showing new accessories the item list only has in colours (the 7th Anniversary Cake Hat) as a barrier named CAKE_HAT_2026: they get the item's icon and name.
- Fix Farming and Mining profit trackers counting compacted items as the raw item: what a compactor turns your drops into (Enchanted or Compacted Moonflower, Mutant Nether Wart, Box of Seeds and the rest) is now shown instead, including compactions straight into your sacks, without counting anything twice.
- Fix the Garden drop animation playing for other players' dye drops and for player chat.
- Fix visitors that should keep their chat (like Spaceman) being hidden by Hide Chat, and Item Preview not showing "Unknown" rewards: the visitor data's flags weren't read.
- Fix enchant colouring skipping a tool's enchant list: Minecraft's own enchant line under the name (like "Efficiency V" on farming tools) got coloured instead. It's now hidden (Hide Vanilla Enchants under Enchant Parsing, on by default), so only Hypixel's enchant list shows and gets coloured.
- Fix the Sea Creature Tracker showing over /storage: it's hidden in the storage overview, ender chest and backpack pages (and Sky2M's storage screens), and still shows over other menus.
- Fix Command Tab Complete never learning your friends: Hypixel sends each /f list page as one message, which wasn't read. Opening /f list now fills /pv, /p, /msg and the rest with your friends (and /g online or /g list with your guild).
- Fix Estimated Item Value counting master stars on fishing rods and Kuudra armour: Kuudra armour is now priced by its ten essence stars (Crimson Essence and Heavy Pearls), shown star by star in the breakdown, and items with no stars of their own, like fishing rods, get no star cost. Master stars stay for dungeon items.
- Dungeon splits don't time a part whose start wasn't seen, so a missed start can't print a time like 1793018752s or save a 0.20s PB over a real one. Reconnecting keeps the run's splits, and joining a run already going picks the timer up from the sidebar's Time Elapsed (only parts seen from their start count for PBs).
- Skill Progress > Progress Bar > Textured Bar Width and Height work.
- HUDs don't draw over the Held Item editor (/s2 helditem).
- Setting descriptions that said "Move it in /s2 hud" now say /s2 gui, and Use /pv no longer says it's off by default.
- Slayer profit takes the tier from the sidebar's quest line when a boss's name tag doesn't show it, so its quest cost is never counted as 0.
- Armor Stack Display names Aurora's Ѫ stacks "Arcane Energy" and Fervor's ҉ stacks "Fervor" (they were swapped, and Aurora's was called "Arcane Vision").
- Slayer profit always takes the quest's cost out, as the wiki's price for the slayer and tier (100k for a T5 Tarantula, whatever discount you got; Riftstalker costs motes, so 0), instead of "unknown" or a misread purse change.
- Cocoon Label counts down to the hatch from the first cocoon (about 6.5s until one has been timed), and says "Hatching..." if it runs over.
- The boss HUD finds your slayer boss again after it hatches from a cocoon (its "Spawned by" tag stays with the cocoon).
- Cocoon Label shows over cocoons that appear together with (or just before) the "CAUGHT!" / "YOU COCOONED YOUR SLAYER BOSS" message.
- Protected items (/s2 protect) can be put into The Hex, like the anvil and enchanting table.
- Slayer profit: with auto-slayer, the spawn fee taken from your bank counts for the quest it starts, not the one that just ended, so the profit line no longer says "Slayer cost: unknown" (for every slayer). A purse change of a few coins at the quest start is no longer taken for the fee.
- Slayer Boss Phase HUD: your boss no longer goes missing (with only minibosses showing) when someone else's boss is next to it, when the player picked with the boss-cycle key has no boss nearby, when "Spawned by" shows your name with a rank, or when Hypixel puts an icon before "SLAYER BOSS" and leaves out the "Spawned by" line.
- Fix the Item Pickup Log adding different pets (and enchanted books) into one line and valuing them at the wrong price.

## 1.0.3

### Added
- Item List recipes: hold Shift over an ingredient needed more than once (like 32 Wheat) to see its prices for the whole amount, with the price each.
- Enter Confirms Signs (Inventory, on by default): press Enter in a SkyBlock sign (an auction price like 1m, a bazaar amount) to send it, like clicking Done.
- Item List sorting: a sort button beside the search bar (and Sort By / Reverse Sort settings) orders items by Price (most expensive first), Rarity, Type or Name; right click reverses it. Search `type:armor`, `type:sword` or `rarity:legendary` to narrow the list, and `armor` now finds every helmet, chestplate, leggings and boots.
- Live chat calculator: typing `/s2 calc 8*9`, or just `8*9`, shows "= 72" at the end of the chat box as you type, without pressing Enter.
- [Upload to Website] after uploading a screenshot (and an "Upload to Website" button in `/s2 screenshots`): puts it on shadowisabot.com/screenshots with your name and head.
- Armor Stack Display (Combat > HUDs & Counters): your Crimson, Terror, Aurora or Fervor armor stacks in a movable HUD, with the time until the next stack decays.
- `-Dsky2m.hypixelHosts=<address,...>` launch option for testing on a local Hypixel-style server: the listed addresses count as Hypixel for Discord Rich Presence, the self-test and other address checks. It does nothing unless set, and the cross-mod bridge still only connects on the real hypixel.net.
- Coins Per Hour HUD (Misc): graphs your purse per minute, with optional last slayer boss profit and powder goal ETA lines.
- Skill achievements for Farming, Mining, Combat, Foraging, Fishing, Enchanting, Alchemy, Carpentry, Runecrafting, Social and Taming, with named tiers and symbols, plus a Skills tab in `/s2 achievements`.
- Settings profiles: `/s2 profile save|load|list|delete <name>` keeps named copies of your settings.
- One-time warning when other installed mods overlap Sky2M features, with a setting to turn it off.
- `/s2 import` carries over a few matching settings from other installed mods.
- `/s2 health`: Sky2M version, startup time, Sky2M chat connection, related mods and this session's error count.
- HUD Theme setting (GUI) with High contrast, Deuteranopia, Protanopia and Tritanopia palettes for text HUDs.
- RNG Meter Advisor HUD and `/s2 rngadvice`: the slayer RNG meter closest to dropping.
- Trophy Fish tracker (Fishing): counts each trophy fish by tier, with a HUD and `/s2 trophyfish`.
- Mineshaft Stats HUD (Mining): time in the shaft and blocks broken, with an optional summary when you leave.
- Mentions (Chat): highlight your name and keywords in chat with a colour and sound.
- Recipe Cost line in price tooltips (Inventory > Price Tooltips): the cost to craft the item from its recipe, with how much it saves or costs versus buying, Shift for the ingredient list, and an option to include cheaper sub-crafts.
- Remove All Fog (Misc > Visual > Random): removes every kind of fog, including the fog in water, lava, powder snow, darkness and blindness, on your own screen.
- Dungeons > Run Recap: a Death Recap (who died, to what, in which room and when; `/s2 deathrecap`, also saved in Run History), a Class Cooldowns HUD for Bonzo's Mask, Spirit Mask, Phoenix Pet and your class ultimate, a Run Summary card (`/s2 runsummary` opens it; with "Post Run Summary to /s2c" on, one /s2c message with a clickable [View] opens the full summary for anyone who clicks it; nothing goes to party or guild chat) and editable Boss Phase Notes per floor.
- Route Replay (Dungeon > Run History): your path through each run is recorded and can be replayed on the dungeon map with your head, a trail through the rooms, play/pause, 1x-8x speed and a scrub bar. Use the Replay button in a run's details in `/s2 runs` or `/s2 replay` (also works for Dungeon Sim runs). New "Record Route" option.
- `/s2 rng` is now a screen with tabs (All, Combat, Slayers, Fishing, Mining, Farming, Foraging, Pets, Other) and collapsible groups: enter Magic Find, Pet Luck, Overbloom, Looting and Luck, search every drop those stats affect (M, P and O badges and filters) and see the real chance and average tries per drop (one compact row per item; the formula is in the tooltip). Dungeon and gift drops are left out, pets show their rarity colour without the level, and the End dragon pets are one "Dragon Pets" dropdown. Farming shows only the rare pest drops and Harvest Feast drops.
- Winter and Jerry tools (Events > Winter): Highlight Jerries and Line to Jerries, a Unique Gift Counter, Unique Gifting Opportunities, a Gift Profit Tracker (`/s2 resetgifttracker`), Gift Clean Display, a Frozen Treasure highlighter and a New Year Cake reminder.
- Chat rooms can have passwords or be invite-only: `/s2c create <room> [password]`, `/s2c join <room> [password]`, `/s2c room <room> invite|uninvite|kick|password|invite-only|public|private`, `/s2c rooms public`, and a clickable [Join] message when you are invited.
- Global search (`/s2 find`, `/s2 search <text>`, or an unbound key) that finds settings, HUDs and commands, shows their values and lets you toggle switches inline.
- `/s2 link` links your Minecraft account to shadowisabot.com (new Link page). With "Share Sessions to Website" on (off by default) your tracker sessions can be public on your player page; `/s2 link delete` removes everything stored.
- `/s2 staff` has new Audit, Player, Online and Announce tabs and a Features tab that lists every remote feature switch; `/s2 staff audit [n]` prints the staff audit log. New remote switches cover Sky2M chat, chat rooms, nicknames, who, emblems, leaderboards, slayer PBs, party finder stats, museum tooltips and screenshot sharing.
- Party Message Style (Fishing > Rare Sea Creatures): choose Sky2M Classic, Compact or a custom template. The Compact style sends and understands "WOAH! An Alligator just surfaced! Catch #245 after 18d 17h!" party messages, and other players' messages in that style now trigger your sea creature alerts.
- Dungeon Map styles (Dungeon > Dungeon Map > Map Style): choose between three map styles. The first has its room and door colours, checkmarks, room names and secrets, player markers and Secrets / Score / Deaths / Crypts lines; the second has its room colours, doors, room names with secret counts, ticks and player markers. All three draw from one shared model of the floor, so they work on Hypixel and in the Dungeon Sim.
- The Dungeon Map, its score and the secret waypoints and secret routes now work inside the Dungeon Sim, read from the sim's own floor.
- Kuudra suite (Crimson Isle > Kuudra): supply pick-up and drop-off waypoints with spot labels and supply times, pre-spot and missing-crate alerts with crate priority, unfinished-pile waypoints, a build helper HUD with a stun alert, a Fresh Tools timer, phase splits (HUD and chat) with personal bests per tier, chest profit with key cost in the Free and Paid chest menus, Kuudra's hitbox and health, and a Perk Menu cleaner that hides unused perks.
- Dungeon Extras (Dungeon > Dungeon Extras): secret waypoint type toggles, door room labels, a Spring Boots jump-height HUD, a dungeon creation cooldown timer (can block `/joininstance`), Hide Dungeon Clutter (healer orbs, blessings, Superboom TNT, Revive Stones, skulls, Journal Entries), Clean End, a solo class message hider, a Milestones Display, Quick Close (close dungeon chests with a movement key) and a Shard Score Message. "Quality As Stack Size" draws dungeon item quality like a stack count (Inventory > Item Quality).
- Croesus overlay now shows a "Chests: n/60" HUD, unopened runs dark purple, opened runs dark aqua, a check on runs that used a Kismet Feather, the Feather count on the Reroll Chest and a warning at 55 waiting runs.
- Mining: Glacite Mineshaft corpse finder with corpse loot profit, entrance and ladder waypoints, a cave-in timer and a pity HUD; a Powder Tracker HUD; a Fossil Excavator solver and excavation profit tracker; Fetchur, Puzzler and Metal Detector solvers; a Crystal Nucleus run tracker; a Glacite cold overlay and Ascension Rope reminder; Precision Mining highlight and a Flowstate helper with personal best; Heart of the Mountain and Heart of the Forest overlays; a mining events HUD with alerts; and red Dwarven Mines carpets.
- Farming (Garden > Farming): a Crop Milestone HUD (crops per minute, coins per hour, blocks per second, time to the next tier), a Garden Level HUD, Jacob's Contest timer, notification, medal cut-offs and stats summary with Zorro's Cape protection, a true Farming Fortune HUD, optimal angle and speed HUDs with a wrong-speed warning, garden plot borders, a pest trap HUD with warnings, a Pest Profit Tracker and a plot spray display.
- Garden Helpers (Garden > Garden Helpers): a Composter overlay with cost and profit per hour and upgrade previews, a Stereo Harmony display and vinyl helper, an Atmospheric Filter display, DNA Analyzer and Phantomleaf solvers, Anita shop helpers and a Farming Weight HUD with time to a goal weight.
- Fishing: a Totem of Corruption overlay with its range, a Sea Creature Tracker, a Golden Fish timer, a sea creature health list, a Barn Fishing Timer, a Shark Fish Counter, an Odger waypoint with trophy totals in Odger's menu, lava drawn as water, an option to hide other players' bobbers and a lava bobber fix.
- Foraging: a Foraging Tracker for tree gifts, a Tree Progress display, Clean Tree View, a tutorial quest helper, Birries and Hideonleaf highlights, Mute Phantoms, Agatha and Miria coupon profit tooltips and a Honeyhive reminder.
- Combat: a boss damage indicator HUD with DPS and heal messages, Vampire Slayer helpers, Ashfang helpers, a Ghost counter and profit tracker, a dragon profit tracker with a weight display and Superior Dragon notification, an Ender Node tracker and area boss highlights with kill timers.
- Economy (Inventory > Items & Tooltips > Economy): a Value Breakdown (Shift tooltip section and a J-key window), Bazaar best sell method and a daily sales counter, a Trade Value overlay, a Bits Gained message with Community Shop coins per bit, Reforge Helper with rare reforge blocking and an Anvil combine helper.
- Events (new Events category): Hoppity's Hunt egg waypoints, Chocolate Factory upgrade advice with a Time Tower and Stray Rabbit timers, Carnival helpers, Great Spook helpers and winter tools (Refined Jyrre timer, Frozen Treasure tracker, Reindrake warp).
- Misc: movable health, mana, defense, XP and speed status bars; a compact tab list and a Tab Widgets HUD; more slot labels (pet, attribute shard, minion tier, collection, bestiary); a hold-key Radial Menu; Fullbright, fog and cloud/lightning/fire hiding, an Armor Hider, dead and far entity hiding and a Particle Hider (Misc > Visual Tweaks); a Disconnect Fix that skips a corrupted entity packet instead of kicking you; and SkyBlock Level Guide highlights.
- Chat: Chat Rules (hide, replace or notify by regex), Chat Peeking (hold a key to see the whole chat), party shortcuts (`/rp`, `/pa`, `/pback`, `/pkick`), clickable waypoints for coordinates in any chat with `/sendcoords`, and profile icons next to chat names.
- Fishing > Rare Sea Creatures: a custom rare sea creature alert title (preset, duration, preview, sound and volume), a lootshare range sphere (with a filled option), custom party and cocoon messages with `{name}`, `{total}`, `{count}`, `{time}`, `{dh}` and `{coords}` and a Double Hook Text, boss health bars for rare sea creatures (blue while shurikened), and a Rare SC Display HUD with count, average, total and time since each rare creature.
- Fishing > Fishing Extras: a failed cast alert, a no fishing armor alert, a Lord Jawbus death sound, a through-walls hotspot highlight, Time to Kill for rare sea creatures with a saved personal best for each, and the time and number of catches since your last catch of the same rare creature in the catch message. The catch message template also takes `{dh}`, `{time}` and `{count}`.
- Private chat rooms in S2C: `/s2c join`, `create`, `leave`, `rooms`, `use` and `room <room> <message>`; rooms are rejoined after reconnecting. Also a local mute list (`/s2c mute`, `unmute`, `mutes`) and `/s2c block` / `unblock` as shortcuts for `/s2 ignore`.
- "! Chat Commands" and "Calendar In Chat" settings (Chat): turn the Sky2M ! commands off so ! messages go out as normal chat, and hide or show calendar reminders in S2C (clicking one opens `/s2 calendar`).
- `/s2 recap` prints a one-message session summary (playtime, profit, coins, drops and each activity), with an optional "Recap on Leaving" setting.
- Beacon Ready alert (Foraging, off by default): a title and chat message when the Moonglade Beacon's cooldown is over.
- Dungeon split timers show an estimated end of run (ETA) from your average split times for the floor (Dungeon > Timers and Alerts > Split ETA).
- Auction House price tooltips show how a listing's price compares with the lowest BIN.
- Moonglade Beacon solver (Foraging > Beacon Solver, off by default): in the Tune Frequency and Upgrade Signal Strength menus it highlights matching controls, labels how many clicks each other control is off, shows the reference colour, speed and pitch, and can middle-click and block over-clicks.
- Catch Streak HUD (Fishing > Catch Streak, off by default, movable in `/s2 gui`): shows the time since your last sea creature catch and how many you've caught in a row within a set time window (5-600 seconds).
- Composter reminder (Garden settings, off by default): warns you with a title and chat message when the composter runs out of Organic Matter or Fuel, or drops below an amount you set.
- Safari ticket reminder (Garden settings, off by default): reminds you once every SkyBlock day to get your Safari ticket.
- Greenhouse Preview (Garden settings): copy a layout link from the layout planner and run `/s2 greenhouse paste` to preview the 10x10 greenhouse layout with crops labelled and mutation spots outlined; rotate or mirror it, and reopen it with `/s2 greenhouse`.
- `/s2 rng [magicFind] [petLuck] [bonus] [filter]` (and `/s2 rng find <text>`) lists every known RNG drop with its base chance and your chance with Magic Find, Pet Luck and an Overbloom-style bonus.
- Drop Chat Message option (Combat > Rare Drops, off by default): prints "+Drop: Item (value)" in chat for every rare drop.
- RNG Drop Title option (Combat > Rare Drops, off by default): shows RNG drops as a big fading on-screen title with the item and its value.
- Imported humanoid Blockbench models now walk with bent knees and elbows and swing the attacking arm with held items.
- Item List highlighter: double-click the search bar to highlight every item in the open menu that matches your search (type `maxor` and all the Maxor items light up) and dim the rest. Double-click it again to turn it off; the bar has a yellow outline while it's on.
- Clips (new Clips settings, off by default, Windows): press Save Clip (F8) or type `/s2 clip [name]` to save the last 10-120 seconds of the game as an MP4 in Videos\Sky2M Clips, with [Open] and [Folder] links in chat, and `/s2 clip status` shows what the recorder is doing. Choose the quality (720p, 1080p, 1440p or the window's size), frame rate, sound (everything your PC plays, or none) and microphone, with volumes. Recording is done by the Sky2M Clipping mod, which goes in your mods folder next to Sky2M and adds an in-game clip browser and editor: the first time you open Sky2M after this update it asks once whether to download it (Yes downloads the JAR for your Minecraft version from its GitHub releases, checks it, turns Clips on and asks you to restart), and it can be downloaded later from the Clips settings or with `/s2 clip download`. Clips need Minecraft's OpenGL graphics backend.
- Play as Mob: pick a look in `/s2 cosmetics` (Model), with `/s2 playasmob` or on shadowisabot.com, and every Sky2M player near you sees you as it: any mob (free for everyone, and works even when the Sky2M server is offline: your pick is saved in your settings), or a 3D model Sky2M staff gave you on the website (glTF/GLB, VRM, Blockbench or STL; downloaded once per version and checked). Models follow your head and walk with you: realistic models (glTF/VRM) walk like a person, with knees and elbows that bend (bones named shin, calf, forearm, lower leg/arm, or Mixamo and VRM rigs), a gentle swing and a slight bob, and smooth skinning so joints bend instead of splitting; Blockbench models swing their arms and legs like a player. The items you hold show in the model's hands (at a hand bone, or the end of its arms) and move with them. Settings in Misc > Visual > Play as Mob: Show My Look, Show Others' Looks, In Dungeons (off, so teammates aren't mistaken for mobs), Use Player Size and Animate Models. Staff can switch looks off for everyone.
- F7 Extras (Dungeon > Floor 7 > F7 Extras, all off by default):
  - Maxor's Crystals: a crystal respawn timer, how long you took to place your crystal (with your PB), and a "⚠ Crystal ⚠" reminder while you hold one in P1.
  - Boss titles: "Crystal (1/2)" in place of Hypixel's crystal subtitles; titles when Maxor is stunned or dies, Storm is crushed or dies, Goldor dies, Necron dies, or Maxor or Storm is enraged.
  - Storm Lightning Timer: replaces Storm's countdown titles with how long his lightning has left, then "Storm's Lightning Ended!".
  - Gate Highlight: boxes your P3 section's gate until it's destroyed.
  - Terminal Boxes: boxes the inactive terminals in your P3 section, and they flash when you click one.
  - Leap Counter: on a leap spot (Simon Says, the early enters, the core, the relics), "2/4 Players Leaped" with an "Everyone Leaped!" alert.
  - M7 Relic Spawn Timer: counts down from Necron's death to the relics spawning, in your class colour.
- Tick Timers: Maxor Start, Storm Lightning and Goldor Start (time until terminals can be done) countdowns.
- M7 Dragons and Relics: Relic Beacon, Relic Tracer, Arrow Stack Indicator (where to aim to stack arrows on a spawning dragon) and Arrows Hit (how many of your arrows hit your priority dragon in its skip window).
- Terminals: Terminal Click Sound (mutes Hypixel's click) and Terminal Complete Sound.
- Team Melody: Send Coords when you open Melody, and a Progress Alert title when a teammate's Melody progress comes in.
- Terminal Progress: Replace Hypixel's Titles, Phase Done and Gate Titles options.

### Changed
- Event Calendar reminders now come 30, 5 and 1 minute before each event (no per-event minutes setting), mayor events only remind when the current mayor or minister has the perk, and the calendar refreshes every 30 seconds.
- Reorganise the /s2 settings into categories: About (What's New, update notifications, performance warnings, error reporter and tools), GUI (HUD theme and editor, Custom Scoreboard, Tab List Extras, status bars, server info, speed, inventory HUD, radial menu, custom crosshair, slot labels), Garden, Crimson Isle (Kuudra, Ashfang), Fishing, Mining, Foraging, Hunting, Combat, Slayer, Dungeon, Inventory (item tooltips, storage overlay, inventory buttons, item protection, wardrobe keys, item list, signs, sacks value, item pickup log, Bazaar), Events (now with Diana and Mayor & Election; the Mayors category is gone), Skill Progress, Chat, Sky2M Online and Misc (with Profit Trackers and Clips inside). Your saved settings move with them.
- Make the Compact Tab List look: Hypixel's tab sections side by side without blank filler lines, each column's title once, the footer as an "Other" column, player heads, and Toggle Tab, Hide Hypixel Adverts, Hide Fire Sales, Hide Tab Background and Hide Player Heads options (GUI > Tab List Extras).
- RNG HUD drops look like this: the item in its rarity colour (Lucky Clover Core in purple, not cyan) and its value as "(+851.0k)".
- `/s2 rng` groups all start closed when the game launches, and stay as you left them (even after closing the menu) until you restart.
- Sky2M HUDs now draw under the tab list: holding Tab shows the player list on top instead of HUDs covering it.
- Remove the "Per hour" line (and its "Tracker: Per Hour" setting) from the Sea Creature Tracker.
- Profit Trackers are split by activity, except Farming and Mining which keep their own: Fishing counts only fishing items, with "Fished Coins" from catch messages; Foraging counts logs and tree gift bonus drops; the Mythological Ritual counts Diana drops.
- The Sea Creature Tracker (Fishing > More) is now on by default and works: each sea creature in its group's chat colour (rare ones bold), a Category selector (All, Water, Lava, Spooky and the other groups you've caught from) and a Total / This Session display mode. With your inventory or a menu open, click the tracker's Category line (right click goes back) or its Display Mode line; the mode is also a setting.
- Safari Shard Checklist: new "Unique Critters" style (on by default) with a "Unique Critters" title and a green ✔ or red ✖ before each critter caught this run; the checklist is now on by default.
- Right-clicking the Item List search bar clears it and lets you type straight away.
- `!dyes` lists only dyes with a drop chance, each with its chance, and no longer the Bucket of Dye or Dye Guide.
- Uploaded screenshots no longer go on the website by themselves; only [Upload to Website] puts them there.
- Remove the AFK auto-reply to private messages and `/s2 afk`.
- Protected unique items (weapons, armor, pets) no longer block the Bazaar's "Sell Inventory Now" button, which never sells them. A protected stackable Bazaar item still blocks it.
- Replies to `!` commands in /s2c now show as just "[S2M] <text>", without the sender label.
- Remove the built-in positional waypoints (Py Stand Here, Mage Stop, Arch Stand Here, Healer Stand Here After Lighting, Tank Stand Here and SS with its automatic "At SS" party message). Your own `/s2 posmsg` positional messages are unchanged.
- Cut start-up lag: storage, dungeon route and item emoji data load in the background, armor trims are only prepared when needed, repo data, Hypixel items, dungeon routes and slayer drops are cached on disk instead of re-downloaded every launch (downloads are capped and low priority), and the Run History, Route Replay, `/s2 find` and `/s2 rng` screens no longer do heavy work on the game thread. A startup timing log now reports any setup step over 25 ms.
- Reduce lag in play: the tab list, chat lines, the action bar, chat emoji icons, inventory slots, tooltips and the dungeon clutter filter do far less work per tick and per frame.
- Remove the "[Floor Size]" chat message from the Dungeon Sim.
- The Dungeon Sim's Aspect of the Void teleport now follows the 1.8.9 eye line (new "1.8.9 AOTV Eye Line" option, on by default).
- `/s2 gui` snaps HUDs to the screen edges, the centre and other HUDs (hold Alt to drag without snapping) and shows each HUD's anchor.
- Price tooltips now show in the Item List (including pets, enchanted books and runes) and price Bazaar, Auction House and Pets menu items that have no item data, by name and rarity (Inventory > Price Tooltips, new "Show in Item List" and "Bazaar, Auction House & Pets Menus" settings).
- `/s2 gui` now only lists the HUDs that were on screen in the last 10 seconds, like the HUD editor; the new Show button switches to every HUD that is turned on.
- Screenshots shared in `/s2c` now show a clickable [View] button instead of the raw link.
- `/s2 cosmetics` is now a page in the settings' look: your supporter tier and an Emblem, a Cape and a Model card, each opening a list of what you have (and what's locked, with how to get it when staff say). The cape page previews capes as you hover them, and the Model page has a search.
- The M7 dragon spawn timer can now be moved and resized in /s2 gui.

### Fixed
- Fix the Taming skill showing a barrier icon in /pv (it's a Bone now).
- Fix What's New's settings buttons for features listed under a category that has since been renamed or moved (Dungeons, Slayers, Farming, Mayors, Misc > Sacks Value, ...), and "Events" opening GUI > Custom Scoreboard instead of the Events category.
- S2M chat: messages from Discord show as "[Discord] [Name]" with the name in blue, instead of "[Discord] [[Discord] Name]" or "[Discord] [DiscordName]" with a Minecraft hover and /msg click that didn't apply.
- Fix a crash opening /s2 gui (with the RNG or Commission HUD on) after settings were replaced in-game (`/s2 profile load`, `/s2 import`, a settings code or settings sync); the RNG HUD, Commission HUD and Mouse Lock also kept using the old settings until a restart.
- Fix the `/s2 keybinds` hover text showing a box symbol instead of starting "Click to open it in /s2" on its own line.
- Fix unreadable text in the /s2 settings: every page's top line is short enough to show full size, option names use the box's full width, long descriptions make their box taller instead of shrinking, dropdown values are short enough to fit (e.g. Tritanopia, Side Chat, Hold Key), and the Waypoint Type, Door Highlight and Room Label dropdowns no longer show raw internal keys.
- Make the Crystal Hollows map's structure labels bigger.
- Fix pet overflow levels showing one level too high (a level 116 Bal showed 117), and false "Your pet leveled up" messages when Autopet swaps pets.
- Fix pets in the Item List showing "{HEALTH}", "{0}" and "[Lvl {LVL}]": their stats and ability numbers now show at max level, like Hypixel's tooltip.
- Fix the Item List calculator's answer being hidden behind the search bar: it now shows in green right after your sum ("5*5 =25") as you type, no Enter needed.
- Fix Alligator Skin and runes showing as barriers in `/pv` (sacks and elsewhere).
- Fix "Network Protocol Error" disconnects when a Sky2M dungeon, sound, teleport or map hook fails (for example after replacing the mod jar while the game is open): the error is now logged and you stay connected.
- Fix the black and pink missing textures on the Assert/Send/Hold buttons in the command keybinds screen.
- Fix sack items in `/pv` showing as barriers, some named "Barrier": items Hypixel lists with only a model now show properly, and unknown ones are named after their id.
- Fairy Souls Finder put Backwater Bayou's souls on the Hub ("Fairy Souls: 0/5 — Hub" after the real 0/80) and Galatea's and two other islands' souls in The Park; each island now gets its own souls.
- The update check kept asking GitHub every minute after hitting its rate limit (HTTP 403); it now waits until the limit resets.
- Fix the dungeon map writing an error line to the game log every frame (thousands a minute) while it couldn't match a map marker to a party member from the tab list; it now logs it at most every 30 seconds.
- Fix `/s2c` messages that start with a command word (for example `/s2c block hi nix`) not being sent: they now go to Sky2M chat, while `/s2c block nix` still blocks nix.
- Fix the Chronomatron solver losing track from the second round: it missed the first item when the same item started the next round, so it stopped highlighting, misclick prevention blocked correct clicks and the game got stuck.
- Fix Chronomatron disconnecting you with "Network Protocol Error" when a game ended, and the Chronomatron solver stopping for the rest of the menu after a round.
- Fix the F7 terminal solvers showing nothing (and not solving) when the server sends the terminal's items all at once, or resends them after a rejected click.
- Fix the Item List staying clickable while hidden during terminals (Terminals > Hide Menu) and Case Opening, which blocked clicks on the terminal slots underneath it.
- Fix keybinds set to a mouse button: newer settings store them as the button number, so mouse-bound keys didn't work, the Key Conflicts check missed them and `/s2 keybinds` hit an "Invalid key" error. Affects the Copy Message Key (right click by default), shard and Item List keys, and every key using the shared bind check.
- Fix Dwarven Mines fairy souls being listed as "Deep Caverns" in `/s2 souls`, so their waypoints didn't show in the Dwarven Mines.
- Fix `!dyes` never finding your dyes: opening any page of Vincent's `/dyes` menu now syncs your dye list and shows "Synced N dyes for !dyes" in chat.
- Fix the currently equipped loadout highlight in the Loadouts menu: Hypixel now shows "Left-click to equip!" on the equipped loadout too, so it is found from the last "You equipped X!" message, or else by matching its armor to what you are wearing. Opening a loadout menu also writes what the highlight saw to the game log.
- Fix the Experimentation Table solvers (Chronomatron, Ultrasequencer, Superpairs) and their misclick prevention not working: they could be saved as off, so they are switched back on once, and the table titles are matched ignoring case and colour codes. The solvers only start in the actual game menu (for example "Ultrasequencer (Metaphysical)"), so with misclick prevention on you can still click the level buttons such as Metaphysical Experiment.
- Fix protected items being sellable to NPC shops through number-key swaps, the Bazaar, Buy Back and auction-creation menus, or "Sell Inventory" and "Sell All" buttons, and in any menu that is not a known storage, equipment or crafting menu (NPC shops such as the Weaponsmith have many different titles).
- Fix your cosmetics symbol and emblem not showing in guild, party, private and all chat.
- Blockbench models load JPEG textures, respect a model-specific facing turn, attach held items to hand locator bones, and show their arms in first person.
- Fix Auto Requeue still requeueing after someone left: Cancel If Someone Leaves now also counts teammates who leave, get kicked or disconnect during the run, not only in the seconds after it ends.
- Fix Melody solver for the 3-row Melody: only the 3 real buttons can be clicked.
- Fix Simon Says progress announcing "SS n/5": it's now "SS n/4", for the 4 rounds.
- Fix the Storm PY timer counting 95 ticks: it's now 55, matching Hypixel's 2026 dungeon update.
- Fix M7 splits, Boss Phases and area waypoints never starting the Wither King phase: they now start it on "[BOSS] Wither King: You... again?", since Necron's "All this, for nothing..." line is gone.
- GitHub link for updates: the "New Sky2M Mod Version" message in chat now ends with a blue, underlined "GitHub Link" that opens Sky2M's GitHub page for your Minecraft version (2m3s/Sky2M-26.2), and General has a Sky2M GitHub button that opens it too.

## 1.0.2 — 2026-10-16

### Added
- Staff tools in game (for Sky2M staff): get a code on shadowisabot.com (Staff > Mod login) and type `/s2 stafflogin <code>`; you stay logged in on that computer for 30 days (`/s2 stafflogout` ends it). `/s2 staff` opens the tools: mute (for some minutes or permanently), ban (permanent, and they stop seeing Sky2M chat) and unmute players in Sky2M chat, with the list of who's muted and banned; admins and owners can also switch mod features off or on for everyone, with a message players see. The Sky2M server checks your staff role on every action.
- Sky2M emblems can be pictures: emblems staff upload on the website are downloaded once (kept in `config/sky2m/emblems`) and drawn at text height wherever emblems show (chat, tab list, name tags, `/s2 cosmetics`), and the new Fish emblem (🐟) shows like the other symbols.
- Mining Commissions > Highlight Event (off by default): in the Dwarven Mines, outlines the goblins and golems of a Goblin Raid, and outlines and boxes the Raffle Tickets on the ground during a Raffle, only while that event is running. Both colours can be changed.
- Crystal Hollows Waypoints: Auto-Find From Nametags (off by default) marks King Yolkar, Odawa, Xalx, Corleone, the Key Guardian and the Jungle Temple as soon as their nametags load, and Share Finds In Party Chat (off by default) posts each place you find yourself once per lobby in party chat, where Sky2M turns it into a waypoint.
- New installs start from Sky2M's recommended settings and HUD layout (bundled defaults) instead of everything off at the top-left. Only when there's no Sky2M config yet: existing players, and players carrying settings over from SkyBalls, keep theirs.
- Boss Spawn Alert (Slayers > Boss Fight, on by default): "BOSS SPAWNED" with your boss and tier (e.g. "Tarantula Broodfather V") and a sound the moment the sidebar says "Slay the boss!" for your quest, so the spawn isn't missed while AFK, even when the boss is off-screen or out of range; your boss's nametag appearing triggers it if the sidebar doesn't. When the boss is off-screen the subtitle says where it is ("→ to your right, 23 m"). Pick the sound (Anvil, Bell, Pling, Level Up, Wither Spawn, Dragon Growl) and volume, and optionally repeat it every 2 seconds until the boss is on-screen (up to 10 seconds).
- Rival picker in `/s2 leaderboard`: above a board's standings, "Closest above you" lists the 1-3 players ranked just above you with their value and how far ahead they are, each with a one-click [Rival] button to make them your rival on that board ([Rival ✓] to undo). When you're not on the board it shows the bottom of the list as "Closest to beat". It shows fewer players, or hides, when the screen is small.
- Weekly Rival Recap (Misc > Collections, on by default): the first time you're on SkyBlock each week after the weekly boards reset (Monday 00:00 UTC), chat says who gained more last week on each board you have a rival on, e.g. "Wheat: you +1.2M vs Grimbly +900k — you won by 300k". Click a board's name for its standings. Sky2M keeps the latest weekly standings it sees for your rivals' boards (checked every 30 minutes on SkyBlock) in `config/sky2m/rival-weekly.json`; with no data for the week, nothing is said.
- Rival HUD (Misc > Collections > Rival HUD, off by default; move it in /s2 gui): while you farm, mine, forage, fish or gather a collection, shows that collection's Sky2M board against your rivals on it — your rank and amount, theirs, and how far ahead or behind you are. It follows what you're doing: the block you break (crops; ores, gemstones, Mithril, Hard Stone, Tungsten, Umber, Glacite and other mining blocks; logs), the crop your farming tool is for, the fishing item you last caught while fishing, or the collection the Collection Tracker sees you gather, so farming Wheat shows the Wheat board and switching to Cactus shows Cactus. Hidden when you have no rival on that board; the standings refresh every 5 minutes while it's showing.
- Rival Alerts (Misc > Collections, next to Rival HUD, on by default; needs the Rival HUD on): a title and a sound when a rival passes you, or you pass a rival, on the board the Rival HUD is showing — at most once a minute per rival and board.
- Settings codes (`/s2 config export`, `/s2 config import [code]`, or the Export/Import Settings Code buttons in General): copy all your Sky2M settings as one code to share, and load someone's code from the clipboard after an [Apply] click in chat. Your current settings are backed up to `config/sky2m/config-backups` first (the last 10 are kept); versions seen, warning mutes and your cloud-sync slot aren't shared and are kept as they are.
- Performance Warnings (General, on by default): when one Sky2M HUD or in-world renderer takes over 1 ms a frame for 15 seconds in a row, chat names it with its cost, an [Open settings] button and [Don't warn again]. Once per feature per session.
- Flag Kicked Players (Party Finder Stats, next to Played Before, on by default): when someone you kicked before joins your Party Finder group or your party, chat warns "⚠ Name — you kicked them 2× before (last: 3 days ago)" with your note on them and [Kick] and [History] buttons. Kicks from the [KICK] buttons and `/p kick` now count too, once Hypixel says the player was removed.
- Auto-Note Kicks (Party Finder Stats, off by default): the first time you kick someone who joined your Party Finder group, a note "Kicked from M7 on Oct 18, 2026" is saved on them, unless they already have one.
- Sack value history (Misc > Sacks Value > Value History, on by default; needs Sacks Value): your sacks' total value saved once a day per profile (the latest value of the day) in `config/sky2m/sack-value-history.json`, and drawn as a graph with `/s2 sacks history` or the Open Value Graph button. The Networth History graph has a button to switch between the two.
- `/s2 selftest`: checks that the item data, slayer drop lists and island graphs, item prices, the Sky2M server connection, location detection and the config loaded, with a pass/fail line and reason each, and a [Copy] button for bug reports (with your Sky2M and Minecraft versions).
- Error Reporter (General, on by default): when a Sky2M HUD, chat feature or in-world renderer hits an error, chat says "⚠ Sky2M: <feature> hit an error (…)" with [Report to staff], [Copy] and [Ignore]. Reporting asks first, then files a bug report (like `/s2 bugreport`, so staff can reply) with the error and stack trace, the `/s2 selftest` report, your Sky2M and Minecraft versions and recent game log errors. Once per error per session and at most one message every 2 minutes; `/s2 errors` lists this session's errors.
- HUD Overview (`/s2 huds`, or General > HUD Overview): every Sky2M HUD with whether it's on, its saved position and scale, and whether it's off-screen, with [Reset] (back to its default position and scale) and [Edit] (opens `/s2 gui`) per HUD, a search box and an Open /s2 gui button. Click a HUD's name for its settings. Searching a HUD's name in the settings finds HUD Overview. It sits in General > HUDs, a dropdown with an Edit HUDs (/s2 gui) button.
- T5 phase times (Slayers > Boss Fight > Slayer HUDs, off by default): for Tier 5 Tarantula and Tier 5 Revenant, the Boss Phase Display shows hits left while the nametag shows hits, the current phase's time, and each finished phase with the downtime between phases (while the boss's nametag is gone, e.g. Tarantula Broodfather to Conjoined Brood). T5 Phase Summary (off by default) says at the kill "T5 Tara: 41.2s (phase 1 18.1s · downtime 3.4s · phase 2 19.7s)". The Phase Timer HUD and its chat summary now list downtime too.
- Slayer RNG Meter Display (Slayers > Loot & Profit, off by default): a HUD for your quest's slayer with the selected RNG Meter drop, its progress ("Scythe Blade: 63.2% (XP / needed)") and about how many bosses are left. The drop and its needed XP are read from Maddox's RNG Meter menu (open it once), the progress from the "RNG Meter - … Stored XP" line after each boss, and it starts again from 0 when the drop comes. Saved per slayer in `config/sky2m/slayer-rng-meter.json`.
- Slayer profit trackers: a new "Slayer Pace" summary line (add it in the tracker's Summary Lines) with this session's bosses per hour and profit per boss, and your best session for that slayer (sessions with at least 5 bosses and 10 minutes active). Bests are saved in `config/sky2m/slayer-pace-bests.json`.
- Fairy Soul finder (Misc > Waypoints, Trackers & Sounds > Fairy Souls): outlines the Fairy Souls you haven't collected on your island using soul coordinates — the nearest ones you still need are highlighted, with distance labels, and they draw through walls. Clicking right on a soul marks it found (or not found again with another click) and so does Hypixel's pickup message; a HUD counts the island's souls ("Fairy Souls 45/81 — Hub") and the count is said in chat when you arrive. One set of found souls is saved for all profiles in `config/sky2m/fairy-souls.json`. `/s2 souls` lists every island, and `/s2 souls mark`, `unmark`, `markall`, `unmarkall` mark souls around you.
- Shopping list (/s2 shopping): keep what you still want to get — `/s2 shopping add <item> [amount]` (also `... bale 12` or `... ×24`), `/s2 shopping` shows the list in chat with a tick one, reset, and remove button per line, `/s2 shopping clear` empties it. With Auto Pickups on, what lands in your inventory goes into each entry's counter on its own and says when it's done. A HUD (Misc > Shopping List, move it in /s2 gui) shows what's still missing. Saved in `config/sky2m/shopping.json`.
- Rivals (`/s2 rival add <name> <board>`, `/s2 rival remove <name> [board]`, or click a player in `/s2 leaderboard`'s standings): a rival is set per board. On those boards they're highlighted in orange with how far ahead or behind you they are, and you're told in chat when one passes you.
- Title screen "S2" button: a small button beside Multiplayer (and the Hypixel button, when on) opens the Sky2M settings without joining a world; closing them goes back to the title screen.
- Leaderboard GUI: bare `/s2 leaderboard` opens a full-screen leaderboard laid out like `/s2 collections`. Collections, Slayer XP, Kill Times and Events tabs along the top, a search box, and category filters (Farming, Mining, Combat, Foraging, Fishing, Rift, Other) for collections. The boards are listed on the left with their item icons, and the picked board's standings are a Rank / Player / Value table on the right with your own row highlighted and your rank shown above it. Boards you've looked at open instantly the next time. `/s2 leaderboard <name>` and the other chat lookups still answer in chat as before.
- Profit trackers: click an item in the tracker (shown over your inventory or any menu) to change how many you have or remove it. The change applies to Session, Today and Total together and to today's `/s2 session`. In `/s2 session`, click a drop to edit or remove it for that day.
- Setup (`/s2 setup`): pick what you play (Dungeons, Slayers, Farming & Garden, Mining, Fishing, Foraging, Hunting, Diana & Mayors) and the areas you don't are switched off as a whole. Their settings are kept and come back when you turn the area on again, and each area has a Reset to Sky2M's defaults. The first time you join, a [Set up Sky2M] button is offered in chat.
- Performance (`/s2 perf`): which Sky2M HUDs, in-world renderers and chat listeners take the most time each frame, as time per frame and share of the frame, with calls per second and the slowest call. Updates every 5 seconds; click a HUD to find its settings.
- Weekly leaderboards: an All Time / This Week switch on `/s2 leaderboard`'s Collections and Slayer XP tabs shows what everyone gained since Monday (00:00 UTC), so newer players can compete too.
- Command aliases (`/s2 alias add <name> <command>`, `/s2 alias remove <name>`, `/s2 alias list`): your own shortcut commands, with anything typed after them added on (or put where `{args}` is). Built in: `/f1`-`/f7` and `/m1`-`/m7` join that Catacombs floor, `/e` the Entrance, and `/k1`-`/k5` that Kuudra tier (Basic, Hot, Burning, Fiery, Infernal); your own alias with the same name replaces them.
- Player notes (`/s2 note <player> <text>`, `/s2 notes`, `/s2 note remove <player>`): your own note on a player ("good M7 tank"), shown in chat when they join your party or Party Finder group, or talk in chat (at most once every 10 minutes per player).
- Party Finder history (Party Finder Stats > Played Before, on by default): when someone you've seen before joins your group, how many dungeon runs you played together (from Run History), how many finished, your best together, when you last played, and how often they joined your groups and you kicked them. `/s2 pfhistory` lists recent players; `/s2 pfhistory <name>` shows one, with your note.
- Keybinds (`/s2 keybinds`): every key Sky2M uses (its settings, its Controls and Command Keys macros) in one searchable table, with keys that something else also uses in red and what that is. Click a settings key to open it.
- Screenshot gallery (`/s2 screenshots`): your screenshots folder with previews, newest first. Pick one to upload it, copy or re-send its link in Sky2M chat (uploads are remembered), open the folder or the website's Screenshots page.
- `/s2 session`: a Copy button copies the day (or the open tracker) as text for Discord: total, profit per hour, playtime and each tracker with its top drops.
- Lobby Finder (`/s2 lobby`): the Sky2M players in your lobby (same Hypixel server), and who's elsewhere on your island in another lobby, each clickable to invite to your party. The Lobby Finder HUD (Sky2M Online > Friends & Who) keeps the list on screen. Only players who share their location with you show.
- Per-floor Party Finder requirements (`/s2 pfreq`): a table of F1-F7 and M1-M7 with their own slowest S+, minimum Catacombs level, secrets and magical power. With Per-Floor Requirements on (Party Finder Stats settings), auto kick uses the row for the floor you're queued for or in (the Party Finder menu also remembers Master Mode now); floors without their own use the usual requirements.
- `/s2 session` Days view: a chart of your daily profit over the last 30 days, with your best day in gold. Hover a bar for its date and profit, click it to open that day.
- Profit Goal (each profit tracker's Settings): a goal in millions for the period the tracker shows, with a progress line on the HUD and a title and chat message when you reach it.
- Shared inventories (`[inv]`) show what each item is worth in its tooltip and the whole inventory's value under it (Bazaar or lowest BIN, for the base item).
- Bug reports (`/s2 bugreport`) can attach game info: your Sky2M and Minecraft versions, where you are on SkyBlock and the latest warnings and errors from your game log (never chat, and without your user folder name). On by default for bug reports, with an Attach game info button to turn it off.
- Leap Menu: left-clicking with Spirit Leap or Infinileap in a dungeon opens the leap menu too, like right-clicking.
- Shared name tags (Misc > Visual > Own Name Tag): the line above your head is shared with other Sky2M users, who see it above you. Add your own Custom Text (up to 40 characters), and turn on Show Collection Leaderboard with a Collection ID to show that collection's amount and your placement.
- Settings search and category filters: use `/s2 settings [filter]` or `/s2 gui <filter>` to find settings quickly. The HUD editor now has All, Mining, Dungeons, Combat, Pets, Trackers and Other filters, so you can focus on the HUDs you want to arrange.
- Session Tracker (`/s2 session`): one section per day instead of one per game session, with a Total tab and a tab for every profit tracker (all six slayers, Farming, Fishing, Foraging, Mining and Mythological Ritual). The Days list shows each day's total; click a day for its tracker breakdown. Daily history records the built-in profit trackers in the background even when their HUDs are off, keeps the day across game restarts, and recalculates values using the latest prices.
- Slayer Boss Profit: see the profit or loss after a slayer boss, with a breakdown of drops, their values, quest cost and net result, plus a HUD summary.
- Command Autofill improvements: more helpful in-game suggestions for supported Bazaar and auction/item commands, with normalized matching for spaces, underscores and hyphens.
- Permanent stat leaderboards: `/s2 leaderboard collection` browses collection rankings, `/s2 leaderboard collection <item>` shows a collection's top players, and `/s2 leaderboard slayer xp <boss>` shows slayer XP standings. Existing event leaderboards and slayer kill-time PB boards remain available.

### Changed
- `/pv`: the Weight tab is now a Fishing tab. Overview has the Fishing skill, items fished (normal, treasure, large treasure, trophy fish), sea creatures killed Trophy Fish (hunter rank, total caught and each fish's best tier, hover for every tier) and Trophy Frogs (each frog's best tier, hover for every tier), each drawn with Hypixel's own item for that tier. Gear shows the fishing rods, fishing armour and fishing equipment found in their inventory, ender chest, backpacks, wardrobe and vault. Bestiary shows the fishing bestiary (Water, Lava, Spooky Festival, Fishing Festival, Winter, Backwater Bayou) with tiers and kills.
- While the storage overlay is open, other Sky2M HUDs and in-menu displays (Profit Trackers, Hunting, the Zealot counter, skill displays, the visitor shopping list and the HUDs behind the screen) are hidden and ignore clicks, so they no longer cover the pages. The Storage Value box still shows.
- Storage Value Breakdown can be moved: drag "Storage Value" in /s2 gui (and resize it there). It used to sit right of the menu, which with the storage overlay on covered the second column of pages.
- `/s2 whatsnew` has Features, Changes and Fixes tabs (with how many of each) instead of one long scrolling list. Removed features are listed under Changes.
- `/s2 session` now looks like the `/s2` settings, `/s2 leaderboard` and `/s2 collections`: a header bar, a toolbar with Day / All Days, the day arrows, Copy and Delete, the tracker tabs shown like the settings' categories (wrapping onto a second row on narrow screens), and the day, the 30-day chart and the day list in sunken boxes with the settings' scroll bars. The drop editor it opens (also used by the profit tracker HUD) uses the same panel, field and buttons. Everything clicks and works as before.
- Dungeon sim: the sidebar no longer starts with a personal testing sim line or ends with a Discord invite, and the tab list's header says "Dungeon Sim" with no Discord link (it still says it's a local practice world, not Hypixel).
- `/s2 leaderboard` and `/s2 collections` now look like the `/s2` settings: the same dark panels, header bar, purple headings, sunken lists with the settings' scroll bars, search field and buttons, and tabs, filters and boards shown like the settings' categories (the selected one aqua and underlined). Every click, tooltip and right-click works as before.
- Name tag above your head: the leaderboard now has its own line at the top, then networth and skill average, then your name. Pick the board by right-clicking it in `/s2 leaderboard` (collections, slayer XP or kill times; right-click again to stop; the board shows an aqua ⬆ in the list) instead of typing a Collection ID, which is gone from the settings. The line is gold, silver or bronze when you're #1-#3, aqua otherwise. Other Sky2M players' tags show the same two lines.
- What's New is no longer shown on a fresh install's first run, only after an update; the setting is now called Show What's New on Update. The last version you ran is kept in `config/sky2m/last-version.txt`, so importing settings can't hide or repeat it.
- `/s2 gui` position editor: the category and Done buttons sit together in a row at the top centre (wrapping onto more rows in a narrow window), with the title and help text under them. Clicks on a button always go to the button, even over a HUD.
- Rivals are per leaderboard: pick a rival on one board or several (e.g. Wheat and Cactus) with `/s2 rival add <name> <board>` (Tab completes the boards; `all` for every board) or by clicking them in `/s2 leaderboard` on the board that's open. The orange highlight, the ahead/behind numbers and the "passed you" messages only apply on those boards, and boards you have a rival on are orange in the list. `/s2 rival remove <name> [board]` drops one board or all of them, and `/s2 rival list` shows each rival's boards. In the standings, hovering a player shows which boards they're your rival on, and right-click removes them from every board. Rivals saved before stay rivals on all boards (the old file is kept as `rivals-v1.json`); clicking one on a board makes them your rival on just that board.
- Screenshots uploaded with the Sky2M host (the default) appear on shadowisabot.com/screenshots with your name and head. The mod gets a one-time token from your logged-in Sky2M connection first (waiting up to 6 seconds) and sends it with the upload, so the website knows it's yours.
- What's New (after an update, or `/s2 whatsnew`) also lists the changes and fixes since your last version under the new features, and is offered when an update only has fixes.
- `/s2 session`'s breakdown of the previous day is also shown when you play through midnight, not only when you start the game on a new day.
- `[item]` and `[inv]` in Hypixel chat show the real item: its reforge, recomb rarity, enchants, stars and skull, as if hovering over it (the sharer's Sky2M stores it on the Sky2M server; without the server it falls back to the plain item as before). Clicking an `[inv]` opens the full inventory with every item's real tooltip, and the rest of a message with an item keeps its colours.
- `/ahs <item>` and `/bzs <item>` (for example `/ahs grand`) search for it straight away instead of opening the search box; on their own they still open it.
- Command Autofill for `/bz`: suggestions are the items' Bazaar names (`enchanted diamond`), with a hyphen only where the name has one, instead of product IDs. IDs still match while typing.
- Party Finder Stats: the floor PBs follow the floor of the group you join or create in the Party Finder (F5/M5 when queued for M5), not F7/M7, and stats show sooner by asking both profile sources at once and taking the first answer.
- `/pv` loads other players faster: when SkyBlockPV is slow, Sky2M's proxy is asked after 2.5 seconds (was 5) and whichever answers first is shown, instead of waiting for SkyBlockPV to finish. SkyBlockPV's fuller data still replaces it for your next look. The networth history keeps using SkyBlockPV first.
- Chat Tabs are drawn under the command suggestions, and clicks go to the suggestions while you type a command.
- Zealot Tracker now prefers Hypixel's TAB-list pity counter for “Since last eye” when it is available, keeping the counter aligned with Hypixel's value even when local entity tracking misses kills.
- Updated Zealot Tracker's eye-drop kill count handling so a Summoning Eye drop does not incorrectly reset the cumulative total-kills counter.
- Improved Party Finder Stats and related party commands, including the player-stat display and kick-list handling.
- Refined profit/session tracker presentation and tracking so session data is retained and displayed more consistently.

### Fixed
- Items drawn with Hypixel's resource-pack textures (trophy fish and others) in the item list and `/pv` stayed plain paper for the rest of the session if they were first drawn before Hypixel's pack loaded. They now pick up the texture once the pack is there.
- Dungeon Sim: `/simitem`, `/item`, `/map` and the other sim-only commands said "Unknown command" inside the sim when another mod gave the singleplayer world server details (seen with the 26.2 modpack). The sim now only checks that the world is your own singleplayer one.
- Storage overlay: pages no longer go blank so that every Ender Chest page and backpack has to be opened again. A page that opened before Hypixel sent its items was saved as empty over the saved copy; an empty page now only replaces saved items once it stays empty for 2 seconds. The save file is also written safely (a backup is kept and used if the file is ever cut off), and one broken page no longer stops the rest from loading.
- Slayer Boss Profit: the quest cost is now taken out of the profit in chat and on the HUD when the boss dies quickly or the next quest starts straight away. The fee measured a few seconds after the spawn used to be missed, so the cost showed "unknown" and counted as 0; the chat line now waits up to 5 seconds for it.
- Dungeon sim: doorways between rooms keep the room's own top trim (upside-down stairs, iron bars, slabs over the opening) instead of being cut into bare 3x4 holes.
- Dungeon sim: generated floors no longer cut a second door into a puzzle, trap, Blood, Entrance, miniboss or rare room, never carve a door that leads into a wall, and pick the thinnest wall when they must carve one.
- Dungeon sim: Quiz and Three Weirdos no longer spawn on the same floor, which left the second of them without a question.
- Dungeon sim: generating a floor the settings can't fit no longer freezes the game for about 2 seconds; it keeps the best floor found within 0.4 s.
- Dungeon sim: doorways are measured at y 69 only (Hypixel's fixed doorway floor) with a wall-frame check, instead of searching y 64..86 and mis-matching stairwells and terracotta panels.
- Dungeon sim: L rooms now use the room database's core hash per tile to find the missing quarter (replacing the old "emptiest tile" guess that misidentified Lava Ravine and Market).
- Dungeon sim: Mage room data replaced with a 15 Oct recapture - `assets/sky2m/sim/rooms/Mage.json`.
- Dungeon sim: the room picker's click test now checks the horizontal position too, so clicks outside the panel no longer load a room.
- Dungeon sim: run state no longer leaks into the next session - `SimRun` resets on every world load, so an armed countdown or running timer from a previous sim can't carry over.
- Dungeon sim: unloaded chunks no longer read as loaded air - door, wither door, crypt and prince scans now check whether a chunk is really loaded instead of trusting `hasChunk` (which always returns true on 26.2).
- Enchanted books dropped in the profit trackers and `/s2 session` show their book icon instead of a barrier (their "ENCHANTMENT_X_1" price id is looked up as the repo's "X;1", else drawn as an enchanted book named after the enchant).
- Tab list emblems: compact tab printed an emblem's exact colour as text ("<#55CCFF>") and drew the emblem uncoloured. In the tab list emblems and symbols now use the nearest of Minecraft's 16 colours (chat and name tags keep the exact one).
- Fix players with a Sky2M emblem or supporter symbol losing their head in compact tab list: in the tab list the symbols now go after the name instead of in front of it.
- Custom Scoreboard's Sowdust line no longer jumps around while farming: Hypixel shortens it to "30.1M (+798)" while you gain sowdust, which was read as 30.1 with huge fake changes. It now keeps the exact amount (from the tab list when shown, else the last exact one) with Hypixel's gain beside it.
- Sweep Display no longer errors in `/s2 gui` before the tab list has shown your sweep (it says "Sweep: ?").
- Slayer cost "unknown" with instant restarts: Hypixel can take the spawn fee when the boss spawns rather than at "SLAYER QUEST STARTED!", so the purse is checked 3 seconds after the quest start and, if no fee showed, again 3 seconds after "SLAYER BOSS! ... spawned!". The per-kill "Profit" line uses the cost of the quest the boss belonged to, even when the next quest started in the same moment.
- Slayer cost "unknown": the purse is now also read from the sidebar's team lines, so it's found when a scoreboard mod (custom scoreboard) takes the sidebar over, and lines starting with Hypixel's padding symbols still count. This also fixes mob kill coins in the slayer trackers and other features that read the purse or scoreboard values. A spawn fee Hypixel takes from your bank ("Took 100k coins from your bank...") now counts too, not only auto-slayer's: within 10 seconds of the quest starting. Each quest logs how its cost was worked out ("[Sky2M] Slayer quest cost: ...").
- A Sky2M feature that keeps failing (e.g. a HUD erroring every frame) no longer writes a log line every time: the first error is logged with its full stack trace, then only a count once a minute. A custom HUD that errors no longer shifts the HUDs drawn after it, and one that errors in `/s2 gui` no longer breaks the editor.
- Slayer Boss Profit (the "T5 Tara Profit" chat line and HUD) now agrees with the slayer profit trackers: only that boss's own slayer drops count (nothing until the drop lists load, shown as "Drop list not loaded" in the hover), items moved in or out of a Sack menu don't count, and the quest cost is what you actually paid or auto-slayer's bank charge ("unknown" when neither was seen) instead of a guessed standard price.
- Hit Colour with Only Entities You Hit: mobs hit by right-click weapons (Soul Whip, Flaming Flay...) now get the colour too. Those hit at range without an attack, so they kept the red flash; a mob hurt in front of you (within 20 blocks) in the 3 seconds after you right-click now counts as your hit.
- Slayer profit trackers now work: each counts while you have its slayer's quest and are in one of that slayer's areas (areas, e.g. Spider Mound, Arachne's Burrow, Burning Desert for Tarantula), and only that slayer's own drops (list), not other slayers' or mob items. Mob kill coins skip gains just after closing a menu (sales), the spawn cost is what you actually paid (Aatrox's discount included), auto-slayer's bank charge counts as the spawn cost, and a boss counts for every "SLAYER QUEST COMPLETE!" wherever you are. Items moved in or out of a Sack menu don't count.
- Rare drops: item names ending in brackets keep them (no more "Enchanted Book (Flash I"), so their price is found.
- Big Drop Animation: drops with no known price no longer say "is worth 0 coins!" when the threshold is 0.
- RNG Drop Totem Animation: dyes now play it.
- Rare drop settings: the Big Drop Animation's threshold and the RNG Drop Totem Animation are explained as separate options.
- Config migration: two settings ("What's New" acknowledged and the mouse lock) are migrated again; a stray condition above them skipped them unless an unrelated key also existed.
- Carry Trackers: a bad answer from the Elite leaderboards no longer disables the tracker and Elite ranks until the game restarts (the request retries after a minute).
- Diana rare mobs: cocooning your mob no longer tells the party "Defeated a <mob>!" a moment before the right "Cocooned a <mob>!".
- Hunting: invisibug highlights no longer keep showing for a moment after you leave Galatea or SkyBlock.
- Item Cooldowns: the ready sound no longer plays for timers that run out after you switch the feature off.
- Server Info: the PING line falls back to your tab-list ping like the rest of the HUD, instead of showing "--" after game start.
- `/s2 who`: the invisible "+Friend" button spot disappears for players whose account Sky2M can't see (or yourself).
- Scatha tracker: leaving the Crystal Hollows clears the "waiting for the burrow pet" state, so a later unrelated drop can't be credited to the old burrow.
- `/s2 leaderboard`: collection and slayer XP boards no longer say "the Sky2M server hasn't answered yet" when it had (fixed on the Sky2M server).
- `/s2 leaderboard`: only Hypixel's real collections are listed, with their proper names (Sunflower, Raw Cod, Spruce Log...). Duplicates such as Double Plant 1/4/5 and Red Rose 1/2 are gone (fixed on the Sky2M server).
- Collection icons in `/s2 leaderboard` and `/s2 collections`: Raw Salmon, Pufferfish, Tropical Fish, Cocoa Beans, Red Sand and the Spruce, Birch, Jungle and Dark Oak Log collections show their item instead of nothing (their old variant ids aren't SkyBlock items, so the vanilla item is used).
- Slayer kill times: Atoned Horror and Conjoined Brood are no longer separate boards. They're Tier 5 Revenant and Tarantula, so they count as Revenant Horror V and Tarantula Broodfather V (your saved times are merged, keeping the faster one), and `/s2 leaderboard` only lists the six slayer bosses.
- Farming RNG drop HUD: drops other players paste in chat ("Guild > Name: RARE CROP! Crystalized Moonlight") no longer show as yours; only Hypixel's own drop messages count.
- Fishing Profit (and every other profit tracker and `/s2 session`) no longer counts bait such as Spooky Bait or Glowy Chum Bait: taking bait out of your sacks or bait bag isn't profit. Bait already counted is removed from saved totals and past days.
- Bug reports, suggestions and feedback (`/s2 bugreport`, `/s2 suggest`, `/s2 feedback`) are sent again: the report's type overwrote the packet's own type, so the Sky2M server didn't recognise the report.
- `[inv]` showed the wrong owner (`[b2m3sbf's Inventory]` instead of `[2m3s's Inventory]`): colour codes are removed before reading the sender's name, which is checked against the tab list and, with the Sky2M server, taken from the sharer's login.
- Copy RNG Drops and the rare drop features only react to your own drops, not other players' drops announced in the Dungeon Hub: a line with another player's rank and name, "Name has obtained/found...", or the name of someone in your lobby is skipped.
- Copy Garden Drops now really controls crops: rare crops and other Garden drops are copied only when it's on. Copy Rare Drops and Copy RNG Drops used to copy them regardless.
- Slayer PBs: Tarantula personal bests are cleared once (on this update and on the Sky2M leaderboard), since times saved before the phase fix could be a single phase (a 3.1s "PB").
- Leaderboard GUI: collections and slayer XP lists load again. The Sky2M server now answers the mod's board-list request (it used to reply "Choose collection or slayer."), so the grouping under Farming/Mining/Combat/Foraging/Fishing works in the GUI and the `/s2 leaderboard collection` and `/s2 leaderboard slayer xp` chat browsing shows the boards again, without that confusing reply. The GUI also no longer sits on a permanent Loading when the server is slow: event boards, slayer kill times, the timeout note and Refresh keep working while the collection list is unavailable.
- Leaderboard GUI: when a standings answer doesn't come, the screen quietly asks the server again twice before falling back to the "hasn't answered" note, and the server now says so in its log when it receives and answers a stat leaderboard request. `/s2 lbdebug status` also shows what the GUI has actually received (board list, a collection/slayer standings answer and event standings, each with age).
- Slayer timers/PBs: a missing boss nametag no longer counts as a kill. Phase summaries finish on Hypixel's confirmed boss-slain/cocoon message, and kill PB timing uses an observed 0-health line or the confirmed kill message. This prevents Tarantula's Conjoined Brood transition from recording a tiny false phase/PB; phase state resets when a new slayer quest starts or fails.
- Copy RNG Drops: rare crops and other Garden drops are no longer copied by the RNG-only toggle; use Copy Garden Drops for those.
- Item Pickup Log: sack entries use repository-matched item IDs for better icons and no longer have the `[Sack]` name prefix. Inventory changes are ignored while container menus are open, preventing false pickup/drop entries from menus such as the Experimentation Table.
- Bazaar Notifications: fully filled (100%) orders are removed from the outbid watcher instead of continuing to trigger outdated alerts.
- Hit Colour: fixed the backwards opacity scale: 0 now shows no flash and 100 the full colour.
- Sacks Value: stopped guessing Bazaar item IDs from unmatched sack names. A guessed ID could point to a different product and apply its price to the wrong item, inflating the total. Unknown items are now skipped rather than assigned a potentially unrelated price.
- Improved category filtering in the HUD editor and settings navigation to make enabled HUDs easier to find and manage.
- Enchanted Book Labels now show each single-enchantment book's numeric level in the bottom corner as well as its abbreviated name at the top.
- Item Protection now blocks protected items from clicks in identifiable NPC sell/shop/trade menus, in addition to blocking drops.
- Improved command suggestion handling for supported Hypixel commands to avoid replacing or suggesting the wrong argument text.

## 1.0.1 — 2026-10-12

### Added
- Crop Fever Effects (Farming > Garden > Crop Fever Effects): when you catch the CROP FEVER, a fanfare and a jackpot sound, a looping note block tune, the screen cycling through colours (six speeds) and coins raining down, until it's cured. /s2 cropfever start and stop to try them.
- Item List (Misc > Inventory & Storage > Item List): every SkyBlock item, attribute, enchantment, mob, NPC, pet, potion and rune in a panel beside your inventory and SkyBlock menus. Search it (@pets wolf, a | b, a & b, #ID), filter it by type, and type sums in the search bar (2.5m*3, bz(ENCHANTED_DIAMOND)*64). Click an item, or press R over any item, for its recipes (crafting, Forge, Kat upgrades, NPC shops, mob drops); U for what uses it, Backspace to go back; right-click for its wiki page. F adds items and recipes to the Favourites panel on the other side, and Ctrl and click pins a favourite recipe at the top. Ctrl+O hides it. It moves its items out of the way of other panels and potion effects. Prices show in the items' tooltips. Off by default; the items come from an online item repo (about 22 MB, downloaded once).
- Custom Scoreboard (Misc > HUDs > Custom Scoreboard), like j10a1n15's Custom Scoreboard: your own sidebar, set up in its own editor with a live preview (the Open Editor button, or /s2 scoreboard). Pick which lines show and their order (title, lobby, date, time, island, area, purse, bank, motes, bits, copper, gems, powder, pet, party, objective, slayer and more), and an Events list in its own order that shows what's going on (a dungeon run, Kuudra, the Garden, contests, the Mining events, the tab list's event and more, with anything unknown kept under Other). Placed like the mod: right and centred by default, growing from there as lines come and go, or anywhere you drag it in /s2 gui. Number changes like "(+12,000)", five number layouts, your own colour and name for each number line (Purse, Bank, Bits...), short or long numbers, a rounded background with a four-colour border, a minimum size and margin, your own picture or GIF from config/sky2m/scoreboard, your own title and footer, and lines you can hover and click with chat open. Hypixel's sidebar is hidden while it's on.
- Ability Timers (Misc > Items & Tooltips > Ability Timers): up to five countdowns you name and time yourself, each started by its own key when you use the ability, in a HUD.
- Rag Axe (Dungeons > Timers and Alerts > Rag Axe): spots your Ragnarock Axe casts and times the channel, the Strength buff and the cooldown (less Mage's reduction), with alerts, the Strength you got, and "rag now" prompts before the moments of F5/M5 Livid, F7/M7 Storm and Necron, and M7's Wither King and dragon spawns.
- Custom Mage Beam (Dungeons > Custom Mage Beam): each Mage beam drawn as one clean beam in your colour and width, with the firework particles hidden.
- Terminal Timers (Dungeons > Timers and Alerts > Terminal Timers): in F7/M7 P3 every terminal, device and lever line gets its section and phase time, the section times and total are posted when the core opens, your own solve time for each terminal, and a HUD.
- Run History (Dungeons > Timers and Alerts > Run History): every dungeon run saved (floor, time, splits, P3 terminal times, score, secrets, crypts, deaths, class and party), a summary in chat, personal best announcements, and /s2 runs to look back through them by floor.
- Termism (/s2 termism): practise F7/M7 terminals on fake ones laid out like the real menus (every kind, Melody too), with a timer, your best time for each, and a solution you can turn on to learn them.
- Best Friends (Sky2M Online > Best Friends): how long you've partied with each player and how many dungeon runs you finished together on each floor, in the new Party Time tab of /s2 friends (or /s2 bestfriends).
- Party Dungeon Data (Dungeons > Party Dungeon Data): teammates running Sky2M share what they know about the run through the Sky2M server (the Mimic and Prince dead, blood, secrets, crypts, deaths, P3 terminals, room secrets, M7 dragons, Melody), so the score calculator counts a Mimic or Prince killed out of your sight. Off by default, with a HUD. Also one-time warnings when another mod does the same job as a Sky2M feature you have on.
- Team Melody (Dungeons > Team Melody): during F7/M7 P3, each teammate's Melody progress from their Sky2M, the Cross-Mod Bridge or other users' "Melody 2/4" party messages; optionally send yours the same way.
- Cross-Mod Bridge (Dungeons > Cross-Mod Bridge): talks to other dungeon mods' party sockets and its own so dungeon data (Melody, map rooms, wither and blood doors, Mimic, Prince, M7 dragon spawns and deaths, room secrets) flows both ways between Sky2M users and theirs. Each one is off by default, Hypixel only, never used when you have that mod installed, and only ever as your own account. /s2 bridge shows how they're doing.
- Dungeon Sim (Dungeons > Dungeon Sim, /s2 sim, or an optional title screen button): practise dungeons in a singleplayer world of your own. Load any of the 135 rooms or generate a whole floor, with secrets, keys and doors, mobs, the Mimic, all ten puzzles, a /start run timer, the sidebar and score, classes and your loadout, room-by-room cycling with filters, and its own map. Everything in it stays inside the Sim's world. The cheat-build parts (auto-clear, auto routes and the Fairy Door path) aren't in it.
- Profile Viewer: /s2 pv <player> (and /pv if you turn it on) opens anyone's SkyBlock profile, laid out: skills and stats, Dungeons, Slayers, every inventory (with the new wardrobe), Pets, Collections, Mining and Foraging (HOTM, powder, crystals, forge, Glacite, HOTF), Bestiary, Crimson Isle, Museum, Rift, Farming and Garden, Networth (valued with Estimated Item Value), Senither and Lily Weight, and Misc. The pages after Pets are new.
- Terminal Progress (Dungeons > Floor 7 > Terminal Progress): during F7/M7 P3, a HUD with the section you're on and who did each terminal, lever and device ("Name 3/7"), and an optional title each time. The HUD is on by default.
- Area Waypoints (/s2w or /s2 wp, Misc > Waypoints, Trackers & Sounds): waypoints that only show in one dungeon boss phase (F1-F5 bosses, each F6 and F7 phase), Kuudra tier or island, as a box (In: between two corners) or a circle (At: one block and a radius) with a label. Visual ones are only drawn; Proximity ones run a command when you walk in, Click ones when you click a block inside. A manager to search areas, switch, edit and delete waypoints, an Add/Edit form with a colour picker, and import/export.
- Ordered Waypoints (/sho, Mining > Ordered Waypoints): load a route from your clipboard and its waypoints show one after another as you reach them, with skip, skipto, unskip, add, delete, save, erase, export and setup mode, and Mineshaft routes that load themselves.
- Bonus score messages (Dungeons > Score > Bonus Score Messages): "Mimic dead!", "Prince dead!" and "Bat dead!" in party chat once a run (not if a teammate already said it), Kill Titles when the Mimic, a Prince or a bonus bat dies, and the crypts reminder once the score reaches a threshold.
- Death Tracker (Dungeons > Death Tracker): who died, what killed them and the score it cost, in a HUD and chat, with deaths counted across runs (/s2 deaths).
- Archer & Tank Counters (Dungeons): arrows you've shot and damage you've taken this run, in HUDs and a summary after the run.
- Key & Door Alerts (Dungeons): a title when a Wither or Blood Key is picked up and by whom, who opened each door and how long after the key, and a key holder HUD.
- M7 Dragon Arrows and Splits (Dungeons > Floor 7): arrows around your crosshair pointing at each spawning dragon with its countdown, and how long each dragon took to kill, with your best per colour.
- Catacombs Calculator (/s2 catacalc [level] [floor or XP]): how many runs until a Catacombs level, using the XP your last run of that floor gave.
- Duplicate Class Warning (Dungeons): parties in the Party Finder that already have your class are marked red, and you're warned when someone joins with a class that's taken.
- Scatha Tracker (Mining): worm and Scatha spawns, worms since your last Scatha, your Scatha rate, Scatha pets by rarity and the spawn cooldown, with spawn alerts.
- Slayer Phase Timer (Slayers > Boss Fight > Phase Timer): how long each hit phase and damage phase of your boss took.
- Voidgloom Laser Warning and Timer (Slayers > Enderman).
- Mayor & Election (Mayors > Mayor & Election, /s2 mayor): the mayor and minister with their perks and who's winning the election, in a HUD and chat.
- Damage Numbers (Combat): short damage numbers (1.2M) keeping their colours, hiding them, and a HUD adding up the damage around you.
- Low Health & Mana (Combat): a warning when either drops below a percentage.
- Carry Tracker (/s2 carry): who you're carrying, how many are done (dungeon runs and slayer bosses count themselves) and what they owe, in a HUD.
- Networth History (/s2 networth): your networth saved every few hours and drawn as a graph.
- Auction Price Guard (Misc > Inventory & Storage): stops a click that would list an item far below its lowest BIN or buy one far above it, until you click again.
- Item Quality (Misc > Items & Tooltips): dungeon items' quality and floor on the slot and in the tooltip.
- Chat Filters (Chat): hide lobby joins, ads, Watchdog lines, warping lines, Mystery Boxes, ability spam and your own filters.
- Clickable Names (Chat): click a player's name on their message to open their profile.
- Chat Tabs, Search & Timestamps (Chat): All, Party, Guild and Private tabs, searching your chat (Ctrl+F), and the time on each message.
- Custom Sounds (Misc): your own sounds for leaping, teleporting, dying and kills.
- Swing In Place (Misc > Visual > Held Item > Settings): your first-person item still swings, but doesn't slide across half the screen while it does, like other mods with every swing setting at 0. Only how it looks.
- Sky2M Achievements: achievements for dungeon runs, S+ runs, slayer bosses, Scathas, carries, dragons, kills, deaths, networth, time played and more. /s2 achievements now opens one screen for all achievements, with Overview (your stats and progress), Dungeons, Slayers, Mining, Combat, Diana and Sky2M tabs.
- Hunting (new category): the Shard Tracker (track the hovered shard with a key in your Hunting Box, see how many you have and need to max it, import shard recipes with /s2 importskyshards), the Hunting Profit Tracker (shards caught, their value, profit per hour), the Lasso and Fusion displays, Fusion Keybinds, Prevent Huntrap Misclick and the Shulker Finder (a route to the nearest Hideonleaf or Hideonsun spot). Galatea Mob Highlights for Birries, Hideonleaf, Hideonsun and Invisibugs. Safari: biome names in the centre, the Hideyho Finder (a route past every spot he can hide), hiding thrown and dropped Critter Capsules, and a Shard Checklist of the shards you've caught this run.
- Own Name Tag (Misc > Visual > Own Name Tag): see your own name tag in third person (F5), with an optional "NW 37.47B   Skill Avg 52.4" line above it.
- Sacks Value (Misc > HUDs > Sacks Value): what everything in your sacks is worth and how many items they hold, as a range from insta-sell to sell offer. Bazaar insta-sells are taken off by themselves, so you don't have to reopen your sacks. /s2 resetsacks forgets them.
- Server Info Display icons (Misc > HUDs > Server Info Display > Show Icons, on by default): small pixel icons before ping, TPS, the time and FPS.
- Chest Spending History (Dungeons > Chest Profit > Spending History, on by default): every reward chest you open is saved with its cost (coins, key, Kismet reroll), contents and profit. /s2 chesthistory opens it, filtered by floor, chest and where you opened it, with totals per floor and chest; /s2 chesthistory chat gives a summary in chat.
- Gemstone Tracker (Mining > Gemstone Tracker): gemstones mined per type as Flawed (or per tier) with their value and rate, pristine procs, and Glossy Gemstones from the Mining Fiesta. /s2 resetgemstones resets it.
- Drill Fuel HUD (Mining): your drill's fuel as an amount, a percentage or both, coloured by how much is left, with an optional low fuel warning.
- Hit Colour (Misc > Visual > Hit Colour): the colour and strength of the flash a mob or player gets when hit, for players, mobs or only the ones you hit.
- Warn About Key Conflicts (General, on by default): says in chat when two features use the same key (Sky2M settings, your Controls and other mods' keys, Command Keys macros). Keys that only work in one menu don't count against keys used in the world. /s2 keyconflicts lists them.
- Boss Phases (Dungeons > Boss Phases): every F1-F7 and M1-M7 boss phase timed on a HUD with your record next to each and the whole fight, "new record" messages, Livid, Storm and Goldor attack timers, and an optional title, sound or party message when the phase changes. Slayer bosses can alert when they switch between hit and damage phases. /s2 resetbossrecords clears the records.
- Sign Autofill (Misc > Inventory & Storage > Sign Autofill): Bazaar buy order and sell offer prices come filled in (top order +0.1, best offer -0.1), custom amounts remember your last one, and Create BIN Auction suggests the lowest BIN minus 1 coin, 1% or 5%. It's selected, so Done uses it and typing replaces it; nothing is sent for you.
- Command Autofill (Chat > Command Autofill): /bz and /bazaar suggest every Bazaar item (enchanted_diamond, enchanted_diamond_block...), /ahs suggests item names and /viewrecipe item ids, with Tab like normal command suggestions.
- Spam Filters (Chat > Spam Filters): 32 kinds of spam (lobby, warping, kill combos, Bazaar and AH, powder mining chests, winter gifts, fire sales and more), each shown, hidden or moved to the Side Chat.
- Side Chat (Chat > Side Chat): a second chat window for messages you move out of the main chat, Pristine procs by default. It fades like chat, scrolls with the mouse wheel while chat is open, and its messages can be hovered and clicked. Move it in /s2 gui.
- Keep Chat Scroll Position (Chat, on by default): scrolled up in chat, new messages, the compactor, tabs and search no longer move what you're reading; it goes back down when you scroll down, send a message or close chat.
- Toggle Sprint HUD Text (Misc > Toggle Sprint): write your own text for the toggle sprint HUD, with & colours and {key}.
- Report Threads: bug reports, suggestions and feedback are now conversations. /s2 reports shows yours (and, for admins, everyone's, with filters); open one to read and reply. Admins can mark a report read, answered or closed, or delete it. When someone replies you get "<name> Has Responded To Your Bug Report: ..." in chat straight away, or the next time you join if you were offline; click it to open the thread. Admins are the owner and any staff ticked as a reports admin in the website's Staff section. Needs the updated Sky2M server; until then reports are sent the old way.

### Changed
- The profile viewer has a new look: a rounded dark panel with a blue accent, tab tiles, the main page's stats as cards, roomier skill bars (overflow levels in purple), and real icons for pets and every sack item (from item data).
- The profile viewer shows overflow levels past Hypixel's max: skills, Catacombs and classes, the garden level and crop milestones (Misc > Profile Viewer > Overflow Levels, on by default; off shows Hypixel's max for everything). Skill Average still uses the capped levels.
- Networth (the profile viewer's Networth page and /s2 networth) is now worked out with the standard community networth method and prices, so it matches the bots and sites that use it (it was billions low on big profiles). Profiles now load from SkyBlockPV's backend first, which is up to date, and /s2 networth includes the museum.
- The Cross-Mod Bridge (Dungeons > Cross-Mod Bridge) is on by default, with its sockets for other mods, and is turned on once for existing settings too.
- Discord Rich Presence works with nothing to set up: Sky2M has its own Discord application built in, so the Discord App ID setting is gone.
- Faster and smaller: the jar is about 8 MB smaller (oversized chat emojis are shrunk to their real size, unused files removed), prices and the item list are downloaded once and shared instead of up to seven times, and the Commission HUD, active pet highlight, RNG HUD, Item Pickup Log and chat image previews do much less work each frame. Chat image previews are kept smaller and the oldest ones are let go. Dungeon rooms load when you first go to the Dungeon Hub or a dungeon instead of at startup.
- /pv opens much faster: the name lookup and the login run at the same time, names are remembered (players in your lobby need no lookup), the backup server is tried after 5 seconds instead of 20, your skin and name show while the rest loads, and networth is worked out in the background. Opening the Networth page no longer freezes the game.
- Item List recipes (R and U) show on their own background instead of over the inventory, and only SkyBlock recipes: plain Minecraft crafting recipes are gone, while drops, Forge, Kat, NPC shops and uses in SkyBlock recipes stay.
- The Runecrafting tab and its Valuable Rune Alert are removed.
- Code clean-up: unused code and imports removed and the dead cheat-build switches in the Dungeon Sim taken out, with nothing changing in game.

### Fixed
- Bazaar & AH Search (Misc > Inventory & Storage) never opened: it looked for the wrong line on Hypixel's search sign. It's now a search overlay: searches longer than 15 letters work, your last search is filled in, enchantments and pets are suggested, the Auction House has Max Pet Level and dungeon star buttons, last searches can be removed, and /ahs and /bzs open it too.
- Profit Trackers: supercrafting (or crafting) with items you'd tracked counted what you made as new profit on top, without taking off what it used up. Crafted items now take the place of the items they were made from, whether those came from your sacks or your inventory, and crafting with items from before you started tracking adds nothing.
- Logging in to the Sky2M server could count as successful when the server never answered: it now counts as failed after 10 seconds and the next try logs in again normally.
- After the connection to the Sky2M server dropped, the friends list, who's online, the party finder and your cosmetics kept showing old data until it reconnected. They now show offline and ask again once it's back.

## 1.0 — 2026-10-10

The first Sky2M release: SkyBalls is now Sky2M. Commands are /s2 and /s2m (/sb and /skyballs are gone), chat messages start with [S2M], and your SkyBalls settings, keybinds and data are copied over the first time you start it. Remove the old SkyBalls jar from your mods folder.

### Added
- Terminal Solver Enabled (Dungeons > F7/M7 > Terminals and Devices, on by default): switch the terminal solver off, so terminals look and click like normal.
- SkyBlock Only (General): one switch that pauses every Sky2M feature outside SkyBlock (the lobby, other games and servers). Singleplayer still works, and there's a few seconds' grace while switching servers so nothing flickers.
- Custom Crosshair (Misc > Visual > Custom Crosshair): design your own crosshair (cross, T, X, dot, circle, cross and circle, or a picture), every size, colour (chroma too), outline and rotation, colours when looking at a mob or block, and spread when you move, sprint, jump or swing. Import a Valorant crosshair code, a CS2 share code, a KXH1 code or a PNG from your clipboard, export yours as a code, or start from a preset.
- Pack Disabler (Misc > Items & Tooltips): SkyBlock items drawn the way they looked before Hypixel's 2026 resource pack, as their old vanilla item (so your own resource packs draw them), their old head, or a new texture for items that never had one. Hypixel's pack still loads; only item looks change. Off while Noamm's PackDisabler is installed.
- Revert Master Stars (Misc > Items & Tooltips): Master Stars shown the old way, as that many of the item's stars in red instead of the new numbered star.
- GIF Player (Misc > HUDs > GIF Player): every GIF in config/sky2m/gifs plays on loop as its own HUD you can move and resize in /s2 gui, with a speed setting, a size limit and a list of GIFs to hide.
- DVD Screensaver (Misc > Visual > DVD Screensaver): text or a GIF bouncing around your screen like an old DVD player, with up to 10 at once, new colours on walls or corners, and a sound and message when it hits a corner exactly.
- Trail (Misc > Visual > Trail): a trail of squares behind you as you move, in one colour on the ground and another in the air, with its length, square size, lifetime and fade.
- Auto Join SkyBlock (Misc > Hypixel & Commands): when you join Hypixel you go straight into SkyBlock instead of staying in the main lobby. Only once per join, so /lobby still works.
- Livid Finder (Dungeons > Floors 4-6, on by default): once the wool above the arena shows which Livid is real, she's boxed and labelled with a line from your crosshair (not while you're blind). It can also hide the wrong Livids and force the highlight colour. Replaces Livid Solver.
- Enchanted Book Labels (Misc > Items & Tooltips, on by default): an abbreviated enchantment name in the top corner and its numeric level in the bottom corner (for example, Legion V shows the label and 5), so you can tell books apart without hovering. Books with several enchantments aren't labelled.
- Discord Rich Presence (Misc > Discord & Screenshots, on by default): your Discord profile shows you're playing Sky2M, with where you are on SkyBlock and for how long. Needs the Discord app open; Show Location in Discord turns the location off.
- Collection Portfolio (Misc > Collections, on by default): your collections are saved every 30 minutes on SkyBlock so /s2 collections can show how much each one went up over the last day, week or month. Needs your Collections API on.
- Livid Solver (Dungeons, F5/M5): once the wool above the arena shows which Livid is real, a chat line names her and she's boxed in a colour you choose (not while you're blind), plus a HUD counting down her invulnerability.
- Terracotta Timer (Dungeons, F6/M6): seconds until each terracotta respawns, over its flower pot.
- Blessing Display (Dungeons): a HUD with the dungeon's blessings and their levels from the tab list, each with its own toggle and colour. Move it in /s2 gui.
- Relic Place Timer (Dungeons > F7/M7 > Dragons and Relics): once all five relics are placed, who placed each one and how long after the Wither King appeared, with your PB for your relic.
- Spawn Timer also shows your priority dragon's timer big in the middle of the screen.
- Garden Visitors (Farming > Visitors): the Visitor Shopping List (what your visitors need, with prices, how many you have in your sacks, "Craftable!" and the items new visitors usually want; also in the visitor's menu, the Bazaar, your inventory and number signs, and optionally in the Bazaar Alley and farming areas), the Visitor Timer (visitors waiting and time until the next one, with the sixth visitor estimate, a warning and an optional ping), prices in the offer's tooltip (each item, coins per copper and per Garden Experience, and the base crops needed), the Reward Warning (a chat message and a warning over the visitor for rare rewards, and blocking refusing or accepting by reward, copper price, coin loss or never-accepted visitors; hold the bypass key to click anyway), status highlights on the visitors (new, items ready, accepted, refused), arrival title and chat message, hidden visitor chat and Hypixel's arrival message, compact reward messages, an accept hotkey, a Supercraft button, Drops Statistics, Charmed Visitors, the Jacob/Anita NPC fix, and highlighting or blocking visitors outside the Garden. Visitor names, rarities and wanted items come from the online item data.
- Enchant Parsing (Misc > Enchant Parsing): enchants in tooltips coloured by level (perfect enchants in moving chroma by default, then great, good and poor), ultimate enchants bold, sorted, laid out Normal, Compressed or Stacked, with stacking enchants' progress and an option to hide enchant descriptions. Enchant levels come from the online item data.
- Stash Messages (Chat > Stash Messages): Hypixel's stash reminder becomes one line you can click to pick up (or view) your stash, repeats of the same counts are hidden, and so is "One or more items didn't fit in your inventory...".
- Hook & Bobber (Fishing): the Fishing Bobber Timer (how long your bobber has been out, from the cast or from when it lands) and the Fishing Hook Display (Hypixel's reel-in countdown and "!!!" bigger on your screen, with the original hidden). Move and resize them in /s2 gui.
- Bestiary Overlay (Combat > Bestiary Overlay): in the Bestiary menu, each family's kills and progress to max or to the next tier (hover for the details), sorted by global progress, total kills or kills needed, and each category's families found and completed, with clickable Number Format, Display Type, Number Type (Roman or normal) and Hide Maxed buttons. Maxed families and categories are highlighted green, and if Overall Progress is hidden the overlay asks you to turn it on and highlights its Eye of Ender red. Move and resize it in /s2 gui.
- Highlight Withers (Dungeons > Mobs): a box around the F7/M7 boss withers you can see, hidden behind walls, in a colour you choose.
- Highlight Teammates (Dungeons > Mobs): your dungeon teammates glow in their class colour, the same colours as the Leap Menu.
- Highlight Active Pet (Misc > Pets): your summoned pet is highlighted in the Pets menu. Its colour can be changed.
- Sack amounts are remembered (from the sack menus and the "[Sacks]" messages) for the visitor shopping list.
- Protect Item key (Options > Controls > Sky2M, unbound by default): runs /s2 protect on the item you're holding, or on the item under your mouse in any menu.
- Estimated Item Value (Misc > Item Price Tooltip, on by default): below the lowest BIN and 3 day average, the item's price plus what's applied to it: recombobulator, hot and fuming potato books, enchantments, master stars, gemstones, Art of War and Art of Peace, scrolls, dyes, skins, rune, drill parts, Wood Singularity, Farming for Dummies, Polarvoid, Transmission Tuners, Mana Disintegrators, Jalapeño, Etherwarp, Book of Stats, Divan's Powder Coating and talisman enrichment, each at its bazaar insta-buy price or lowest BIN.
- Bazaar Order Colours (Misc > Bazaar, on by default): in your Bazaar orders menu each order's slot is green when it's the best price, yellow when another order matches its price, and red when it's been outbid. Fully filled orders aren't coloured.
- Highlight Infested Plots (Farming > Garden > Pest Finder, on by default): plots with pests are red in Configure Plots (/desk).
- Plot Teleport Panel (Farming > Garden > Pest Finder, on by default): in the Garden, a map of your plots to the right of your inventory. Click a plot to /plottp there; plots with pests are red with their pest count, locked plots grey and the plot you're in outlined, and "TP to Pests" warps to the nearest plot with pests.
- Shard Level Up Highlight (Misc, on by default): attribute shards you own enough of to level up or unlock are highlighted green in the Hunting Box and the Attribute Menu (open the Hunting Box first so the menu knows how many you have).
- Show Pet Level (Misc > Pets, on by default): each pet's level on its slot in the Pets menu, in gold when it's maxed.
- Spirit Bear (Dungeons > Timers and Alerts, on by default): in the F4 and M4 boss, a HUD with the spirits killed (25 on F4, 30 on M4), then the countdown until the Spirit Bear spawns once the last one dies, then "Alive!". Move it in /s2 gui.
- What's New (General > What's New After Updates, on by default): after Sky2M updates, a chat message with a [What's New] button opens a list of the new features, each with an ON/OFF toggle and a button to its settings, plus All On / All Off. /s2 whatsnew opens it any time.
- Party Finder Stats (Dungeons > Party Finder Stats): when someone joins your group from the Party Finder, their Catacombs level, class levels, secrets (and per run), watcher kills, floor times (hover Normal or Master), magical power, armour (hover each piece) and missing key items (Wither Blade, Terminator, Golden and Ender Dragon) are shown in chat, only to you, with a [KICK] button. Optional Auto Kick by S+ time on a floor, secrets, Catacombs level and magical power, remembering who it kicked. /s2 cata <name> shows anyone's.
- Auto Requeue (Dungeons > Auto Requeue): when a run ends, the party goes into another run of the same floor after a delay you set, unless someone left. /s2 requeue cancel skips the next one.
- Item Pickup Log (Misc > HUDs > Item Pickup Log): a HUD of the items you just picked up (+) and lost (-), sacks included, with options: compact lines and numbers, sacks, shards, coins, the coin value of what you picked up, alignment, layout and how long lines stay. Moving items around your inventory isn't logged.
- Translator (Chat > Translator): click a player's chat message to translate it into your language. The translation only shows in your chat; nothing is sent. /s2 translate <language> <message> translates your own message and copies it, ready to paste.
- Bazaar & AH Search (Misc > Inventory & Storage): clicking Search in the Bazaar or Auction House opens a search box instead of the sign, suggesting item names as you type (only bazaar items in the Bazaar) and your last searches.
- Inventory HUD (Misc > HUDs > Inventory HUD): your inventory as a HUD you can move and resize in /s2 gui.
- Slayer Minibosses (Slayers, on by default): the slayer HUD also lists the minibosses near you, and "SLAYER BOSS" or "SLAYER MINIBOSS" is written above their name and health.
- Right-click a HUD in /s2 gui to open its settings. Middle-click (or shift and right-click) turns its background on or off.
- Discord App ID (Misc > Discord & Screenshots): Discord Rich Presence needs a Discord application's ID to show anything; paste yours here.

### Changed
- The /s2 menu is reorganised: the categories are in a clearer order (General, Chat, Online, Dungeons, Slayers, Combat, Mayors, Farming, Mining, Fishing, ...) and their settings are grouped into dropdowns and sub-dropdowns. Misc is split into Items & Tooltips, Inventory & Storage, HUDs, Collections, Visual, Hypixel & Commands and Discord & Screenshots; Puzzle Solvers has a dropdown per puzzle, and Secrets, Timers, Score, Mobs, Chest Profit, Diana, the slayers, Fishing and more are grouped the same way. Your settings are kept.
- Offer Sharing Found Hotspots (Fishing > Alerts > Hotspots & Wormholes) is now off by default (and switched off once on update), and its chat message has a [Turn off] button.
- Shard Level Up Highlight remembers your shard amounts between sessions and matches shards by item, so the Attribute Menu works without opening the Hunting Box every time. If it doesn't know your amounts yet, it says to open the Hunting Box once.
- Performance: storage pages are decoded once instead of every few seconds (the recipe HUD and storage searches stuttered with a lot of storage), and the scoreboard, tab list, sidebar and HUD text are read with less work every tick and frame.
- Show Pet Level has its own Show Overflow Pet Level toggle (Misc > Pets), instead of following the Pet Display's Overflow Pet Levels setting.
- Door Highlight shows wither and blood doors through walls (filled and outlined), and only once they show on your dungeon map: a door appears when a room next to it is opened.
- Spirit Bear, the Livid Solver, the Terracotta Timer and the Blessing Display are on the Dungeons page itself, so you don't have to look through the sub-categories for them.
- M7 dragon priority is updated for the Minister update, where dragons spawn one after another: your priority is the dragon that spawns first, and the new Solo Priority (Healer or Tank) takes the second one, on the first two dragons only unless First Dragon Only is off. The Split Power and Easy Power settings are gone.
- Dungeon chest profit is now Dungeon Chest Value and Croesus Solver: the reward chest's value over the chest, Croesus's runs coloured unopened, rerolled (Kismet Feather), opened or opened with a key, with their floor on them, and in a run's chests the most profitable one highlighted (pink for very valuable chests or a dye) and the second best too (aqua when it's still worth a Dungeon Chest Key), with each chest's value in its tooltip. Its colours and the high-profit threshold can be changed.
- Goldor's death tick timer counts every 60 ticks (it was 50, which drifted), starts from Storm's death too and stops when the core opens. The Goldor Tick Period setting is gone.
- /s2 protect marks protected items with a smaller star only; the green box around them is gone.
- The Deployable Timers HUD works without Item Cooldowns turned on, and also times Warning and Alert Flares.
- SkyBalls is now Sky2M: commands are /s2 and /s2m, chat messages start with [S2M], and the old /sb, /skyballs and /sbc commands are gone (/sbc is /s2c). Settings, keybinds and data in config/skyballs are copied to config/sky2m once.
- Update checks look at the Sky2M releases on GitHub (2m3s/Sky2M-26.2 and 2m3s/Sky2M-26.3).
- Party commands (!warp, !pt, !f7, ...) are always run, even when Sky2M thinks someone else leads: if you don't, Hypixel says so instead of the command silently doing nothing.
- Deployable Timers finds power orbs and flares placed near you (yours or anyone's), instead of only ones you placed.
- Slot Locking: binds can be finished by clicking the second slot, bound slots get a border, and Always Show Binds shows every bind in your inventory.

### Fixed
- /s2 recipe showed 0/0 for every ingredient when you already had the item: the ingredients now show what crafting it takes, with "You already have N" above them.
- Server Info Display: TPS showed "--" on Hypixel.
- Tooltip Scroll: the mouse wheel didn't move tooltips that fit on screen, like normal item tooltips. Those now move when the screen isn't using the wheel.
- Storage overlay: the mouse wheel didn't scroll it while another mod's item list was under the mouse.
- The game lagged when a bestiary message (or any burst of chat) came in: compact chat compared every new line with your whole chat history (huge with More Chat History) and rebuilt the chat when the bestiary's two separator lines matched. It now only looks at the last 5 seconds and never compacts separator lines, and nickname replacement skips names that aren't in the message.
- Terminals: the vanilla terminal menu no longer shows for a split second when a terminal opens or Hypixel reopens it.
- Starred mob boxes no longer go on teammates standing next to a starred mob (often the Mage and Tank).
- /s2 log showed the 26.2 changelog for 26.3 versions.
- Deployable Timers HUD never showed power orbs (Overflux, Plasmaflux, Mana Flux, Radiant) or flares: they have no cooldown in their lore, so the timer was never started. Flares now last their real 3 minutes (the SOS Flare showed 30s), and power orbs' timers follow the time left on the orb's name tag.
- Bazaar order notifications compared buy orders with the lowest sell offer (and sell offers with the top buy order), so buy orders were nearly always called outbid. Hypixel's API lists buy orders under "sell_summary"; they're now read the right way round.
- The boss-target hotkey could target someone else's slayer boss; the slayer HUD now follows the boss you targeted.
- Hypixel Button didn't show over custom menus (Sky2M's and other mods' screens); it now draws on top of them.
- Terracotta Timer (F6/M6): the timer stayed on the flower pot; it's above the terracotta once it's grown.
- Discord Rich Presence never showed: it had no Discord application to connect to. Set Discord App ID.

## SkyBalls 1.5 — 2026-10-06

Everything from the Minecraft 26.3 build (its 1.0 to 1.1 and what came after), so both builds have the same features, plus the new features below.

### Added
- Livid Solver (Dungeons, F5/M5): once the wool above the arena shows which Livid is real, a chat line names her and she's boxed in a colour you choose (not while you're blind), plus a HUD counting down her invulnerability.
- Terracotta Timer (Dungeons, F6/M6): seconds until each terracotta respawns, over its flower pot.
- Blessing Display (Dungeons): a HUD with the dungeon's blessings and their levels from the tab list, each with its own toggle and colour. Move it in /s2 gui.
- Relic Place Timer (Dungeons > F7/M7 > Dragons and Relics): once all five relics are placed, who placed each one and how long after the Wither King appeared, with your PB for your relic.
- Spawn Timer also shows your priority dragon's timer big in the middle of the screen.
- Garden Visitors (Farming > Visitors): the Visitor Shopping List (what your visitors need, with prices, how many you have in your sacks, "Craftable!" and the items new visitors usually want; also in the visitor's menu, the Bazaar, your inventory and number signs, and optionally in the Bazaar Alley and farming areas), the Visitor Timer (visitors waiting and time until the next one, with the sixth visitor estimate, a warning and an optional ping), prices in the offer's tooltip (each item, coins per copper and per Garden Experience, and the base crops needed), the Reward Warning (a chat message and a warning over the visitor for rare rewards, and blocking refusing or accepting by reward, copper price, coin loss or never-accepted visitors; hold the bypass key to click anyway), status highlights on the visitors (new, items ready, accepted, refused), arrival title and chat message, hidden visitor chat and Hypixel's arrival message, compact reward messages, an accept hotkey, a Supercraft button, Drops Statistics, Charmed Visitors, the Jacob/Anita NPC fix, and highlighting or blocking visitors outside the Garden. Visitor names, rarities and wanted items come from the online item data.
- Enchant Parsing (Misc > Enchant Parsing): enchants in tooltips coloured by level (perfect enchants in moving chroma by default, then great, good and poor), ultimate enchants bold, sorted, laid out Normal, Compressed or Stacked, with stacking enchants' progress and an option to hide enchant descriptions. Enchant levels come from the online item data.
- Stash Messages (Chat > Stash Messages): Hypixel's stash reminder becomes one line you can click to pick up (or view) your stash, repeats of the same counts are hidden, and so is "One or more items didn't fit in your inventory...".
- Hook & Bobber (Fishing): the Fishing Bobber Timer (how long your bobber has been out, from the cast or from when it lands) and the Fishing Hook Display (Hypixel's reel-in countdown and "!!!" bigger on your screen, with the original hidden). Move and resize them in /s2 gui.
- Bestiary Overlay (Combat > Bestiary Overlay): in the Bestiary menu, each family's kills and progress to max or to the next tier (hover for the details), sorted by global progress, total kills or kills needed, and each category's families found and completed, with clickable Number Format, Display Type, Number Type (Roman or normal) and Hide Maxed buttons. Maxed families and categories are highlighted green, and if Overall Progress is hidden the overlay asks you to turn it on and highlights its Eye of Ender red. Move and resize it in /s2 gui.
- Highlight Withers (Dungeons > Mobs): a box around the F7/M7 boss withers you can see, hidden behind walls, in a colour you choose.
- Highlight Teammates (Dungeons > Mobs): your dungeon teammates glow in their class colour, the same colours as the Leap Menu.
- Highlight Active Pet (Misc > Pets): your summoned pet is highlighted in the Pets menu. Its colour can be changed.
- Sack amounts are remembered (from the sack menus and the "[Sacks]" messages) for the visitor shopping list.
- Warp to infested plots (Farming > Garden > Pest Finder): a Teleport Hotkey and /shtpinfested warp you to the nearest plot with pests with /plottp. Optionally even when you're already in one, or back to the Garden when there are no pests. Which plots have pests is tracked from the sidebar, the tab list's Pests widget, the Configure Plots menu and the pest spawn, kill and "no pests" messages; open Configure Plots once so renamed plots and the Barn are known.
- Mute Overflow Drop Sound (Farming > Garden, on by default): no nether portal sound with "OVERFLOW! Your ... has just dropped a Tool Exp Capsule!".
- Loadout Highlight (Misc, on by default): the loadout you have equipped is highlighted in the Loadouts menu, in a colour you choose.
- Party commands: !pt, !promote and !demote take the start of a name (!pt nix transfers to NixJussid), and there's a new !kick (!kick nix kicks NixJussid, never you), from the party members Sky2M has seen in party messages and /p list. If several members start with it, it says so in party chat instead.
- Pest Spawn alert (Farming > Garden > Pest Spawn): a title naming how many pests spawned and in which plot, Hypixel's spawn message kept, replaced by a compact one you can click to /plottp there, or hidden, and the spawn sound kept, muted, replaced by your own sound or by the Plumber tune.
- Skill Progress is now a full version (Skill Progress settings, off by default): the progress display with level, skill icon, XP gained and progress or percentage and actions left, aligned over a progress bar (plain colour, chroma, or textured like the XP bar with five extra textures); the Skill ETA display with XP/hour, time to the next level or your goal, and the session timer (click to reset); the All Skills display (hover for XP, click to open /skills); overflow levels past the cap, with the overflow level-up message; custom goal levels with /shskills goal <skill> <level> (also /shskills levelwithxp and xpforlevel); overflow and goal progress in the Your Skills menu's tooltips; XP from Jerry Boxes, gifts and Lily-splosions; and hiding the skill XP in the action bar.

### Removed
- The old Pest Cooldown HUD and "Pests Spawned!" alert; the Pest Spawn Timer and Pest Spawn alert replace them, and keep your Pest Cooldown Time.

## SkyBalls 1.0.1 — 2026-10-04

### Fixed
- Sky2M chat, ranks, login, bug reports, crash reports, screenshots, the event calendar, capes and Discord linking use the new server, shadowisabot.com (tastyfish.org no longer runs it, which caused "Couldn't check for bug reports: ... malformed JSON").
- Nickname colours now show for you and other players in Sky2M chat, Hypixel chat, tab and nametags: a nickname update with an empty (null) custom colour or font used to be dropped entirely, so the nickname appeared without its colour. Colour names are also read in any spelling ("Dark Blue", "dark_blue", "DarkBlue"), custom colours with or without "#", and a "Plain" nickname with no colour keeps the colour the name had.
- When the server turns Discord down, the Discord screen says so with the server's reason instead of staying on "Checking Discord connection...", and a failed Discord DM gives a clear message.

## SkyBalls 1.0 — 2026-10-03

The Minecraft 26.3 build starts again at 1.0, and checks for updates on its own releases (2m3s/sky2m-26.3).

### Added
- Skill Progress (Skills): the skill you're getting XP in with its level, a progress bar, percent and XP to the next level, XP per hour and the time until you level up.
- Party Coord Waypoints (Mayors > Diana, on by default): coordinates a party member sends ("x: -30, y: 87, z: 126") get a beacon waypoint with their name and distance, until you reach it or for a minute.
- Dungeon Chest Profit (Dungeons > Chest Profit): a reward chest's value minus its cost above the chest; at Croesus, each chest's profit with the best one highlighted, and the list of runs tinted green (unopened), yellow (one chest opened) or red (all claimed).
- Highlight Bats (Dungeons > Mobs), and /s2 debug starred to see what the starred mob highlight finds.
- Blood Camp Beam Time: the mob kill countdown (and its box) turns red at the time to shoot your Mage beam, 0.2s by default.
- /pt Name runs /p transfer Name. Minecraft's advancement and recipe popups are always hidden.
- Hide Block Break Particles (Misc > Random): no particles when a block breaks, yours or anyone's, and none flying off the block you're mining.
- Protect Item key (Options > Controls > Sky2M, unbound by default): runs /s2 protect on the item you're holding, or on the item under your mouse in any menu.
- Estimated Item Value (Misc > Item Price Tooltip, on by default): below the lowest BIN and 3 day average, the item's price plus what's applied to it: recombobulator, hot and fuming potato books, enchantments, master stars, gemstones, Art of War and Art of Peace, scrolls, dyes, skins, rune, drill parts, Wood Singularity, Farming for Dummies, Polarvoid, Transmission Tuners, Mana Disintegrators, Jalapeño, Etherwarp, Book of Stats, Divan's Powder Coating and talisman enrichment, each at its bazaar insta-buy price or lowest BIN.
- Bazaar Order Colours (Misc > Bazaar, on by default): in your Bazaar orders menu each order's slot is green when it's the best price, yellow when another order matches its price, and red when it's been outbid. Fully filled orders aren't coloured.
- Highlight Infested Plots (Farming > Garden > Pest Finder, on by default): plots with pests are red in Configure Plots (/desk).
- Plot Teleport Panel (Farming > Garden > Pest Finder, on by default): in the Garden, a map of your plots to the right of your inventory. Click a plot to /plottp there; plots with pests are red with their pest count, locked plots grey and the plot you're in outlined, and "TP to Pests" warps to the nearest plot with pests.
- Shard Level Up Highlight (Misc, on by default): attribute shards you own enough of to level up or unlock are highlighted green in the Hunting Box and the Attribute Menu (open the Hunting Box first so the menu knows how many you have).
- Show Pet Level (Misc > Pets, on by default): each pet's level on its slot in the Pets menu, in gold when it's maxed.
- Spirit Bear (Dungeons > Timers and Alerts, on by default): in the F4 and M4 boss, a HUD with the spirits killed (25 on F4, 30 on M4), then the countdown until the Spirit Bear spawns once the last one dies, then "Alive!". Move it in /s2 gui.
- What's New (General > What's New After Updates, on by default): after Sky2M updates, a chat message with a [What's New] button opens a list of the new features, each with an ON/OFF toggle and a button to its settings, plus All On / All Off. /s2 whatsnew opens it any time.

### Changed
- Show Pet Level has its own Show Overflow Pet Level toggle (Misc > Pets), instead of following the Pet Display's Overflow Pet Levels setting.
- Door Highlight shows wither and blood doors through walls (filled and outlined), and only once they show on your dungeon map: a door appears when a room next to it is opened.
- Spirit Bear, the Livid Solver, the Terracotta Timer and the Blessing Display are on the Dungeons page itself, so you don't have to look through the sub-categories for them.
- M7 dragon priority is updated for the Minister update, where dragons spawn one after another: your priority is the dragon that spawns first, and the new Solo Priority (Healer or Tank) takes the second one, on the first two dragons only unless First Dragon Only is off. The Split Power and Easy Power settings are gone.
- Dungeon chest profit is now Dungeon Chest Value and Croesus Solver: the reward chest's value over the chest, Croesus's runs coloured unopened, rerolled (Kismet Feather), opened or opened with a key, with their floor on them, and in a run's chests the most profitable one highlighted (pink for very valuable chests or a dye) and the second best too (aqua when it's still worth a Dungeon Chest Key), with each chest's value in its tooltip. Its colours and the high-profit threshold can be changed.
- Goldor's death tick timer counts every 60 ticks (it was 50, which drifted), starts from Storm's death too and stops when the core opens. The Goldor Tick Period setting is gone.
- Diana Profit Tracker is laid out as a loot tracker: every rare drop always listed with its count, lootshares, rate per mob it drops from and value, then your other drops, coins, burrows, mobs, profit (and per hour) and playtime.
- Arrow Counter only shows while you hold a bow or crossbow (Arrow Counter Only With Bow, on by default).
- Shorter dropdown labels in the settings, so they're no longer shrunk to fit (e.g. "Own + Party", "Insta-Sell", "24h + sec", "In Quest"). What each choice means is in the option's description.
- [item] in plain chat now reads "[Heroic Hyperion](sb:HYPERION)" instead of a coded blob, so players without Sky2M can read it; Sky2M players still see the hoverable item. Old [item] links still work.
- /s2 protect marks protected items with a smaller star only; the green box around them is gone.
- The Deployable Timers HUD works without Item Cooldowns turned on, and also times Warning and Alert Flares.

### Fixed
- Server Info Display: TPS showed "--" on Hypixel.
- Tooltip Scroll: the mouse wheel didn't move tooltips that fit on screen, like normal item tooltips. Those now move when the screen isn't using the wheel.
- Storage overlay: the mouse wheel didn't scroll it while another mod's item list was under the mouse.
- The game lagged when a bestiary message (or any burst of chat) came in: compact chat compared every new line with your whole chat history (huge with More Chat History) and rebuilt the chat when the bestiary's two separator lines matched. It now only looks at the last 5 seconds and never compacts separator lines, and nickname replacement skips names that aren't in the message.
- Terminals: the vanilla terminal menu no longer shows for a split second when a terminal opens or Hypixel reopens it.
- Starred mob boxes no longer go on teammates standing next to a starred mob (often the Mage and Tank).
- /s2 protect's box and star no longer draw over tooltips and the item on your cursor.
- Pet Display: a pet favourited in the Pets menu (⭐) never showed its held item on the icon, as its name didn't match the tab list's.
- Settings search (and other MoulConfig text boxes) couldn't be typed in on 26.3.
- !pt Name transfers the party to Name; leader commands work when the game started while you were already in a party (it checks /p list).
- Starred mob boxes no longer need a clear line of sight to the mob's head (they're hidden behind walls anyway).
- Party Commands (!warp, !pt, !f7, !fps, !ping, the Diana ones...) didn't answer anyone with a Hypixel emblem (☘, ☣...) before their name, so they never worked for you. Your own !warp, !allinvite and !f7 / !m7 work too now while you're leader.
- Blaze puzzle solver: blazes' names now have a symbol before "Blaze", which it didn't expect, so it found none. The kill order now follows where the blazes are (low in the room: highest HP first).
- Pet Display and other item icons: items Hypixel lists with old 1.8 names (Raw Fish, Ink Sack dyes, Lily Pad, Dandelion, wool, glass...) showed as barriers or the wrong item; newer paper-based items (Winding Ivy, Sloth Claws...) use Hypixel's model or a downloaded icon instead of paper. A held "Saddle" is the pet item, not the plain saddle.
- Shared items (Sky2M chat, [item], [inv]) were drawn as paper even when their icon was available.
- [inv]: clicking an item in a shared inventory shows it big with its tooltip (Esc goes back to the inventory).
- [item] with a pet, enchanted book or rune (ids with ";") showed as raw text instead of the item.
- /s2 who: a presence update from the server no longer empties the online list, and the screen says so when the server doesn't answer instead of loading forever. Errors from the Sky2M server are now shown instead of being dropped silently.
- Deployable Timers HUD never showed power orbs (Overflux, Plasmaflux, Mana Flux, Radiant) or flares: they have no cooldown in their lore, so the timer was never started. Flares now last their real 3 minutes (the SOS Flare showed 30s), and power orbs' timers follow the time left on the orb's name tag.
- Bazaar order notifications compared buy orders with the lowest sell offer (and sell offers with the top buy order), so buy orders were nearly always called outbid. Hypixel's API lists buy orders under "sell_summary"; they're now read the right way round.

## SkyBalls 1.4.5 — 2026-10-04

### Added
- Pest Spawn Timer (Farming > Garden > Pest Spawn Timer, on by default, while holding a farming tool): time since the last pest spawned, the pest cooldown and the average time pests take to spawn (leaving out spawns where you were AFK). The cooldown counts down the Pest Cooldown Time you set from each pest spawn; it doesn't read the tab list. Optional warnings a few seconds before the cooldown ends and when it's over (title, chat and a sound you choose), repeating until you open your wardrobe or loadouts, and a chat message with how long each spawn took. Show it only while holding a farming tool, vacuum or lasso.
- Pest Spawn alert (Farming > Garden > Pest Spawn): a title naming how many pests spawned and in which plot, Hypixel's spawn message kept, replaced by a compact one you can click to /plottp there, or hidden, and the spawn sound kept, muted, replaced by your own sound or by the Plumber tune.

### Removed
- The old Pest Cooldown HUD and "Pests Spawned!" alert; the Pest Spawn Timer and Pest Spawn alert replace them, and keep your Pest Cooldown Time.

## SkyBalls 1.4.1 — 2026-10-04

### Fixed
- Sky2M chat, ranks, login, bug reports, crash reports, screenshots, the event calendar, capes and Discord linking use the new server, shadowisabot.com (tastyfish.org no longer runs it, which caused "Couldn't check for bug reports: ... malformed JSON").
- Nickname colours now show for you and other players in Sky2M chat, Hypixel chat, tab and nametags: a nickname update with an empty (null) custom colour or font used to be dropped entirely, so the nickname appeared without its colour. Colour names are also read in any spelling ("Dark Blue", "dark_blue", "DarkBlue"), custom colours with or without "#", and a "Plain" nickname with no colour keeps the colour the name had.
- When the server turns Discord down, the Discord screen says so with the server's reason instead of staying on "Checking Discord connection...", and a failed Discord DM gives a clear message.

## SkyBalls 1.4 — 2026-10-03

### Added
- Inquisitor Gamble (Diana, on by default): when an Inquisitor you dug up dies or you lootshare one, it gets shot on screen. A crosshair sways over its heart while a heartbeat speeds up, then the gun fires: through the heart with "CHIMERA!" if a Chimera dropped, past the body with "MISSED!" if not. Nothing spoils it: Sky2M's HUDs are hidden while it plays, and the Chimera chat line, drop announcer, rare drop animations and achievement popups wait until it's over. /s2 inqgamble hit|miss to preview it.
- Item Protect (/s2 protect): protect the held item from dropping; protection follows its UUID as it moves, and a star marks protected items. Slot binding remains available separately.
- Inventory Buttons (Misc): up to 14 creative-inventory tabs above and below every SkyBlock menu (Skills, Collections, Pets, Armor Sets, Sacks, Accessories, Storage, Home, Garden, Hub, Dungeon Hub, Auction House, Bazaar, Craft). The tab for the menu you're in is drawn selected; warps need a double click. Each tab's icon, menu title, command and tooltip can be changed.
- Wardrobe and Loadout Hotkeys (Misc): configurable keys equip slots on the current Armor Sets or Loadouts page.
- Item Sharing: [item] adds the held item to messages in plain chat and in /pc, /gc, /ac, /cc, /oc, /msg and /r, as well as Sky2M chat. [inv] shares your whole inventory, hotbar and armour as one clickable [Name's Inventory] that opens it in a menu for other Sky2M users ([brag] does the same).
- Bazaar notifications (Misc > Bazaar): track orders from setup messages or the Manage Orders screen, notify in chat when an order becomes outbid, and play sounds for outbid and filled orders.
- Storage Value Breakdown: show an estimated total and the most valuable contents when an Ender Chest page or backpack is open.
- Deployable Timers HUD: countdowns for active Power Orbs and SOS Flare, separate from item cooldowns.
- Zealot Tracker uptime: counts active farming time from confirmed kills and includes a 10-second grace period after the last kill.
- Slayer Boss Phase target keybind: cycle the health/phase HUD through nearby players' slayer bosses while personal kill timing continues to follow your own.
- Experimental Table Prevent Misclicks: block incorrect Chronomatron and Ultrasequencer clicks, including early clicks before the pattern is ready. On by default (also for existing settings).
- Fishing (replaces the old fishing stats, hook timer, bait and rare creature alert):
  - Alerts when you or your party catch or cocoon a sea creature from a list you choose (own or own and party), and when a fishing boss kills you or a party member.
  - Party messages for your catches, cocoons and deaths, and for your rare drops (with Magic Find).
  - Rare drop alerts (own by default) with the item's price in the title.
  - Compact catch messages ("DOUBLE HOOK! A Yeti has spawned!") with rarity colours or gradients and your own double hook and catch templates.
  - Alerts for new Trophy Fish and Trophy Frogs, deployables about to run out (pick which), pets reaching max level with their estimated price, hotspots and wormholes closing, the Fishing Festival ending (with your shark counts and personal bests) and "Lootshare!" in party chat.
  - Hotspot sharing: coming near a hotspot offers buttons to share it to party or all chat.
  - Sea creature highlights in their rarity colour, never through walls.
- Profit Trackers: Farming, Fishing, Foraging, Mining, Mythological Ritual and all six slayers, each shown while you do it, in their own layout and colours: item icons, quantities that light up when they change, coins, quest costs, Kernels, actions, profit per hour and uptime, for this session, today or in total. With a menu open, click Display Mode, Price Source and Reset (with Cancel / Confirm) and scroll the items. The Farming Profit Tracker's settings and totals move over.
- Pet Display: pet icon, your pet's head (or skin) with its held item, on a circle in its rarity colour inside a level progress ring.
- Room Clear Alert (Dungeons > Secrets): "Room Cleared!" when your room gets its white checkmark and "Room Complete!" when all its secrets are done.
- Secret Chime and Secret Boxes (Dungeons > Secrets): a sound and a gold highlight box for a few seconds when you get a secret (a chest, lever, wither essence or redstone key, a dungeon item picked up, or a secret bat killed). The box turns red if the chest was locked. The sound, pitch, volume, box colours and time can be changed, with Play Chime to preview it.
- Storm PY Timer (Dungeons > Timers and Alerts): when Storm calls his lightning, a HUD counts down the 95 ticks to when to crush him under the purple pillar.

### Changed
- Dungeon secret waypoints default to outline-only rendering, and the compact terminal solver style is the default.
- Pest spawn timer and pest-spawn alerts parse and notify more accurately.
- Pet Display caches the active pet's tab-list icon so it remains visible across tab-row refreshes.

### Fixed
- Spirit Leap menu: the Spirit Leap chest no longer shows behind Sky2M's leap menu (and the inventory tabs and Profit Tracker stay off it).
- Blaze puzzle solver (higher or lower) works again: it waited for a roof marker the blaze rooms don't have, so it never started.
- Quiz solver: leaving the room while a question was being asked no longer loses the answer, and questions asked while you're outside the room are still read.
- Party Commands: !help no longer disconnects you. It sent every Diana command in one message, which was over Minecraft's 256-character limit; now it's a short list.
- Keep Terrain Loaded no longer drops and reloads the terrain at random: the island and server it keeps terrain for are now fixed for the whole visit once read, instead of being re-read from the tab list and scoreboard (which flicker) every tick.
- Keep Terrain Loaded: chunks are saved to the terrain cache on a background thread instead of the game's (it stuttered joining an island), cached terrain loads twice as fast, and when Hypixel rebuilds the world on the same island and server (dying, for example) the cached terrain comes back at once instead of after two seconds.
- Performance: HUDs that draw themselves (Collection Tracker, Profit Trackers, Crystal Hollows map) work out their size and contents once per tick instead of several times a frame; the Profit Tracker no longer re-checks your activity 11 times a frame; item price lookups in inventory scans no longer copy every item's data; the Hypixel check run for every item drawn is worked out once per connection; the pet icon's rings use fewer draw calls.
- Chat image previews now extract URLs from nested hover content and link styles, so hovering a preview works across more chat components.
- Case Opening's GOLD GOLD GOLD sound is registered correctly, so it plays when a Legendary-or-better winner starts spinning.
- Disabled Zealot Tracker no longer scans nearby entities; Slayer Boss Phase searches nearby owner tags spatially instead of walking every rendered entity.

## SkyBalls 1.3.9.5 — 2026-09-30

### Added
- Diana Mob Tracker: how many of each mythological creature you dug up with their share of the total, your lootshared Inquisitors, King Minos, Manticores and Sphinxes, mobs per hour and how many creatures since each rare one, for this session, this mayor term or all time (/s2 mobtracker session|season|alltime|reset). Hypixel's "You dug out a ..." message gets how many creatures it's been since the last one of that kind.
- Diana Rare Drop Announcer: your RNG drops (Chimera, Shimmering Wool, Manti-core, Fateful Stinger, Brain Food, Daedalus Stick, Minos Relic, Crown of Greed, Mythological Dye, Myth the Fish, Braided Griffin Feather) in chat with this season's count, the lootshare count and price, as a title, and sent to party chat (pick which drops). Also "Took 12 Inquisitors to get Chimera!", "Took 240 mobs and 1h 2m to get an Inquisitor!" and b2b messages, and optionally "Cocooned a ...!" in party chat. Lootshared drops and rare mobs are counted separately.
- Diana Mob HP: the health of the Diana mobs near you and King Minos's hits left on a HUD, with an optional "HP LOW!" alert for rare mobs.
- Diana Achievements: Diana achievements (b2b Chimera, 5k burrows in one event, 100 Inquisitors since Chimera, max bestiaries, Crown of Avarice and more) with a title and chat message, and /s2 achievements to see them (/s2 achievements backtrack checks your saved seasons). Repeat Each Event lets them be earned again every season.
- Diana party commands (Party Commands → Diana Commands, on when Party Commands is): !chim, !chimls, !inq, !king, !manti, !sphinx, !relic, !stick, !core, !wool, !food, !stinger, !feathers, !mobs, !burrows, !profit, !playtime, !mf, !stats <you>, !help and !since <chim|inq|relic|stick|king|manti|core|wool|food|...>, answered from this season's Diana mob, drop and profit trackers. Also !demote, !carrot and !time, and !promote / !demote can name a player.

### Changed
- Diana Profit Tracker: keeps counting burrows and time while the mob tracker, achievements or Diana party commands are on, even with its HUD off.
- Diana: Rare Mob Sharing has a Shared Mobs section to pick which rare mobs are sent and received: Minos Inquisitors, King Minos and Manticores are on by default and Sphinxes can be turned on. It replaces the All Rare Mobs setting, and other rare mobs are no longer shared.

### Fixed
- Keep Terrain Loaded could crash the game with Sodium ("RenderRegion.getResources() is null"): when the chunk storage shrank (like when the scoreboard's server line went missing for a moment during a restart warning), chunks were forgotten without being unloaded, so Sodium kept drawing them. They're unloaded properly now, and a moment without the server line no longer turns the feature off and on.
- Leaderboards: drops that name the enchantment in the text, like "RARE DROP! Enchanted Book (Chimera 1) (+304 ✯ Magic Find)", now count (as "Chimera I") instead of being missed.
- Diana: Siamese Lynx Highlight outlines the lynx the angry villager particles are over. It used to find the cats through their nametags and often picked the other one.

## SkyBalls 1.3.9 — 2026-09-30

### Added
- Smart Disconnect (Misc, on by default): clicking Disconnect in the pause menu asks first, with Cancel and a red Disconnect button.
- Server Info Display (Misc): your FPS, the server's TPS, your ping and the time (Real Time Display, 12- or 24-hour, with or without seconds) on a HUD, as one display (vertical or horizontal) or a separate one for each, with text labels, symbols or values only, and a colour for each.
- Hide Status Effects (Misc, on by default): hides potion effects beside inventories and in the top-right of the screen.
- Keep Terrain Loaded (Misc): on SkyBlock islands, terrain you've visited stays loaded out to your render distance, past Hypixel's view distance, and is remembered on disk for next time. Islands can be left out. Off when Bobby is installed.
- Boss Highlight (Slayers, on by default): a box (or a glowing outline) on your slayer boss and the minibosses you spawned while you can see them (not through walls), with a line to your boss or the closest miniboss.
- Egg Hits Display (Slayers, on by default): while you fight a Tarantula Broodfather, how many hits each egg sack still needs, shown big on the egg.
- Etherwarp Overlay (Misc, on by default): while you sneak with an etherwarp item, a box on the block you'd teleport to, in red when it would fail.
- Farming Profit Tracker (Farming → Profit Tracker): in the Garden, what your crops and Garden drops were worth, Bountiful coins, Kernels, pests vacuumed, total profit, profit per hour and your farming time (paused when you stop farming), for this session, today or in total (/s2 farmingtracker session|today|total|reset). Replenish and compactors don't make crops count twice.
- Party Commands: !f1-!f7, !m1-!m7 and !t1-!t5 join that floor or Kuudra tier while you're leader, and !fps, !ping and !tps answer in party chat whoever is leader (a moment later, so Hypixel doesn't say "Woah slow down"). Each has its own toggle.

### Removed
- The Sky2M casino: /s2 casino, its games, the daily reward and the Daily Reward Reminder setting.
- Diana's Own Mob Alerts: no more title across the screen when you dig up a rare mob yourself.

### Changed
- The slayer profit chat line names the boss you killed: "[S2M] T5 Tara Profit: -52.0k".
- Diana: only Minos Inquisitors, Manticores and King Minos glow; other rare mobs (Minotaurs and the rest) no longer get a purple outline. Manticores are now shared and received with All Rare Mobs off.
- Diana: Siamese Lynx Highlight (on by default) outlines the lynx you can hit (the one with angry villager particles) in green.
- Diana: an arrow guess is only dropped for showing no burrow particles after 2.5 s in range, and only with Close Burrow Detection on, so it no longer vanishes just before the real burrow shows up (or when detection is off).
- Diana warp keys: the guess warp goes to your newest guess instead of the nearest waypoint (a burrow you'd already found next to you blocked it), the rare mob warp no longer needs your spade in hand, and both say in chat why they didn't warp.

## SkyBalls 1.3.8 — 2026-09-29

### Added
- Diana burrows (Mayors → Diana → Burrows):
  - Close Burrow Detection: burrows near you are found from their particles and shown as Start, Mob or Treasure burrows. /s2 clearburrows clears the waypoints.
  - Arrow Guess: after each burrow, the arrow's particles point to the next one.
  - Spade Guess: where your spade's trail lands.
  - Waypoints are a coloured block border (guesses purple, mob burrows red, treasure gold, start green; all changeable), with an optional beacon beam in the same colour, and dig progress ([1/2]) to the right, left, above or below the name.
  - Multi Guesses keeps earlier guesses when a new one comes in, and Keep Waypoints on World Change keeps them when you change servers.
- Diana Warp keys (Options → Controls → Key Binds → Sky2M): warp to the warp closest to your next burrow or guess, or to the newest rare mob your party shared. Pick which warps can be used under Mayors → Diana → Diana Warp.
- Sphinx Solver (Mayors → Diana): the Sphinx's answers show in chat with the right one in green, and clicking anywhere while chat is open answers it. There's also a key for it (use at your own risk).
- Diana Profit Tracker (Mayors → Diana → Profit Tracker): what each Diana drop was worth, the coins you dug out, burrows dug, total profit, profit per burrow and per hour, and the time you spent, for this session, this mayor term or all time (/s2 dianatracker session|season|alltime|reset). Move it in /s2 hud.
- Lobby Compromised (Mayors → Diana): an alert when too many players who aren't in your party join your lobby while you do Diana, as a title and optionally in party chat.
- Copy RNG Drops (Combat → Rare Drops): copies only RNG drops to your clipboard (PRAY TO RNGESUS and RNG METER drops, and slayer, Diana and fishing RNG items), for when you don't want every rare drop copied.
- Copy Slayer Drops and Copy Garden Drops (Combat → Rare Drops): copy only slayer drops (anything on a slayer's drop list), or only Garden drops (RARE CROP drops and anything else that drops in the Garden, like pest drops).

### Changed
- The jumpscare now has a 1 in 1,000 chance each time you run /s2: it plays, then the menu opens, instead of a random chance every second while playing. Still never in dungeons or Kuudra.
- One Sky2M category in Options → Controls → Key Binds: the Command Keys binds are in it now, with the new Diana keys.
- Pest Highlight draws a box around each pest (seen through crops and walls) instead of outlining its invisible Silverfish or Bat and the armor stand it wears.
- New Mayors category in the sidebar, with Diana under it: the Diana rare mob sharing and lootshare settings moved there from Combat (your settings move with them).
- Screenshot uploads go through the Sky2M server to ImgBB (links last 30 days). If that doesn't work they go to Catbox instead. Catbox (permanent) and Uguu (3 hours) can still be picked under Misc → Screenshots.

### Removed
- 0x0.st as a screenshot host: it has stopped taking uploads.

## SkyBalls 1.3.7 — 2026-09-29

### Added
- Pet HUD shows your pet's held item (Pets → Pets Display → Show Held Item). The tab list doesn't show it, so it's learned from the Pets menu (open it once), "Your pet is now holding ..." and Autopet messages, and remembered per pet.
- Overflow pet level ups in chat again: "[S2M] Your Golden Dragon leveled up to level 158!" when your pet reaches the next overflow level. Needs Overflow Pet Levels on (Pets).
- Boss Profit (Slayers): after each slayer boss, "Profit: +50k" (or "-10k") in chat, and a Boss Profit HUD that shows the boss's profit when it dies and hides 2 seconds after its drops are in. Only that boss's drops count (slayer drop lists), not mob drops or other items picked up meanwhile. Hover the chat line for each drop and its value, the drops' total, the quest's cost and the total. The HUD shows the moment the boss dies and fills in as the drops arrive (sack drops come with Hypixel's "[Sacks]" message); the drops are read from the items the boss shows on the ground, your inventory and your sacks, and the chat line goes out once they've landed (or the "[Sacks]" message with them comes). The cost is Hypixel's price for the boss and tier, or half of it with Aatrox's Slashed Pricing when your purse shows that.
- Sign Calculator (Misc): on SkyBlock's number signs (auction prices, bazaar amounts) the number you typed shows above the sign, e.g. `15m = 15,000,000`, and sums like `2.5m*3` are worked out and sent as the number.
- RNG Drop Totem Animation (Combat → Rare Drops): big RNG drops pop up like a Totem of Undying, with particles and a sound.
- Miniboss Alert (Slayers): a title and a ding when one of your slayer minibosses spawns (from Hypixel's "SLAYER MINI-BOSS ... has spawned!", so other players' minibosses don't count).
- RNG Meter Value (Slayers): in a slayer or dungeon RNG Meter menu, each drop shows its price and how many coins one Slayer XP (or Score) of meter progress is worth, e.g. a 10M drop needing 100k XP shows "1 XP = 100 coins". Above the menu, "Best Profit" names the drop worth the most per point.
- Slayer time messages: how long your boss took to kill, timed to the moment it dies (its health hits 0 or it's gone; a cocooned boss when it's cocooned), not to Hypixel's chat message, your personal best for that boss and tier on the same line, e.g. "It took 34.52s to kill Revenant Horror V (PB: 30.10s)" or "(NEW PERSONAL BEST! Previous: 36.00s)", and how long the whole quest took. Each can be turned off, and there's a compact style.
- The slayer boss phase display shows your Tarantula's egg sacs (time left and hits) under its health.
- Slayer kill time leaderboard: your slayer personal bests are shared with the Sky2M leaderboard (Slayers → Personal Best → Share Slayer PBs, on by default; bests from before this update are sent the next time you connect). `/s2 leaderboard slayer` shows every boss and tier with its record holder and your time and rank (click a row for its top 10), and `/s2 leaderboard slayer <boss>` shows the top 10 for one boss, e.g. `Revenant Horror V`. Without a connection it shows your own times. The board is also in Discord (`/leaderboard slayer`).
- Slayer PB Leaderboard HUD (Slayers → PB Leaderboard HUD): the kill time standings for your current or last slayer boss (or one you pin), your place, and while your boss is alive a live timer against your PB and the #1 time. Shows during a slayer quest by default (or always, or on slayer islands), with 3 to 10 rows; move it in `/s2 hud`. Offline it keeps the last standings it got.
- Enderman Slayer (Slayers → Enderman): highlights the Yang Glyph (beacon) while a Voidgloom holds it, throws it and after it lands, with a timer until it explodes, plus an optional title warning and line to it; highlights Nukekubi Fixation skulls in gold with an optional line to each; phase numbers (1/3, or 1/6 for tier IV) in the Slayer Boss Phase HUD; hides the smoke, flame and witch particles around endermen in The End; and a line to your Voidgloom Seraph.
- Blaze Slayer (Slayers → Blaze): outlines the Inferno Demonlord and its demons in their Hellion Shield's colour with the shield above them; a dagger HUD with your Twilight and Firedust attunements that can mark the one matching the nearest shield (Hypixel's attunement title is hidden while it shows); hides the "Strike using the ... attunement" and "Your hit was reduced by Hellion Shield!" messages; a Fire Pits warning for tiers III and IV; phase numbers in the Slayer Boss Phase HUD; Clear View, which hides particles and fireballs within 10 blocks of a boss; and a Fire Pillar countdown HUD (move it in `/s2 hud`).
- Diana Rare Mobs (Combat → Diana Rare Mobs). Rare Mob Sharing: when you dig up a Minos Inquisitor or King Minos (or every rare mob, with All Rare Mobs) its coordinates go out in party chat, and rare mobs your party shares get a waypoint, a title and a line from your crosshair. Lootshare Helper: your hits on a shared rare mob are counted, and once you've done 1% of its health (enough to lootshare it) "Lootsharing" over the mob turns from red to cyan and "Loot share secured!" goes out in party chat. Party members who secured it get a cyan ✓ above their head, and whoever spawned the mob a pink one. It also draws the 30 block lootshare radius. Uses the same party messages as other mods, so they see each other's shares and checkmarks. Damage only counts with a Griffin pet out.
- Party Finder Announcements (Sky2M Online → S2M Chat, on by default): when someone opens a new `/s2 pf` listing, the Sky2M server announces it in chat (who is looking for how many more, for what, and their note) with a [JOIN] button (not on your own listings). Turn it off to stop seeing them.

### Changed
- Settings reorganised. Your settings move with them.
  - Categories can have sub-categories in the sidebar, shown when you open the category: Slayers has Blaze and Enderman, Dungeons has one per section, and Misc has Pets (the Pets tab is gone).
  - Dungeons → F7/M7 holds the M7 dragons and relics, the terminal and device solvers, and the 3x3 platform highlight.
  - Misc: Screenshots, Storage Overlay, Collection Tracker (with its Elite rank) and Toggle Sprint (with its HUD) are each one dropdown, and Price Paid is in Item Price Tooltip with the lowest BIN and 3 day average.
  - In every category the dropdowns come before the single toggles; Kills Since Rare Drop is last in Slayers.
- Screenshot uploads go to 0x0.st (kept for at least 30 days) instead of Litterbox. Uguu (3 hours) and Catbox (permanent) can be picked under Misc → Screenshots.
- Warp Shortcuts use short warp commands: every warp name works without /warp (/dhub, /crypts, /garden, ...) and tab-completes, and in the Garden /home, /barn and /tp <plot> work. It applies straight away, and the list of warps to set up is gone.
- New installs start with almost every feature off: turn on what you want in /s2. Options inside a feature keep their defaults, and SBC chat stays on. Existing settings don't change.
- /s2 gui only shows the HUDs whose feature is turned on.
- Performance: the slayer boss scan only runs during a slayer quest and skips non-boss nametags early; starred mob highlighting checks every 4 ticks; SkyBlock item ids are cached instead of copying each item's data; the pickaxe ability reads the tab list every 4 ticks; settings are checked for changes every 5 seconds outside menus (and saved when the game closes); two chat regexes are built once.
- Museum tooltip: your donations are also read from Hypixel's museum API (through SBC) when you join and every 10 minutes, so you don't have to open the museum menus first.
- The jumpscare lasts 1 second.
- `/s2 leaderboard` lists the running event boards plus a clickable Slayer PBs entry, and tab-completes slayer bosses. Event boards keep their names: one called "slayer" still opens that board.

### Fixed
- Pest Highlight didn't find any pests: Hypixel's pests are now an invisible Silverfish or Bat under the pest's name, with a new icon, and the name can be a text display. Pests are found by their name again, and the pest count on the scoreboard is read with the new icon.
- /storage: the mouse wheel scrolled a little, then stopped once an item came under the mouse. Block Scrolling on Items was still on for settings saved before 1.3.4; it is switched off once (you can turn it back on).
- The PB HUD's live timer froze while a Tier 5 Tarantula swapped phases. It now keeps running until the boss's health hits 0.
- Slayer PBs: a Tier 5 Tarantula was two bosses ("Tarantula Broodfather V", then "Conjoined Brood"), so the PB HUD switched to an empty board at the start of each fight. Both phases are now one boss, Tarantula Broodfather V, and older Conjoined Brood times move over to it.
- Screenshot upload: when the host failed (e.g. Litterbox's HTTP 500) its whole error web page was pasted into chat. It now tries once more, then says what went wrong in one line with a [Retry] button.
- Storage overview: smooth-scrolling mice and touchpads barely scrolled (each small wheel step was rounded to nothing).
- Storage overlay and overview: Retain Scroll Position was lost the first time you opened them after starting the game.

### Removed
- Auto Welcome.

## SkyBalls 1.3.6 — 2026-09-28

### Removed
- The SS skip helper (start-click counter and limit) from the Simon Says solver.
- The accessory helper next to the Accessory Bag.
- The profile viewer (`/s2 pv`), and the Profile buttons in `/s2 who` and the friends list.
- The Hide Menu terminal option: the vanilla terminal menu is now always hidden while a solver shows (Melody too, unless its solver is off).

### Fixed
- Simon Says: the SS skip reordering could highlight the wrong buttons and block the right one; a quick correct click on the next button was blocked until the server showed the previous press. Every highlighted button now shows its number in the sequence.
- Terminals: two terminal styles looked the same. The compact one now draws: only the terminal's own cells in a compact grid, with its title, padding and border.
- Cocoon alerts now fire for Special Zealots and other elusive mobs (and names with an apostrophe).
- Items shared in Sky2M chat show their real icon when clicked (off Hypixel too) instead of paper or a barrier.
- Copy Rare Drops (and the big drop animation) now work for every rare drop line: VERY RARE, CRAZY RARE, INSANE, PRAY TO RNGESUS, PET and RNG METER drops, the Garden's RARE CROP lines, RARE REWARD, OUTSTANDING CATCH and Diana's "You dug out a ..." drops.
- The slayer boss phase display only shows your boss's health (or its hits), not nearby pets or damage numbers.

### Changed
- The accessory tooltip is now more complete: it also remembers recombobulated accessories, and shows nothing until your SkyBlock profile is known. "↑ Upgradable" means you own that accessory and a higher tier of it exists.

## SkyBalls 1.3.5 — 2026-09-28

### Added
- Museum tooltip: item tooltips say whether the item is donated to your museum, and which museum category it's in. Look through your Museum's category menus once and it's remembered per profile.
- Accessory tooltip: accessory tooltips say whether you're missing it, already have it, or whether it's an upgrade or downgrade of the one you have from the same family, with the tiers, e.g. "✦ Upgrade (2→3/4)". Look through each page of your Accessory Bag once and it's remembered per profile.

- Sky2M Online (new settings category): replies and a ↩ button in Sky2M chat, highlighted mentions with a ping, @name completion, emoji reactions (hover a message with chat open), item sharing (`/s2 share`, the Share Item key, `[item]`), and clear notices when a message is refused or you're muted.
- `/s2 ignore`, `/s2 unignore`, `/s2 friend add|remove|accept|deny`, and `/s2 friends` with requests and privacy settings. Popups when friends come online.
- `/s2 who` is now a screen with nicknames, ranks, badges, friends, location, AFK, time online and mod version. Your area, server and AFK status are shared (you can turn this off).
- Casino: coinflip, dice, roulette, slots and higher/lower next to blackjack, plus the daily reward (with a reminder), stats and leaderboards (`/s2 casino`, `/s2 casino daily`).
- Profile viewer: `/s2 pv [player] [profile]`.
- Gradient and Chroma nickname styles, badges and supporter symbols before names, capes, and `/s2 cosmetics`.
- Update notices from the Sky2M server (required ones on every join and on the title screen), announcements and the message of the day, feature flags, crash reports (can be turned off) and settings cloud sync (`/s2 settings`).
- Item cooldowns on item slots, the event calendar with reminders (`/s2 calendar`), the accessory helper next to the Accessory Bag, and pest highlight in the Garden.
- `/s2 help` lists every command.

### Changed
- Copy Rare Drops shows what was copied in chat, using Copy Chat's preview settings.
- Sky2M chat logs in on every connection and reconnects with a growing delay, saying "SBC offline" once instead of on every retry. Casino actions are queued to the server's limit of 5 a second.
- Performance: nicknames in nametags and the tab list are worked out once per name change instead of every frame, and HUD text is built once per tick instead of every frame.

### Removed
- The Slayer Tracker HUD.

### Fixed
- The slayer boss phase display never showed when you had a nickname set, because it looked for your nickname instead of your username on the boss's "Spawned by" line. It also no longer needs the sidebar to show your slayer quest, and keeps the colours of multi-line nametags.

## SkyBalls 1.3.4.5 — 2026-09-27

### Fixed
- "Took N bosses to drop" said 0 bosses the first time you got a drop. It now counts every boss since tracking started, and waits a second before counting so the kill that gave the drop is included. Drops in the Rift count for Vampire slayer. After you change worlds, a drop only counts if that slayer has given it before, until you kill another boss.
- Leaderboards and the casino wait for the server to confirm your Minecraft login before sending anything. A leaderboard drop the server refused because you weren't logged in is sent again once after logging back in, so it isn't lost.

## SkyBalls 1.3.4 — 2026-09-27

### Added
- Discord leaderboards: leaderboards run from the Sky2M Discord (for example "most Summoning Eyes this week") count your drops and other chat events through the mod automatically. Enchanted book drops count by their enchantment (a Chimera leaderboard counts Chimera books), and a drop counts once even if Hypixel sends it twice. /s2 leaderboard lists the running ones; /s2 leaderboard <name> shows the standings.

### Changed
- The [S2M] in front of Sky2M messages is light purple instead of dark green.

### Fixed
- Hovering an image link in chat shows just the image, without the link's hover text on top.
- Storage overlay: the mouse wheel still didn't scroll over items whose tooltip is taller than the screen (Tooltip Scroll took it). In the storage overlay and /s2 storageoverview the wheel now always scrolls the storage; Tooltip Scroll's keys still move long tooltips.

## SkyBalls 1.3.3 — 2026-09-27

### Added
- /s2 search is now a new item search: category buttons (All, Storage, Island, Museum, Inventory), sorting by Amount, Price or Rarity (up or down), a $ button with the total value of what's listed, and copies of the same item shown as one entry with the total count. The tooltip lists where each copy is. Clicking an item opens its Ender Chest page or backpack, warps to your island and draws a rainbow box around its chest, or warps to the museum; the item then stays highlighted in menus for a minute (it used to flash for one frame).
- /s2 search remembers the chests on your private island: open a chest and its items are saved (per profile, like your storage). Breaking the chest or turning it into a Minion Chest forgets it.
- /s2 search remembers what's in your museum: browse the museum's category menus in the Hub and the items kept there are saved. Items shown as not donated or taken out are forgotten. Museum items don't count for the craft helper or the portfolio.
- Nicknames now live on shadowisabot.com (run /website in the Sky2M Discord to get a login code) and show for your own name and everyone else's. Once your account is linked there, /s2 nick sets it in game too: /s2 nick <name>, /s2 nick <colour> <name>, /s2 nick rainbow <name>, /s2 nick #hex <name> or /s2 nick off. Without a linked account /s2 nick doesn't show. /s2 togglenick, the nickname editor and the Nickname settings are removed, and everyone's nickname always shows.
- /s2 discord: the link to the Sky2M Discord.
- /s2 casino: blackjack with play money. Everyone starts with $100; bet, then Hit, Stand or Double (blackjack pays 3:2, the dealer stands on 17). If you go broke you get $100 again a day later. A leaderboard beside the table ranks everyone with the mod by most money. The SBC chat server holds the balances and deals the cards, and your Minecraft login is checked, so nobody can edit their money.
- Held Item Model is replaced by a new Held Item editor (Misc > Held Item, or /s2 helditem): an editor over the game where you drag the item to move it (right-drag for depth), scroll to resize it, and use sliders for position, scale, swing speed and rotation, for every item (Global) or just the one in your hand (This Item), with undo and redo. New: an Item Only swing style (the item swings, not your arm), switching an item to its vanilla texture instead of Hypixel's, and the Held Item Update Fix (on by default: the item doesn't dip when Hypixel updates it, and mining isn't interrupted). Your old settings and items saved with /s2 helditem save are copied over; check them in the editor, since positions are measured differently. Swing X/Y/Z, Swing Rotation, No Swing Animation and No Re-equip Animation are gone.
- SBC chat rank announcements: when someone is given a rank prefix or has it removed, SBC chat shows "Steve Has Been Granted [VIP] By Console" (or "Steve's [VIP] Prefix Has Been Removed By Console") with the prefix in its exact colour. Hidden when SBC chat is hidden.

### Fixed
- Mouse Lock now works: it locks with every farming tool (all Theoretical Hoe tiers including Sunflower and Wild Rose, Fungi Cutter, Cactus Knife, Melon and Pumpkin Dicers, Coco Chopper, Gardening Hoes and Axes, Binghoe), goes by the SkyBlock id so renamed tools still lock, and pauses in the Garden's barn. Before, it never locked with Theoretical Hoes (it looked for the tool's id in the item's name) or renamed tools.
- Storage overlay: pages opened after you searched (like /ec 8) didn't show, and searching could hide Ender Chest pages until the search changed.
- Storage overlay: searching left the open page's items in the top left corner, over the other pages.
- Storage overlay: the mouse wheel didn't scroll while over an item. Block Scrolling on Items is now off by default, and Tooltip Scroll no longer takes the wheel from it.
- Storage overlay: the scroll bar keeps the knob under the mouse when clicked or dragged, and reaches the top and bottom.
- Tooltip Scroll took the mouse wheel whenever any tooltip showed (settings, lists, menus). It now only moves tooltips too big to fit on screen.
- /s2 search did nothing off Hypixel, and could be closed again by the chat closing.

## SkyBalls 1.3.2.5 — 2026-09-27

### Added
- Hypixel item emojis in every chat (all, party, guild, private and Sky2M chat; everyone with Sky2M sees the icons): :summoning_eye:, :hyperion:, :enchanted_diamond: (any SkyBlock item id in lower case) show the item's real SkyBlock icon; hover it for the name. The icons are downloaded once from an online source and kept in config/sky2m/item-icons, so they don't need Hypixel's resource pack (without it the Summoning Eye is just paper). Chat > Hypixel Item Emojis.
- Emoji autocomplete shows each emoji's picture next to its name, includes the item emojis, and can be turned off (Chat > Emoji Autocomplete).

### Fixed
- Typing ":" in chat lagged: it listed every emoji. The list is now up to 50 matches (names starting with what you typed first).
- Storage overlay Dark Mode (Misc > Storage Overlay Settings): the backgrounds, slots and scroll bar are drawn dark, with a Dark Mode Shade to pick how dark.

## SkyBalls 1.3.2 — 2026-09-27

### Added
- /s2 opens where you left it: the same category, scroll position and open sections, until you restart the game.
- RNG HUD colours: Farming > Farming RNG HUD has Drop Colour, Pet Rarity Colours and Price Colour; Misc > Item Notification has Use Item Rarity Colour and Name Colour.

### Changed
- Update notifications are checked every minute while you play (was every 10 minutes), so a new release shows in chat within a minute. Checks that find nothing new don't count toward GitHub's limit.
- Current Chat Display ("Chat: All") is drawn under the command and emoji suggestions instead of over them.
- Storage overlay: one scrollable view of every Ender Chest page and backpack with your inventory, a search box (matching pages only, results highlighted) and "Edit Pages" for the normal Storage menu. The open page is the real menu, so clicking, dragging, shift-click and tooltips work as normal, and it stays open while Hypixel switches pages (no mouse jump). New settings under Misc > Storage Overlay Settings (columns, height, scroll, outline, highlight colours). New commands: /s2 storage, /s2 storageoverview, /s2 storagename enderchest|backpack <page> [name]. Pages saved before still show.
- Sky2M is now licensed GPL-3.0-or-later.
- Messages from Discord in Sky2M chat start with the green [S2M] like the rest, then a blue [Discord]: "[S2M] [Discord] [name]: message".

### Fixed
- Item Notification stopped counting (and hid) with a personal compactor putting items into your sacks, with Check Sacks off: each new enchanted item that came and went within 10 seconds was taken for the same one. Only a quick swap (under half a second) is ignored now, once.
- Storage overlay: hovering an item didn't show its name or tooltip (the overlay drew after the game had already drawn this frame's tooltips).
- Collection Tracker went up by millions when you supercrafted (Enchanted Gold Blocks into your sacks were counted, the Gold Ingots taken out weren't). Each "[Sacks]" message is now counted per collection with what went in and what came out together.
- Collection Tracker counted items taken out of your sacks as gathered: they landed in your inventory and looked like a pickup. When the "[Sacks]" message shows them coming out, that pickup is taken back.

## SkyBalls 1.3.1 — 2026-09-27

### Fixed
- Item Notification (and the Collection Tracker) counted items after you opened and closed a menu such as your sacks: Hypixel resends your inventory a moment after a menu closes. They now wait a second after a menu closes or you change area, and items taken out of your sacks (the Sacks menu or /gfs) don't count.
- Putting items back into your sacks showed them as a drop (twice) and added them to the Collection Tracker again (a stack too many). Hypixel puts the same list on several parts of the "[Sacks]" message and it was read for each; each list is now read once, what the message takes out is subtracted, and items that just left your inventory aren't a drop.
- Storage overlay: moving an item could throw it on the ground (releasing the mouse reached the hidden menu, which saw a click outside it). Switching pages no longer jumps the mouse to the middle of the screen and back.

## SkyBalls 1.3.0 — 2026-09-27

### Added
- Hypixel Button (Misc, on by default): a Hypixel button on the title screen, next to Multiplayer, that joins play.hypixel.net in one click.
- Held Item Model > No Re-equip Animation (on by default): the held item doesn't dip and roll back up when Hypixel updates it or you switch items. This was the "roll across the screen" that happened sometimes even with Swing X, Y and Z at 0.

### Changed
- Built-in positional messages are class specific again (on F7/M7): Py Stand Here and Mage Stop for Mage, Arch for Archer, Healer and SS for Healer, Tank for Tank.
- Platform Highlight (3x3) shows whenever you're on F7/M7 (it waited for Goldor's chat line and often didn't show).
- Pickaxe Ability HUD and ready alert only show on the mining islands (Gold Mine, Deep Caverns, Dwarven Mines, Crystal Hollows, Mineshafts), not in the End or on the Crimson Isle.
- Update notifications are checked every 10 minutes while you play (not only when you join, at most every 3 hours), so a new release shows in chat without restarting.
- One RNG HUD: Item Notification items now show in the Farming RNG HUD (renamed RNG HUD) instead of a HUD of their own, and an item already shown as an RNG drop isn't listed twice.
- Collection Tracker: your inventory and sack messages are a live guess on top of the API number, and each API refresh only replaces what it covers, so the total no longer jumps back while the API catches up.
- Storage overlay: pages listed in the Storage menu that aren't saved yet show as boxes you can click to open, and the normal menu shows until there's something to put on the overlay.

### Fixed
- "At SS" was sent again every time you stepped back onto the spot; it's sent once per run.
- Simon Says solver didn't work: it waited for the floor and boss-room detection; it now works anywhere in a dungeon (it only reacts to the Simon Says blocks).
- Copy Chat could copy a line a couple of rows above the one under the mouse; it now uses where chat really drew each line.
- Copy Chat's key set to right click (or another mouse button) did nothing.
- /s2 search, the Storage Search key and saving storage pages did nothing when your server address had a port (play.hypixel.net:25565) or until Hypixel said your Profile ID again; the profile is now remembered and any Hypixel address works. Pages saved before still show.
- Collection Tracker counted too much: items picked up and then moved into your sacks were counted again from the "[Sacks]" message, and a compactor adding the enchanted item a tick before removing the 160 base items counted 160 each time. Gains now count once they've stayed for half a second, and a sack message only adds what didn't just come out of your inventory.
- Item Notification could show the same drop twice (Hypixel swapping the stack out and back, or the drop also going into your sacks).

## SkyBalls 1.2.9 — 2026-09-26

### Added
- Terminals > Hide Menu (on by default): while a terminal is being solved, only the solver shows. The chest, its items, your inventory and item tooltips are hidden, like other terminal solvers. One style shows the terminal's name above the solver, and Melody keeps its lanes and buttons.
- Score Time Message (Dungeons > Score, on by default):, a chat message when the run reaches 270 and 300 score with how long it took and the floor, e.g. "300 score reached in 6m 12s || M7." It no longer needs the 270/300 alerts on, and a run that jumps straight past 300 gets both messages.
- Summoning Eye drops show how many Zealot kills that eye took, on Hypixel's drop message: "RARE DROP! Summoning Eye (Kills: 100)". The Zealot that dropped it is counted too.
- Held Item Model > Swing Rotation: how far the item tilts and rolls when you swing (1 = vanilla, 0 = it doesn't turn). Swing X, Y and Z only move the item, so at 0/0/0 it stayed in place but still did the big forward roll; lower Swing Rotation to shrink that.

### Removed
- The alternative dungeon map (and its Map Style, checkmark, name, scale and colour options). The dungeon map is always the classic map now.

### Changed
- Click in order! colours are now Numbers Next / Second / Third under Terminals (green, yellow and red by default).
- The 1 in 10,000 jumpscare can't happen in Kuudra runs either (it already couldn't in dungeons), or while Sky2M hasn't read your location yet.
- Copy Chat has one setting, Copy Message Key: any key or mouse button (right click by default) copies the message under the mouse. Right-Click To Copy, Shift+right-click and Copy Line Key are gone.
- The "GOLD GOLD GOLD" sound is louder again.

### Fixed
- The dungeon floor still showed as "-" for some players. Sky2M now also reads the sidebar straight from the scoreboard's teams, so it's found even when a scoreboard mod hides or replaces the sidebar, and doesn't take the Dungeon Hub's queue line for the floor. The backup that reads "[MVP++] Name entered The Catacombs, Floor VII!" now matches the message (it has lines of dashes around it) and is kept on the way into the run, and the Floor 7 bosses talking also set floor 7. This fixes F7/M7 positional messages, the Score Display, Platform Highlight and the device solvers when the sidebar can't be read.
- Held Item Model: Swing X/Y/Z and Swing Speed were skipped for players who also run another mod with swing animations, so the item still moved across the screen. Sky2M now applies them last. If it still moves, turn off the other mod's animations.
- Arrow Align misclick protection: when more than one layout fitted, frames that were already right could still be clicked. Only the first layout that fits is used now.
- Nicknames above heads (yours and other Sky2M users') kept the plain name with no colour or font. The nick is now put into the player name tag right where it's made, and also into every entity's name tag, so it shows however the tag was made (vanilla or another mod). A nickname that contains the real username as a word is no longer replaced twice, and text before a skipped partial match (like "2m3sx") is no longer dropped from the name.
- Platform Highlight (3x3) didn't show: it needed the floor from the sidebar and could be switched off by a moment where the tab list area wasn't read. It now uses the F7/M7 detection from chat and the boss, turns on from any Goldor line (or Storm's death) in case the first was missed, and Healer Only uses the Your Class setting.
- Zealot Tracker sometimes counted one Summoning Eye twice, and pasting "RARE DROP! Summoning Eye" into chat counted as a drop. Only Hypixel's own drop line counts now: it has to start the message and "RARE DROP!" has to be bold like Hypixel writes it, which players can't do. The same line arriving twice at once counts once. The tracker also saves when the game closes.
- Copy Chat sometimes copied the message above the one you clicked. It now finds the line under the mouse with the same maths as vanilla chat.
- Quiz solver didn't highlight the answer when it couldn't find the room's corner block; it now uses the dungeon room matching to place the answers.

## SkyBalls 1.2.8.5 — 2026-09-26

### Changed
- Click in order! terminal: the next three numbers are green, yellow and red (they were three greens that were hard to tell apart), in every terminal solver style. Settings still on the old greens are updated; Numbers 1-3 can still be changed.
- Dungeon Case Opening: the "GOLD GOLD GOLD" sound is much louder (about 4x), and plays as soon as the spin starts when it is going to land on a gold (Legendary or better) item, instead of when it stops.

### Fixed
- The dungeon floor wasn't recognised (`/s2 debug` showed "Dungeon floor: -"), so F7/M7 positional messages (Py Stand Here, Mage Stop, SS, ...) didn't show, and anything else that needs the floor (Score Display, dungeon map, device solvers) could break. Sky2M now finds the SkyBlock sidebar with any scoreboard mod, even one that puts its own sidebar in its place, reads the floor even when one of Hypixel's hidden padding characters sits inside "(F7)", and falls back to the "... entered The Catacombs, Floor VII!" message when a run starts. `/s2 debug` also shows the sidebar's title and location line.
- Terminal Solver: terminals could open as the normal menu with no solver, because the solver waited for Sky2M to know you were in a dungeon. It now starts for any terminal on Hypixel (their names only exist in F7/M7).
- Melody (one solver style): with the menu's items hidden, only the lit slots were drawn, so the board and buttons couldn't be seen. Like Melody GUI, every lane and button now has a background cell (Melody Background colour), with the column, pointer and button to press lit on top.
- Arrow Align Block Wrong Clicks still didn't block anything: the solver only ran once the dungeon floor was known. It now runs next to the Arrow Align board in any dungeon, and wrong clicks are stopped before they're sent.

## SkyBalls 1.2.8 — 2026-09-26

### Added
- Dungeon Case Opening at Croesus (Dungeons > Case Opening > Croesus, on by default): the chests you open at Croesus spin too, with that run's floor drops in the reel. Hide Contents In Croesus (on by default) hides what's in those chests in the run's menu so the spin isn't spoiled.

### Changed
- Zealot Tracker: in Total mode the kills line says "Total Kills:" (Session mode still says "Kills:"), and the lines are now kills, Since last eye, then Summoning Eyes.
- Storage Overlay: the top row of each page (the glass panes, Go Back arrow, Close barrier and page buttons) isn't shown any more, only your items.

### Fixed
- Dungeon Case Opening: the chest could still be seen through the spin, and its tooltips drawn over it; the chest is now hidden until the spin ends.
- Terminal Solver: the vanilla terminal showed through. In the panel styles the real menu isn't drawn behind the panel any more; in the other style the terminal's own items and their tooltips are hidden and only the solution shows.
- Arrow Align Block Wrong Clicks: each click on a frame was counted twice, so the last click a frame needed could be blocked as wrong. Clicks are counted once, and frames that are already right can't be clicked (hold shift to click anyway).

## SkyBalls 1.2.7 — 2026-09-26

### Fixed
- With a custom scoreboard mod, Sky2M couldn't read the sidebar, so the dungeon floor and time were unknown: the Score Display stayed at 0, the dungeon map drew rooms at the wrong size and place, and F7/M7 positional messages didn't show. It now finds the SkyBlock sidebar either way.

## SkyBalls 1.2.6 — 2026-09-26

### Added
- Join commands (Misc > Join Commands): `/f0` (Entrance) to `/f7` and `/m1` to `/m7` join that Catacombs floor, and `/t1` to `/t5` join Kuudra (Basic, Hot, Burning, Fiery, Infernal).
- Held Item Model: Swing X, Swing Y and Swing Z. Set them to 0 and the item still rotates when you swing but doesn't move across the screen.
- Screenshot Sharing (Misc): after F2, the "Saved screenshot as ..." message has an [Upload] button. It uploads the picture to Litterbox (or Catbox) and gives you the link with [Send in /s2c] and [Copy Link]; the link previews when hovered.

### Changed
- Positional messages: the built-in spots (Py Stand Here, Mage Stop, Arch/Healer/Tank Stand Here, SS) show on F7 and M7 while Built-in Waypoints is on, instead of only for your class in the right boss phase.
- Terminals and Devices: the Terminal Solver switch is now a Terminal Solver dropdown with three styles. The panel style shows a big centred panel with the terminal's name, a Scale setting, three slot styles (Rect, Bordered Rect, Button) and its colours; you click on the panel, and rubix picks the right mouse button for you.

### Fixed
- Dungeon Case Opening showed almost only enchanted books; the reel now mixes in the floor's drops (Necron's Handle, Giant's Sword, Shadow Fury, master stars, ...) with the chest's real items.
- Teleport maze solver could send you round in a loop back to the pad you came from; the pad you leave now counts as used, like solver.
- The game could crash when entering a dungeon (the dungeon map crashed while logging a player it couldn't match). The same hidden problem in waypoint groups is fixed too.
- Storage Overlay: opening /ec showed the real Ender Chest page underneath the overlay; now only the overlay shows.
- Messages from the Sky2M chat bot showed as "[SkyJew]: [SJ] ..."; they show as Sky2M and [S2M].
- Hovering an ImgBB link in chat (like "Screenshot uploaded: https://ibb.co/...") showed no preview. Links to image pages on ImgBB, Imgur, Gyazo, Lightshot and Postimages now preview the picture on the page.
- Update notifications check the renamed Sky2M GitHub page (they stopped arriving after the rename).

## SkyBalls 1.2.5 — 2026-09-26

### Changed
- SkyJew is now **Sky2M**: `/s2`, `/sky2m`, `/s2c` for Sky2M chat, and [S2M] in chat (the old `/s2` commands are gone). The [S2M] in Sky2M chat is dark green, like Hypixel's "Guild >". Your settings carry over automatically. **Delete the old SkyJew jar** when you install this one, or both will load.
- Ranks ([OWNER], [TESTER], ...) only show in Sky2M chat, and Chat > Custom Chat > Show Ranks turns them off completely. Rank changes made on the website show up right away when the server announces them.
- The Collection Tracker is just two lines now: "Collection: 12,345,678" (with the item's icon), and the next player above you on the Elite leaderboard with how far ahead of you they are.
- The Pickaxe Ability HUD reads Hypixel's Pickaxe Ability tab list widget, instead of guessing from chat. Turn that widget on in Hypixel's tab list settings.
- The Enchanting Runes nickname font is made of letters now (the Unicode enchanting table alphabet), so it shows in every tab list, including other mods'.
- Leap menu: press 1-4 (changeable) to leap to the teammate in that box; each box shows its key.
- Chat image previews work with Discord, Imgur and Gyazo links, show "Loading image..." while downloading, and sit above the link's tooltip.

### Added
- `/s2 bugreport`, `/s2 suggest` and `/s2 feedback`: send a bug report, suggestion or feedback (a title and a description) to the Sky2M team.
- Dungeon Case Opening (Dungeons > Case Opening, off by default): Obsidian and Bedrock chests open like a CS2 case (Dungeon Gambling) and stop on the best item. Legendary or better plays "GOLD GOLD GOLD".
- Item Notification (Misc > Item Notification): Sack Notification as a HUD. When an item on your list goes into your sacks or inventory it shows like the farming RNG HUD ("5x Enchanted Diamond 8.5k"). The list is edited in its own window with item name suggestions (EDIT, or `/s2 itemnotify`).
- Storage Overlay (Misc, on by default): every Ender Chest page and backpack at once in /storage and in any page. Click a page's name to open it; the open page and your inventory work as normal.
- Slot Locking & Binding (Misc): press L over a slot to lock it (it can't be clicked, moved or dropped), and B to bind a hotbar slot to an inventory slot so a shift-click swaps them (Slot Binds).
- Copy Chat (Chat > Copy Chat): right-click a chat message to copy it, Shift+right-click for one line, with a preview. Rank prefixes aren't copied.
- `/s2 toggle <setting>` turns any setting on or off, `/s2 togglenick <player>` hides or shows someone's nickname for you, `/s2 who` lists who is online with the mod, and `/s2 disableall` (or `/s2disableall`) turns everything off after you click to confirm.
- No Swing Animation (Misc > Held Item Model, off by default).
- S2M Chat Ping (Chat > Custom Chat, off by default): a ping when someone sends a message in /s2c.
- Farming RNG HUD: Epic and Legendary slug pets from pests, shown in their rarity colour ("1x Legendary Slug Pet") at a set price of 500k (Epic) and 5m (Legendary).

### Fixed
- `/s2 nick`: picking a preset colour also updates the colour picker and hex box.
- Calendar dates are also added from the menu's own tooltip, so another mod's tooltip code can't stop them showing.
- Mouse Reset puts the cursor in the middle of the screen (it went near the top-left at GUI scales above 1).
- `/s2 log` said the changelog wasn't available; it shows it again.
- No Swing Animation didn't do anything; it works now.

## SkyBalls 1.2.4 — 2026-09-26

### Added
- Update notifications: when a newer SkyJew is out you get "New SkyJew Mod Version 1.2.4 --> 1.2.6" in chat (always the newest one), with a Download link (Misc > Update Notifications).
- Auto Welcome (Misc > Auto Welcome): put players on your list and SkyJew welcomes them when they come online, in guild chat or with /msg, with your own message ({name} is their name). It can also welcome new guild members. Manage the list with `/s2 welcome add|remove <name>` and `/s2 welcome list`.

### Changed
- SkyJew's chat messages start with [SJ] instead of [SkyJew].
- SkyJew ranks ([OWNER], [TESTER] and the ones set on tastyfish.org) now show in front of those players' names in every chat, not only /sjc (Chat > Custom Chat > Ranks In All Chat).
- The Collection Tracker HUD copies Crop Milestones display, for any collection: "Collection Milestones", the item's icon with your collection tier ("Cobblestone 11➜12"), your progress in that tier ("12,345/20,000"), the time to the next tier, Items/Hour and the percentage, then your Elite rank and how much you need to pass the next player. `/s2 trackcollection <item> [goal]` pins one collection with an optional goal (e.g. `/s2 trackcollection wheat 10m`); `/s2 trackcollection` follows what you gather again and `/s2 trackcollection stop` hides it.
- Ranked players can use their own name as a nickname.

### Fixed
- `/s2 nick` Font button: the ◀ arrow went forward too; it now goes back.
- The Enchanting Runes and Illager Runes nickname fonts showed broken characters for anything they don't have (numbers and symbols in the enchanting one); those now use the normal font.
- Rune prices: the lowest BIN list only has runes someone is selling right now, so most rune levels had no price. The price tooltip and Portfolio now fall back to the 3 day average and then to the last price seen (with how long ago), and Portfolio knows the names of runes that are in the 3 day average too.
- Nicknames (with their font) now show in tab lists drawn by other mods too.
- The `/s2 nick` menu couldn't be closed: Esc and Done sent you back to the chat box, or did nothing when the name wasn't allowed. Esc now always closes (a name that isn't allowed just isn't saved) and Done closes once the name is allowed.

## SkyBalls 1.2.3 — 2026-09-26

### Changed
- Dungeon map: new Legit style, now the default. Rooms are redrawn in clean colours with checkmarks, room names or secret counts, bordered player heads with optional names (Holding Leap / Always), and optional extra info under the map. Every colour and size can be changed. The old look is still there as Map Style: Classic.
- Score Display now uses a new score calculation, read straight from the tab list and sidebar, so it no longer depends on the dungeon start being detected. Optional Detailed mode and Force Paul. The 270/300 alerts use it too.
- Terminals: terminal solvers for all six terminals, with misclick blocking (clicks on wrong slots are ignored), first click protection and client prediction. Highlights are still available with Terminal Solver off.
- Devices: Simon Says, Arrow Align and Sharp Shooter (i4) solvers. Simon Says and Arrow Align block wrong clicks (hold Shift to click anyway).
- Blood Camp tracking is improved: a head is only tracked once the Watcher throws it, so the heads hanging on the walls no longer throw off the landing boxes. Adds a position box moved ahead by your ping, box colours and size, offset, spawn tick, interpolation and the Watcher bar (blood mobs left in the boss bar).
- Goldor tick timer counts 50 ticks by default (adjustable).
- `/s2 nick` has a new screen laid out like `/s2 custom`: name and toggles, colour swatches with Rainbow and a custom colour picker, and live TAB / chat / nametag previews.
- `/s2 recipe` only uses the Recipe HUD now; the panel next to the inventory is gone.
- HUDs keep their place relative to the screen when you change GUI scale or window size, instead of piling up at an edge. Storage search fits on the screen at high GUI scale.
- All boxes, lines and text in the world are drawn every frame, so they follow moving mobs and your camera smoothly.
- Last Breath RELEASE plays a bell by default (Bell, Note Block Bell, Ding, XP Orb or None) at full volume.
- Compact chat stacks repeats onto the newest message at the bottom instead of the old one higher up.
- Price tooltips: items sold on the bazaar show the bazaar insta-buy and insta-sell price where the lowest BIN and 3 day average would be (for the whole sack in the Sacks menu).
- The settings title shows the installed version (e.g. SkyJew Mod v1.2.3).
- `/s2 log` opens a changelog window instead of printing in chat: arrows (or the left and right keys) switch versions, and the list scrolls.
- Launchers show the mod as "SkyJew by 2m3s", with 2m3s's head as its icon.

### Added
- Dungeon routes folder: put any route file in `config/skyjew/dungeon route/` (any common route format). Rooms without a route there use the built-in routes. Changes load automatically; `/s2 route reload` and `/s2 route folder` too.
- Water Board: water path and lever previews, next to solver.
- SS skip helper: counts your Simon Says start button clicks above the button and blocks clicks past the limit (default 4).
- Starred mob highlight colour, fill and line width.
- Scrollable tooltips: scroll to move long tooltips (Shift for sideways).
- Toggle Sprint, with a key in Controls and a small HUD.
- "Your Class" option for the built-in positional waypoints, if your class isn't detected.
- `/s2 waypoints`: waypoint editor, with groups per island, ordered waypoints (`/s2 waypoints ordered next|previous|reset`) and import and export.
- `/s2 log`: the changes in the version you have installed, in game.
- Crystal Hollows waypoints: places you find are marked (Mines of Divan, Jungle Temple, Goblin Queen's Den, ...), coordinates in chat become waypoints, and `/s2 crystalwaypoints add|share|remove|clear`.
- Pickaxe ability HUD: cooldown of Mining Speed Boost, Pickobulus and the other abilities, with a ready alert.
- Warp shortcuts: `/dhub` instead of `/warp dhub`, and the same for every warp in Misc > Warp Shortcut List.
- Price Paid tooltip: items you buy on the auction house show what you paid for them.
- Collection tracker, like a farming display but for every collection: while you mine, farm, forage or fish it shows your collection, what you've gained this session (and per hour) and your rank on the Elite collection leaderboard, with how much you need to pass the next player. Enchanted items from compactors count as the items they're made of (Enchanted Cobblestone = 160 Cobblestone).
- /s2 nick fonts: a Font button in the nickname menu with Bold, Italic, Small Caps, Full Width, Bubble, Script, Fraktur, Double Struck, Monospace, Sans Bold, Minecraft's enchanting and illager runes and Uniform. The nickname filter also sees through look-alike letters now.
- Custom Chat > Show SJ Chat: turn off to hide other players' `/sjc` messages.
- SJ chat rank prefixes, tied to the accounts themselves and managed from the tastyfish.org admin page (the mod checks for changes every 5 minutes). [OWNER] and [TESTER] are built in. Nicknames that copy a ranked player's name or a rank are not allowed.
- Portfolio: auction house and bazaar prices have their own buttons (AH: Lowest BIN / 3-day avg, BZ: Sell / Buy price), so all four combinations work.
- Portfolio: new rows get today's lowest BIN (or bazaar buy price) as their buy price; you can still change it.
- Portfolio: click any column header to sort by it, click again to reverse; the sorted column shows an arrow.
- Portfolio: item icons next to names, columns sized to fit so Qty and Buy each no longer overlap, sales can be removed from the Sold list, and the summary shows profit per hour (each row's profit divided by the hours since you added it).

### Fixed
- Portfolio: runes (e.g. Barkshatter Rune III) showed "?" as their price. Runes, pets and enchanted books are now counted and priced by their market ID, and rune names can be typed in.
- Water Board: the line to the next lever jumped around while moving. Only one solver draws it now (the other drew a second line), and it starts from the camera.
- Built-in positional waypoints (Py Stand Here, Mage Stop, ...) didn't show: your class is now read from any tab line with your name and remembered for the run, even as a ghost.
- Sharp Shooter (i4) solver didn't work.
- Pet display was blank when the server address had a port or wasn't exactly hypixel.net, and when Hypixel put icons around "[Lvl N]".
- Calendar real-time dates didn't show: calendar menus and dates written in tooltips are matched more loosely.
- Slayer tracker and boss phase HUDs didn't work: Hypixel's padding emoji in the sidebar broke the matching, and boss nametags are now text displays.
- Last Breath, Ice Spray, masks, arrows, farming tools and other items renamed with `/s2 custom` are still recognised.
- The 1/10,000 jumpscare no longer happens in dungeons.
- Storm pad tick timer was one tick short; it now counts down to 0 on the pad tick.
- Superpairs solver didn't show the cards you had revealed; they now stay visible on their slots.
- Scrollable tooltips are now Tooltip Scroll: smooth panning, WASD / Page Up / Page Down keys, a reset key, speed and smoothness settings (Misc > Tooltip Scroll).

### Removed
- Farming Profit Tracker.

## SkyBalls 1.2.2 — 2026-09-25

### Added
- Leap Menu (Dungeons): a Spirit Leap menu with one box per teammate. Each class has its own colour (Archer orange, Mage blue, Berserk red, Healer purple, Tank green) and corner, and both can be changed.
- Blood Camp (Dungeons): Watcher move prediction with a Move Timer HUD and a "Kill Mobs" title, and kill timers that box where each blood mob lands with a countdown until it spawns.
- Door and key highlight: wither and blood doors are outlined green when your team has the key and red when locked; dropped keys are outlined and announced.
- Score (Dungeons): 270 and 300 score titles, sounds and chat messages, a separate party-chat toggle and editable message for each (sent as "[SJ] ..."), and a Score Display HUD with score, secrets, crypts, deaths and mimic/prince.
- Positional messages: `/s2 posmsg add here|at|in ...` sends a party message when you reach a spot. Built-in waypoints include "Py Stand Here" at 95, 165.5, 94.4 during Storm on floor 7 (Mage only), "Mage Stop" at 34, 169, 65 during Storm (Mage only), "Arch Stand Here" at 102-104, 168, 49 during Storm (Archer only), "Tank Stand Here" at 109, 170, 93 during Storm (Tank only), "Healer Stand Here After Lighting" at 58, 169, 66 during Storm (Healer only), and "SS" during Goldor until Necron (Healer only): the block at 109, 120, 93 is highlighted and standing at 108, 120, 93 sends "At SS" to party chat once. Radius messages draw a ring.
- `/s2 route import`: imports routes from your clipboard or a file (common route formats).
- Last Breath release cue: a sound and RELEASE title once you have charged Last Breath for 5 server ticks (adjustable).
- Misc > Random: Low Fire (lowers the burning overlay) and Hide Explosions.
- Platform Highlight (3x3) (Dungeons): one box over the floor 7 3x3 platform (x 53-55, z 113-115) from when Goldor starts, with Healer Only, style and colour options.
- Pristine Record (Mining): remembers your highest pristine proc, overall and per gemstone, and alerts on a new PB. `/s2 pristine` lists them.
- Portfolio (`/s2 portfolio`): track items you own (e.g. pet skins) with live prices. Quantities are counted from your inventory and every Ender Chest / backpack page you have opened, plus an extra amount you can type. Set a buy price to see profit/loss. Auction and bazaar sales of tracked items can be logged (asking first or automatically), value history is saved every 30 minutes with an in-game graph, and Export CSV writes portfolio.csv, history.csv and sold.csv for Excel.
- `/s2 recipe` now works like craft helper: the panel next to your inventory has -/+ buttons for the amount (Shift 10, Ctrl 64), and a movable Recipe HUD shows the item and the base ingredients you still need while you play (Misc > Recipe HUD).
- Misc > Player Size: make yourself, other players, or both smaller or bigger (client side).
- Misc > Held Item Model: move, rotate and scale the item in your hand and change swing speed; `/s2 helditem save` stores settings for one item.

### Changed
- Splits now work: Blood Open, Blood Clear, Portal Entry, each boss phase and Total, with Boss Entry, tick times, per-floor personal bests and a "took" message after each split.
- Mask timers: Spirit, Bonzo and Phoenix always show invincibility time, cooldown or ready, counted in server ticks, with your Bonzo cooldown read from the mask. Optional party announce.
- Nicknames now also replace your name in Hypixel's name lines above heads, not just the vanilla nametag.
- Starred mob boxes no longer show through walls.
- The puzzle solvers are replaced: Ice Fill (with optional shorter paths), Boulder, Creeper Beams, Three Weirdos, Quiz, Teleport Maze, Water Board (with optional faster solutions) and Blaze. Tic Tac Toe and Silverfish keep their solvers.

### Fixed
- SkyJew now reads chat straight from the server, so it still sees [BOSS] and [NPC] lines when another mod hides them. This was why Simon Says, splits, boss tick timers, the dungeon score and the map did not start.
- Simon Says also turns on near the device on floor 7 if the Maxor message was missed.
- Terminal solver highlights are drawn with the slots, so mods that hide tooltips in terminals no longer hide them.
- The dungeon map now updates whenever Hypixel sends a map update, not only when a room is identified.
- The dungeon floor is read correctly from the sidebar ("Floor pattern doesn't match").
- Beacon beams from mods built for Minecraft 26.1 (such as quiz and terminal beams) no longer show the missing texture.
- The "Kills Since Rare Drop" setting was not saved.
- Storage search (`/s2 search`) kept one storage for every profile, so your ironman showed your main profile's items. Each SkyBlock profile now has its own storage (reopen your Ender Chest and backpacks once per profile).

## SkyBalls 1.2.1 — 2026-09-25

### Fixed
- The Zealot Tracker could count zealots other players killed right next to you. A kill now only counts when you also get the Combat XP for it.
- The Item Price Tooltip didn't show NPC sell prices. The lines are now in the order NPC Sell Price, Lowest BIN Price, 3 Day Avg. Price, and the settings are in the same order.

## SkyBalls 1.2 — 2026-09-25

### Added
- Commands are no longer case-sensitive: `/SJ GUI` works the same as `/s2 gui`.
- Item Price Tooltip (Misc): 3 day average price, lowest BIN and NPC sell price on SkyBlock items.
- Current chat display: shows which chat you're typing in (All, Party, Guild, Officer, Co-op, a private conversation or SkyJew chat) above the chat box.
- Ultrasequencer order numbers: every slot shows its place in the order, with the next one in yellow.

### Changed
- The zealot counter is now a Zealot Tracker in the style of trackers: kills, Summoning Eyes and kills since your last eye. Click Total / This Session while your inventory is open to switch. Only your own kills count, including Hyperion multi-kills.
- HUD elements no longer have a background by default. Right-click any HUD in `/s2 gui` to turn its background on.
- In every settings section, dropdowns are now listed above the single toggles.
- The Enchanting tab has moved into Misc as the Experimental Table section. Your settings carry over.
- Settings now save as soon as you change them, not only when the settings screen closes.
- The "no custom skin" barrier is now the first slot in the helmet skin picker.
- In the helmet skin picker, animated heads only animate when you hover or select them.
- The README is much shorter.

### Removed
- The Alchemy tab and the Alchemy 50 Estimate HUD.
- The Hunting tab (Safari Critter Tracker and Hunting Box Value), for now.

### Fixed
- Animated helmet skins (Celestial Necron/Storm/Goldor, Golden Dragon Swap Plushies and every other animated head) couldn't be applied: selecting one cleared the skin instead. They now apply, wait for each frame to load instead of flashing Steve, and Cancel restores them properly. Skins that fail to load are retried.
- The zealot counter counted other players' kills.
- The item rarity style went back to Square after restarting the game.
- The Chronomatron solver didn't highlight anything.
- Calendar real-time dates didn't show in the calendar menus.

## SkyBalls 1.1 — 2026-09-25

### Added

**General**
- `/s2 gui` can now move and resize every HUD element, not just a few. Elements snap to the screen edges and can't be dragged off screen.
- Right-click any HUD in `/s2 gui` to turn its background on or off.
- `/s2 keys` now has full command keybinds (keybinds, macros and profiles). Your old command keys are migrated automatically.
- `/s2 custom` has been rebuilt with item customisation: custom names, dyes (including animated dyes), armor trims and helmet textures.
- `/s2 recipe <item> [amount]` shows a craft helper. It shows the full recipe tree and what you still need, counting items in your storage. It also has `/s2 recipe amount <n>` and `/s2 recipe clear`.
- Item Rarity is now a dropdown with style and opacity options. It works in your inventory, in containers and on the hotbar.
- SkyBlock calendar time and a date calculator.
- Nicknames now show above players' heads and in the tab list for everyone using SkyJew. Hovering a nickname shows the player's real name. Offensive nicknames are blocked.
- SJ chat now shows each player's SkyBlock level in its level colour. Hovering a name shows the real name, and clicking starts a `/msg`.
- `/sjc <message>` sends a message to SJ chat. `/chat sj` switches your chat to SJ chat, and `/chat <anything else>` switches back.

**Pets**
- The pet HUD now shows overflow levels automatically from the tab list. You no longer need to open the Pets menu. It also shows progress to the next level.
- Pet display background option.

**Combat**
- Arrow counter: your selected arrow and how many are left in your quiver.
- Zealot counter: zealot kills, kills since your last Summoning Eye and eyes dropped.
- Legion display: how many players are in Legion range.
- Cocoon alert for slayer bosses, slayer minibosses, elusive mobs and important bosses.
- Rare drops: copy drop messages and show an animation for valuable drops.

**Slayer**
- Slayer tracker: progress to spawning the boss, XP to your next level and session totals.
- Boss phase display showing your boss's nametag lines (Voidgloom hits, Inferno attunement and so on).

**Garden**
- Yaw, pitch and facing direction HUD (Garden only).
- Pest cooldown, blocks-per-second and special drop animation.
- Mouse lock can be set to only work in the Garden.

**Other skills**
- Fishing, mining (Crystal Hollows map, Mineshaft timer), foraging, alchemy, enchanting, runecrafting and hunting features.

**Dungeons** (ported)
- Dungeon map with player heads and room names.
- Puzzle solvers: Tic Tac Toe, Three Weirdos, Creeper Beams, Water Board, Blaze, Boulder, Ice Fill, Silverfish, Trivia and Teleport Maze.
- Secret waypoints.
- Floor 7 terminal and device solvers.
- Splits, tick timers, mask timers and an M7 debuff alert.
- Highlight starred mobs: draws a box around ✯ mobs, visible through walls.
- Secret routes. Rooms without your own route use the built-in routes.
  - `/s2 route start` records a route automatically: secrets, levers, etherwarps, superbooms, pearls and mined blocks. `/s2 route stop` saves it.
  - `/s2 route next` / `back` step through a route, and `/s2 route clear` deletes your route for the current room.
  - All your routes are saved in one file. `/s2 export` writes them to `routes-export.json` and copies them to your clipboard.

**Party**
- Party commands.

### Changed
- The notes screen (`/s2 notes`) has been rebuilt with a proper multi-line editor and autosave.
- The cocoon alert no longer has a mob list text box. It alerts for important mobs only.
- The commission HUD now looks. Its background toggle is now saved.

### Removed
- The "you have been ratted" start-up screen and its sound.
- The slayer profit tracker, for now.

### Fixed
- HUDs saved off screen (such as the zealot counter) now appear on screen.
- The zealot counter never counted kills.
- The arrow counter didn't detect your arrows.
- Pet level was shown twice in the pet HUD.
- Item rarity backgrounds didn't show in the player inventory.
- Calendar time was wrong.
- `/s2 search` still showed the first page's items on later pages.
- Image link previews in SJ chat stopped showing on hover.
- Other players' nicknames in the tab list.
- A crash on start-up when items were created too early.
- A crash from nicknames being applied repeatedly in the tab list.

## SkyBalls 1 — 2026-09-25

First release.

- Farming RNG tracker and HUD.
- Storage search (`/s2 search`).
- Custom item tools (`/s2 custom`).
- Command keys (`/s2 keys`).
- Notes (`/s2 notes`).
- Main `/s2` GUI.
- Version checker.
