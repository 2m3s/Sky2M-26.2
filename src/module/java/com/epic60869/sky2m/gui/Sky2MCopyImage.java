package com.epic60869.sky2m.gui;

import com.epic60869.sky2m.sim.compat.McRender;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;

import javax.imageio.ImageIO;
import java.awt.GraphicsEnvironment;
import java.awt.Image;
import java.awt.Toolkit;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.Transferable;
import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

/**
 * Copies part of the screen to the clipboard as a picture, for a menu's Copy button: paste it straight into Discord.
 * The last frame is read back, cut to the menu's window and handed to the clipboard. Minecraft runs Java without a
 * desktop (headless), so Java's own clipboard usually can't take images; then the picture is saved as a PNG and the
 * system's clipboard tool takes it (PowerShell on Windows, osascript on macOS, wl-copy or xclip on Linux).
 */
public final class Sky2MCopyImage {
    private Sky2MCopyImage() {}

    /**
     * Copies the GUI rectangle x, y, w, h. {@code done} runs on the game thread with null when it worked, else what
     * went wrong.
     */
    public static void copy(int x, int y, int w, int h, Consumer<String> done) {
        Minecraft mc = Minecraft.getInstance();
        double scale = mc.getWindow().getGuiScale();
        Screenshot.takeScreenshot(McRender.mainRenderTarget(mc), image -> {
            BufferedImage out;
            try (image) {
                int x0 = Math.clamp((int) Math.round(x * scale), 0, image.getWidth() - 1);
                int y0 = Math.clamp((int) Math.round(y * scale), 0, image.getHeight() - 1);
                int x1 = Math.clamp((int) Math.round((x + w) * scale), x0 + 1, image.getWidth());
                int y1 = Math.clamp((int) Math.round((y + h) * scale), y0 + 1, image.getHeight());
                out = new BufferedImage(x1 - x0, y1 - y0, BufferedImage.TYPE_INT_RGB);
                for (int py = y0; py < y1; py++) {
                    for (int px = x0; px < x1; px++) out.setRGB(px - x0, py - y0, image.getPixel(px, py) & 0xFFFFFF);
                }
            } catch (RuntimeException e) {
                done.accept("couldn't read the screen");
                return;
            }
            BufferedImage picture = out;
            Thread thread = new Thread(() -> {
                String error = toClipboard(picture);
                mc.execute(() -> done.accept(error));
            }, "Sky2M copy image");
            thread.setDaemon(true);
            thread.start();
        });
    }

    /** Puts the picture on the clipboard; null when it worked, else why not. */
    static String toClipboard(BufferedImage image) {
        if (!GraphicsEnvironment.isHeadless()) {
            try {
                Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new Picture(image), null);
                return null;
            } catch (RuntimeException ignored) {
                // Fall through to the system's own tool.
            }
        }
        Path file;
        try {
            file = Files.createTempFile("sky2m-copy-", ".png");
            ImageIO.write(image, "png", file.toFile());
            file.toFile().deleteOnExit();
        } catch (Exception e) {
            return "couldn't save the picture";
        }
        String path = file.toAbsolutePath().toString();
        String os = System.getProperty("os.name", "").toLowerCase(Locale.ROOT);
        {
            if (os.contains("win")) {
                // SetDataObject(..., true) keeps the picture on the clipboard after PowerShell exits.
                String quoted = "'" + path.replace("'", "''") + "'";
                return run("powershell", "-NoProfile", "-NonInteractive", "-STA", "-Command",
                    "Add-Type -AssemblyName System.Windows.Forms; Add-Type -AssemblyName System.Drawing; "
                        + "$img = [System.Drawing.Image]::FromFile(" + quoted + "); "
                        + "[System.Windows.Forms.Clipboard]::SetDataObject($img, $true); $img.Dispose()");
            }
            if (os.contains("mac")) {
                return run("osascript", "-e", "set the clipboard to (read (POSIX file \"" + path.replace("\"", "\\\"") + "\") as «class PNGf»)");
            }
            String wayland = run("sh", "-c", "wl-copy --type image/png < \"$0\"", path);
            return wayland == null ? null : run("xclip", "-selection", "clipboard", "-t", "image/png", "-i", path);
        }
    }

    private static String run(String... command) {
        try {
            Process process = new ProcessBuilder(command).redirectErrorStream(true).start();
            process.getInputStream().readAllBytes();
            if (!process.waitFor(15, TimeUnit.SECONDS)) {
                process.destroy();
                return "the clipboard tool took too long";
            }
            return process.exitValue() == 0 ? null : "the clipboard tool failed";
        } catch (Exception e) {
            return "no clipboard tool (" + command[0] + ")";
        }
    }

    private record Picture(BufferedImage image) implements Transferable {
        @Override
        public DataFlavor[] getTransferDataFlavors() {
            return new DataFlavor[]{DataFlavor.imageFlavor};
        }

        @Override
        public boolean isDataFlavorSupported(DataFlavor flavor) {
            return DataFlavor.imageFlavor.equals(flavor);
        }

        @Override
        public Object getTransferData(DataFlavor flavor) {
            return (Image) image;
        }
    }
}
