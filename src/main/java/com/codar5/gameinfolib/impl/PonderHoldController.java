package com.codar5.gameinfolib.impl;

import com.codar5.gameinfolib.api.PonderKeySource;
import com.codar5.gameinfolib.api.PonderTexts;
import com.codar5.gameinfolib.api.PonderTopic;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;

public final class PonderHoldController {

    private final PonderKeySource keySource;
    private final PonderTexts texts;
    private final int maxHoldTicks;
    private final Map<AbstractWidget, PonderTopic> topics = new LinkedHashMap<>();

    private boolean held;
    private int holdTicks;
    private AbstractWidget hovered;
    private double mouseX;
    private double mouseY;

    public PonderHoldController(PonderKeySource keySource, PonderTexts texts) {
        this(keySource, texts, 10);
    }

    public PonderHoldController(PonderKeySource keySource, PonderTexts texts, int maxHoldTicks) {
        this.keySource = keySource;
        this.texts = texts;
        this.maxHoldTicks = Math.max(1, maxHoldTicks);
    }

    public void bind(AbstractWidget widget, PonderTopic topic) {
        this.topics.put(widget, topic);
    }

    public void clear() {
        this.topics.clear();
        this.held = false;
        this.holdTicks = 0;
        this.hovered = null;
    }

    public void bindAll(Map<AbstractWidget, PonderTopic> bindings) {
        this.topics.putAll(bindings);
    }

    public void updateHover(double mouseX, double mouseY) {
        this.mouseX = mouseX;
        this.mouseY = mouseY;
        this.hovered = null;
        for (Map.Entry<AbstractWidget, PonderTopic> entry : this.topics.entrySet()) {
            if (entry.getKey().isMouseOver(mouseX, mouseY)) {
                this.hovered = entry.getKey();
                break;
            }
        }
    }

    public boolean keyPressed(KeyEvent event) {
        var key = this.keySource.ponderKey();
        if (key != null && key.matches(event)) {
            this.held = true;
            return true;
        }
        return false;
    }

    public boolean keyReleased(KeyEvent event) {
        var key = this.keySource.ponderKey();
        if (key != null && key.matches(event)) {
            resetHold();
            return true;
        }
        return false;
    }

    public void resetHold() {
        this.held = false;
        this.holdTicks = 0;
    }

    public boolean tick(Minecraft minecraft, Screen parent) {
        if (!this.held || this.hovered == null) {
            this.holdTicks = 0;
            return false;
        }
        this.holdTicks++;
        if (this.holdTicks < this.maxHoldTicks) {
            return false;
        }
        PonderTopic topic = this.topics.get(this.hovered);
        resetHold();
        if (topic == null) {
            return false;
        }
        minecraft.gui.setScreen(new PonderScreen(parent, topic, this.texts));
        return true;
    }

    public void render(GuiGraphicsExtractor context, Font font, String holdKey) {
        if (this.hovered == null) {
            return;
        }
        int px = (int) this.mouseX + 10;
        int py = (int) this.mouseY + 10;
        Component text = Component.translatable(holdKey, this.keySource.ponderKeyLabel());
        int textWidth = font.width(text);

        if (this.held) {
            int progressWidth = 80;
            int progressHeight = 6;
            context.fill(px - 2, py - 2, px + Math.max(progressWidth, textWidth) + 2, py + progressHeight + 2, 0xCC000000);
            context.fill(px, py, px + (int) (progressWidth * ((float) this.holdTicks / this.maxHoldTicks)), py + progressHeight, 0xFF55FF55);
            context.text(font, text, px, py - 12, 0xFFFFFFFF, true);
        } else {
            context.fill(px - 2, py - 2, px + textWidth + 2, py + 10, 0xCC000000);
            context.text(font, text, px, py, 0xFFFFFFFF, true);
        }
    }
}
