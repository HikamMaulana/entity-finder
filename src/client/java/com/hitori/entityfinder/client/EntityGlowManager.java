
package com.hitori.entityfinder.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.player.PlayerEntity;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class EntityGlowManager {

    // Default OFF
    private static boolean enabled = false;

    private static final Map<UUID, Boolean> originalGlowStates =
            new HashMap<>();

    private static final Map<UUID, Entity> glowingEntities =
            new HashMap<>();

    // Mendeteksi pergantian dunia
    private static Object lastWorld = null;

    public static void setEnabled(boolean value) {
        if (enabled == value) {
            return;
        }

        enabled = value;

        if (!enabled) {
            restoreAll();
        }
    }

    public static void toggle() {
        setEnabled(!enabled);
    }

    public static boolean isEnabled() {
        return enabled;
    }

    public static boolean shouldGlow(Entity entity) {

        MinecraftClient client = MinecraftClient.getInstance();

        if (!enabled
                || entity == null
                || client.world == null
                || client.player == null
                || entity == client.player
                || !entity.isAlive()) {
            return false;
        }

        if (entity instanceof PlayerEntity player) {
            String username = player.getGameProfile().name();

            if (!EntityTracker.isPlayerEnabled(username)) {
                return false;
            }

        } else {
            EntityType<?> type = entity.getType();

            if (!EntityTracker.isEnabled(type)) {
                return false;
            }
        }

        double radius = EntityFinderScreen.getSearchRadius();

        return client.player.squaredDistanceTo(entity)
                <= radius * radius;
    }

    public static void update() {

        MinecraftClient client = MinecraftClient.getInstance();

        // Reset ketika keluar dari dunia
        if (client.world == null || client.player == null) {
            restoreAll();
            enabled = false;
            lastWorld = null;
            return;
        }

        // Reset ketika masuk dunia baru
        if (lastWorld != client.world) {
            restoreAll();
            enabled = false;
            lastWorld = client.world;
        }

        if (!enabled) {
            return;
        }

        Set<UUID> currentlyTracked = new HashSet<>();

        for (Entity entity : client.world.getEntities()) {

            if (!shouldGlow(entity)) {
                continue;
            }

            UUID uuid = entity.getUuid();

            originalGlowStates.putIfAbsent(
                    uuid,
                    entity.isGlowingLocal()
            );

            glowingEntities.put(uuid, entity);
            currentlyTracked.add(uuid);
        }

        for (UUID uuid : new HashSet<>(glowingEntities.keySet())) {

            if (!currentlyTracked.contains(uuid)) {
                restoreEntity(uuid);
            }
        }
    }

    public static void restoreAll() {

        for (UUID uuid : new HashSet<>(glowingEntities.keySet())) {
            restoreEntity(uuid);
        }
    }

    private static void restoreEntity(UUID uuid) {

        Entity entity = glowingEntities.remove(uuid);
        Boolean originalState = originalGlowStates.remove(uuid);

        if (entity != null && originalState != null) {
            entity.setGlowing(originalState);
        }
    }
}
