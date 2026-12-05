package com.codar5.gameinfo.hud;

import com.codar5.gameinfo.GameinfoClient;
import com.codar5.gameinfolib.impl.FloatingTextManager;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;

public class DamageNumberHudRenderer implements HudElement {

    @Override
    public void extractRenderState(GuiGraphicsExtractor drawContext) {
        if (!GameinfoClient.config.showDamageNumbers) return;

        Minecraft client = Minecraft.getInstance();
        if (client == null || client.level == null || client.player == null) return;

        FloatingTextManager.render(drawContext, client.font);
    }

    public static void addDamage(double x, double y, double z, float amount) {
        if (amount <= 0.0f) return;

        String text = formatAmount(amount);
        int color = colorFor(amount);
        FloatingTextManager.spawn(x, y, z, Component.literal(text), color);
    }

    private static String formatAmount(float amount) {
        float rounded = Math.round(amount * 10.0f) / 10.0f;
        if (rounded == Math.floor(rounded)) {
            return String.valueOf((int) rounded);
        }
        return String.valueOf(rounded);
    }

    private static int colorFor(float amount) {
        if (amount >= 10.0f) return 0xFFFF3B30;
        if (amount >= 5.0f) return 0xFFFFA500;
        return 0xFFFFFFFF;
    }
}
