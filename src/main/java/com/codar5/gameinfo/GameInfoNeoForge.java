package com.codar5.gameinfo;

import com.codar5.gameinfo.command.ChunkLoader;
import com.codar5.gameinfo.command.GameInfoCommand;
import com.codar5.gameinfo.command.SeedCommand;
import com.codar5.gameinfo.config.GameInfoConfig;
import com.codar5.gameinfo.gui.GameInfoConfigScreen;
import com.codar5.gameinfo.hud.BlockInfoHudRenderer;
import com.codar5.gameinfo.hud.DamageNumberHudRenderer;
import com.codar5.gameinfo.hud.EntityHealthHudRenderer;
import com.codar5.gameinfo.hud.HudOverlay;
import com.codar5.gameinfo.network.DamageNumberPayload;
import com.codar5.gameinfo.network.FurnaceDataPayload;
import com.codar5.gameinfo.network.GameInfoNetwork;
import com.codar5.gameinfo.network.SlimeChunkSyncPayload;
import com.codar5.gameinfo.util.SlimeChunkUtil;
import com.codar5.gameinfolib.impl.FloatingTextManager;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;
import net.neoforged.neoforge.client.event.RegisterHudLayersEvent;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.client.gui.VanillaHudLayers;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

@Mod(value = "gameinfo", dist = Dist.CLIENT)
public class GameInfoNeoForge {
    public static final String MOD_ID = "gameinfo";
    public static GameInfoConfig config;
    private static final Map<LivingEntity, Float> PRE_HIT_HEALTH = new WeakHashMap<>();
    private static int cacheCleanupTimer;

    public GameInfoNeoForge(ModContainer container) {
        config = new GameInfoConfig();
        container.registerExtensionPoint(IConfigScreenFactory.class, (minecraft, screen) -> new GameInfoConfigScreen(screen));
    }

    @EventBusSubscriber(modid = MOD_ID, value = Dist.CLIENT)
    public static class ClientEvents {
        @SubscribeEvent
        public static void onRegisterHudLayers(RegisterHudLayersEvent event) {
            event.registerBelow(VanillaHudLayers.CHAT, Identifier.fromNamespaceAndPath(MOD_ID, "custom_text"), new HudOverlay());
            event.registerBelow(VanillaHudLayers.CHAT, Identifier.fromNamespaceAndPath(MOD_ID, "block_info"), new BlockInfoHudRenderer());
            event.registerBelow(VanillaHudLayers.CHAT, Identifier.fromNamespaceAndPath(MOD_ID, "entity_health"), new EntityHealthHudRenderer());
            event.registerBelow(VanillaHudLayers.CHAT, Identifier.fromNamespaceAndPath(MOD_ID, "damage_number"), new DamageNumberHudRenderer());
        }

        @SubscribeEvent
        public static void onRegisterClientCommands(RegisterClientCommandsEvent event) {
            GameInfoCommand.register(event.getDispatcher());
            SeedCommand.register(event.getDispatcher());
        }

        @SubscribeEvent
        public static void onClientTick(ClientTickEvent.Post event) {
            pruneCaches(Minecraft.getInstance());
        }

        @SubscribeEvent
        public static void onLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
            HudOverlay.serverFurnaceCache.clear();
            HudOverlay.slimeChunkCache.clear();
            FloatingTextManager.clear();
        }
    }

    @EventBusSubscriber(modid = MOD_ID)
    public static class ServerEvents {
        @SubscribeEvent
        public static void onRegisterCommands(RegisterCommandsEvent event) {
            ChunkLoader.register(event.getDispatcher());
        }

        @SubscribeEvent
        public static void onIncomingDamage(LivingIncomingDamageEvent event) {
            PRE_HIT_HEALTH.put(event.getEntity(), event.getEntity().getHealth());
        }

        @SubscribeEvent
        public static void onDamage(LivingDamageEvent.Post event) {
            PRE_HIT_HEALTH.remove(event.getEntity());
            if (event.getInflictedDamage() <= 0.0f) return;
            sendDamageNumber(event.getEntity(), event.getInflictedDamage());
        }

        @SubscribeEvent
        public static void onDeath(LivingDeathEvent event) {
            Float preHealth = PRE_HIT_HEALTH.remove(event.getEntity());
            if (preHealth == null || preHealth <= 0.0f) return;
            sendDamageNumber(event.getEntity(), preHealth);
        }

        @SubscribeEvent
        public static void onServerTick(ServerTickEvent.Post event) {
            for (ServerPlayer player : event.getServer().getPlayerList().getPlayers()) {
                if (!(player.level() instanceof ServerLevel level)) continue;
                if (player.tickCount % 10 != 0) continue;

                BlockPos center = player.blockPosition();
                for (BlockPos pos : BlockPos.betweenClosed(center.offset(-6, -3, -6), center.offset(6, 3, 6))) {
                    BlockEntity blockEntity = level.getBlockEntity(pos);
                    if (blockEntity instanceof AbstractFurnaceBlockEntity furnace) {
                        GameInfoNetwork.sendToPlayer(player, new FurnaceDataPayload(
                                pos.immutable(),
                                furnace.getItem(0).copy(),
                                furnace.getItem(1).copy(),
                                furnace.getItem(2).copy()
                        ));
                    }
                }

                int chunkX = center.getX() >> 4;
                int chunkZ = center.getZ() >> 4;
                boolean slime = SlimeChunkUtil.isSlimeChunk(level.getSeed(), chunkX, chunkZ);
                GameInfoNetwork.sendToPlayer(player, new SlimeChunkSyncPayload(chunkX, chunkZ, slime));
            }
        }
    }

    private static void sendDamageNumber(LivingEntity entity, float damage) {
        if (!(entity.level() instanceof ServerLevel level)) return;

        double x = entity.getX() + (level.getRandom().nextDouble() - 0.5) * 0.3;
        double y = entity.getY() + entity.getBbHeight() * 0.5;
        double z = entity.getZ() + (level.getRandom().nextDouble() - 0.5) * 0.3;
        DamageNumberPayload payload = new DamageNumberPayload(x, y, z, damage);
        for (ServerPlayer player : level.players()) {
            if (player.distanceToSqr(x, y, z) <= 1024.0) {
                GameInfoNetwork.sendToPlayer(player, payload);
            }
        }
    }

    private static void pruneCaches(Minecraft client) {
        if (++cacheCleanupTimer < 600) return;
        cacheCleanupTimer = 0;
        if (client.level == null || client.player == null) {
            HudOverlay.serverFurnaceCache.clear();
            HudOverlay.slimeChunkCache.clear();
            return;
        }
        BlockPos center = client.player.blockPosition();
        HudOverlay.serverFurnaceCache.keySet().removeIf(pos -> pos.distSqr(center) > 1024);
        if (HudOverlay.slimeChunkCache.size() > 512) {
            HudOverlay.slimeChunkCache.clear();
        }
    }
}
