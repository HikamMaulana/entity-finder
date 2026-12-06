
package com.hitori.entityfinder.client;

import net.minecraft.entity.EntityType;
import net.minecraft.registry.Registries;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class EntitySearchManager {

    public static List<EntityType<?>> search(String query) {

        List<EntityType<?>> results = new ArrayList<>();

        if (query == null || query.isBlank()) {
            return results;
        }

        String searchText = query.toLowerCase(Locale.ROOT);

        for (EntityType<?> type : Registries.ENTITY_TYPE) {

            String entityName = type.getName()
                    .getString()
                    .toLowerCase(Locale.ROOT);

            String entityId = Registries.ENTITY_TYPE
                    .getId(type)
                    .getPath()
                    .toLowerCase(Locale.ROOT);

            if (entityName.contains(searchText)
                    || entityId.contains(searchText)) {

                results.add(type);
            }
        }

        return results;
    }
}
