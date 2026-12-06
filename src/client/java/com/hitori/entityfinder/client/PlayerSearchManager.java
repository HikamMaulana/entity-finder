
package com.hitori.entityfinder.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public class PlayerSearchManager {

    public static List<PlayerListEntry> search(String username) {
        List<PlayerListEntry> results = new ArrayList<>();

        MinecraftClient client = MinecraftClient.getInstance();

        if (client.getNetworkHandler() == null) {
            return results;
        }

        String query = username == null
                ? ""
                : username.trim().toLowerCase(Locale.ROOT);

        for (PlayerListEntry entry : client.getNetworkHandler().getPlayerList()) {
            if (entry == null || entry.getProfile() == null) {
                continue;
            }

            String name = readUsername(entry);

            if (name.isBlank()) {
                continue;
            }

            if (query.isEmpty()
                    || name.toLowerCase(Locale.ROOT).contains(query)) {
                results.add(entry);
            }
        }

        results.sort(Comparator.comparing(
                PlayerSearchManager::readUsername,
                String.CASE_INSENSITIVE_ORDER
        ));

        return results;
    }

    public static String getUsername(PlayerListEntry entry) {
        return readUsername(entry);
    }

    private static String readUsername(PlayerListEntry entry) {
        if (entry == null || entry.getProfile() == null) {
            return "";
        }

        String username = entry.getProfile().name();

        if (username != null && !username.isBlank()) {
            return username.trim();
        }

        Text displayName = entry.getDisplayName();

        if (displayName != null) {
            String fallback = displayName.getString().trim();

            if (!fallback.isBlank()) {
                return fallback;
            }
        }

        return "";
    }
}
