
package com.hitori.entityfinder.client;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.entity.EntityType;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.SpawnEggItem;
import net.minecraft.registry.Registries;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public class EntityAddScreen extends GuiBase {

    private final EntityFinderScreen parent;
    private TextFieldWidget searchField;

    private List<EntityType<?>> results = List.of();

    private int scrollOffset = 0;

    private static final int SEARCH_WIDTH = 202;
    private static final int ROW_HEIGHT = 21;
    private static final int MAX_VISIBLE_ROWS = 5;

    private static final int TEXT_WHITE = 0xFFFFFFFF;
    private static final int TEXT_GRAY = 0xFFAAAAAA;
    private static final int ACCENT = 0xFF55AA66;

    private int panelX;
    private int panelY;
    private int contentX;

    private int getListTop() {
        return panelY + 78;
    }

    public EntityAddScreen(EntityFinderScreen parent) {
        super(Text.literal("Add Entity"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        panelX = getMainPanelX(false);
        panelY = getMainPanelY();
        contentX = panelX + 13;

        searchField = new TextFieldWidget(
                textRenderer,
                contentX,
                panelY + 40,
                SEARCH_WIDTH,
                18,
                Text.literal("Search")
        );

        searchField.setMaxLength(50);
        searchField.setPlaceholder(
                Text.literal("Search entity...")
        );

        styleSearchField(searchField);

        searchField.setChangedListener(text -> {
            scrollOffset = 0;
            updateResults();
        });

        addDrawableChild(searchField);

        addDrawableChild(
                ButtonWidget.builder(
                        Text.literal("Close"),
                        button -> close()
                ).dimensions(
                        width / 2 - 30,
                        panelY + 207,
                        60,
                        20
                ).build()
        );

        updateResults();
    }

    private ItemStack getEntityIcon(EntityType<?> type) {
        for (Item item : Registries.ITEM) {
            if (item instanceof SpawnEggItem spawnEgg) {
                ItemStack stack = new ItemStack(item);

                if (spawnEgg.getEntityType(stack) == type) {
                    return stack;
                }
            }
        }

        var entityId = Registries.ENTITY_TYPE.getId(type);
        Item matchingItem = Registries.ITEM.get(entityId);

        if (matchingItem != Items.AIR) {
            return new ItemStack(matchingItem);
        }

        String path = entityId.getPath();

        if (path.endsWith("_minecart") || path.equals("minecart")) {
            return new ItemStack(Items.MINECART);
        }

        return ItemStack.EMPTY;
    }

    private void updateResults() {
        if (searchField == null) {
            return;
        }

        String query = searchField.getText().trim();

        if (query.isEmpty()) {
            List<EntityType<?>> all = new ArrayList<>();

            for (EntityType<?> type : Registries.ENTITY_TYPE) {
                all.add(type);
            }

            all.sort(Comparator.comparing(
                    type -> type.getName().getString()
                            .toLowerCase(Locale.ROOT)
            ));

            results = all;
        } else {
            results = EntitySearchManager.search(query);
        }

        int maxScroll = Math.max(
                0,
                results.size() - MAX_VISIBLE_ROWS
        );

        scrollOffset = Math.clamp(
                scrollOffset,
                0,
                maxScroll
        );
    }

    @Override
    public void render(
            DrawContext context,
            int mouseX,
            int mouseY,
            float delta
    ) {
        drawAdvancedXRayBackground(
                context,
                false,
                "ADD ENTITY",
                null
        );

        updateResults();

        int listX = contentX;
        int listY = getListTop();

        context.drawText(
                textRenderer,
                "Search",
                contentX,
                panelY + 27,
                TEXT_GRAY,
                false
        );

        context.drawText(
                textRenderer,
                "Results: " + results.size(),
                contentX,
                panelY + 64,
                TEXT_GRAY,
                false
        );

        context.fill(
                listX,
                listY,
                listX + SEARCH_WIDTH,
                listY + MAX_VISIBLE_ROWS * ROW_HEIGHT,
                0x30000000
        );

        int visibleCount = Math.min(
                MAX_VISIBLE_ROWS,
                Math.max(0, results.size() - scrollOffset)
        );

        if (results.isEmpty()) {
            context.drawCenteredTextWithShadow(
                    textRenderer,
                    searchField.getText().isBlank()
                            ? "No entities available"
                            : "No entity found",
                    width / 2,
                    listY + 12,
                    TEXT_GRAY
            );
        }

        for (int i = 0; i < visibleCount; i++) {
            EntityType<?> type = results.get(i + scrollOffset);

            int rowY = listY + i * ROW_HEIGHT;

            boolean hovered =
                    mouseX >= listX
                            && mouseX <= listX + SEARCH_WIDTH
                            && mouseY >= rowY
                            && mouseY < rowY + ROW_HEIGHT;

            boolean alreadyAdded = EntityTracker.isTracked(type);

            context.fill(
                    listX,
                    rowY,
                    listX + SEARCH_WIDTH,
                    rowY + ROW_HEIGHT,
                    hovered ? 0x60444444 : 0x20333333
            );

            ItemStack icon = getEntityIcon(type);

            if (!icon.isEmpty()) {
                context.drawItem(icon, listX + 3, rowY + 2);
            }

            String entityName = textRenderer.trimToWidth(
                    type.getName().getString(),
                    125
            );

            context.drawText(
                    textRenderer,
                    entityName,
                    listX + 25,
                    rowY + 6,
                    TEXT_WHITE,
                    false
            );

            String addText = alreadyAdded ? "Added" : "+ Add";

            int addColor = alreadyAdded
                    ? ACCENT
                    : 0xFFFFAA55;

            int addWidth = textRenderer.getWidth(addText);

            context.drawText(
                    textRenderer,
                    addText,
                    listX + SEARCH_WIDTH - addWidth - 6,
                    rowY + 6,
                    addColor,
                    false
            );
        }

        if (results.size() > MAX_VISIBLE_ROWS) {
            String pageText =
                    (scrollOffset + 1)
                            + "-"
                            + Math.min(
                            scrollOffset + MAX_VISIBLE_ROWS,
                            results.size()
                    )
                            + " / "
                            + results.size();

            context.drawCenteredTextWithShadow(
                    textRenderer,
                    pageText,
                    width / 2,
                    panelY + 190,
                    TEXT_GRAY
            );
        }

        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        if (click.button() == 0) {
            int listX = contentX;
            int listY = getListTop();

            int visibleCount = Math.min(
                    MAX_VISIBLE_ROWS,
                    Math.max(0, results.size() - scrollOffset)
            );

            for (int i = 0; i < visibleCount; i++) {
                int rowY = listY + i * ROW_HEIGHT;

                if (click.x() >= listX
                        && click.x() <= listX + SEARCH_WIDTH
                        && click.y() >= rowY
                        && click.y() < rowY + ROW_HEIGHT) {

                    EntityType<?> type = results.get(i + scrollOffset);

                    if (client != null) {
                        client.setScreen(
                                new EntityColorScreen(parent, type)
                        );
                    }

                    return true;
                }
            }
        }

        return super.mouseClicked(click, doubled);
    }

    @Override
    public boolean mouseScrolled(
            double mouseX,
            double mouseY,
            double horizontalAmount,
            double verticalAmount
    ) {
        int listX = contentX;
        int listY = getListTop();

        boolean insideList =
                mouseX >= listX
                        && mouseX <= listX + SEARCH_WIDTH
                        && mouseY >= listY
                        && mouseY <= listY + MAX_VISIBLE_ROWS * ROW_HEIGHT;

        if (insideList) {
            int maxScroll = Math.max(
                    0,
                    results.size() - MAX_VISIBLE_ROWS
            );

            scrollOffset -= (int) Math.signum(verticalAmount);

            scrollOffset = Math.clamp(
                    scrollOffset,
                    0,
                    maxScroll
            );

            return true;
        }

        return super.mouseScrolled(
                mouseX,
                mouseY,
                horizontalAmount,
                verticalAmount
        );
    }

    @Override
    public void close() {
        if (client != null) {
            client.setScreen(parent);
        }
    }
}
