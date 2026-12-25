package com.epic60869.sky2m.core.update;

import com.epic60869.sky2m.core.module.ModuleManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;

/**
 * "Updating Sky2M": downloads the picked build's feature module, swaps it in and reloads the game's resources, all
 * without closing the game (a build that changes the core is downloaded and waits for the next start). Opened from the
 * title screen's Update Sky2M menu ({@link ChannelScreen}); in dev, with no build, it reloads the build output.
 */
public final class UpdateScreen extends Screen {
    private final boolean reloadOnly;
    private final Release release;
    private volatile double progress;
    private String line = "Downloading...";
    private boolean finished;

    /** Dev: reloads the features from the build output. */
    public UpdateScreen(boolean reloadOnly) {
        this(null, reloadOnly);
    }

    /** Installs {@code release} (main or testing). */
    public UpdateScreen(Release release) {
        this(release, false);
    }

    private UpdateScreen(Release release, boolean reloadOnly) {
        super(Component.literal(release == null ? "Updating Sky2M" : "Updating Sky2M to " + (release.testing() ? "testing " : "") + "build " + release.build()));
        this.release = release;
        this.reloadOnly = reloadOnly;
    }

    @Override
    protected void init() {
        if (finished) {
            addRenderableWidget(Button.builder(Component.literal("Back"), b -> onClose())
                .bounds(width / 2 - 75, height / 2 + 30, 150, 20).build());
        }
    }

    public void start() {
        if (reloadOnly) {
            line = "Updating Sky2M...";
            Minecraft.getInstance().execute(() -> finish(ModuleManager.reloadSame()));
        } else if (release != null) {
            CoreUpdater.install(release, p -> progress = p, this::finish);
        } else {
            CoreUpdater.installModule(p -> progress = p, this::finish);
        }
    }

    private void finish(String error) {
        Minecraft mc = Minecraft.getInstance();
        if ("restart".equals(error)) {
            line = "Build " + release.build() + " changes Sky2M's core: it installs by itself the next time you start the game.";
            finished = true;
            rebuildWidgets();
            return;
        }
        if (error != null) {
            line = error;
            finished = true;
            rebuildWidgets();
            return;
        }
        line = "Reloading resources...";
        // The module's textures, sounds and text come from its own resource pack: reload so the new ones are used.
        mc.reloadResourcePacks().thenRun(() -> mc.execute(() -> mc.gui.setScreen(new TitleScreen())));
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        super.extractRenderState(graphics, mouseX, mouseY, delta);
        graphics.centeredText(font, title, width / 2, height / 2 - 30, 0xFFFFFFFF);
        graphics.centeredText(font, Component.literal(line), width / 2, height / 2 - 10, 0xFFAAAAAA);
        if (!finished && !reloadOnly && progress > 0) {
            int w = 200, x = width / 2 - w / 2, y = height / 2 + 6;
            graphics.fill(x, y, x + w, y + 4, 0xFF333333);
            graphics.fill(x, y, x + (int) (w * Math.min(1, progress)), y + 4, 0xFF55FF55);
        }
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return finished;
    }

    @Override
    public void onClose() {
        Minecraft.getInstance().gui.setScreen(new TitleScreen());
    }
}
