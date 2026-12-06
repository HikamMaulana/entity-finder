
package com.hitori.entityfinder.client;

import net.minecraft.entity.EntityType;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class EntityTracker {

    // ARGB: opaque green.
    private static final int DEFAULT_COLOR = 0xFF55FF55;

    private static final Map<EntityType<?>, EntitySettings> trackedEntities =
            new LinkedHashMap<>();

    private static final Map<String, EntitySettings> trackedPlayers =
            new LinkedHashMap<>();

    private static String selectedPlayer = null;

    private static String normalize(String username) {
        return username == null
                ? ""
                : username.trim().toLowerCase(Locale.ROOT);
    }

    public static class EntitySettings {

        private boolean enabled = true;
        private int color = DEFAULT_COLOR;

        public boolean isEnabled() {
            return enabled;
        }

        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }

        public int getColor() {
            return color;
        }

        // Simpan seluruh ARGB, jangan menghapus Alpha.
        public void setColor(int color) {
            this.color = color;
        }

        public int getAlpha() {
            return (color >>> 24) & 255;
        }

        public int getRed() {
            return (color >>> 16) & 255;
        }

        public int getGreen() {
            return (color >>> 8) & 255;
        }

        public int getBlue() {
            return color & 255;
        }
    }

    // ENTITY TARGETS

    public static void addTarget(EntityType<?> type) {
        if (type != null) {
            trackedEntities.putIfAbsent(type, new EntitySettings());
        }
    }

    public static void removeTarget(EntityType<?> type) {
        if (type != null) {
            trackedEntities.remove(type);
        }
    }

    public static boolean isTracked(EntityType<?> type) {
        return trackedEntities.containsKey(type);
    }

    public static boolean isEnabled(EntityType<?> type) {
        EntitySettings settings = trackedEntities.get(type);
        return settings != null && settings.isEnabled();
    }

    public static void toggleEnabled(EntityType<?> type) {
        EntitySettings settings = trackedEntities.get(type);

        if (settings != null) {
            settings.setEnabled(!settings.isEnabled());
        }
    }

    public static int getColor(EntityType<?> type) {
        EntitySettings settings = trackedEntities.get(type);

        return settings != null
                ? settings.getColor()
                : DEFAULT_COLOR;
    }

    public static void setColor(EntityType<?> type, int color) {
        EntitySettings settings = trackedEntities.get(type);

        if (settings != null) {
            settings.setColor(color);
        }
    }

    public static List<EntityType<?>> getTargets() {
        List<EntityType<?>> result = new ArrayList<>();

        for (Map.Entry<EntityType<?>, EntitySettings> entry
                : trackedEntities.entrySet()) {

            if (entry.getValue().isEnabled()) {
                result.add(entry.getKey());
            }
        }

        return result;
    }

    public static List<EntityType<?>> getAllTargets() {
        return new ArrayList<>(trackedEntities.keySet());
    }

    // PLAYER TARGETS

    public static void addPlayer(String username) {
        if (username == null || username.isBlank()) {
            return;
        }

        String name = username.trim();
        String key = normalize(name);

        trackedPlayers.putIfAbsent(key, new EntitySettings());

        selectedPlayer = name;
    }

    public static void removePlayer(String username) {
        if (username == null) {
            return;
        }

        String key = normalize(username);
        trackedPlayers.remove(key);

        if (selectedPlayer != null
                && normalize(selectedPlayer).equals(key)) {
            selectedPlayer = null;
        }
    }

    public static boolean isTrackedPlayer(String username) {
        return username != null
                && trackedPlayers.containsKey(normalize(username));
    }

    public static boolean isPlayerEnabled(String username) {
        EntitySettings settings =
                trackedPlayers.get(normalize(username));

        return settings != null && settings.isEnabled();
    }

    public static void togglePlayerEnabled(String username) {
        EntitySettings settings =
                trackedPlayers.get(normalize(username));

        if (settings != null) {
            settings.setEnabled(!settings.isEnabled());
        }
    }

    public static int getPlayerColor(String username) {
        EntitySettings settings =
                trackedPlayers.get(normalize(username));

        return settings != null
                ? settings.getColor()
                : DEFAULT_COLOR;
    }

    public static void setPlayerColor(String username, int color) {
        EntitySettings settings =
                trackedPlayers.get(normalize(username));

        if (settings != null) {
            settings.setColor(color);
        }
    }

    public static List<String> getTrackedPlayers() {
        return new ArrayList<>(trackedPlayers.keySet());
    }

    // COMPASS TARGET

    public static void setSelectedPlayer(String username) {
        if (username == null || username.isBlank()) {
            return;
        }

        String key = normalize(username);

        if (trackedPlayers.containsKey(key)) {
            selectedPlayer = username.trim();
        }
    }

    public static String getSelectedPlayer() {
        return selectedPlayer;
    }

    public static void clearSelectedPlayer() {
        selectedPlayer = null;
    }

    // CLEAR ALL

    public static void clearTargets() {
        trackedEntities.clear();
        trackedPlayers.clear();
        selectedPlayer = null;
    }
}
