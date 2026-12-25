package com.epic60869.sky2m.core.update;

import com.epic60869.sky2m.core.CoreInfo;
import com.epic60869.sky2m.core.module.ModuleManager;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/**
 * The title screen's Update Sky2M menu: the newest Main build and the newest Testing build (a GitHub pre-release), side
 * by side. The newer of the two is green, the other red; one that isn't newer than the running build can't be picked.
 */
public final class ChannelScreen extends Screen {
    private final Screen parent;

    public ChannelScreen(Screen parent) {
        super(Component.literal("Update Sky2M"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        Release main = CoreUpdater.latestMain(), testing = CoreUpdater.latestTesting();
        int newest = Math.max(main == null ? -1 : main.build(), testing == null ? -1 : testing.build());
        int y = height / 2 - 10;
        addRenderableWidget(channel("Main", main, newest, width / 2 - 155, y));
        addRenderableWidget(channel("Testing", testing, newest, width / 2 + 5, y));
        addRenderableWidget(Button.builder(Component.literal("Back"), b -> onClose()).bounds(width / 2 - 75, y + 34, 150, 20).build());
    }

    private Button channel(String name, Release r, int newest, int x, int y) {
        boolean pick = CoreUpdater.newer(r);
        ChatFormatting colour = r != null && r.build() == newest && pick ? ChatFormatting.GREEN : ChatFormatting.RED;
        String label = r == null ? name + ": none" : name + " (build " + r.build() + ")";
        Button button = Button.builder(Component.literal(label).withStyle(colour), b -> {
            UpdateScreen screen = new UpdateScreen(r);
            Minecraft.getInstance().gui.setScreen(screen);
            screen.start();
        }).bounds(x, y, 150, 20).build();
        String tip;
        if (r == null) {
            tip = name.equals("Main") ? "No signed main build on GitHub yet." : "No testing build on GitHub yet.";
        } else if (!pick) {
            tip = "You already have build " + ModuleManager.build() + ", which is this one or newer.";
        } else {
            tip = (r.testing() ? "A test build from the testing branch: newest features, may have bugs. " : "The normal release. ")
                + (r.coreHash().equals(CoreInfo.CORE_HASH)
                    ? "Installs now, the game stays open."
                    : "It changes Sky2M's core, so it downloads now and installs the next time you start the game.");
        }
        button.setTooltip(Tooltip.create(Component.literal(tip)));
        button.active = pick && !CoreUpdater.busy();
        return button;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        super.extractRenderState(graphics, mouseX, mouseY, delta);
        graphics.centeredText(font, title, width / 2, height / 2 - 50, 0xFFFFFFFF);
        graphics.centeredText(font, Component.literal("You have build " + ModuleManager.build() + ". Pick the one to install:"),
            width / 2, height / 2 - 32, 0xFFAAAAAA);
    }

    @Override
    public void onClose() {
        Minecraft.getInstance().gui.setScreen(parent);
    }
}
