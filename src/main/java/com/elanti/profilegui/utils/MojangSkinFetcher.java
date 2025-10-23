package com.elanti.profilegui.utils;

import com.elanti.profilegui.ProfileGuiPlugin;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

import java.io.IOException;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;

public class MojangSkinFetcher {

    private final ProfileGuiPlugin plugin;
    private final OkHttpClient httpClient;
    private final String MOJANG_API_URL = "https://sessionserver.mojang.com/session/minecraft/profile/";

    public MojangSkinFetcher(ProfileGuiPlugin plugin) {
        this.plugin = plugin;

        int timeout = plugin.getConfig().getInt("api.timeout", 10);
        this.httpClient = new OkHttpClient.Builder()
                .connectTimeout(timeout, TimeUnit.SECONDS)
                .readTimeout(timeout, TimeUnit.SECONDS)
                .writeTimeout(timeout, TimeUnit.SECONDS)
                .build();
    }

    public CompletableFuture<SkinData> fetchSkinDataAsync(String playerName) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                plugin.apiLog("Fetching skin data for player: " + playerName);

                String uuid = getPlayerUuid(playerName);
                if (uuid == null) {
                    plugin.debugLog("Player UUID not found for: " + playerName);
                    return null;
                }

                return getSkinDataByUuid(uuid, playerName);

            } catch (Exception e) {
                plugin.getLogger().log(Level.WARNING,
                        "Error fetching skin data for " + playerName + ": " + e.getMessage(), e);
                return null;
            }
        });
    }

    private String getPlayerUuid(String playerName) {
        try {
            String url = "https://api.mojang.com/users/profiles/minecraft/" + playerName;
            Request request = new Request.Builder()
                    .url(url)
                    .build();

            plugin.apiLog("Making request to: " + url);

            try (Response response = httpClient.newCall(request).execute()) {
                if (!response.isSuccessful()) {
                    plugin.debugLog("Failed to get UUID for " + playerName + ": " + response.code());
                    return null;
                }

                String responseBody = response.body().string();
                if (responseBody == null || responseBody.trim().isEmpty()) {
                    plugin.debugLog("Empty response for player: " + playerName);
                    return null;
                }

                JsonObject jsonObject = JsonParser.parseString(responseBody).getAsJsonObject();
                return jsonObject.get("id").getAsString();
            }
        } catch (IOException e) {
            plugin.getLogger().log(Level.WARNING,
                    "Error getting UUID for " + playerName + ": " + e.getMessage(), e);
            return null;
        }
    }

    private SkinData getSkinDataByUuid(String uuid, String playerName) {
        try {
            String url = MOJANG_API_URL + uuid;
            Request request = new Request.Builder()
                    .url(url)
                    .build();

            plugin.apiLog("Making request to: " + url);

            try (Response response = httpClient.newCall(request).execute()) {
                if (!response.isSuccessful()) {
                    plugin.debugLog("Failed to get skin data for " + playerName + ": " + response.code());
                    return null;
                }

                String responseBody = response.body().string();
                if (responseBody == null || responseBody.trim().isEmpty()) {
                    plugin.debugLog("Empty response for UUID: " + uuid);
                    return null;
                }

                JsonObject jsonObject = JsonParser.parseString(responseBody).getAsJsonObject();

                if (jsonObject.has("properties")) {
                    var properties = jsonObject.getAsJsonArray("properties");
                    for (var property : properties) {
                        JsonObject prop = property.getAsJsonObject();
                        if (prop.has("name") && prop.get("name").getAsString().equals("textures")) {
                            String value = prop.get("value").getAsString();
                            return new SkinData(playerName, value, uuid);
                        }
                    }
                }

                plugin.debugLog("No texture data found for player: " + playerName);
                return null;
            }
        } catch (IOException e) {
            plugin.getLogger().log(Level.WARNING,
                    "Error getting skin data for " + playerName + ": " + e.getMessage(), e);
            return null;
        }
    }

    public static class SkinData {
        private final String playerName;
        private final String textureValue;
        private final String uuid;

        public SkinData(String playerName, String textureValue, String uuid) {
            this.playerName = playerName;
            this.textureValue = textureValue;
            this.uuid = uuid;
        }

        public String getPlayerName() {
            return playerName;
        }

        public String getTextureValue() {
            return textureValue;
        }

        public String getUuid() {
            return uuid;
        }
    }
}
