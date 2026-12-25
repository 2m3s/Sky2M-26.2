package com.epic60869.sky2m.core;

import com.epic60869.sky2m.core.hook.HookSlot;
import com.epic60869.sky2m.core.module.ModuleManager;
import com.epic60869.sky2m.core.update.CoreUpdater;
import com.epic60869.sky2m.core.update.UpdateScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.fabricmc.loader.api.entrypoint.PreLaunchEntrypoint;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;

/**
 * The part of Sky2M that Fabric loads and that never reloads: the mixins, the module loader and the updater. Every
 * feature lives in the feature module, which this loads at startup and can swap for a newer build while the game runs.
 */
public final class Sky2MCore implements PreLaunchEntrypoint, ClientModInitializer {
    private static boolean prepared;

    @Override
    public void onPreLaunch() {
        prepared = true;
        ModuleManager.prepare();
    }

    @Override
    public void onInitializeClient() {
        if (!prepared) ModuleManager.prepare();
        ModuleManager.start();
        CoreUpdater.init();
        ClientLifecycleEvents.CLIENT_STOPPING.register(client -> {
            ModuleManager.onExit();
            CoreUpdater.onExit();
        });
        ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
            if (screen instanceof TitleScreen) {
                addTitleButton(screen, width, height);
                devAutoReload(client);
            }
        });
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
            dispatcher.register(ClientCommands.literal("s2core")
                .executes(c -> {
                    status();
                    return 1;
                })
                .then(ClientCommands.literal("check").executes(c -> {
                    CoreUpdater.checkNow();
                    say(Component.literal("Checking for a new Sky2M build...").withStyle(ChatFormatting.GRAY));
                    return 1;
                }))));
    }

    /**
     * The title screen's Update Sky2M button, always in the bottom-left corner: green when the main or the testing
     * channel has a newer build (click to pick one), gold when one installs on the next start, red when there's none
     * (click to check again). It follows the updater's state while the title screen is open.
     */
    private static void addTitleButton(net.minecraft.client.gui.screens.Screen screen, int width, int height) {
        Button button = Button.builder(Component.empty(), b -> pressUpdate()).bounds(4, height - 34, 150, 20).build();
        refreshUpdateButton(button);
        Screens.getWidgets(screen).add(button);
        ScreenEvents.afterTick(screen).register(s -> refreshUpdateButton(button));
    }

    private static boolean devReload() {
        return System.getProperty("sky2m.module") != null && ModuleManager.canReload();
    }

    private static void pressUpdate() {
        Minecraft mc = Minecraft.getInstance();
        if (CoreUpdater.updateWaiting()) mc.gui.setScreen(new com.epic60869.sky2m.core.update.ChannelScreen(mc.gui.screen()));
        else if (devReload()) open(true);
        else if (CoreUpdater.state() == CoreUpdater.State.IDLE) CoreUpdater.checkNow();
    }

    private static void refreshUpdateButton(Button button) {
        CoreUpdater.State state = CoreUpdater.state();
        var r = CoreUpdater.available();
        String label, tip;
        ChatFormatting colour;
        if (state == CoreUpdater.State.WORKING || CoreUpdater.busy()) {
            label = "Downloading update...";
            colour = ChatFormatting.GOLD;
            tip = "Sky2M is downloading the new build.";
        } else if (CoreUpdater.updateWaiting()) {
            var main = CoreUpdater.latestMain();
            var testing = CoreUpdater.latestTesting();
            int newest = Math.max(CoreUpdater.newer(main) ? main.build() : -1, CoreUpdater.newer(testing) ? testing.build() : -1);
            label = "Update Sky2M (build " + newest + ")";
            colour = ChatFormatting.GREEN;
            tip = "A new Sky2M build is out. Click to pick Main or Testing.";
        } else if (state == CoreUpdater.State.RESTART_READY && r != null) {
            label = "Restart to update Sky2M";
            colour = ChatFormatting.GOLD;
            tip = "Build " + r.build() + " changes Sky2M's core, which can't load into a running game. "
                + "It is downloaded and installs by itself the next time you start the game.";
        } else if (devReload()) {
            label = "Update Sky2M (dev)";
            colour = ChatFormatting.GREEN;
            tip = "Reloads Sky2M's features from the build output. The game stays open.";
        } else if (CoreUpdater.checking()) {
            label = "Checking for updates...";
            colour = ChatFormatting.RED;
            tip = "Asking GitHub for a new Sky2M build.";
        } else {
            label = "Update Sky2M";
            colour = ChatFormatting.RED;
            tip = "No update right now: you have build " + ModuleManager.build() + ". Click to check again.";
        }
        if (label.equals(button.getMessage().getString())) return; // each label has one colour and tooltip
        button.setMessage(Component.literal(label).withStyle(colour));
        button.setTooltip(Tooltip.create(Component.literal(tip)));
        button.active = !label.startsWith("Downloading") && !label.startsWith("Restart");
    }

    private static int devReloadsLeft = Integer.getInteger("sky2m.devAutoReload", 0);

    /**
     * Dev check of live reloading without clicking: {@code -Dsky2m.devAutoReload=<n>} reloads the module n times on the
     * title screen (with a resource reload each time), logs the result and the leak count, then closes the game.
     */
    private static void devAutoReload(Minecraft mc) {
        if (devReloadsLeft <= 0) return;
        int n = devReloadsLeft--;
        mc.execute(() -> {
            long t0 = System.nanoTime();
            String error = ModuleManager.reloadSame();
            long ms = (System.nanoTime() - t0) / 1_000_000L;
            org.slf4j.LoggerFactory.getLogger("Sky2M").info("[Sky2M] dev reload {}: {} in {} ms, {}/{} hooks, {} old modules still in memory",
                n, error == null ? "ok" : error, ms, HookSlot.installedCount(), HookSlot.count(), ModuleManager.leakedModules());
            mc.reloadResourcePacks().thenRun(() -> mc.execute(() -> {
                if (devReloadsLeft > 0) mc.gui.setScreen(new TitleScreen());
                else {
                    org.slf4j.LoggerFactory.getLogger("Sky2M").info("[Sky2M] dev reload done, {} old modules still in memory", ModuleManager.leakedModules());
                    if (Boolean.getBoolean("sky2m.devExitAfterReload")) mc.stop();
                    else mc.gui.setScreen(new TitleScreen());
                }
            }));
        });
    }

    private static void open(boolean reloadOnly) {
        UpdateScreen screen = new UpdateScreen(reloadOnly);
        Minecraft.getInstance().gui.setScreen(screen);
        screen.start();
    }

    private static void status() {
        ModuleManager.Source s = ModuleManager.source();
        say(Component.literal("Sky2M core build " + CoreInfo.BUILD + " (" + CoreInfo.CORE_HASH.substring(0, Math.min(12, CoreInfo.CORE_HASH.length())) + ")")
            .withStyle(ChatFormatting.AQUA));
        say(Component.literal("Feature module: build " + ModuleManager.build() + (s != null && s.isJar() ? " (" + s.primary().getFileName() + ")" : "")
            + ", " + HookSlot.installedCount() + "/" + HookSlot.count() + " hooks").withStyle(ChatFormatting.GRAY));
        say(Component.literal("Update: " + CoreUpdater.state() + (CoreUpdater.available() != null ? " (build " + CoreUpdater.available().build() + ")" : ""))
            .withStyle(ChatFormatting.GRAY));
        int leaked = ModuleManager.leakedModules();
        if (leaked > 0) say(Component.literal(leaked + " replaced module(s) are still in memory").withStyle(ChatFormatting.YELLOW));
        if (!ModuleManager.lastError().isEmpty()) say(Component.literal("Last error: " + ModuleManager.lastError()).withStyle(ChatFormatting.RED));
    }

    private static void say(Component text) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null) mc.player.sendSystemMessage(text);
    }
}
