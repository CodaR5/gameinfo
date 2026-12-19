package com.codar5.gameinfo.gui;

import com.codar5.gameinfolib.api.PonderTopic;
import net.minecraft.world.item.Items;

public final class PonderTopics {

    private PonderTopics() {
    }

    public static PonderTopic fps() {
        return new PonderTopic(Items.CLOCK, "ponder.gameinfo.title.fps", "ponder.gameinfo.desc.fps.1", "ponder.gameinfo.desc.fps.2");
    }

    public static PonderTopic nether() {
        return new PonderTopic(Items.FLINT_AND_STEEL, "ponder.gameinfo.title.nether", "ponder.gameinfo.desc.nether.1", "ponder.gameinfo.desc.nether.2");
    }

    public static PonderTopic time() {
        return new PonderTopic(Items.COMPASS, "ponder.gameinfo.title.time", "ponder.gameinfo.desc.time.1", "ponder.gameinfo.desc.time.2");
    }

    public static PonderTopic biome() {
        return new PonderTopic(Items.GRASS_BLOCK, "ponder.gameinfo.title.biome", "ponder.gameinfo.desc.biome.1");
    }

    public static PonderTopic coordinates() {
        return new PonderTopic(Items.MAP, "ponder.gameinfo.title.coord", "ponder.gameinfo.desc.coord.1", "ponder.gameinfo.desc.coord.2");
    }

    public static PonderTopic enabled() {
        return new PonderTopic(Items.LEVER, "ponder.gameinfo.title.enabled", "ponder.gameinfo.desc.enabled.1");
    }

    public static PonderTopic equipment() {
        return new PonderTopic(Items.DIAMOND_CHESTPLATE, "ponder.gameinfo.title.equip", "ponder.gameinfo.desc.equip.1", "ponder.gameinfo.desc.equip.2");
    }

    public static PonderTopic blockInfo() {
        return new PonderTopic(Items.IRON_PICKAXE, "ponder.gameinfo.title.block", "ponder.gameinfo.desc.block.1", "ponder.gameinfo.desc.block.2");
    }

    public static PonderTopic remark() {
        return new PonderTopic(Items.NAME_TAG, "ponder.gameinfo.title.remark", "ponder.gameinfo.desc.remark.1");
    }

    public static PonderTopic furnaceInfo() {
        return new PonderTopic(Items.FURNACE, "ponder.gameinfo.title.furnace", "ponder.gameinfo.desc.furnace.1", "ponder.gameinfo.desc.furnace.2");
    }

    public static PonderTopic entityHealth() {
        return new PonderTopic(Items.IRON_SWORD, "ponder.gameinfo.title.entity", "ponder.gameinfo.desc.entity.1", "ponder.gameinfo.desc.entity.2");
    }

    public static PonderTopic damage() {
        return new PonderTopic(Items.IRON_SWORD, "ponder.gameinfo.title.damage", "ponder.gameinfo.desc.damage.1", "ponder.gameinfo.desc.damage.2");
    }

    public static PonderTopic slimeChunk() {
        return new PonderTopic(Items.SLIME_BALL, "ponder.gameinfo.title.slime", "ponder.gameinfo.desc.slime.1", "ponder.gameinfo.desc.slime.2", "ponder.gameinfo.desc.slime.3");
    }
}
