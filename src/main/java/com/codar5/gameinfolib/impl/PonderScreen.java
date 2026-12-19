package com.codar5.gameinfolib.impl;

import com.codar5.gameinfolib.api.PonderTexts;
import com.codar5.gameinfolib.api.PonderTopic;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.item.ItemStack;

public class PonderScreen extends Screen {

    private static final long ANIM_DURATION = 350L;

    private final Screen parent;
    private final PonderTopic topic;
    private final PonderTexts texts;
    private final long startTime;

    private int currentPage;
    private ItemStack cachedIcon;
    private Button actionButton;

    public PonderScreen(Screen parent, PonderTopic topic, PonderTexts texts) {
        super(texts.title());
        this.parent = parent;
        this.topic = topic;
        this.texts = texts;
        this.startTime = System.currentTimeMillis();
    }

    @Override
    protected void init() {
        super.init();

        this.cachedIcon = createIconStack();

        this.actionButton = Button.builder(this.texts.next(), button -> {
            if (this.currentPage < this.topic.pageCount() - 1) {
                this.currentPage++;
                updateButtonText();
            } else {
                this.onClose();
            }
        }).bounds(this.width / 3 + 40, this.height - 40, 120, 20).build();

        this.addRenderableWidget(this.actionButton);
        updateButtonText();
    }

    private ItemStack createIconStack() {
        try {
            return new ItemStack(this.topic.icon());
        } catch (RuntimeException e) {
            return null;
        }
    }

    private void updateButtonText() {
        if (this.actionButton != null) {
            if (this.currentPage >= this.topic.pageCount() - 1) {
                this.actionButton.setMessage(this.texts.close());
            } else {
                this.actionButton.setMessage(this.texts.next());
            }
        }
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor context) {
        long elapsed = System.currentTimeMillis() - this.startTime;
        float rawProgress = (float) elapsed / ANIM_DURATION;
        rawProgress = Math.max(0.0f, Math.min(1.0f, rawProgress));

        float ease = 1.0f - (float) Math.pow(1.0f - rawProgress, 3);
        float translateY = (1.0f - ease) * 150.0f;

        int maskAlpha = (int) (180 * ease);
        context.fill(0, 0, this.width, this.height, (maskAlpha << 24) | 0x101010);

        int splitPoint = this.width / 3;
        int centerY = this.height / 2;
        int stageX = splitPoint / 2;
        int stageY = centerY - 20;

        var poseStack = context.pose();
        poseStack.pushMatrix();
        poseStack.translate(0, translateY);

        context.fill(splitPoint, 0, splitPoint + 2, this.height, 0x60FFFFFF);
        context.fill(stageX - 40, stageY - 40, stageX + 40, stageY + 40, 0x80000000);
        context.fill(stageX - 40, stageY + 40, stageX + 40, stageY + 42, 0xFFFFD700);

        if (this.cachedIcon != null) {
            poseStack.pushMatrix();
            poseStack.translate(stageX, stageY);
            float iconScale = 2.5f + (1.5f * ease);
            poseStack.scale(iconScale, iconScale);
            context.item(this.cachedIcon, -8, -8);
            poseStack.popMatrix();
        }

        int titleColor = ((int) (255 * ease) << 24) | 0xFFD700;
        context.centeredText(this.font, this.topic.title(), stageX, stageY + 55, titleColor);

        int textX = splitPoint + 40;
        int textY = 60;

        int descAlpha = (int) (255 * ease);
        context.text(this.font, this.texts.description(), textX, textY, (descAlpha << 24) | 0xAAAAAA, true);
        textY += 25;

        for (int i = 0; i <= this.currentPage; i++) {
            if (i < this.topic.pageCount()) {
                float lineProgress = (rawProgress - i * 0.05f) / 0.8f;
                lineProgress = Math.max(0.0f, Math.min(1.0f, lineProgress));
                float lineEase = 1.0f - (float) Math.pow(1.0f - lineProgress, 3);

                int lineColor = ((int) (255 * lineEase) << 24) | 0xFFFFFF;
                if (lineEase > 0) {
                    context.text(this.font, this.topic.description().get(i), textX, (int) (textY + (1.0f - lineEase) * 20.0f), lineColor, true);
                }
                textY += 16;
            }
        }

        poseStack.popMatrix();

        super.extractRenderState(context);
    }

    @Override
    public void onClose() {
        this.minecraft.gui.setScreen(this.parent);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
