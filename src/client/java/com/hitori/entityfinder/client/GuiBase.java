
package com.hitori.entityfinder.client;

import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public abstract class GuiBase extends Screen {

    protected static final Identifier BG =
            Identifier.of("entityfinder", "textures/gui/bg.png");

    protected static final int BG_TEXTURE_WIDTH = 218;
    protected static final int BG_TEXTURE_HEIGHT = 193;

    protected static final int MAIN_WIDTH = 229;
    protected static final int MAIN_HEIGHT = 235;

    protected static final int SIDE_WIDTH = 142;
    protected static final int SIDE_HEIGHT = 180;

    protected static final int TEXT_WHITE = 0xFFFFFFFF;
    protected static final int TEXT_GRAY = 0xFFAAAAAA;
    protected static final int TITLE_YELLOW = 0xFFFFFF00;

    protected GuiBase(Text title) {
        super(title);
    }

    protected void drawGuiOverlay(DrawContext context) {
        context.fill(0, 0, width, height, 0x90000000);
    }

    protected void drawGuiBackground(
            DrawContext context,
            int x,
            int y,
            int drawWidth,
            int drawHeight
    ) {
        context.drawTexture(
                RenderPipelines.GUI_TEXTURED,
                BG,
                x,
                y,
                0.0f,
                0.0f,
                drawWidth,
                drawHeight,
                BG_TEXTURE_WIDTH,
                BG_TEXTURE_HEIGHT,
                BG_TEXTURE_WIDTH,
                BG_TEXTURE_HEIGHT
        );
    }

    protected void styleSearchField(TextFieldWidget field) {
        field.setEditableColor(TEXT_WHITE);
        field.setUneditableColor(TEXT_GRAY);
    }

    /*
     * GUI utama tetap digeser ke kiri
     * agar bisa berdampingan dengan panel Tools.
     *
     * GUI tanpa panel samping akan berada
     * tepat di tengah layar.
     */
    protected int getMainPanelX(boolean hasSide) {
        return hasSide
                ? width / 2 - 170
                : width / 2 - MAIN_WIDTH / 2;
    }

    protected int getMainPanelY() {
        return height / 2 - MAIN_HEIGHT / 2;
    }

    protected int getSidePanelX() {
        return getMainPanelX(true) + MAIN_WIDTH;
    }

    protected int getSidePanelY() {
        return height / 2 - SIDE_HEIGHT / 2;
    }

    protected void drawAdvancedXRayBackground(
            DrawContext context,
            boolean hasSide,
            String title,
            String sideTitle
    ) {
        drawGuiOverlay(context);

        int mainX = getMainPanelX(hasSide);
        int mainY = getMainPanelY();

        drawGuiBackground(
                context,
                mainX,
                mainY,
                MAIN_WIDTH,
                MAIN_HEIGHT
        );

        if (hasSide) {
            int sideX = getSidePanelX();
            int sideY = getSidePanelY();

            drawGuiBackground(
                    context,
                    sideX,
                    sideY,
                    SIDE_WIDTH,
                    SIDE_HEIGHT
            );

            if (sideTitle != null && !sideTitle.isEmpty()) {
                context.drawText(
                        textRenderer,
                        sideTitle,
                        sideX + 10,
                        sideY + 10,
                        TITLE_YELLOW,
                        false
                );
            }
        }

        if (title != null && !title.isEmpty()) {
            context.drawText(
                    textRenderer,
                    title,
                    mainX + 13,
                    mainY + 13,
                    TITLE_YELLOW,
                    false
            );
        }
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
