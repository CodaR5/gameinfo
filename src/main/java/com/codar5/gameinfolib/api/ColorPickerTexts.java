package com.codar5.gameinfolib.api;

import net.minecraft.network.chat.Component;

public record ColorPickerTexts(String titleKey, String presetsKey, String customTitleKey, String inputHintKey,
                               String useKey, String cancelKey, String formatHintKey) {

    public static ColorPickerTexts of(String prefix, String cancelKey) {
        return new ColorPickerTexts(
                prefix + ".title",
                prefix + ".presets",
                prefix + ".custom_title",
                prefix + ".input_hint",
                prefix + ".use",
                cancelKey,
                prefix + ".format_hint");
    }

    public Component title() {
        return Component.translatable(this.titleKey);
    }

    public Component presets() {
        return Component.translatable(this.presetsKey);
    }

    public Component customTitle() {
        return Component.translatable(this.customTitleKey);
    }

    public Component inputHint() {
        return Component.translatable(this.inputHintKey);
    }

    public Component use() {
        return Component.translatable(this.useKey);
    }

    public Component cancel() {
        return Component.translatable(this.cancelKey);
    }

    public Component formatHint() {
        return Component.translatable(this.formatHintKey);
    }
}
