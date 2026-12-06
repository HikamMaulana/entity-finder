
package com.hitori.entityfinder.client;

import net.minecraft.client.gui.screen.Screen;
import net.minecraft.entity.EntityType;
import net.minecraft.text.Text;

public class EntityColorScreen extends ColorEditorScreen {

    public EntityColorScreen(
            Screen parent,
            EntityType<?> entityType
    ) {
        super(
                parent,
                Text.literal("Configure Entity Color"),
                entityType.getName(),
                EntityTracker.getColor(entityType),
                color -> {
                    if (!EntityTracker.isTracked(entityType)) {
                        EntityTracker.addTarget(entityType);
                    }

                    EntityTracker.setColor(entityType, color);
                }
        );
    }
}
