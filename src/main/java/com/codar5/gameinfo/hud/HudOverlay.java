package com.codar5.gameinfo.hud;

import com.codar5.gameinfo.GameinfoClient;
import com.codar5.gameinfo.config.GameInfoConfig;
import com.codar5.gameinfo.network.WorldSeedStore;
import com.codar5.gameinfo.util.SlimeChunkUtil;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.minecraft.SharedConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.inventory.AbstractFurnaceMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.AbstractFurnaceBlock;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

public class HudOverlay implements HudElement {
    private static final int DEFAULT_COLOR = 0xFFFFFFFF;
    private static final int LINE_HEIGHT = 10;
    private static final int SLIME_CHUNK_COLOR = 0xFF55FF55;
    private static final EquipmentSlot[] ARMOR_SLOTS = {
            EquipmentSlot.OFFHAND, EquipmentSlot.MAINHAND, EquipmentSlot.FEET,
            EquipmentSlot.LEGS, EquipmentSlot.CHEST, EquipmentSlot.HEAD
    };

    public static final Map<BlockPos, ItemStack[]> serverFurnaceCache = new ConcurrentHashMap<>();
    public static final Map<Long, Boolean> slimeChunkCache = new ConcurrentHashMap<>();

    private Minecraft client;
    private Font font;
    private GameInfoConfig config;
    private int mainColor;

    private int getDefaultColor() {
        return 0xFF000000 | (DEFAULT_COLOR & 0xFFFFFF);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor context) {
        this.client = Minecraft.getInstance();
        this.config = GameinfoClient.config;
        LocalPlayer player = this.client.player;
        if (player == null || this.client.level == null || !this.config.enabled) return;

        this.font = this.client.font;
        this.mainColor = 0xFF000000 | (this.config.color & 0xFFFFFF);

        int xPos = this.config.xPos;
        int yPos = this.config.yPos;
        yPos += renderFPS(context, xPos, yPos);
        yPos += renderTimeAndDays(context, xPos, yPos);
        yPos += renderCoordinates(context, xPos, yPos);
        yPos += renderNetherCoordinates(context, xPos, yPos);
        yPos += renderBiome(context, xPos, yPos);

        renderRemark(context);
        renderPlayerEquipment(context);
        renderFurnaceInfo(context);
    }

    private void renderFurnaceInfo(GuiGraphicsExtractor context) {
        if (!this.config.showFurnaceInfo) return;
        if (this.client.level == null || this.client.hitResult == null) return;
        if (this.client.hitResult.getType() != HitResult.Type.BLOCK) return;

        BlockPos pos = ((BlockHitResult) this.client.hitResult).getBlockPos().immutable();
        var block = this.client.level.getBlockState(pos).getBlock();
        if (!(block instanceof AbstractFurnaceBlock)) return;

        ItemStack input = ItemStack.EMPTY;
        ItemStack fuel = ItemStack.EMPTY;
        ItemStack output = ItemStack.EMPTY;

        ItemStack[] cached = serverFurnaceCache.get(pos);
        if (cached != null) {
            input = cached[0];
            fuel = cached[1];
            output = cached[2];
        } else if (this.client.level.getBlockEntity(pos) instanceof AbstractFurnaceBlockEntity furnace) {
            input = furnace.getItem(0);
            fuel = furnace.getItem(1);
            output = furnace.getItem(2);
        }

        if (this.client.player != null && this.client.player.containerMenu instanceof AbstractFurnaceMenu menu) {
            input = menu.getSlot(0).getItem();
            fuel = menu.getSlot(1).getItem();
            output = menu.getSlot(2).getItem();
        }

        int panelWidth = 160;
        int panelHeight = 78;
        int screenWidth = this.client.getWindow().getGuiScaledWidth();
        int screenHeight = this.client.getWindow().getGuiScaledHeight();
        int panelX = (screenWidth - panelWidth) / 2;
        int panelY = screenHeight / 2 + 40;

        context.fill(panelX, panelY, panelX + panelWidth, panelY + panelHeight, 0xC0000000);
        context.fill(panelX, panelY, panelX + panelWidth, panelY + 1, 0xFFAAAAAA);
        context.fill(panelX, panelY + panelHeight - 1, panelX + panelWidth, panelY + panelHeight, 0xFFAAAAAA);
        context.fill(panelX, panelY, panelX + 1, panelY + panelHeight, 0xFFAAAAAA);
        context.fill(panelX + panelWidth - 1, panelY, panelX + panelWidth, panelY + panelHeight, 0xFFAAAAAA);

        Component title = Component.translatable(block.getDescriptionId());
        context.centeredText(this.font, title, panelX + panelWidth / 2, panelY + 5, this.mainColor);

        int rowX = panelX + 8;
        int rowY = panelY + 22;
        drawFurnaceRow(context, input, "gameinfo.hud.furnace.input", rowX, rowY);
        rowY += 18;
        drawFurnaceRow(context, fuel, "gameinfo.hud.furnace.fuel", rowX, rowY);
        rowY += 18;
        drawFurnaceRow(context, output, "gameinfo.hud.furnace.output", rowX, rowY);
    }

    private void drawFurnaceRow(GuiGraphicsExtractor context, ItemStack stack, String labelKey, int x, int y) {
        Component label = Component.translatable(labelKey);
        context.text(this.font, label, x, y + 4, this.mainColor, true);
        int itemX = x + this.font.width(label) + 6;

        if (!stack.isEmpty()) {
            context.item(stack, itemX, y);
            String name = stack.getHoverName().getString();
            int count = stack.getCount();
            String text = count > 1 ? name + " x" + count : name;
            context.text(this.font, Component.literal(text), itemX + 20, y + 5, getDefaultColor(), true);
        } else {
            context.text(this.font, Component.translatable("gameinfo.hud.furnace.empty"), itemX, y + 5, 0xFF808080, true);
        }
    }

    private void renderPlayerEquipment(GuiGraphicsExtractor context) {
        if (!this.config.showEquipment) return;
        LocalPlayer player = this.client.player;
        if (player == null || this.client.gui.hud.isHidden()) return;

        int screenWidth = this.client.getWindow().getGuiScaledWidth();
        int screenHeight = this.client.getWindow().getGuiScaledHeight();
        int startX = screenWidth / 2 + 91 + 10;
        int startY = screenHeight - 22;

        List<ItemStack> durableItems = getShowItemStacks(player);
        for (int i = 0; i < durableItems.size(); i++) {
            ItemStack stack = durableItems.get(i);
            int currentY = startY - (i * 20);
            context.item(stack, startX, currentY);

            int maxDamage = stack.getMaxDamage();
            int durability = maxDamage - stack.getDamageValue();
            String durabilityText = String.format("%d/%d", durability, maxDamage);
            context.text(this.font, durabilityText, startX + 20, currentY + 5, this.mainColor, true);
        }
    }

    private static List<ItemStack> getShowItemStacks(LocalPlayer player) {
        List<ItemStack> durableItems = new ArrayList<>();
        for (EquipmentSlot slot : ARMOR_SLOTS) {
            ItemStack stack = player.getItemBySlot(slot);
            if (stack.isEmpty() || !stack.isDamageableItem()) continue;
            boolean isHand = slot == EquipmentSlot.MAINHAND || slot == EquipmentSlot.OFFHAND;
            if (!isHand || stack.getDamageValue() > 0) {
                durableItems.add(stack);
            }
        }
        return durableItems;
    }

    private void renderRemark(GuiGraphicsExtractor context) {
        if (!this.config.remark) return;
        Component versionLabel = Component.translatable("gameinfo.hud.version");
        String versionValue = this.config.version != null && !this.config.version.trim().isEmpty()
                ? this.config.version
                : SharedConstants.getCurrentVersion().name();

        int y = 2;
        int x = this.client.getWindow().getGuiScaledWidth() - this.font.width(versionLabel) - this.font.width(versionValue) - 2;
        context.text(this.font, versionLabel, x, y, this.mainColor, true);
        x += this.font.width(versionLabel);
        context.text(this.font, versionValue, x, y, getDefaultColor(), true);
    }

    private int renderFPS(GuiGraphicsExtractor context, int x, int y) {
        if (!this.config.showFPS) return 0;
        int fps = this.client.getFps();
        Component fpsLabel = Component.translatable("gameinfo.hud.fps");
        context.text(this.font, fpsLabel, x, y, this.mainColor, true);
        int width = this.font.width(fpsLabel);
        String value = fps == -1 ? Component.translatable("gameinfo.hud.unknown").getString() : String.valueOf(fps);
        context.text(this.font, Component.literal(value), x + width, y, getDefaultColor(), true);
        return LINE_HEIGHT;
    }

    private int renderTimeAndDays(GuiGraphicsExtractor context, int x, int y) {
        if (!this.config.showTimeAndDays) return 0;
        LocalPlayer player = this.client.player;
        if (player == null) return 0;
        Level world = player.level();

        long dayTime = world.getOverworldClockTime();
        long timeOfDay = dayTime % 24000;
        int hours = (int) ((6 + (timeOfDay / 1000)) % 24);
        int minutes = (int) ((timeOfDay % 1000) * 60 / 1000);
        int days = (int) (dayTime / 24000);

        Component daysLabel = Component.translatable("gameinfo.hud.days");
        context.text(this.font, daysLabel, x, y, this.mainColor, true);
        String daysValue = String.valueOf(days);
        int width = this.font.width(daysLabel);
        context.text(this.font, Component.literal(daysValue), x + width, y, getDefaultColor(), true);
        width += this.font.width(daysValue);

        Component timeLabel = Component.translatable("gameinfo.hud.time");
        context.text(this.font, timeLabel, x + width, y, this.mainColor, true);
        width += this.font.width(timeLabel);

        String time = String.format("%02d:%02d", hours, minutes);
        context.text(this.font, Component.literal(time), x + width, y, getDefaultColor(), true);
        return LINE_HEIGHT;
    }

    private int renderCoordinates(GuiGraphicsExtractor context, int x, int y) {
        if (!this.config.showCoordinates) return 0;
        LocalPlayer player = this.client.player;
        if (player == null) return 0;
        BlockPos pos = player.blockPosition();
        String direction = getDirectionString();
        Component xyzLabel = Component.translatable("gameinfo.hud.xyz");
        context.text(this.font, xyzLabel, x, y, this.mainColor, true);
        int width = this.font.width(xyzLabel);
        String xyz = String.format("%d %d %d - %s", pos.getX(), pos.getY(), pos.getZ(), direction);
        context.text(this.font, Component.literal(xyz), x + width, y, getDefaultColor(), true);

        if (this.config.showSlimeChunk && isSlimeChunk(pos)) {
            int xyzWidth = this.font.width(xyz);
            Component slimeText = Component.literal(" - ").append(Component.translatable("gameinfo.hud.slime_chunk"));
            context.text(this.font, slimeText, x + width + xyzWidth, y, SLIME_CHUNK_COLOR, true);
        }
        return LINE_HEIGHT;
    }

    private boolean isSlimeChunk(BlockPos pos) {
        if (this.client.level == null) return false;
        if (!this.client.level.dimension().equals(Level.OVERWORLD)) return false;

        int chunkX = pos.getX() >> 4;
        int chunkZ = pos.getZ() >> 4;

        long seed = WorldSeedStore.resolve();
        if (seed != 0L) {
            return SlimeChunkUtil.isSlimeChunk(seed, chunkX, chunkZ);
        }

        long chunkKey = ((long) chunkX & 0xFFFFFFFFL) | (((long) chunkZ & 0xFFFFFFFFL) << 32);
        return slimeChunkCache.getOrDefault(chunkKey, false);
    }

    private int renderNetherCoordinates(GuiGraphicsExtractor context, int x, int y) {
        if (!this.config.showNetherCoordinates) return 0;
        LocalPlayer player = this.client.player;
        if (player == null) return 0;
        Level world = player.level();
        BlockPos pos = player.blockPosition();
        String coordinateText;
        String labelKey;

        if (world.dimension().equals(Level.OVERWORLD)) {
            coordinateText = String.format("%d %d", pos.getX() / 8, pos.getZ() / 8);
            labelKey = "gameinfo.hud.nether";
        } else if (world.dimension().equals(Level.NETHER)) {
            coordinateText = String.format("%d %d", pos.getX() * 8, pos.getZ() * 8);
            labelKey = "gameinfo.hud.overworld";
        } else {
            return 0;
        }

        Component coordinateLabel = Component.translatable(labelKey);
        context.text(this.font, coordinateLabel, x, y, this.mainColor, true);
        int width = this.font.width(coordinateLabel);
        context.text(this.font, Component.literal(coordinateText), x + width, y, getDefaultColor(), true);
        return LINE_HEIGHT;
    }

    private int renderBiome(GuiGraphicsExtractor context, int x, int y) {
        if (!this.config.showBiome) return 0;
        LocalPlayer player = this.client.player;
        if (player == null) return 0;
        Level world = player.level();
        BlockPos pos = player.blockPosition();

        Holder<Biome> biomeEntry = world.getBiome(pos);
        Identifier biomeId = biomeEntry.unwrapKey().map(ResourceKey::identifier).orElse(null);
        String biomeName = biomeId == null
                ? Component.translatable("gameinfo.hud.unknown_biome").getString()
                : Component.translatable("biome." + biomeId.getNamespace() + "." + biomeId.getPath()).getString();

        Component biomeLabel = Component.translatable("gameinfo.hud.biome");
        context.text(this.font, biomeLabel, x, y, this.mainColor, true);
        int width = this.font.width(biomeLabel);
        context.text(this.font, Component.literal(biomeName), x + width, y, getDefaultColor(), true);
        return LINE_HEIGHT;
    }

    private String getDirectionString() {
        if (this.client.player == null) {
            return Component.translatable("gameinfo.direction.unknown").getString();
        }
        Direction direction = this.client.player.getDirection();
        String key = switch (direction) {
            case NORTH -> "gameinfo.direction.north";
            case SOUTH -> "gameinfo.direction.south";
            case EAST -> "gameinfo.direction.east";
            case WEST -> "gameinfo.direction.west";
            default -> "gameinfo.direction.unknown";
        };
        return Component.translatable(key).getString();
    }
}
