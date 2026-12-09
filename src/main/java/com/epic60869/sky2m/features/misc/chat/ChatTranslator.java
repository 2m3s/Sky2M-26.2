package com.epic60869.sky2m.features.misc.chat;

import com.epic60869.sky2m.features.core.RepoPattern;

import com.epic60869.sky2m.config.Sky2MConfig;
import com.epic60869.sky2m.custom.util.Compat;
import com.epic60869.sky2m.features.FeatureConfigs;
import com.epic60869.sky2m.sim.util.ModNet;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.regex.Matcher;

/**
 * Click to translate, like SkyHanni's Translator: player chat messages can be clicked (or their optional [T] button) to
 * translate them into your language, and /s2 translate &lt;language&gt; &lt;message&gt; translates your own message
 * and copies it, ready to paste. Uses Google Translate's free endpoint (the same as SkyHanni), and MyMemory when
 * Google fails; only what you click or type is sent.
 * <p>
 * The click runs {@code /s2 translatechat <id>}: the message itself stays here under that id, so no character in it
 * can break the command. Before the ": " Hypixel's own clicks stay (the player's name opens their profile); after it,
 * the message text translates, even where Hypixel put a click on the whole line. Item links and web links keep theirs.
 */
public final class ChatTranslator {
    private static final HttpClient HTTP = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();
    /**
     * "[289] ✭ [MVP++] ☘ Name ♲: message", "Party > Name: message", "Guild > [VIP] Name [Rank]: message",
     * "From Name: message". A symbol after the name (Ironman ♲, Bingo Ⓑ...) is allowed.
     */
    private static final RepoPattern PLAYER_CHAT = RepoPattern.of("misc.chat.ChatTranslator.PLAYER_CHAT",
        "^(?:\\[\\d+\\] .*?|(?:Party|Guild|Officer|Co-op) > .*?|(?:From|To) .*?)\\b(?<name>\\w{1,16})(?: \\[[^]]+])?(?: [^\\w\\s:\\[\\]]+)?: (?<message>.+)$");
    /** Messages that can be clicked, by id; the oldest are forgotten. */
    private static final int KEEP = 500;
    private static final Map<Integer, String> MESSAGES = new LinkedHashMap<>(16, 0.75f, false) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<Integer, String> eldest) {
            return size() > KEEP;
        }
    };
    private static int nextId = 1;

    private ChatTranslator() {}

    private static FeatureConfigs.Translator config() {
        Sky2MConfig c = Sky2MConfig.current();
        return c == null ? null : c.chat.translator;
    }

    /** The message part of a player chat line (colours removed), or null when it isn't one. */
    public static String playerMessage(String text) {
        Matcher m = PLAYER_CHAT.matcher(text.trim());
        if (!m.matches() || m.group("message").isBlank()) return null;
        return m.group("message").trim();
    }

    /**
     * The line rebuilt part by part: up to the first ": " (rank and name) every part keeps its own click; after it the
     * message text gets the translate click, even when Hypixel set a click on the whole line (which every part would
     * otherwise inherit). Parts showing an item or opening a link keep theirs.
     */
    public static MutableComponent clickable(Component component, ClickEvent click, HoverEvent hover) {
        MutableComponent out = Component.empty();
        boolean[] body = {false};
        StringBuilder seen = new StringBuilder();
        component.visit((style, text) -> {
            if (text.isEmpty()) return java.util.Optional.empty();
            Style own = style;
            if (body[0]) own = keepsClick(style) ? style : style.withClickEvent(click).withHoverEvent(hover);
            else {
                int before = seen.length();
                seen.append(text);
                int colon = seen.indexOf(": ");
                if (colon >= 0) {
                    // The part holding the ": " splits: name side as Hypixel made it, message side translates.
                    int cut = Math.max(0, Math.min(text.length(), colon + 2 - before));
                    if (cut > 0) out.append(Component.literal(text.substring(0, cut)).setStyle(style));
                    body[0] = true;
                    text = text.substring(cut);
                    if (text.isEmpty()) return java.util.Optional.empty();
                    own = keepsClick(style) ? style : style.withClickEvent(click).withHoverEvent(hover);
                }
            }
            out.append(Component.literal(text).setStyle(own));
            return java.util.Optional.empty();
        }, Style.EMPTY);
        return out;
    }

    private static boolean keepsClick(Style style) {
        return style.getHoverEvent() instanceof HoverEvent.ShowItem || style.getClickEvent() instanceof ClickEvent.OpenUrl;
    }

    public static void init() {
        ClientReceiveMessageEvents.MODIFY_GAME.register((component, overlay) -> {
            FeatureConfigs.Translator c = config();
            if (overlay || c == null || !c.enabled || !Compat.isOnSkyblock()) return component;
            String text = ChatFormatting.stripFormatting(component.getString());
            if (text == null) return component;
            String message = playerMessage(text);
            if (message == null) return component;
            int id;
            synchronized (MESSAGES) {
                id = nextId++;
                MESSAGES.put(id, message);
            }
            ClickEvent click = new ClickEvent.RunCommand("/s2 translatechat " + id);
            HoverEvent hover = new HoverEvent.ShowText(Component.literal("Click to translate into " + c.language).withStyle(ChatFormatting.GRAY));
            MutableComponent out = clickable(component, click, hover);
            if (c.button) {
                out.append(Component.literal(" [T]").setStyle(Style.EMPTY.withColor(ChatFormatting.DARK_AQUA)
                    .withBold(false).withItalic(false).withUnderlined(false).withStrikethrough(false).withObfuscated(false)
                    .withClickEvent(click).withHoverEvent(hover)));
            }
            return out;
        });
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, context) -> {
            for (String root : Compat.COMMAND_ROOTS) {
                dispatcher.register(ClientCommands.literal(root)
                    .then(ClientCommands.literal("translatechat").then(ClientCommands.argument("id", IntegerArgumentType.integer(1))
                        .executes(ctx -> {
                            String message;
                            synchronized (MESSAGES) {
                                message = MESSAGES.get(IntegerArgumentType.getInteger(ctx, "id"));
                            }
                            if (message == null) {
                                say(Component.literal("That message is too old to translate now.").withStyle(ChatFormatting.RED));
                                return 0;
                            }
                            FeatureConfigs.Translator c = config();
                            translate(message, c == null ? "en" : c.language.code, false);
                            return 1;
                        })))
                    .then(ClientCommands.literal("translate").then(ClientCommands.argument("language", StringArgumentType.word())
                        .then(ClientCommands.argument("message", StringArgumentType.greedyString()).executes(ctx -> {
                            translate(StringArgumentType.getString(ctx, "message"), languageCode(StringArgumentType.getString(ctx, "language")), true);
                            return 1;
                        })))));
            }
        });
    }

    /** "es", "spanish" or "Spanish" -> "es". */
    private static String languageCode(String typed) {
        for (FeatureConfigs.Translator.Language l : FeatureConfigs.Translator.Language.values()) {
            if (l.code.equalsIgnoreCase(typed) || l.label.equalsIgnoreCase(typed)) return l.code;
        }
        return typed.toLowerCase(Locale.ROOT);
    }

    private record Translation(String text, String from) {}

    private static void translate(String text, String target, boolean copy) {
        say(Component.literal("Translating...").withStyle(ChatFormatting.GRAY));
        google(text, target)
            .exceptionallyCompose(error -> {
                System.err.println("[Sky2M] Google Translate failed, trying MyMemory: " + error);
                return myMemory(text, target);
            })
            .whenComplete((result, error) -> Minecraft.getInstance().execute(() -> {
                if (error != null || result == null) {
                    System.err.println("[Sky2M] Translation failed: " + error);
                    say(Component.literal("Couldn't translate that right now.").withStyle(ChatFormatting.RED)
                        .withStyle(s -> s.withHoverEvent(new HoverEvent.ShowText(Component.literal(String.valueOf(error))))));
                    return;
                }
                if (copy) Minecraft.getInstance().keyboardHandler.setClipboard(result.text());
                say(Component.literal("[" + result.from() + " → " + target + "] ").withStyle(ChatFormatting.DARK_AQUA)
                    .append(Component.literal(result.text()).withStyle(ChatFormatting.WHITE))
                    .append(Component.literal(copy ? " (copied)" : "").withStyle(ChatFormatting.GRAY)));
            }));
    }

    private static CompletableFuture<Translation> google(String text, String target) {
        String url = ModNet.url("google-translate", "https://translate.googleapis.com/translate_a/single?client=gtx&sl=auto&tl="
            + URLEncoder.encode(target, StandardCharsets.UTF_8) + "&dt=t&q=" + URLEncoder.encode(text, StandardCharsets.UTF_8));
        return get(url).thenApply(body -> {
            JsonArray root = JsonParser.parseString(body).getAsJsonArray();
            StringBuilder out = new StringBuilder();
            for (JsonElement part : root.get(0).getAsJsonArray()) {
                JsonArray piece = part.getAsJsonArray();
                if (!piece.get(0).isJsonNull()) out.append(piece.get(0).getAsString());
            }
            if (out.isEmpty()) throw new IllegalStateException("Google sent an empty translation");
            String from = root.size() > 2 && !root.get(2).isJsonNull() ? root.get(2).getAsString() : "?";
            return new Translation(out.toString(), from);
        });
    }

    private static CompletableFuture<Translation> myMemory(String text, String target) {
        String to = target.equals("iw") ? "he" : target;
        String url = ModNet.url("mymemory", "https://api.mymemory.translated.net/get?q=" + URLEncoder.encode(text, StandardCharsets.UTF_8)
            + "&langpair=" + URLEncoder.encode("Autodetect|" + to, StandardCharsets.UTF_8));
        return get(url).thenApply(body -> {
            JsonObject data = JsonParser.parseString(body).getAsJsonObject().getAsJsonObject("responseData");
            String translated = data == null || !data.has("translatedText") ? null : data.get("translatedText").getAsString();
            if (translated == null || translated.isBlank()) throw new IllegalStateException("MyMemory sent no translation");
            String from = data.has("detectedLanguage") && !data.get("detectedLanguage").isJsonNull() ? data.get("detectedLanguage").getAsString() : "?";
            return new Translation(translated, from);
        });
    }

    private static CompletableFuture<String> get(String url) {
        HttpRequest request = HttpRequest.newBuilder(URI.create(url)).timeout(Duration.ofSeconds(10)).header("User-Agent", "Sky2M").GET().build();
        return ModNet.sendAsync(HTTP, request, HttpResponse.BodyHandlers.ofString()).thenApply(response -> {
            if (response.statusCode() != 200) throw new IllegalStateException("HTTP " + response.statusCode());
            return response.body();
        });
    }

    private static void say(Component text) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null) mc.gui.hud.getChat().addClientSystemMessage(Compat.PREFIX.get().append(text));
    }
}
