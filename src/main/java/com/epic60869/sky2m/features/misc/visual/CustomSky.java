package com.epic60869.sky2m.features.misc.visual;

import com.epic60869.sky2m.features.qol.VisualTweaks;
import com.mojang.blaze3d.PrimitiveTopology;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.ColorTargetState;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.platform.BlendFactor;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.Properties;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * QoL > Visual Tweaks > Custom Skies: skies from resource packs in the OptiFine / MCPatcher format, drawn over the
 * normal sky colour and under the sun, moon and stars. A pack puts {@code sky1.properties}, {@code sky2.properties}
 * ... in {@code assets/minecraft/optifine/sky/world0/} (or {@code mcpatcher/sky/world0/}), each one layer:
 *
 * <ul>
 * <li>{@code source}: the texture, a 3x2 cube map (bottom, top, south / north, east, west); default {@code skyN.png}
 * next to the file. {@code ./name.png} is next to the file, {@code textures/...} or {@code namespace:path} anywhere.</li>
 * <li>{@code startFadeIn}, {@code endFadeIn}, {@code startFadeOut}, {@code endFadeOut} ({@code hh:mm}): when the layer
 * shows. None: always. Without {@code startFadeOut} the fade out takes as long as the fade in, ending at
 * {@code endFadeOut} (what most packs do for their night layer).</li>
 * <li>{@code blend}: alpha, add (default), subtract, multiply, dodge, burn, screen, overlay or replace.</li>
 * <li>{@code rotate} (default true), {@code speed} (default 1) and {@code axis} (default {@code 0 0 1}): turning with
 * the sun. Like OptiFine, the axis {@code x y z} is read as {@code (z, y, -x)}, and a speed that isn't a whole number
 * starts each day where the last one left off.</li>
 * <li>{@code weather}: clear (default), rain and/or thunder.</li>
 * </ul>
 *
 * Biomes, heights, days and transition aren't supported. Only the overworld sky (world0) is used; Hypixel's islands
 * are all overworld skies.
 */
public final class CustomSky {
    private static final String[] FOLDERS = {"optifine/sky/world0", "mcpatcher/sky/world0"};
    private static final Pattern SKY_FILE = Pattern.compile("sky(\\d+)\\.properties$");
    private static final Pattern TIME = Pattern.compile("^\\s*(\\d{1,2}):(\\d{2})\\s*$");

    /** OptiFine's blend modes: the blend function and how the layer's brightness is passed (as alpha or as colour). */
    public enum Blend {
        ALPHA(BlendFactor.SRC_ALPHA, BlendFactor.ONE_MINUS_SRC_ALPHA, true),
        ADD(BlendFactor.SRC_ALPHA, BlendFactor.ONE, true),
        SUBTRACT(BlendFactor.ONE_MINUS_DST_COLOR, BlendFactor.ZERO, false),
        MULTIPLY(BlendFactor.DST_COLOR, BlendFactor.ONE_MINUS_SRC_ALPHA, false),
        DODGE(BlendFactor.ONE, BlendFactor.ONE, false),
        BURN(BlendFactor.ZERO, BlendFactor.ONE_MINUS_SRC_COLOR, false),
        SCREEN(BlendFactor.ONE, BlendFactor.ONE_MINUS_SRC_COLOR, false),
        OVERLAY(BlendFactor.DST_COLOR, BlendFactor.SRC_COLOR, false),
        REPLACE(null, null, true);

        final BlendFactor src, dst;
        /** True: brightness goes in alpha (1, 1, 1, a). False: in colour (a, a, a, 1), or (a, a, a, a) for multiply. */
        final boolean alphaFade;

        Blend(BlendFactor src, BlendFactor dst, boolean alphaFade) {
            this.src = src;
            this.dst = dst;
            this.alphaFade = alphaFade;
        }

        static Blend parse(String value) {
            if (value == null || value.isBlank()) return ADD;
            try {
                return valueOf(value.trim().toUpperCase(Locale.ROOT));
            } catch (IllegalArgumentException e) {
                return ADD;
            }
        }

        Vector4f modulator(float brightness) {
            if (alphaFade) return new Vector4f(1, 1, 1, brightness);
            if (this == MULTIPLY) return new Vector4f(brightness, brightness, brightness, brightness);
            return new Vector4f(brightness, brightness, brightness, 1);
        }
    }

    /**
     * One sky layer. Fade times are in ticks of the day (0 = 6:00, sunrise), or -1 when the layer has none and always
     * shows. Public for the game test.
     */
    public record Layer(Identifier texture, int startFadeIn, int endFadeIn, int startFadeOut, int endFadeOut,
                        Blend blend, boolean rotate, float speed, Vector3f axis, boolean clear, boolean rain, boolean thunder) {

        /** How much of the layer shows at this time of day (ticks, 0-23999) with this rain and thunder: 0 to 1. */
        public float brightness(long dayTime, float rainLevel, float thunderLevel) {
            float time = fade(Math.floorMod(dayTime, 24000L));
            float clearPart = 1 - rainLevel;
            float rainPart = rainLevel * (1 - thunderLevel);
            float weather = (clear ? clearPart : 0) + (rain ? rainPart : 0) + (thunder ? rainLevel * thunderLevel : 0);
            return Math.max(0, Math.min(1, time * Math.min(1, weather)));
        }

        private float fade(long t) {
            if (startFadeIn < 0) return 1;
            if (inRange(t, startFadeIn, endFadeIn)) return part(t, startFadeIn, endFadeIn);
            if (inRange(t, endFadeIn, startFadeOut)) return 1;
            if (inRange(t, startFadeOut, endFadeOut)) return 1 - part(t, startFadeOut, endFadeOut);
            return 0;
        }

        private static boolean inRange(long t, int from, int to) {
            return from <= to ? t >= from && t < to : t >= from || t < to;
        }

        private static float part(long t, int from, int to) {
            int length = Math.floorMod(to - from, 24000);
            if (length == 0) return 1;
            return Math.floorMod(t - from, 24000L) / (float) length;
        }
    }

    private static final Map<Blend, RenderPipeline> PIPELINES = new EnumMap<>(Blend.class);
    private static volatile List<Layer> layers = List.of();
    /** The layers whose textures are loaded: drawing only uses these, so it never loads a texture mid-frame. */
    private static volatile List<Layer> ready = List.of();
    private static String loadedPacks = null;
    private static long checkedAt;
    private static GpuBuffer cube;
    private static boolean failed;

    private CustomSky() {}

    /** Registers a pipeline per blend mode at startup, so they're compiled with the others. */
    public static void init() {
        net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.END_CLIENT_TICK.register(CustomSky::prepare);
        try {
            registerPipelines();
        } catch (Throwable t) {
            PIPELINES.clear();
            System.err.println("[Sky2M] Custom Skies is unavailable: " + t);
        }
    }

    private static void registerPipelines() {
        for (Blend blend : Blend.values()) {
            ColorTargetState target = blend.src == null ? ColorTargetState.DEFAULT
                : new ColorTargetState(new BlendFunction(blend.src, blend.dst));
            PIPELINES.put(blend, RenderPipelines.register(RenderPipeline.builder(RenderPipelines.GLOBALS_SNIPPET)
                .withBindGroupLayout(BindGroupLayouts.MATRICES_PROJECTION)
                .withLocation(Identifier.fromNamespaceAndPath("sky2m", "pipeline/custom_sky_" + blend.name().toLowerCase(Locale.ROOT)))
                .withVertexShader("core/position_tex_color")
                .withFragmentShader("core/position_tex_color")
                .withBindGroupLayout(BindGroupLayouts.SAMPLER0)
                .withColorTargetState(target)
                .withVertexBinding(0, DefaultVertexFormat.POSITION_TEX_COLOR)
                .withPrimitiveTopology(PrimitiveTopology.QUADS)
                .build()));
        }
    }

    /** "6:00" -> 0, "18:00" -> 12000, "0:00" -> 18000; -1 if it isn't a time. Public for the game test. */
    public static int ticks(String time) {
        if (time == null) return -1;
        Matcher m = TIME.matcher(time);
        if (!m.matches()) return -1;
        int hours = Integer.parseInt(m.group(1)), minutes = Integer.parseInt(m.group(2));
        if (hours > 24 || minutes > 59) return -1;
        return Math.floorMod(hours * 1000 + minutes * 1000 / 60 - 6000, 24000);
    }

    /**
     * Reads one {@code skyN.properties}. {@code file} is its resource ("minecraft:optifine/sky/world0/sky1.properties").
     * Null when it has no usable texture name. Public for the game test.
     */
    public static Layer parse(Identifier file, Properties p) {
        String path = file.getPath();
        String dir = path.substring(0, path.lastIndexOf('/') + 1);
        String name = path.substring(path.lastIndexOf('/') + 1).replace(".properties", "");
        Identifier texture = texture(file.getNamespace(), dir, p.getProperty("source", "./" + name + ".png"));
        if (texture == null) return null;

        int startIn = ticks(p.getProperty("startFadeIn")), endIn = ticks(p.getProperty("endFadeIn"));
        int startOut = ticks(p.getProperty("startFadeOut")), endOut = ticks(p.getProperty("endFadeOut"));
        int fadeIn = Math.floorMod(endIn - startIn, 24000);
        if (startIn < 0 || endIn < 0 || (startOut < 0 && endOut < 0)) {
            startIn = endIn = startOut = endOut = -1;
        } else if (startOut < 0) {
            // OptiFine: startFadeOut is optional; the fade out then takes as long as the fade in, ending at endFadeOut.
            startOut = Math.floorMod(endOut - fadeIn, 24000);
        } else if (endOut < 0) {
            // Not OptiFine's format, but some packs leave out endFadeOut instead: same length, from startFadeOut.
            endOut = Math.floorMod(startOut + fadeIn, 24000);
        }

        float speed = 1;
        try {
            speed = Float.parseFloat(p.getProperty("speed", "1").trim());
        } catch (NumberFormatException ignored) {
        }
        // OptiFine turns the pack's "x y z" into (z, y, -x), so the default "0 0 1" is the X axis.
        Vector3f axis = new Vector3f(1, 0, 0);
        String[] parts = p.getProperty("axis", "").trim().split("\\s+");
        if (parts.length == 3) {
            try {
                Vector3f a = new Vector3f(Float.parseFloat(parts[2]), Float.parseFloat(parts[1]), -Float.parseFloat(parts[0]));
                if (a.lengthSquared() > 0) axis = a.normalize();
            } catch (NumberFormatException ignored) {
            }
        }
        Set<String> weather = Set.of(p.getProperty("weather", "clear").toLowerCase(Locale.ROOT).trim().split("[\\s,]+"));
        return new Layer(texture, startIn, endIn, startOut, endOut, Blend.parse(p.getProperty("blend")),
            !"false".equalsIgnoreCase(p.getProperty("rotate", "true").trim()), speed, axis,
            weather.contains("clear"), weather.contains("rain"), weather.contains("thunder"));
    }

    /** OptiFine's texture paths: "./x.png" next to the file, "ns:path", "assets/ns/path" or a path from assets/minecraft. */
    private static Identifier texture(String namespace, String dir, String source) {
        String s = source.trim().replace('\\', '/');
        if (s.isEmpty()) return null;
        if (!s.endsWith(".png")) s = s + ".png";
        String ns = namespace, path;
        if (s.startsWith("./")) path = dir + s.substring(2);
        else if (s.startsWith("~/")) path = "optifine/" + s.substring(2);
        else if (s.startsWith("assets/") && s.indexOf('/', 7) > 0) {
            ns = s.substring(7, s.indexOf('/', 7));
            path = s.substring(s.indexOf('/', 7) + 1);
        } else if (s.contains(":")) {
            ns = s.substring(0, s.indexOf(':'));
            path = s.substring(s.indexOf(':') + 1);
        } else path = s;
        return Identifier.tryBuild(ns.toLowerCase(Locale.ROOT), path.toLowerCase(Locale.ROOT));
    }

    /**
     * Each tick, outside any render pass: reads the layers when the packs changed, loads their textures and builds the
     * cube. 26.3 draws the sky inside its own open render pass, where uploading a texture throws (and crashed the game).
     */
    private static void prepare(Minecraft mc) {
        if (failed || !VisualTweaks.customSkies() || PIPELINES.isEmpty()) return;
        try {
            reloadIfChanged(mc);
            List<Layer> current = layers;
            if (current != ready) {
                for (Layer layer : current) mc.getTextureManager().getTexture(layer.texture());
                if (!current.isEmpty()) cube();
                ready = current;
            }
        } catch (Throwable t) {
            failed = true;
            System.err.println("[Sky2M] Custom Skies stopped after an error: " + t);
            t.printStackTrace();
        }
    }

    /** Reads the layers again when the resource packs changed (checked once a second). */
    private static void reloadIfChanged(Minecraft mc) {
        long now = System.currentTimeMillis();
        if (loadedPacks != null && now - checkedAt < 1000) return;
        checkedAt = now;
        StringBuilder packs = new StringBuilder();
        mc.getResourceManager().listPacks().forEach(pack -> packs.append(pack.packId()).append('|'));
        if (packs.toString().equals(loadedPacks)) return;
        loadedPacks = packs.toString();
        layers = load(mc);
    }

    private static List<Layer> load(Minecraft mc) {
        for (String folder : FOLDERS) {
            Map<Identifier, Resource> found = mc.getResourceManager().listResources(folder,
                id -> SKY_FILE.matcher(id.getPath()).find());
            if (found.isEmpty()) continue;
            List<Map.Entry<Identifier, Resource>> sorted = new ArrayList<>(found.entrySet());
            sorted.sort((a, b) -> Integer.compare(number(a.getKey()), number(b.getKey())));
            List<Layer> out = new ArrayList<>();
            for (Map.Entry<Identifier, Resource> entry : sorted) {
                Properties p = new Properties();
                try (InputStream in = entry.getValue().open()) {
                    p.load(new InputStreamReader(in, StandardCharsets.UTF_8));
                } catch (Exception e) {
                    continue;
                }
                Layer layer = parse(entry.getKey(), p);
                if (layer != null && mc.getResourceManager().getResource(layer.texture()).isPresent()) out.add(layer);
            }
            if (!out.isEmpty()) return List.copyOf(out);
        }
        return List.of();
    }

    /**
     * How far round a layer is, in turns: the sun's turn times its speed, plus, for a speed that isn't a whole number,
     * where the last day left off (OptiFine), so it doesn't jump back at the start of each day. Public for the game test.
     */
    public static float turn(long dayTime, float celestial, float speed) {
        float dayStart = 0;
        if (speed != Math.round(speed)) dayStart = (((dayTime + 18000L) / 24000L) * (speed % 1)) % 1;
        return dayStart + celestial * speed;
    }

    private static int number(Identifier id) {
        Matcher m = SKY_FILE.matcher(id.getPath());
        return m.find() ? Integer.parseInt(m.group(1)) : Integer.MAX_VALUE;
    }

    /**
     * The sky cube, 100 blocks out, white, with OptiFine's 3x2 cube map UVs. Faces are built like the vanilla End sky;
     * each gets the OptiFine side it shows (bottom, top, south / north, east, west).
     */
    private static GpuBuffer cube() {
        if (cube != null) return cube;
        // Vanilla's face order (no turn, X +90, X -90, X 180, Z +90, Z -90) -> OptiFine's side.
        int[] sides = {4, 1, 0, 3, 5, 2};
        try (ByteBufferBuilder bytes = ByteBufferBuilder.exactlySized(24 * DefaultVertexFormat.POSITION_TEX_COLOR.getVertexSize())) {
            BufferBuilder builder = new BufferBuilder(bytes, PrimitiveTopology.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
            for (int i = 0; i < 6; i++) {
                Matrix4f m = new Matrix4f();
                switch (i) {
                    case 1 -> m.rotationX((float) (Math.PI / 2));
                    case 2 -> m.rotationX((float) (-Math.PI / 2));
                    case 3 -> m.rotationX((float) Math.PI);
                    case 4 -> m.rotationZ((float) (Math.PI / 2));
                    case 5 -> m.rotationZ((float) (-Math.PI / 2));
                    default -> {}
                }
                int side = sides[i];
                float u = (side % 3) / 3f, v = (side / 3) / 2f, du = 1 / 3f, dv = 1 / 2f;
                builder.addVertex(m, -100, -100, -100).setUv(u, v).setColor(-1);
                builder.addVertex(m, -100, -100, 100).setUv(u, v + dv).setColor(-1);
                builder.addVertex(m, 100, -100, 100).setUv(u + du, v + dv).setColor(-1);
                builder.addVertex(m, 100, -100, -100).setUv(u + du, v).setColor(-1);
            }
            try (MeshData mesh = builder.buildOrThrow()) {
                cube = RenderSystem.getDevice().createBuffer(() -> "Sky2M custom sky", GpuBuffer.USAGE_VERTEX, mesh.vertexBuffer());
            }
        }
        return cube;
    }

    /**
     * Called at the start of the sun, moon and stars (SkyRenderer), so the layers go over the sky colour and under
     * them. {@code pose} is the sky's pose before the sun's turn; {@code sunAngle} the sun's turn in radians.
     */
    public static void render(RenderTarget target, PoseStack pose, float sunAngle) {
        if (failed || !VisualTweaks.customSkies() || PIPELINES.isEmpty()) return;
        try {
            draw(target, pose, sunAngle);
        } catch (Throwable t) {
            // A broken pack or a renderer change shouldn't crash the game: turn custom skies off until a restart.
            failed = true;
            System.err.println("[Sky2M] Custom Skies stopped after an error: " + t);
            t.printStackTrace();
        }
    }

    private static void draw(RenderTarget target, PoseStack pose, float sunAngle) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;
        List<Layer> current = ready;
        if (current.isEmpty() || cube == null) return;

        long dayTime = mc.level.getOverworldClockTime();
        float partial = mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        float rain = mc.level.getRainLevel(partial), thunder = mc.level.getThunderLevel(partial);
        float celestial = (float) (sunAngle / (2 * Math.PI));

        GpuBuffer vertices = cube();
        RenderSystem.AutoStorageIndexBuffer indices = RenderSystem.getSequentialBuffer(PrimitiveTopology.QUADS);
        GpuBuffer indexBuffer = indices.getBuffer(36);
        for (Layer layer : current) {
            float brightness = layer.brightness(dayTime, rain, thunder);
            // Replace draws without blending, so it can't fade: like OptiFine (alpha test at 0.1), it shows from 10%.
            if (brightness <= 0.0001f || (layer.blend() == Blend.REPLACE && brightness < 0.1f)) continue;
            AbstractTexture texture = mc.getTextureManager().getTexture(layer.texture());
            Matrix4f model = RenderSystem.getModelViewMatrixCopy().mul(pose.last().pose());
            model.rotateY((float) Math.toRadians(-90));
            if (layer.rotate()) model.rotate((float) (2 * Math.PI * turn(dayTime, celestial, layer.speed())), layer.axis());
            GpuBufferSlice transform = RenderSystem.getDynamicUniforms().writeTransform(model, layer.blend().modulator(brightness));
            try (RenderPass pass = RenderSystem.getDevice().createCommandEncoder().createRenderPass(() -> "Sky2M custom sky",
                target.getColorTextureView(), Optional.empty(), target.getDepthTextureView(), OptionalDouble.empty())) {
                pass.setPipeline(PIPELINES.get(layer.blend()));
                RenderSystem.bindDefaultUniforms(pass);
                pass.setUniform("DynamicTransforms", transform);
                // Clamped and sharp, like OptiFine: the texture's own sampler can repeat and show lines on the cube's edges.
                pass.bindTexture("Sampler0", texture.getTextureView(),
                    RenderSystem.getSamplerCache().getClampToEdge(com.mojang.blaze3d.textures.FilterMode.NEAREST));
                pass.setVertexBuffer(0, vertices.slice());
                pass.setIndexBuffer(indexBuffer, indices.type());
                pass.drawIndexed(36, 1, 0, 0, 0);
            }
        }
    }
}
