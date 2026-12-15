package com.codar5.gameinfolib.impl;

import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.client.gui.components.AbstractWidget;

public final class ScrollPane {

    private final int top;
    private int viewHeight;
    private int contentHeight;
    private int step;
    private int offset;
    private final Map<AbstractWidget, Integer> baseY = new LinkedHashMap<>();

    public ScrollPane(int top, int viewHeight) {
        this(top, viewHeight, 18);
    }

    public ScrollPane(int top, int viewHeight, int step) {
        this.top = top;
        this.viewHeight = viewHeight;
        this.step = step;
    }

    public void setViewHeight(int viewHeight) {
        this.viewHeight = viewHeight;
    }

    public void setContentHeight(int contentHeight) {
        this.contentHeight = contentHeight;
        this.offset = Math.min(this.offset, maxScroll());
    }

    public void setStep(int step) {
        this.step = step;
    }

    public void register(AbstractWidget widget, int baseY) {
        this.baseY.put(widget, baseY);
        widget.setY(this.top + baseY - this.offset);
    }

    public void clear() {
        this.baseY.clear();
        this.offset = 0;
        this.contentHeight = 0;
    }

    public int offset() {
        return this.offset;
    }

    public int maxScroll() {
        return Math.max(0, this.contentHeight - this.viewHeight);
    }

    public boolean scroll(double amount) {
        int max = maxScroll();
        if (max <= 0) {
            return false;
        }
        int next = this.offset - (int) (amount * this.step);
        next = Math.max(0, Math.min(max, next));
        if (next == this.offset) {
            return false;
        }
        this.offset = next;
        apply();
        return true;
    }

    public void apply() {
        for (Map.Entry<AbstractWidget, Integer> entry : this.baseY.entrySet()) {
            entry.getKey().setY(this.top + entry.getValue() - this.offset);
        }
    }
}
