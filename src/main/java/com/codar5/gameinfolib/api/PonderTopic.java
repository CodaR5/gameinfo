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
    private final Component hint;

    public PonderTopic(Item icon, Component title, List<Component> description) {
        this(icon, title, description, null);
    }

    public PonderTopic(Item icon, Component title, List<Component> description, Component hint) {
        this.icon = icon;
        this.title = title;
        this.description = Collections.unmodifiableList(new ArrayList<>(description));
        this.hint = hint;
    }

    public PonderTopic(Item icon, String titleKey, String... descriptionKeys) {
        this(icon, Component.translatable(titleKey), toComponents(descriptionKeys), null);
    }

    public PonderTopic(Item icon, String titleKey, Component hint, String... descriptionKeys) {
        this(icon, Component.translatable(titleKey), toComponents(descriptionKeys), hint);
    }

    private static List<Component> toComponents(String... keys) {
        List<Component> list = new ArrayList<>();
        for (String key : keys) {
            list.add(Component.translatable(key));
        }
        return list;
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

    public Component hint() {
        return this.hint;
    }

    public int pageCount() {
        return this.description.size();
    }
}
