
package com.hitori.entityfinder.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.PlayerSkinDrawer;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.SkinTextures;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class PlayerDistanceHud {

    private static final int COMPASS_WIDTH = 220;
    private static final int COMPASS_HEIGHT = 18;
    private static final int BOTTOM_OFFSET = 112;

    private static final int LABEL_GAP = 5;
    private static final int LABEL_ROW_HEIGHT = 10;

    private static final int PLAYER_HEAD_SIZE = 12;
    private static final int PLAYER_HEAD_BORDER = 1;

    private static final int BAR_BACKGROUND = 0x70000000;
    private static final int TICK_COLOR = 0xFFAAAAAA;
    private static final int MAJOR_TICK_COLOR = 0xFFFFFFFF;
    private static final int TEXT_COLOR = 0xFFFFFFFF;
    private static final int MUTED_COLOR = 0xFFBBBBBB;

    private static final int STALE_COLOR = 0xFFFFC45C;
    private static final int OFFLINE_COLOR = 0xFF808080;

    private static final Map<String, PlayerSnapshot> LAST_POSITIONS =
            new HashMap<>();

    private static Object lastWorld = null;

    private record PlayerSnapshot(
            String username,
            Vec3d position,
            SkinTextures skinTextures
    ) {
    }

    private record PlayerDisplay(
            String username,
            double distance,
            double relativeAngle,
            int color,
            boolean live,
            boolean offline,
            SkinTextures skinTextures
    ) {
    }

    private record PlayerLabel(
            PlayerDisplay display,
            int centerX,
            int width,
            int row,
            boolean above
    ) {
    }

    public static void setSearchTargetFromQuery(String username) {
        if (username == null || username.isBlank()) {
            return;
        }

        EntityTracker.addPlayer(username);
        EntityTracker.setSelectedPlayer(username);
    }

    public static void clearSearchTarget() {
        EntityTracker.clearSelectedPlayer();
    }

    public static void render(DrawContext context) {

        if (!EntityGlowManager.isEnabled()) {
            return;
        }

        MinecraftClient client = MinecraftClient.getInstance();

        if (client.player == null || client.world == null) {
            LAST_POSITIONS.clear();
            lastWorld = null;
            return;
        }

        if (lastWorld != client.world) {
            LAST_POSITIONS.clear();
            lastWorld = client.world;
        }

        List<String> trackedPlayers = EntityTracker.getTrackedPlayers();

        LAST_POSITIONS.keySet().removeIf(
                key -> !trackedPlayers.contains(key)
        );

        List<PlayerDisplay> displays = new ArrayList<>();

        Vec3d cameraPos = client.gameRenderer
                .getCamera()
                .getCameraPos();

        double cameraYaw = client.gameRenderer
                .getCamera()
                .getYaw();

        Vec3d playerPos = new Vec3d(
                client.player.getX(),
                client.player.getY(),
                client.player.getZ()
        );

        for (String username : trackedPlayers) {

            if (!EntityTracker.isPlayerEnabled(username)) {
                continue;
            }

            String key = normalize(username);
            PlayerEntity target = findTarget(client, username);

            if (target != null) {

                Vec3d targetPosition = new Vec3d(
                        target.getX(),
                        target.getY(),
                        target.getZ()
                );

                SkinTextures skinTextures = null;

                if (target instanceof AbstractClientPlayerEntity clientTarget) {
                    skinTextures = clientTarget.getSkin();
                }

                PlayerSnapshot previous = LAST_POSITIONS.get(key);

                if (skinTextures == null && previous != null) {
                    skinTextures = previous.skinTextures();
                }

                LAST_POSITIONS.put(
                        key,
                        new PlayerSnapshot(
                                username,
                                targetPosition,
                                skinTextures
                        )
                );
            }

            PlayerSnapshot snapshot = LAST_POSITIONS.get(key);

            if (snapshot == null) {
                continue;
            }

            Vec3d targetPos = snapshot.position();

            double dx = targetPos.x - cameraPos.x;
            double dz = targetPos.z - cameraPos.z;

            double distance = playerPos.distanceTo(targetPos);

            double targetAngle = Math.toDegrees(
                    Math.atan2(-dx, dz)
            );

            double relativeAngle = normalizeAngle(
                    targetAngle - cameraYaw
            );

            int color = 0xFF000000
                    | (EntityTracker.getPlayerColor(username) & 0xFFFFFF);

            boolean offline = !isPlayerOnline(client, username);

            displays.add(
                    new PlayerDisplay(
                            snapshot.username(),
                            distance,
                            relativeAngle,
                            color,
                            target != null,
                            offline,
                            snapshot.skinTextures()
                    )
            );
        }

        if (displays.isEmpty()) {
            return;
        }

        int screenWidth = context.getScaledWindowWidth();
        int screenHeight = context.getScaledWindowHeight();

        int compassWidth = Math.min(
                COMPASS_WIDTH,
                screenWidth - 10
        );

        if (compassWidth <= 0) {
            return;
        }

        int compassX = (screenWidth - compassWidth) / 2;
        int compassY = screenHeight - BOTTOM_OFFSET;

        EntityFinderConfig.HudMode mode =
                EntityFinderConfig.get().getHudMode();

        switch (mode) {
            case COMPASS_BAR -> {
                drawCompass(
                        context,
                        client,
                        compassX,
                        compassY,
                        compassWidth,
                        cameraYaw
                );

                drawPlayerMarkers(
                        context,
                        displays,
                        compassX,
                        compassY,
                        compassWidth
                );

                drawPlayerLabels(
                        context,
                        client,
                        displays,
                        compassX,
                        compassY,
                        compassWidth
                );
            }

            case PLAYER_LOCATOR_BAR -> {
                drawLocatorBar(
                        context,
                        compassX,
                        compassY,
                        compassWidth
                );

                drawPlayerMarkers(
                        context,
                        displays,
                        compassX,
                        compassY,
                        compassWidth
                );

                drawPlayerLabels(
                        context,
                        client,
                        displays,
                        compassX,
                        compassY,
                        compassWidth
                );
            }

            case TEXT_ONLY -> drawTextOnly(
                    context,
                    client,
                    displays,
                    screenWidth,
                    screenHeight
            );
        }
    }

    // ==================================================
    // COMPASS BAR
    // ==================================================

    private static void drawCompass(
            DrawContext context,
            MinecraftClient client,
            int compassX,
            int compassY,
            int compassWidth,
            double cameraYaw
    ) {

        int centerX = compassX + compassWidth / 2;

        if (EntityFinderConfig.get().isShowBackground()) {
            context.fill(
                    compassX,
                    compassY,
                    compassX + compassWidth,
                    compassY + COMPASS_HEIGHT,
                    BAR_BACKGROUND
            );
        }

        for (int bearing = 0; bearing < 360; bearing += 5) {

            double worldAngle = bearing - 180.0;

            double relativeAngle = normalizeAngle(
                    worldAngle - cameraYaw
            );

            int x = angleToScreenX(
                    relativeAngle,
                    centerX,
                    compassWidth
            );

            if (x < compassX || x >= compassX + compassWidth) {
                continue;
            }

            boolean major = bearing % 10 == 0;
            boolean showNumber = bearing % 30 == 0;

            int tickHeight = major ? 5 : 3;

            context.fill(
                    x,
                    compassY + COMPASS_HEIGHT - tickHeight,
                    x + 1,
                    compassY + COMPASS_HEIGHT,
                    major ? MAJOR_TICK_COLOR : TICK_COLOR
            );

            if (showNumber) {
                drawSmallCenteredText(
                        context,
                        client,
                        String.valueOf(bearing),
                        x,
                        compassY + 1,
                        MUTED_COLOR
                );
            }
        }

        for (int bearing = 0; bearing < 360; bearing += 45) {

            double worldAngle = bearing - 180.0;

            double relativeAngle = normalizeAngle(
                    worldAngle - cameraYaw
            );

            int x = angleToScreenX(
                    relativeAngle,
                    centerX,
                    compassWidth
            );

            if (x < compassX || x >= compassX + compassWidth) {
                continue;
            }

            drawSmallCenteredText(
                    context,
                    client,
                    getDirection(bearing),
                    x,
                    compassY + 9,
                    TEXT_COLOR
            );
        }

        context.fill(
                centerX - 1,
                compassY - 2,
                centerX + 2,
                compassY + COMPASS_HEIGHT + 2,
                0xFFFFFFFF
        );
    }

    // ==================================================
    // PLAYER LOCATOR BAR
    // ==================================================

    private static void drawLocatorBar(
            DrawContext context,
            int compassX,
            int compassY,
            int compassWidth
    ) {

        int lineY = compassY + COMPASS_HEIGHT / 2;

        if (EntityFinderConfig.get().isShowBackground()) {
            context.fill(
                    compassX,
                    compassY,
                    compassX + compassWidth,
                    compassY + COMPASS_HEIGHT,
                    BAR_BACKGROUND
            );
        }

        context.fill(
                compassX,
                lineY,
                compassX + compassWidth,
                lineY + 1,
                0xFFBBBBBB
        );

        int centerX = compassX + compassWidth / 2;

        context.fill(
                centerX - 1,
                compassY + 2,
                centerX + 2,
                compassY + COMPASS_HEIGHT - 2,
                0xFFFFFFFF
        );
    }

    private static String getDirection(int bearing) {
        return switch (bearing) {
            case 0 -> "N";
            case 45 -> "NE";
            case 90 -> "E";
            case 135 -> "SE";
            case 180 -> "S";
            case 225 -> "SW";
            case 270 -> "W";
            case 315 -> "NW";
            default -> "";
        };
    }

    // ==================================================
    // PLAYER SKIN HEAD MARKERS
    // ==================================================

    private static void drawPlayerMarkers(
            DrawContext context,
            List<PlayerDisplay> displays,
            int compassX,
            int compassY,
            int compassWidth
    ) {

        int centerX = compassX + compassWidth / 2;

        for (PlayerDisplay display : displays) {

            int markerX = angleToScreenX(
                    display.relativeAngle(),
                    centerX,
                    compassWidth
            );

            markerX = Math.clamp(
                    markerX,
                    compassX + PLAYER_HEAD_SIZE / 2 + PLAYER_HEAD_BORDER,
                    compassX + compassWidth
                            - PLAYER_HEAD_SIZE / 2
                            - PLAYER_HEAD_BORDER
            );

            int markerY = compassY + 2;

            int borderColor;

            if (display.offline()) {
                borderColor = OFFLINE_COLOR;
            } else if (display.live()) {
                borderColor = display.color();
            } else {
                borderColor = STALE_COLOR;
            }

            int outerSize = PLAYER_HEAD_SIZE
                    + PLAYER_HEAD_BORDER * 2;

            context.fill(
                    markerX - outerSize / 2,
                    markerY,
                    markerX + outerSize / 2,
                    markerY + outerSize,
                    borderColor
            );

            if (display.skinTextures() != null) {

                PlayerSkinDrawer.draw(
                        context,
                        display.skinTextures(),
                        markerX - PLAYER_HEAD_SIZE / 2,
                        markerY + PLAYER_HEAD_BORDER,
                        PLAYER_HEAD_SIZE
                );

            } else {

                context.fill(
                        markerX - PLAYER_HEAD_SIZE / 2,
                        markerY + PLAYER_HEAD_BORDER,
                        markerX + PLAYER_HEAD_SIZE / 2,
                        markerY + PLAYER_HEAD_BORDER + PLAYER_HEAD_SIZE,
                        borderColor
                );
            }
        }
    }

    // ==================================================
    // PLAYER NAME AND DISTANCE
    // ==================================================

    private static void drawPlayerLabels(
            DrawContext context,
            MinecraftClient client,
            List<PlayerDisplay> displays,
            int compassX,
            int compassY,
            int compassWidth
    ) {

        int centerX = compassX + compassWidth / 2;

        List<PlayerDisplay> sorted = new ArrayList<>(displays);

        sorted.sort(
                Comparator.comparingInt(display ->
                        angleToScreenX(
                                display.relativeAngle(),
                                centerX,
                                compassWidth
                        )
                )
        );

        List<Integer> aboveRowEnds = new ArrayList<>();
        List<Integer> belowRowEnds = new ArrayList<>();

        List<PlayerLabel> labels = new ArrayList<>();

        int aboveCount = 0;
        int belowCount = 0;

        for (PlayerDisplay display : sorted) {

            String text = createPlayerText(display);

            int textWidth = client.textRenderer.getWidth(text);
            int halfWidth = textWidth / 2;

            int markerX = angleToScreenX(
                    display.relativeAngle(),
                    centerX,
                    compassWidth
            );

            int minCenter = compassX + halfWidth;
            int maxCenter = compassX + compassWidth - halfWidth;

            int labelCenter;

            if (minCenter > maxCenter) {
                labelCenter = centerX;
            } else {
                labelCenter = Math.clamp(
                        markerX,
                        minCenter,
                        maxCenter
                );
            }

            int left = labelCenter - halfWidth;
            int right = labelCenter + halfWidth;

            int aboveRow = 0;

            while (aboveRow < aboveRowEnds.size()
                    && left <= aboveRowEnds.get(aboveRow) + LABEL_GAP) {
                aboveRow++;
            }

            int belowRow = 0;

            while (belowRow < belowRowEnds.size()
                    && left <= belowRowEnds.get(belowRow) + LABEL_GAP) {
                belowRow++;
            }

            boolean placeAbove;

            if (aboveCount < belowCount) {
                placeAbove = true;
            } else if (belowCount < aboveCount) {
                placeAbove = false;
            } else {
                placeAbove = aboveRow <= belowRow;
            }

            int selectedRow;

            if (placeAbove) {

                selectedRow = aboveRow;

                if (selectedRow == aboveRowEnds.size()) {
                    aboveRowEnds.add(right);
                } else {
                    aboveRowEnds.set(selectedRow, right);
                }

                aboveCount++;

            } else {

                selectedRow = belowRow;

                if (selectedRow == belowRowEnds.size()) {
                    belowRowEnds.add(right);
                } else {
                    belowRowEnds.set(selectedRow, right);
                }

                belowCount++;
            }

            labels.add(
                    new PlayerLabel(
                            display,
                            labelCenter,
                            textWidth,
                            selectedRow,
                            placeAbove
                    )
            );
        }

        int belowStartY = compassY + COMPASS_HEIGHT + 10;
        int aboveStartY = compassY - 12;

        for (PlayerLabel label : labels) {

            PlayerDisplay display = label.display();
            String text = createPlayerText(display);

            int color = getDisplayColor(display);

            int y;

            if (label.above()) {
                y = aboveStartY - label.row() * LABEL_ROW_HEIGHT;
            } else {
                y = belowStartY + label.row() * LABEL_ROW_HEIGHT;
            }

            context.drawTextWithShadow(
                    client.textRenderer,
                    text,
                    label.centerX() - label.width() / 2,
                    y,
                    color
            );
        }
    }

    // ==================================================
    // TEXT ONLY
    // ==================================================

    private static void drawTextOnly(
            DrawContext context,
            MinecraftClient client,
            List<PlayerDisplay> displays,
            int screenWidth,
            int screenHeight
    ) {

        List<PlayerDisplay> sorted = new ArrayList<>(displays);

        sorted.sort(
                Comparator.comparingDouble(PlayerDisplay::distance)
        );

        int centerX = screenWidth / 2;
        int startY = screenHeight - BOTTOM_OFFSET;

        int rowHeight = 11;

        for (int i = 0; i < sorted.size(); i++) {

            PlayerDisplay display = sorted.get(i);
            String text = createPlayerText(display);

            int textWidth = client.textRenderer.getWidth(text);

            context.drawTextWithShadow(
                    client.textRenderer,
                    text,
                    centerX - textWidth / 2,
                    startY + i * rowHeight,
                    getDisplayColor(display)
            );
        }
    }

    private static int getDisplayColor(PlayerDisplay display) {

        if (display.offline()) {
            return OFFLINE_COLOR;
        }

        if (display.live()) {
            return display.color();
        }

        return STALE_COLOR;
    }

    private static String createPlayerText(PlayerDisplay display) {

        String distance = String.format(
                Locale.ROOT,
                "%.1f",
                display.distance()
        );

        String status;

        if (display.offline()) {
            status = "X ";
        } else if (!display.live()) {
            status = " *";
        } else {
            status = "";
        }

        return status
                + display.username()
                + " - "
                + distance
                + " blocks";
    }

    // ==================================================
    // SMALL TEXT
    // ==================================================

    private static void drawSmallCenteredText(
            DrawContext context,
            MinecraftClient client,
            String text,
            int centerX,
            int y,
            int color
    ) {

        int textWidth = client.textRenderer.getWidth(text);

        context.getMatrices().pushMatrix();

        float scale = 0.65f;

        context.getMatrices().translate(centerX, y);
        context.getMatrices().scale(scale, scale);

        context.drawText(
                client.textRenderer,
                text,
                -textWidth / 2,
                0,
                color,
                false
        );

        context.getMatrices().popMatrix();
    }

    // ==================================================
    // UTILITIES
    // ==================================================

    private static int angleToScreenX(
            double relativeAngle,
            int centerX,
            int compassWidth
    ) {

        double normalized = (relativeAngle + 180.0) / 360.0;

        return centerX + (int) Math.round(
                (normalized - 0.5) * compassWidth
        );
    }

    private static PlayerEntity findTarget(
            MinecraftClient client,
            String username
    ) {

        if (client.world == null) {
            return null;
        }

        String normalizedUsername = normalize(username);

        for (PlayerEntity player : client.world.getPlayers()) {

            if (player == client.player || !player.isAlive()) {
                continue;
            }

            String playerName = player.getGameProfile().name();

            if (playerName == null || playerName.isBlank()) {
                continue;
            }

            if (normalize(playerName).equals(normalizedUsername)) {
                return player;
            }
        }

        return null;
    }

    private static boolean isPlayerOnline(
            MinecraftClient client,
            String username
    ) {

        if (findTarget(client, username) != null) {
            return true;
        }

        if (client.getNetworkHandler() == null) {
            return false;
        }

        String normalizedUsername = normalize(username);

        return client.getNetworkHandler()
                .getPlayerList()
                .stream()
                .anyMatch(entry ->
                        normalize(entry.getProfile().name())
                                .equals(normalizedUsername)
                );
    }

    private static String normalize(String username) {
        return username == null
                ? ""
                : username.trim().toLowerCase(Locale.ROOT);
    }

    private static double normalizeAngle(double angle) {
        return ((angle + 180.0) % 360.0 + 360.0)
                % 360.0 - 180.0;
    }
}
