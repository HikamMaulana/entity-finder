
package com.hitori.entityfinder.client;

import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import java.util.function.IntConsumer;

public abstract class ColorEditorScreen extends GuiBase {

    private static final Identifier COLOR_WHEEL =
            Identifier.of("entityfinder", "textures/gui/colorwheel.png");

    private static final Identifier CHECKERBOARD =
            Identifier.of("entityfinder", "textures/gui/transparent-background.png");

    private static final int PANEL_WIDTH = 310;
    private static final int PANEL_HEIGHT = 250;

    private static final int WHEEL_TEXTURE_SIZE = 160;
    private static final int WHEEL_SIZE = 110;
    private static final double WHEEL_RADIUS = 51.5;

    private static final int PREVIEW_WIDTH = 270;
    private static final int PREVIEW_HEIGHT = 24;

    private final Screen parent;
    private final Text targetName;
    private final IntConsumer saveConsumer;

    private ColorSlider redSlider;
    private ColorSlider greenSlider;
    private ColorSlider blueSlider;
    private ColorSlider alphaSlider;

    private int panelX;
    private int panelY;

    private int wheelX;
    private int wheelY;

    private int sliderX;

    protected ColorEditorScreen(
            Screen parent,
            Text title,
            Text targetName,
            int initialColor,
            IntConsumer saveConsumer
    ) {
        super(title);

        this.parent = parent;
        this.targetName = targetName;
        this.saveConsumer = saveConsumer;

        this.initialColor = initialColor;
    }

    private final int initialColor;

    @Override
    protected void init() {
        panelX = (width - PANEL_WIDTH) / 2;
        panelY = (height - PANEL_HEIGHT) / 2;

        wheelX = panelX + 20;
        wheelY = panelY + 65;

        sliderX = panelX + 145;

        redSlider = new ColorSlider(
                sliderX,
                panelY + 72,
                150,
                20,
                "Red",
                (initialColor >> 16) & 255
        );

        greenSlider = new ColorSlider(
                sliderX,
                panelY + 101,
                150,
                20,
                "Green",
                (initialColor >> 8) & 255
        );

        blueSlider = new ColorSlider(
                sliderX,
                panelY + 130,
                150,
                20,
                "Blue",
                initialColor & 255
        );

        alphaSlider = new ColorSlider(
                sliderX,
                panelY + 159,
                150,
                20,
                "Alpha",
                (initialColor >>> 24) & 255
        );

        addDrawableChild(redSlider);
        addDrawableChild(greenSlider);
        addDrawableChild(blueSlider);
        addDrawableChild(alphaSlider);

        addDrawableChild(
                ButtonWidget.builder(
                        Text.literal("Cancel"),
                        button -> close()
                ).dimensions(
                        panelX + 20,
                        panelY + 218,
                        85,
                        20
                ).build()
        );

        addDrawableChild(
                ButtonWidget.builder(
                        Text.literal("Save"),
                        button -> saveColor()
                ).dimensions(
                        panelX + 110,
                        panelY + 218,
                        180,
                        20
                ).build()
        );
    }

    private int getSelectedColor() {
        return (alphaSlider.getValue() << 24)
                | (redSlider.getValue() << 16)
                | (greenSlider.getValue() << 8)
                | blueSlider.getValue();
    }

    private void setSelectedRGB(int color) {
        redSlider.setSliderValue((color >> 16) & 255);
        greenSlider.setSliderValue((color >> 8) & 255);
        blueSlider.setSliderValue(color & 255);
    }

    private void saveColor() {
        saveConsumer.accept(getSelectedColor());
        close();
    }

    private void drawColorWheel(DrawContext context) {
        context.drawTexture(
                RenderPipelines.GUI_TEXTURED,
                COLOR_WHEEL,
                wheelX,
                wheelY,
                0.0f,
                0.0f,
                WHEEL_SIZE,
                WHEEL_SIZE,
                WHEEL_TEXTURE_SIZE,
                WHEEL_TEXTURE_SIZE,
                WHEEL_TEXTURE_SIZE,
                WHEEL_TEXTURE_SIZE
        );

        drawWheelSelector(context);
    }

    private void drawWheelSelector(DrawContext context) {
        int color = getSelectedColor();

        float[] hsv = rgbToHsv(
                (color >> 16) & 255,
                (color >> 8) & 255,
                color & 255
        );

        // Arah Y dibalik agar sesuai dengan gambar color wheel.
        double angle = hsv[0] * Math.PI * 2.0;
        double radius = hsv[1] * WHEEL_RADIUS;

        int markerX = wheelX + WHEEL_SIZE / 2
                + (int) Math.round(Math.cos(angle) * radius);

        int markerY = wheelY + WHEEL_SIZE / 2
                - (int) Math.round(Math.sin(angle) * radius);

        context.fill(
                markerX - 4,
                markerY - 4,
                markerX + 4,
                markerY + 4,
                0xFF000000
        );

        context.fill(
                markerX - 3,
                markerY - 3,
                markerX + 3,
                markerY + 3,
                0xFFFFFFFF
        );
    }

    private void selectWheelColor(double mouseX, double mouseY) {
        double centerX = wheelX + WHEEL_SIZE / 2.0;
        double centerY = wheelY + WHEEL_SIZE / 2.0;

        double dx = mouseX - centerX;
        double dy = mouseY - centerY;

        double distance = Math.sqrt(dx * dx + dy * dy);

        if (distance > WHEEL_RADIUS) {
            return;
        }

        // Y negatif: arah warna mengikuti gambar wheel.
        float hue = (float) (
                (Math.atan2(-dy, dx) / (Math.PI * 2.0) + 1.0) % 1.0
        );

        float saturation = (float) Math.min(
                1.0,
                distance / WHEEL_RADIUS
        );

        int rgb = hsvToRgb(hue, saturation, 1.0f);

        setSelectedRGB(rgb);
    }

    private static int hsvToRgb(
            float hue,
            float saturation,
            float value
    ) {
        float h = hue * 6.0f;

        int sector = (int) Math.floor(h);
        float fraction = h - sector;

        float p = value * (1.0f - saturation);
        float q = value * (1.0f - fraction * saturation);
        float t = value * (1.0f - (1.0f - fraction) * saturation);

        float r;
        float g;
        float b;

        switch (sector % 6) {
            case 0 -> {
                r = value;
                g = t;
                b = p;
            }
            case 1 -> {
                r = q;
                g = value;
                b = p;
            }
            case 2 -> {
                r = p;
                g = value;
                b = t;
            }
            case 3 -> {
                r = p;
                g = q;
                b = value;
            }
            case 4 -> {
                r = t;
                g = p;
                b = value;
            }
            default -> {
                r = value;
                g = p;
                b = q;
            }
        }

        return ((int) (r * 255) << 16)
                | ((int) (g * 255) << 8)
                | (int) (b * 255);
    }

    private static float[] rgbToHsv(
            int red,
            int green,
            int blue
    ) {
        float r = red / 255.0f;
        float g = green / 255.0f;
        float b = blue / 255.0f;

        float max = Math.max(r, Math.max(g, b));
        float min = Math.min(r, Math.min(g, b));

        float delta = max - min;

        float hue = 0.0f;

        if (delta != 0.0f) {
            if (max == r) {
                hue = ((g - b) / delta) % 6.0f;
            } else if (max == g) {
                hue = ((b - r) / delta) + 2.0f;
            } else {
                hue = ((r - g) / delta) + 4.0f;
            }

            hue /= 6.0f;

            if (hue < 0.0f) {
                hue += 1.0f;
            }
        }

        float saturation = max == 0.0f
                ? 0.0f
                : delta / max;

        return new float[]{
                hue,
                saturation,
                max
        };
    }

    private void drawColorPreview(
            DrawContext context,
            int color
    ) {
        int x = panelX + 20;
        int y = panelY + 190;

        context.drawTexture(
                RenderPipelines.GUI_TEXTURED,
                CHECKERBOARD,
                x,
                y,
                0.0f,
                0.0f,
                PREVIEW_WIDTH,
                PREVIEW_HEIGHT,
                16,
                16,
                16,
                16
        );

        context.fill(
                x,
                y,
                x + PREVIEW_WIDTH,
                y + PREVIEW_HEIGHT,
                color
        );

        context.fill(
                x,
                y,
                x + PREVIEW_WIDTH,
                y + 1,
                0x80FFFFFF
        );
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        if (click.button() == 0) {
            double mouseX = click.x();
            double mouseY = click.y();

            double centerX = wheelX + WHEEL_SIZE / 2.0;
            double centerY = wheelY + WHEEL_SIZE / 2.0;

            double dx = mouseX - centerX;
            double dy = mouseY - centerY;

            if (dx * dx + dy * dy <= WHEEL_RADIUS * WHEEL_RADIUS) {
                selectWheelColor(mouseX, mouseY);
                return true;
            }
        }

        return super.mouseClicked(click, doubled);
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

        context.drawText(
                textRenderer,
                "CONFIGURE COLOR",
                panelX + 12,
                panelY + 9,
                0xFFFFFF00,
                false
        );

        context.drawText(
                textRenderer,
                targetName,
                panelX + 20,
                panelY + 35,
                0xFFFFFFFF,
                false
        );

        drawColorWheel(context);

        drawColorPreview(
                context,
                getSelectedColor()
        );

        super.render(context, mouseX, mouseY, delta);
    }

    private static class ColorSlider extends SliderWidget {

        private final String label;

        ColorSlider(
                int x,
                int y,
                int width,
                int height,
                String label,
                int initialValue
        ) {
            super(
                    x,
                    y,
                    width,
                    height,
                    Text.literal(label + ": " + initialValue),
                    initialValue / 255.0
            );

            this.label = label;
        }

        int getValue() {
            return (int) Math.round(value * 255);
        }

        void setSliderValue(int newValue) {
            value = Math.clamp(newValue, 0, 255) / 255.0;
            updateMessage();
        }

        @Override
        protected void updateMessage() {
            setMessage(
                    Text.literal(label + ": " + getValue())
            );
        }

        @Override
        protected void applyValue() {
            updateMessage();
        }
    }

    @Override
    public void close() {
        if (client != null) {
            client.setScreen(parent);
        }
    }
}
