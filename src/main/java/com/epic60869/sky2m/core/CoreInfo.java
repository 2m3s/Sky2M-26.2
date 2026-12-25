package com.epic60869.sky2m.core;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

/**
 * What this core is: its build, the Minecraft version and GitHub repo it belongs to, and the hash of its own sources.
 * A feature module only loads into a core with the same hash (it was built against exactly these hooks), so a build
 * that changes the core is installed on the next start instead of reloaded. Written by the build (sky2m-core.json).
 */
public final class CoreInfo {
    public static final int BUILD;
    public static final String CORE_HASH;
    public static final String MINECRAFT;
    public static final String REPO;

    static {
        JsonObject json = new JsonObject();
        try (InputStream in = CoreInfo.class.getResourceAsStream("/sky2m-core.json")) {
            if (in != null) json = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
        } catch (Exception ignored) {}
        BUILD = json.has("build") ? json.get("build").getAsInt() : 0;
        CORE_HASH = json.has("coreHash") ? json.get("coreHash").getAsString() : "dev";
        MINECRAFT = json.has("minecraft") ? json.get("minecraft").getAsString() : "";
        REPO = json.has("repo") ? json.get("repo").getAsString() : "2m3s/Sky2M-26.2";
    }

    private CoreInfo() {}
}
