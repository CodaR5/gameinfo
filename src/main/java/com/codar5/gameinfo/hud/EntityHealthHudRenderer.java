package com.codar5.gameinfo.hud;

import com.codar5.gameinfo.GameinfoClient;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

public class EntityHealthHudRenderer implements HudElement {

    @Override
    public void extractRenderState(GuiGraphicsExtractor context) {
        if (!GameinfoClient.config.showEntityInfo) return;

        Minecraft client = Minecraft.getInstance();
        if (client.level == null || client.player == null) return;

        HitResult hitResult = client.hitResult;
        if (hitResult != null && hitResult.getType() == HitResult.Type.ENTITY) {
            renderEntityInfo(context, (EntityHitResult) hitResult, client);
        }
    }

    private void renderEntityInfo(GuiGraphicsExtractor context, EntityHitResult entityHitResult, Minecraft client) {
        Entity entity = entityHitResult.getEntity();
        if (!(entity instanceof LivingEntity livingEntity)) return;

        Component nameText = Component.literal(entity.getName().getString());
        float health = livingEntity.getHealth();
        float maxHealth = livingEntity.getMaxHealth();
        Component healthText;
        if (health > 1000.0f || maxHealth > 1000.0f) {
            healthText = Component.translatable("gameinfo.hud.entity.health_unknown");
        } else {
            float displayHealth = Math.min(maxHealth, (float) (Math.ceil(health * 2.0) / 2.0));
            healthText = Component.translatable("gameinfo.hud.entity.health", formatNumber(displayHealth), formatNumber(maxHealth));
        }

        int screenWidth = client.getWindow().getGuiScaledWidth();
        int nameWidth = client.font.width(nameText);
        int healthWidth = client.font.width(healthText);
        int maxTextWidth = Math.max(nameWidth, healthWidth);

        int itemSize = 16;
        int padding = 8;
        int textPadding = 4;
        int lineHeight = 10;
        int barHeight = 3;
        int barPadding = 2;

        int totalWidth = itemSize + textPadding + maxTextWidth + padding * 2;
        int totalHeight = Math.max(itemSize, lineHeight * 2 + barHeight + barPadding) + padding * 2;

        int startX = (screenWidth - totalWidth) / 2;
        int startY = 10;
        context.fill(startX, startY, startX + totalWidth, startY + totalHeight, 0x80400000);

        int itemX = startX + padding;
        int itemY = startY + padding + (totalHeight - padding * 2 - itemSize) / 2;
        int textAreaX = itemX + itemSize + textPadding;
        int nameY = startY + padding + 2;
        int healthY = nameY + lineHeight + 2;
        int barY = healthY + lineHeight + barPadding;

        context.item(getEntityDisplayItem(entity), itemX, itemY);
        context.text(client.font, nameText, textAreaX + (maxTextWidth - nameWidth) / 2, nameY, 0xFFFFFFFF, true);
        context.text(client.font, healthText, textAreaX, healthY, getHealthColor(health, maxHealth), true);
        renderHealthBar(context, health, maxHealth, textAreaX, barY, maxTextWidth);
    }

    private static String formatNumber(float value) {
        return value % 1.0f == 0.0f ? String.valueOf((int) value) : String.valueOf(value);
    }

    private ItemStack getEntityDisplayItem(Entity entity) {
        if (entity instanceof Player) {
            return new ItemStack(Items.PLAYER_HEAD);
        } else if (entity instanceof Mob) {
            return new ItemStack(Items.IRON_SWORD);
        } else if (entity instanceof Animal) {
            return new ItemStack(Items.WHEAT);
        } else {
            return new ItemStack(Items.EGG);
        }
    }

    private int getHealthColor(float health, float maxHealth) {
        if (health > 1000.0f || maxHealth > 1000.0f) {
            return 0xFFAA00AA;
        }
        float healthPercentage = health / maxHealth;
        if (healthPercentage > 0.6f) {
            return 0xFF00FF00;
        } else if (healthPercentage > 0.3f) {
            return 0xFFFFFF00;
        } else {
            return 0xFFFF0000;
        }
    }

    private void renderHealthBar(GuiGraphicsExtractor context, float health, float maxHealth, int x, int y, int width) {
        int barHeight = 3;
        context.fill(x, y, x + width, y + barHeight, 0xFF333333);
        if (health > 1000.0f || maxHealth > 1000.0f) {
            context.fill(x, y, x + width, y + barHeight, 0xFFAA00AA);
            return;
        }
        int healthWidth = (int) (width * (health / maxHealth));
        context.fill(x, y, x + healthWidth, y + barHeight, getHealthColor(health, maxHealth));
    }
}
