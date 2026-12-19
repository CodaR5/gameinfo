package com.codar5.gameinfolib.api;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;

public final class PonderTopic {
    private final Item icon;
    private final Component title;
    private final List<Component> description;

    public PonderTopic(Item icon, String titleKey, String... descriptionKeys) {
        this.icon = icon;
        this.title = Component.translatable(titleKey);
        List<Component> lines = new ArrayList<>();
        for (String key : descriptionKeys) {
            lines.add(Component.translatable(key));
        }
        this.description = Collections.unmodifiableList(lines);
    }

    public Item icon() {
        return this.icon;
    }

    public Component title() {
        return this.title;
    }

    public List<Component> description() {
        return this.description;
    }

    public int pageCount() {
        return this.description.size();
    }
}
