package com.codar5.gameinfolib.api;

import net.minecraft.network.chat.Component;

public record PonderTexts(String titleKey, String descriptionKey, String nextKey, String closeKey) {

    public static PonderTexts of(String prefix) {
        return new PonderTexts(prefix + ".title", prefix + ".description", prefix + ".next", prefix + ".close");
    }

    public Component title() {
        return Component.translatable(this.titleKey);
    }

    public Component description() {
        return Component.translatable(this.descriptionKey);
    }

    public Component next() {
        return Component.translatable(this.nextKey);
    }

    public Component close() {
        return Component.translatable(this.closeKey);
    }
}
