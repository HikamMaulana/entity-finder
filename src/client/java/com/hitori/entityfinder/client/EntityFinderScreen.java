
package com.hitori.entityfinder.client;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.EntityType;
import net.minecraft.registry.Registries;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class EntityFinderScreen extends GuiBase {

    private static final int[] RADIUS_OPTIONS = {
            3, 6, 9, 12, 15, 18, 24, 32, 48, 64
    };

    private static int radiusIndex = 2;

    private static final int LIST_WIDTH = 201;
    private static final int LIST_HEIGHT = 195;
    private static final int ROW_HEIGHT = 24;

    private static final int TEXT_WHITE = 0xFFFFFFFF;
    private static final int TEXT_GRAY = 0xFF999999;

    private static final int LIST_BACKGROUND = 0xA0101010;
    private static final int ROW_BACKGROUND = 0xB0202020;
    private static final int HOVER_COLOR = 0xB0444444;

    private int listX;
    private int listY;

    private TextFieldWidget searchField;

    private int scrollOffset;

    private record Entry(
            EntityType<?> entityType,
            String playerName
    ) {
        public boolean isPlayer() {
            return playerName != null;
        }
    }

    public EntityFinderScreen() {
        super(Text.literal("Entity Finder"));
    }

    public static int getSearchRadius() {
        return RADIUS_OPTIONS[radiusIndex];
    }

    private List<Entry> getEntries() {
        List<Entry> entries = new ArrayList<>();

        for (EntityType<?> type : EntityTracker.getAllTargets()) {
            entries.add(new Entry(type, null));
        }

        for (String username : EntityTracker.getTrackedPlayers()) {
            entries.add(new Entry(null, username));
        }

        return entries;
    }

    private List<Entry> getFilteredEntries() {
        List<Entry> filtered = new ArrayList<>();

        String query = searchField == null
                ? ""
                : searchField.getText().toLowerCase(Locale.ROOT);

        for (Entry entry : getEntries()) {
            String name;

            if (entry.isPlayer()) {
                name = entry.playerName().toLowerCase(Locale.ROOT);
            } else {
                String entityName = entry.entityType()
                        .getName()
                        .getString()
                        .toLowerCase(Locale.ROOT);

                String entityId = Registries.ENTITY_TYPE
                        .getId(entry.entityType())
                        .toString()
                        .toLowerCase(Locale.ROOT);

                name = entityName + " " + entityId;
            }

            if (query.isBlank() || name.contains(query)) {
                filtered.add(entry);
            }
        }

        return filtered;
    }

    private boolean isEntryEnabled(Entry entry) {
        return entry.isPlayer()
                ? EntityTracker.isPlayerEnabled(entry.playerName())
                : EntityTracker.isEnabled(entry.entityType());
    }

    private int getEntryColor(Entry entry) {
        return entry.isPlayer()
                ? EntityTracker.getPlayerColor(entry.playerName())
                : EntityTracker.getColor(entry.entityType());
    }

    private int getVisibleRows() {
        return Math.max(1, LIST_HEIGHT / ROW_HEIGHT);
    }

    private void clampScrollOffset() {
        int total = getFilteredEntries().size();
        int visible = getVisibleRows();

        scrollOffset = Math.clamp(
                scrollOffset,
                0,
                Math.max(0, total - visible)
        );
    }

    private boolean isShiftPressed() {
        if (client == null) {
            return false;
        }

        return InputUtil.isKeyPressed(
                client.getWindow(),
                GLFW.GLFW_KEY_LEFT_SHIFT
        ) || InputUtil.isKeyPressed(
                client.getWindow(),
                GLFW.GLFW_KEY_RIGHT_SHIFT
        );
    }

    @Override
    protected void init() {
        int centerY = height / 2;

        int mainX = getMainPanelX(true);

        listX = mainX + 14;
        listY = centerY - 82;

        // SEARCH FIELD

        searchField = new TextFieldWidget(
                textRenderer,
                listX,
                centerY - 105,
                LIST_WIDTH,
                18,
                Text.literal("")
        );

        searchField.setMaxLength(50);
        searchField.setPlaceholder(Text.literal("Search..."));

        styleSearchField(searchField);

        searchField.setChangedListener(
                text -> scrollOffset = 0
        );

        addDrawableChild(searchField);

        // TOOLS PANEL

        int buttonX = getSidePanelX() + 7;
        int toolWidth = 128;
        int toolHeight = 20;

        int toolY = centerY - 58;

        // ADD ENTITY

        addDrawableChild(
                ButtonWidget.builder(
                        Text.literal("Add Entity"),
                        button -> client.setScreen(
                                new EntityAddScreen(this)
                        )
                ).dimensions(
                        buttonX,
                        toolY,
                        toolWidth,
                        toolHeight
                ).build()
        );

        // ADD PLAYER

        addDrawableChild(
                ButtonWidget.builder(
                        Text.literal("Add Player"),
                        button -> client.setScreen(
                                new PlayerSearchScreen(this)
                        )
                ).dimensions(
                        buttonX,
                        toolY + 25,
                        toolWidth,
                        toolHeight
                ).build()
        );

        // DISTANCE

        addDrawableChild(
                ButtonWidget.builder(
                        Text.literal("Distance: " + getSearchRadius()),
                        button -> {
                            radiusIndex =
                                    (radiusIndex + 1) % RADIUS_OPTIONS.length;

                            button.setMessage(
                                    Text.literal(
                                            "Distance: " + getSearchRadius()
                                    )
                            );
                        }
                ).dimensions(
                        buttonX,
                        toolY + 75,
                        toolWidth,
                        toolHeight
                ).build()
        );

        // HELP

        addDrawableChild(
                ButtonWidget.builder(
                        Text.literal("Help"),
                        button -> client.setScreen(
                                new EntityFinderHelpScreen(this)
                        )
                ).dimensions(
                        buttonX,
                        toolY + 105,
                        61,
                        toolHeight
                ).build()
        );

        // CLOSE

        addDrawableChild(
                ButtonWidget.builder(
                        Text.literal("Close"),
                        button -> close()
                ).dimensions(
                        buttonX + 67,
                        toolY + 105,
                        61,
                        toolHeight
                ).build()
        );
    }

    private String getEntryName(Entry entry) {
        return entry.isPlayer()
                ? entry.playerName()
                : entry.entityType().getName().getString();
    }

    private String getEntryNamespace(Entry entry) {
        if (entry.isPlayer()) {
            return "PLAYER";
        }

        return Registries.ENTITY_TYPE
                .getId(entry.entityType())
                .toString();
    }

    private void renderListBackground(DrawContext context) {
        context.fill(
                listX,
                listY,
                listX + LIST_WIDTH,
                listY + LIST_HEIGHT,
                LIST_BACKGROUND
        );

        // TOP BORDER

        context.fill(
                listX,
                listY,
                listX + LIST_WIDTH,
                listY + 1,
                0x40FFFFFF
        );

        // LEFT BORDER

        context.fill(
                listX,
                listY,
                listX + 1,
                listY + LIST_HEIGHT,
                0x30202020
        );
    }

    private void renderEntry(
            DrawContext context,
            Entry entry,
            int rowY,
            int mouseX,
            int mouseY
    ) {
        int left = listX + 3;
        int right = listX + LIST_WIDTH - 5;

        boolean hovered =
                mouseX >= left
                        && mouseX <= right
                        && mouseY >= rowY
                        && mouseY < rowY + ROW_HEIGHT;

        // ROW BACKGROUND

        context.fill(
                left,
                rowY,
                right,
                rowY + ROW_HEIGHT - 1,
                hovered ? HOVER_COLOR : ROW_BACKGROUND
        );

        context.fill(
                left,
                rowY,
                right,
                rowY + 1,
                0x20FFFFFF
        );

        boolean enabled = isEntryEnabled(entry);
        int color = getEntryColor(entry);

        // COLOR SQUARE

        int swatchX = left + 2;
        int swatchY = rowY + 2;

        context.fill(
                swatchX,
                swatchY,
                swatchX + 20,
                swatchY + 20,
                0xFF000000
        );

        context.fill(
                swatchX + 1,
                swatchY + 1,
                swatchX + 19,
                swatchY + 19,
                color
        );

        // ENTRY NAME

        String name = textRenderer.trimToWidth(
                getEntryName(entry),
                105
        );

        String namespace = textRenderer.trimToWidth(
                getEntryNamespace(entry),
                115
        );

        context.drawTextWithShadow(
                textRenderer,
                name,
                left + 27,
                rowY + 3,
                enabled ? TEXT_WHITE : TEXT_GRAY
        );

        context.drawText(
                textRenderer,
                namespace,
                left + 27,
                rowY + 13,
                TEXT_GRAY,
                false
        );

        // CHECKBOX

        int checkX = listX + 169;
        int checkY = rowY + 6;

        context.fill(
                checkX,
                checkY,
                checkX + 11,
                checkY + 11,
                0xFF111111
        );

        context.fill(
                checkX + 1,
                checkY + 1,
                checkX + 10,
                checkY + 10,
                enabled ? 0xFF777777 : 0xFF333333
        );

        if (enabled) {
            context.drawText(
                    textRenderer,
                    "✓",
                    checkX + 1,
                    checkY,
                    TEXT_WHITE,
                    false
            );
        }

        // REMOVE BUTTON

        int removeX = listX + 184;

        context.fill(
                removeX,
                rowY + 4,
                removeX + 13,
                rowY + 19,
                0xFF333333
        );

        context.drawText(
                textRenderer,
                "x",
                removeX + 4,
                rowY + 7,
                0xFFFF7777,
                false
        );
    }

    /*
     * Instruksi benar-benar berada di luar panel utama.
     * Tidak ada background di belakang teks ini.
     */

    private void renderListInstructions(DrawContext context) {
        int textX = listX + 3;
        int textY = getMainPanelY() + MAIN_HEIGHT + 7;

        context.drawText(
                textRenderer,
                "Click to enable / disable",
                textX,
                textY,
                0xFF999999,
                false
        );

        context.drawText(
                textRenderer,
                "Hold shift and click to edit",
                textX,
                textY + 11,
                0xFF999999,
                false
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
                true,
                "ENTITY FINDER",
                "Tools"
        );

        renderListBackground(context);

        List<Entry> entries = getFilteredEntries();

        clampScrollOffset();

        int visibleRows = getVisibleRows();

        if (entries.isEmpty()) {
            String message = searchField.getText().isBlank()
                    ? "No targets added"
                    : "No results found";

            context.drawCenteredTextWithShadow(
                    textRenderer,
                    message,
                    listX + LIST_WIDTH / 2,
                    listY + LIST_HEIGHT / 2,
                    TEXT_GRAY
            );
        } else {
            int end = Math.min(
                    entries.size(),
                    scrollOffset + visibleRows
            );

            for (int i = scrollOffset; i < end; i++) {
                Entry entry = entries.get(i);

                int rowY = listY
                        + (i - scrollOffset) * ROW_HEIGHT;

                renderEntry(
                        context,
                        entry,
                        rowY,
                        mouseX,
                        mouseY
                );
            }
        }

        renderListInstructions(context);

        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(
            Click click,
            boolean doubled
    ) {
        if (click.button() == 0) {
            List<Entry> entries = getFilteredEntries();

            int end = Math.min(
                    entries.size(),
                    scrollOffset + getVisibleRows()
            );

            for (int i = scrollOffset; i < end; i++) {
                Entry entry = entries.get(i);

                int rowY = listY
                        + (i - scrollOffset) * ROW_HEIGHT;

                if (click.x() < listX + 3
                        || click.x() > listX + LIST_WIDTH - 5
                        || click.y() < rowY
                        || click.y() >= rowY + ROW_HEIGHT) {
                    continue;
                }

                int removeX = listX + 184;

                // REMOVE TARGET

                if (click.x() >= removeX
                        && click.x() <= removeX + 13) {

                    if (entry.isPlayer()) {
                        EntityTracker.removePlayer(entry.playerName());
                    } else {
                        EntityTracker.removeTarget(entry.entityType());
                    }

                    clampScrollOffset();
                    return true;
                }

                // SHIFT + CLICK = EDIT COLOR

                if (isShiftPressed()) {
                    if (entry.isPlayer()) {
                        client.setScreen(
                                new PlayerColorScreen(
                                        this,
                                        entry.playerName()
                                )
                        );
                    } else {
                        client.setScreen(
                                new EntityColorScreen(
                                        this,
                                        entry.entityType()
                                )
                        );
                    }

                    return true;
                }

                // NORMAL CLICK = TOGGLE

                if (entry.isPlayer()) {
                    EntityTracker.togglePlayerEnabled(
                            entry.playerName()
                    );
                } else {
                    EntityTracker.toggleEnabled(
                            entry.entityType()
                    );
                }

                return true;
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
        boolean insideList =
                mouseX >= listX
                        && mouseX <= listX + LIST_WIDTH
                        && mouseY >= listY
                        && mouseY <= listY + LIST_HEIGHT;

        if (insideList) {
            int maxScroll = Math.max(
                    0,
                    getFilteredEntries().size() - getVisibleRows()
            );

            if (verticalAmount != 0) {
                scrollOffset -= (int) Math.signum(verticalAmount);
            }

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
}