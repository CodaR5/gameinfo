package com.codar5.gameinfo.command;

import com.codar5.gameinfo.network.WorldSeedStore;
import net.fabricmc.fabric.api.client.message.v1.ClientSendMessageEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;

public class SeedChatListener {
    public static void register() {
        ClientSendMessageEvents.ALLOW_CHAT.register(message -> {
            if (!message.startsWith("/giseed set ")) return true;

            LocalPlayer player = Minecraft.getInstance().player;
            String seedText = message.substring("/giseed set ".length()).trim();
            try {
                long seed = Long.parseLong(seedText);
                WorldSeedStore.setManual(seed);
                if (player != null) {
                    player.sendSystemMessage(Component.literal("§aGameinfo: slime-chunk seed " + seed + " saved for this server"));
                }
            } catch (NumberFormatException e) {
                if (player != null) {
                    player.sendSystemMessage(Component.literal("§cGameinfo: Invalid seed format!"));
                }
            }
            return false;
        });
    }
}
