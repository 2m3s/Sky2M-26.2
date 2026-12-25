package com.epic60869.sky2m.core.update;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.PublicKey;
import java.security.Signature;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;

/**
 * One released build, from its signed manifest {@code sky2m-<n>.json} (+ {@code .sig}). The manifest is signed in
 * GitHub Actions with Sky2M's release key (Ed25519); this core only trusts a manifest that key signed, and only installs
 * files whose SHA-256 matches it, so nobody can push a fake update through a hijacked download or account.
 */
public record Release(int build, String minecraft, String coreHash, Asset module, Asset mod, String page, boolean testing) {
    public record Asset(String file, String sha256, long size) {}

    /** Sky2M's release key (public half). The private half is the SKY2M_SIGNING_KEY secret of the release repos. */
    private static final String PUBLIC_KEY = "MCowBQYDK2VwAyEAH56cr9RyeyS1z0SIBxdRUp5QsBg6DlklGlHFd00BD64=";

    /** A main-branch build: see {@link #verify(byte[], String, String, boolean)}. */
    public static Release verify(byte[] manifest, String signatureBase64, String page) throws Exception {
        return verify(manifest, signatureBase64, page, false);
    }

    /**
     * Checks the signature, then reads the manifest. Throws when it isn't signed by Sky2M's key. {@code testing}: a
     * pre-release from the testing branch (tag {@code testing-<n>}), else a main build (tag {@code build-<n>}).
     */
    public static Release verify(byte[] manifest, String signatureBase64, String page, boolean testing) throws Exception {
        if (!Boolean.getBoolean("sky2m.allowUnsigned")) {
            PublicKey key = KeyFactory.getInstance("Ed25519").generatePublic(new X509EncodedKeySpec(Base64.getDecoder().decode(PUBLIC_KEY)));
            Signature sig = Signature.getInstance("Ed25519");
            sig.initVerify(key);
            sig.update(manifest);
            if (!sig.verify(Base64.getDecoder().decode(signatureBase64.trim()))) throw new SecurityException("The update's signature is wrong");
        }
        JsonObject json = JsonParser.parseString(new String(manifest, StandardCharsets.UTF_8)).getAsJsonObject();
        return new Release(json.get("build").getAsInt(), json.get("minecraft").getAsString(), json.get("coreHash").getAsString(),
            asset(json.getAsJsonObject("module")), asset(json.getAsJsonObject("mod")), page, testing);
    }

    /** The GitHub release tag its files are downloaded from. */
    public String tag() {
        return (testing ? "testing-" : "build-") + build;
    }

    private static Asset asset(JsonObject json) {
        return new Asset(json.get("file").getAsString(), json.get("sha256").getAsString().toLowerCase(java.util.Locale.ROOT), json.get("size").getAsLong());
    }
}
