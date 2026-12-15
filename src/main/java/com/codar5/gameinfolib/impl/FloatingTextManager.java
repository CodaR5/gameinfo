package com.codar5.gameinfolib.impl;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix3x2fStack;
import org.joml.Vector3fc;

public final class FloatingTextManager {

    private static final List<Entry> ENTRIES = new ArrayList<>();
    private static final int DEFAULT_LIFE_MS = 900;
    private static final int MAX_ENTRIES = 128;
    private static final double RISE_BLOCKS = 0.9;
    private static final double FADE_START = 0.55;
    private static final float DEFAULT_SCALE = 1.8f;

    private FloatingTextManager() {
    }

    public static void spawn(double x, double y, double z, Component text, int color) {
        spawn(x, y, z, text, color, DEFAULT_LIFE_MS, DEFAULT_SCALE);
    }

    public static void spawn(double x, double y, double z, Component text, int color, int lifeMs) {
        spawn(x, y, z, text, color, lifeMs, DEFAULT_SCALE);
    }

    public static void spawn(double x, double y, double z, Component text, int color, int lifeMs, float scale) {
        if (text == null || lifeMs <= 0 || scale <= 0.0f) {
            return;
        }
        if (ENTRIES.size() >= MAX_ENTRIES) {
            ENTRIES.remove(0);
        }
        ENTRIES.add(new Entry(x, y, z, text, color, System.currentTimeMillis(), lifeMs, scale));
    }

    public static void clear() {
        ENTRIES.clear();
    }

    public static int size() {
        return ENTRIES.size();
    }

    public static void render(GuiGraphicsExtractor context, Font font) {
        Minecraft client = Minecraft.getInstance();
        if (client == null || client.level == null || client.player == null || ENTRIES.isEmpty()) {
            return;
        }
        long now = System.currentTimeMillis();
        ENTRIES.removeIf(entry -> now - entry.start >= entry.life);
        if (ENTRIES.isEmpty()) {
            return;
        }
        int guiWidth = client.getWindow().getGuiScaledWidth();
        int guiHeight = client.getWindow().getGuiScaledHeight();
        Camera camera = client.gameRenderer.mainCamera();
        Vec3 eye = camera.position();
        Vector3fc forward = camera.forwardVector();

        for (Entry entry : ENTRIES) {
            double elapsed = (double) (now - entry.start) / (double) entry.life;
            if (elapsed > 1.0) {
                continue;
            }
            double rise = RISE_BLOCKS * elapsed;
            Vec3 world = new Vec3(entry.x, entry.y + rise, entry.z);
            Vec3 relative = world.subtract(eye);
            double depth = relative.x * forward.x() + relative.y * forward.y() + relative.z * forward.z();
            if (depth < 0.15) {
                continue;
            }
            Vec3 projected = client.gameRenderer.projectPointToScreen(world);
            if (projected.z < -1.0 || projected.z > 1.0) {
                continue;
            }
            double screenX = (projected.x + 1.0) * 0.5 * guiWidth;
            double screenY = (1.0 - projected.y) * 0.5 * guiHeight;
            if (screenX < -160 || screenX > guiWidth + 160 || screenY < -160 || screenY > guiHeight + 160) {
                continue;
            }
            int alpha = 255;
            if (elapsed > FADE_START) {
                double fade = 1.0 - (elapsed - FADE_START) / (1.0 - FADE_START);
                alpha = (int) Math.max(0, Math.min(255, Math.round(255 * fade)));
            }
            int color = (alpha << 24) | (entry.color & 0x00FFFFFF);
            int width = font.width(entry.text);
            Matrix3x2fStack pose = context.pose();
            pose.pushMatrix();
            pose.translate((float) screenX, (float) screenY);
            pose.scale(entry.scale, entry.scale);
            context.text(font, entry.text, -width / 2, -font.lineHeight / 2, color, true);
            pose.popMatrix();
        }
    }

    private static final class Entry {

        private final double x;
        private final double y;
        private final double z;
        private final Component text;
        private final int color;
        private final long start;
        private final int life;
        private final float scale;

        private Entry(double x, double y, double z, Component text, int color, long start, int life, float scale) {
            this.x = x;
            this.y = y;
            this.z = z;
            this.text = text;
            this.color = color;
            this.start = start;
            this.life = life;
            this.scale = scale;
        }
    }
}
