
package com.hitori.entityfinder.client;

import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class PlayerColorScreen extends ColorEditorScreen {

    public PlayerColorScreen(
            Screen parent,
            String username
    ) {
        super(
                parent,
                Text.literal("Configure Player Color"),
                Text.literal(username),
                EntityTracker.getPlayerColor(username),
                color -> {
                    if (!EntityTracker.isTrackedPlayer(username)) {
                        EntityTracker.addPlayer(username);
                    }

                    EntityTracker.setPlayerColor(username, color);
                }
        );
    }
}
