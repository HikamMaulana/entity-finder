
package com.hitori.entityfinder.client;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class EntityFinderHelpScreen extends GuiBase {

    private static final int PANEL_WIDTH = 218;
    private static final int PANEL_HEIGHT = 193;

    private final Screen parent;

    private int panelX;
    private int panelY;

    public EntityFinderHelpScreen(Screen parent) {
        super(Text.literal("Entity Finder Help"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        panelX = (width - PANEL_WIDTH) / 2;
        panelY = (height - PANEL_HEIGHT) / 2;

        addDrawableChild(
                ButtonWidget.builder(
                        Text.literal("Back"),
                        button -> {
                            if (client != null) {
                                client.setScreen(parent);
                            }
                        }
                ).dimensions(
                        width / 2 - 50,
                        panelY + 162,
                        100,
                        20
                ).build()
        );
    }

    private void drawSection(
            DrawContext context,
            int x,
            int y,
            int w,
            int h
    ) {
        context.fill(
                x,
                y,
                x + w,
                y + h,
                0xB0000000
        );

        context.fill(
                x,
                y,
                x + w,
                y + 1,
                0x40FFFFFF
        );
    }

    private void drawLine(
            DrawContext context,
            String text,
            int x,
            int y,
            int color
    ) {
        context.drawText(
                textRenderer,
                textRenderer.trimToWidth(text, PANEL_WIDTH - 40),
                x,
                y,
                color,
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
        drawGuiOverlay(context);

        drawGuiBackground(
                context,
                panelX,
                panelY,
                PANEL_WIDTH,
                PANEL_HEIGHT
        );

        // Dark background behind the title
        drawSection(
                context,
                panelX + 9,
                panelY + 8,
                PANEL_WIDTH - 18,
                20
        );

        context.drawCenteredTextWithShadow(
                textRenderer,
                "ENTITY FINDER HELP",
                width / 2,
                panelY + 14,
                0xFFFFFF00
        );

        int x = panelX + 18;
        int y = panelY + 34;

        int headingColor = 0xFFFFD66B;
        int textColor = 0xFFFFFFFF;

        // Keyboard controls section
        drawSection(
                context,
                panelX + 9,
                panelY + 32,
                PANEL_WIDTH - 18,
                43
        );

        context.drawText(
                textRenderer,
                "KEYBOARD CONTROLS",
                x,
                y,
                headingColor,
                false
        );

        drawLine(
                context,
                "R - Open / close Entity Finder",
                x,
                y + 14,
                textColor
        );

        drawLine(
                context,
                "H - Enable / disable Entity Finder",
                x,
                y + 26,
                textColor
        );

        // GUI guide section
        drawSection(
                context,
                panelX + 9,
                panelY + 80,
                PANEL_WIDTH - 18,
                76
        );

        context.drawText(
                textRenderer,
                "GUI GUIDE",
                x,
                panelY + 84,
                headingColor,
                false
        );

        drawLine(
                context,
                "Add Entity - Search entity types",
                x,
                panelY + 98,
                textColor
        );

        drawLine(
                context,
                "Player Finder - Search online players",
                x,
                panelY + 110,
                textColor
        );

        drawLine(
                context,
                "Click target - Toggle ON / OFF",
                x,
                panelY + 122,
                textColor
        );

        drawLine(
                context,
                "Color square - Change target color",
                x,
                panelY + 134,
                textColor
        );

        drawLine(
                context,
                "X - Remove target",
                x,
                panelY + 146,
                textColor
        );

        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
