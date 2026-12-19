package com.codar5.gameinfo.keybind;

import com.codar5.gameinfo.GameInfoNeoForge;
import com.codar5.gameinfo.gui.GameInfoConfigScreen;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;

@EventBusSubscriber(modid = GameInfoNeoForge.MOD_ID, value = Dist.CLIENT)
public class KeybindHandler {
    private static final int SDL_SCANCODE_U = 24;
    private static final int SDL_SCANCODE_G = 10;
    private static final KeyMapping.Category CATEGORY = new KeyMapping.Category(
            Identifier.fromNamespaceAndPath(GameInfoNeoForge.MOD_ID, "keybindings")
    );

    private static KeyMapping openGuiKeyBinding;
    public static KeyMapping ponderKeyBinding;

    @SubscribeEvent
    public static void register(RegisterKeyMappingsEvent event) {
        event.registerCategory(CATEGORY);

        openGuiKeyBinding = new KeyMapping("key.gameinfo.open_gui", SDL_SCANCODE_U, CATEGORY);
        event.register(openGuiKeyBinding);

        ponderKeyBinding = new KeyMapping("key.gameinfo.ponder", SDL_SCANCODE_G, CATEGORY);
        event.register(ponderKeyBinding);
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        if (openGuiKeyBinding == null) return;
        Minecraft mc = Minecraft.getInstance();
        while (openGuiKeyBinding.consumeClick()) {
            if (mc.gui.screen() == null) {
                mc.gui.setScreen(new GameInfoConfigScreen(null));
            }
        }
    }
}
