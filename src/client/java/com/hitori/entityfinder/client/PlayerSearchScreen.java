
package com.hitori.entityfinder.client;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.PlayerSkinDrawer;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.text.Text;

import java.util.List;

public class PlayerSearchScreen extends GuiBase {

    private final EntityFinderScreen parent;

    private TextFieldWidget searchField;

    private static final int SEARCH_WIDTH = 202;
    private static final int ROW_HEIGHT = 21;
    private static final int MAX_VISIBLE_ROWS = 5;

    private static final int TEXT_WHITE = 0xFFFFFFFF;
    private static final int TEXT_GRAY = 0xFFAAAAAA;
    private static final int ACCENT = 0xFF55AA66;

    private int panelX;
    private int panelY;
    private int contentX;

    private int scrollOffset = 0;

    public PlayerSearchScreen(EntityFinderScreen parent) {
        super(Text.literal("Player Finder"));
        this.parent = parent;
    }

    private int getListTop() {
        return panelY + 78;
    }

    @Override
    protected void init() {
        // Panel benar-benar berada di tengah layar.
        panelX = (width - MAIN_WIDTH) / 2;
        panelY = (height - MAIN_HEIGHT) / 2;

        // Semua elemen menggunakan koordinat panel.
        contentX = panelX + (MAIN_WIDTH - SEARCH_WIDTH) / 2;

        searchField = new TextFieldWidget(
                textRenderer,
                contentX,
                panelY + 40,
                SEARCH_WIDTH,
                18,
                Text.literal("Username")
        );

        searchField.setMaxLength(16);

        searchField.setPlaceholder(
                Text.literal("Search username...")
        );

        styleSearchField(searchField);

        searchField.setChangedListener(text -> {
            scrollOffset = 0;
        });

        addDrawableChild(searchField);

        // Tombol Close tepat di tengah panel.
        int closeWidth = 60;

        addDrawableChild(
                ButtonWidget.builder(
                        Text.literal("Close"),
                        button -> close()
                ).dimensions(
                        panelX + (MAIN_WIDTH - closeWidth) / 2,
                        panelY + 207,
                        closeWidth,
                        20
                ).build()
        );
    }

    private List<PlayerListEntry> getResults() {
        String query = searchField == null
                ? ""
                : searchField.getText();

        return PlayerSearchManager.search(query);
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
                "PLAYER FINDER",
                null
        );

        int listX = contentX;
        int listY = getListTop();

        List<PlayerListEntry> results = getResults();

        int maxScroll = Math.max(
                0,
                results.size() - MAX_VISIBLE_ROWS
        );

        scrollOffset = Math.clamp(
                scrollOffset,
                0,
                maxScroll
        );

        // Search label.
        context.drawText(
                textRenderer,
                "Search",
                contentX,
                panelY + 27,
                TEXT_GRAY,
                false
        );

        // Player count.
        context.drawText(
                textRenderer,
                "Players: " + results.size(),
                contentX,
                panelY + 64,
                TEXT_GRAY,
                false
        );

        // Background daftar player.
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
                            ? "No online players"
                            : "No player found",
                    listX + SEARCH_WIDTH / 2,
                    listY + 12,
                    TEXT_GRAY
            );
        }

        for (int i = 0; i < visibleCount; i++) {
            PlayerListEntry entry = results.get(i + scrollOffset);

            String username = PlayerSearchManager.getUsername(entry);

            if (username.isBlank()) {
                continue;
            }

            boolean added = EntityTracker.isTrackedPlayer(username);

            int rowY = listY + i * ROW_HEIGHT;

            boolean hovered =
                    mouseX >= listX
                            && mouseX <= listX + SEARCH_WIDTH
                            && mouseY >= rowY
                            && mouseY < rowY + ROW_HEIGHT;

            context.fill(
                    listX,
                    rowY,
                    listX + SEARCH_WIDTH,
                    rowY + ROW_HEIGHT,
                    hovered ? 0x60444444 : 0x20333333
            );

            // Player skin.
            PlayerSkinDrawer.draw(
                    context,
                    entry.getSkinTextures(),
                    listX + 3,
                    rowY + 1,
                    20,
                    0xFFFFFFFF
            );

            // Username.
            String displayName = textRenderer.trimToWidth(
                    username,
                    112
            );

            context.drawText(
                    textRenderer,
                    Text.literal(displayName),
                    listX + 29,
                    rowY + 6,
                    TEXT_WHITE,
                    false
            );

            // Add status.
            String buttonText = added ? "ADDED" : "+ ADD";

            int buttonColor = added
                    ? ACCENT
                    : 0xFFFFAA55;

            int buttonWidth = textRenderer.getWidth(buttonText);

            context.drawText(
                    textRenderer,
                    buttonText,
                    listX + SEARCH_WIDTH - buttonWidth - 6,
                    rowY + 6,
                    buttonColor,
                    false
            );
        }

        // Page indicator berada di tengah daftar.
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
                    listX + SEARCH_WIDTH / 2,
                    panelY + 190,
                    TEXT_GRAY
            );
        }

        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        if (click.button() == 0 && searchField != null) {
            int listX = contentX;
            int listY = getListTop();

            List<PlayerListEntry> results = getResults();

            int visibleCount = Math.min(
                    MAX_VISIBLE_ROWS,
                    Math.max(0, results.size() - scrollOffset)
            );

            for (int i = 0; i < visibleCount; i++) {
                int rowY = listY + i * ROW_HEIGHT;

                boolean clickedRow =
                        click.x() >= listX
                                && click.x() <= listX + SEARCH_WIDTH
                                && click.y() >= rowY
                                && click.y() < rowY + ROW_HEIGHT;

                if (clickedRow) {
                    PlayerListEntry entry = results.get(i + scrollOffset);

                    String username = PlayerSearchManager.getUsername(entry);

                    if (username.isBlank()) {
                        return true;
                    }

                    if (client != null) {
                        client.setScreen(
                                new PlayerColorScreen(parent, username)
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

        if (!insideList) {
            return super.mouseScrolled(
                    mouseX,
                    mouseY,
                    horizontalAmount,
                    verticalAmount
            );
        }

        List<PlayerListEntry> results = getResults();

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

    @Override
    public void close() {
        if (client != null) {
            client.setScreen(parent);
        }
    }
}
