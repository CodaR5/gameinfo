package com.codar5.gameinfolib.api;

import net.minecraft.client.KeyMapping;
import net.minecraft.network.chat.Component;

public interface PonderKeySource {

    KeyMapping ponderKey();

    default Component ponderKeyLabel() {
        KeyMapping key = this.ponderKey();
        if (key == null) {
            return Component.literal("?");
        }
        Component label = key.getTranslatedKeyMessage();
        return label.getString().isEmpty() ? Component.literal("?") : label;
    }
}
