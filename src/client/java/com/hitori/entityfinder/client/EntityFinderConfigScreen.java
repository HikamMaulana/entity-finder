
package com.hitori.entityfinder.client;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class EntityFinderConfigScreen extends Screen {

    private final Screen parent;

    private ButtonWidget hudModeButton;
    private ButtonWidget backgroundButton;

    public EntityFinderConfigScreen(Screen parent) {
        super(Text.literal("Entity Finder Settings"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int centerX = width / 2;
        int centerY = height / 2;

        hudModeButton = ButtonWidget.builder(
                getHudModeText(),
                button -> {
                    EntityFinderConfig.get().cycleHudMode();
                    button.setMessage(getHudModeText());
                }
        ).dimensions(centerX - 100, centerY - 35, 200, 20).build();

        backgroundButton = ButtonWidget.builder(
                getBackgroundText(),
                button -> {
                    EntityFinderConfig.get().toggleBackground();
                    button.setMessage(getBackgroundText());
                }
        ).dimensions(centerX - 100, centerY - 5, 200, 20).build();

        addDrawableChild(hudModeButton);
        addDrawableChild(backgroundButton);

        addDrawableChild(
                ButtonWidget.builder(
                        Text.literal("Done"),
                        button -> close()
                ).dimensions(centerX - 100, centerY + 35, 200, 20).build()
        );
    }

    private Text getHudModeText() {
        return Text.literal(
                "HUD Style: "
                        + EntityFinderConfig.get()
                        .getHudMode()
                        .getDisplayName()
        );
    }

    private Text getBackgroundText() {
        return Text.literal(
                "HUD Background: "
                        + (EntityFinderConfig.get().isShowBackground()
                        ? "ON"
                        : "OFF")
        );
    }

    @Override
    public void render(
            DrawContext context,
            int mouseX,
            int mouseY,
            float delta
    ) {
        // Background custom tanpa blur
        context.fill(
                0, 0,
                this.width, this.height,
                0xE6101218
        );

        // Panel utama
        int panelWidth = 260;
        int panelHeight = 175;
        int panelX = (width - panelWidth) / 2;
        int panelY = (height - panelHeight) / 2;

        context.fill(
                panelX,
                panelY,
                panelX + panelWidth,
                panelY + panelHeight,
                0xFF202630
        );

        // Border panel
        context.fill(panelX, panelY, panelX + panelWidth, panelY + 1, 0xFF55AAFF);
        context.fill(panelX, panelY + panelHeight - 1, panelX + panelWidth, panelY + panelHeight, 0xFF384454);
        context.fill(panelX, panelY, panelX + 1, panelY + panelHeight, 0xFF384454);
        context.fill(panelX + panelWidth - 1, panelY, panelX + panelWidth, panelY + panelHeight, 0xFF384454);

        context.drawCenteredTextWithShadow(
                textRenderer,
                title,
                width / 2,
                height / 2 - 75,
                0xFFFFFFFF
        );

        context.drawCenteredTextWithShadow(
                textRenderer,
                "Customize your player HUD",
                width / 2,
                height / 2 - 58,
                0xFFAAAAAA
        );

        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public void close() {
        if (client != null) {
            client.setScreen(parent);
        }
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
