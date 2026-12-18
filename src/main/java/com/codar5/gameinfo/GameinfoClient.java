package com.codar5.gameinfo;

import com.codar5.gameinfo.command.ChunkLoader;
import com.codar5.gameinfo.command.GameInfoCommand;
import com.codar5.gameinfo.command.SeedChatListener;
import com.codar5.gameinfo.command.SeedCommand;
import com.codar5.gameinfo.config.GameInfoConfig;
import com.codar5.gameinfo.hud.BlockInfoHudRenderer;
import com.codar5.gameinfo.hud.DamageNumberHudRenderer;
import com.codar5.gameinfo.hud.EntityHealthHudRenderer;
import com.codar5.gameinfo.hud.HudOverlay;
import com.codar5.gameinfo.keybind.KeybindHandler;
import com.codar5.gameinfo.network.GameInfoNetwork;
import com.codar5.gameinfolib.impl.FloatingTextManager;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;

public class GameinfoClient implements ClientModInitializer {
    public static final String MOD_ID = "gameinfo";
    public static final GameInfoConfig config = new GameInfoConfig();

    private static int cacheCleanupTimer;

    @Override
    public void onInitializeClient() {
        ClientCommandRegistrationCallback.EVENT.register(new GameInfoCommand());
        ClientCommandRegistrationCallback.EVENT.register(new SeedCommand());
        CommandRegistrationCallback.EVENT.register(new ChunkLoader());

        SeedChatListener.register();
        KeybindHandler.register();

        GameInfoNetwork.registerPayloads();
        GameInfoNetwork.registerClientReceiver();

        HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT, Identifier.fromNamespaceAndPath(MOD_ID, "custom_text"), new HudOverlay());
        HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT, Identifier.fromNamespaceAndPath(MOD_ID, "block_info"), new BlockInfoHudRenderer());
        HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT, Identifier.fromNamespaceAndPath(MOD_ID, "entity_health"), new EntityHealthHudRenderer());
        HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT, Identifier.fromNamespaceAndPath(MOD_ID, "damage_number"), new DamageNumberHudRenderer());

        ClientTickEvents.END_CLIENT_TICK.register(GameinfoClient::pruneCaches);

        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
            HudOverlay.serverFurnaceCache.clear();
            HudOverlay.slimeChunkCache.clear();
            FloatingTextManager.clear();
        });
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
