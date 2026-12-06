
package com.hitori.entityfinder.client;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class EntityFinderConfig {

    private static final Gson GSON = new GsonBuilder()
            .setPrettyPrinting()
            .create();

    private static final Path CONFIG_FILE = FabricLoader.getInstance()
            .getConfigDir()
            .resolve("entityfinder.json");

    public enum HudMode {
        COMPASS_BAR("Compass Bar"),
        PLAYER_LOCATOR_BAR("Player Locator Bar"),
        TEXT_ONLY("Text Only");

        private final String displayName;

        HudMode(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }

        public HudMode next() {
            HudMode[] modes = values();
            return modes[(ordinal() + 1) % modes.length];
        }
    }

    private HudMode hudMode = HudMode.COMPASS_BAR;
    private boolean showBackground = true;

    private static EntityFinderConfig INSTANCE = new EntityFinderConfig();

    public static EntityFinderConfig get() {
        return INSTANCE;
    }

    public static void load() {
        if (!Files.exists(CONFIG_FILE)) {
            INSTANCE = new EntityFinderConfig();
            save();
            return;
        }

        try {
            String json = Files.readString(CONFIG_FILE);
            EntityFinderConfig loaded =
                    GSON.fromJson(json, EntityFinderConfig.class);

            INSTANCE = loaded != null
                    ? loaded
                    : new EntityFinderConfig();

            if (INSTANCE.hudMode == null) {
                INSTANCE.hudMode = HudMode.COMPASS_BAR;
            }

        } catch (Exception exception) {
            INSTANCE = new EntityFinderConfig();
            System.err.println(
                    "[Entity Finder] Failed to load config: "
                            + exception.getMessage()
            );
        }
    }

    public static void save() {
        try {
            Files.createDirectories(CONFIG_FILE.getParent());
            Files.writeString(CONFIG_FILE, GSON.toJson(INSTANCE));
        } catch (IOException exception) {
            System.err.println(
                    "[Entity Finder] Failed to save config: "
                            + exception.getMessage()
            );
        }
    }

    public HudMode getHudMode() {
        return hudMode;
    }

    public void cycleHudMode() {
        hudMode = hudMode.next();
        save();
    }

    public boolean isShowBackground() {
        return showBackground;
    }

    public void toggleBackground() {
        showBackground = !showBackground;
        save();
    }
}
