package com.codar5.gameinfo.config;

import com.codar5.gameinfolib.util.HexUtil;
import com.codar5.gameinfolib.util.PropertiesFile;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.io.File;
import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

public class GameInfoConfig {
    public boolean showFPS = true;
    public boolean showTimeAndDays = true;
    public boolean showSlimeChunk = true;
    public boolean showCoordinates = true;
    public boolean showNetherCoordinates = true;
    public boolean showBiome = true;
    public int color = 0xFFFFFF00;
    public Integer xPos = 3;
    public Integer yPos = 3;
    public boolean remark = true;
    public String version = "";
    public boolean showEquipment = true;
    public boolean showFurnaceInfo = false;
    public boolean showEntityInfo = false;
    public boolean showBlockInfo = false;
    public boolean showDamageNumbers = false;
    public boolean enabled = true;

    public Map<String, Long> serverSeeds = new HashMap<>();

    private static final PropertiesFile CONFIG_FILE = new PropertiesFile(new File("config", "gameinfo.properties"));
    private static final Gson GSON = new Gson();
    private static final Type SERVER_SEEDS_TYPE = new TypeToken<Map<String, Long>>() {
    }.getType();

    public GameInfoConfig() {
        loadConfig();
    }

    public void copyFrom(GameInfoConfig other) {
        this.showFPS = other.showFPS;
        this.showTimeAndDays = other.showTimeAndDays;
        this.showSlimeChunk = other.showSlimeChunk;
        this.showCoordinates = other.showCoordinates;
        this.showNetherCoordinates = other.showNetherCoordinates;
        this.showBiome = other.showBiome;
        this.color = other.color;
        this.xPos = other.xPos;
        this.yPos = other.yPos;
        this.remark = other.remark;
        this.version = other.version;
        this.showEquipment = other.showEquipment;
        this.showFurnaceInfo = other.showFurnaceInfo;
        this.showEntityInfo = other.showEntityInfo;
        this.showBlockInfo = other.showBlockInfo;
        this.showDamageNumbers = other.showDamageNumbers;
        this.enabled = other.enabled;
        this.serverSeeds = new HashMap<>(other.serverSeeds);
    }

    public void loadConfig() {
        Properties properties = CONFIG_FILE.load();
        showFPS = PropertiesFile.getBoolean(properties, "showFPS", true);
        showTimeAndDays = PropertiesFile.getBoolean(properties, "showTimeAndDays", true);
        showSlimeChunk = PropertiesFile.getBoolean(properties, "showSlimeChunk", true);
        showCoordinates = PropertiesFile.getBoolean(properties, "showCoordinates", true);
        showNetherCoordinates = PropertiesFile.getBoolean(properties, "showNetherCoordinates", true);
        showBiome = PropertiesFile.getBoolean(properties, "showBiome", true);
        color = parseColor(properties.getProperty("color", "0xFFFFFF00"));
        xPos = PropertiesFile.getInt(properties, "xPos", 3);
        yPos = PropertiesFile.getInt(properties, "yPos", 3);
        remark = PropertiesFile.getBoolean(properties, "remark", true);
        version = properties.getProperty("version", "");
        showEquipment = PropertiesFile.getBoolean(properties, "showEquipment", true);
        showFurnaceInfo = PropertiesFile.getBoolean(properties, "showFurnaceInfo", false);
        showEntityInfo = PropertiesFile.getBoolean(properties, "showEntityInfo", false);
        showBlockInfo = PropertiesFile.getBoolean(properties, "showBlockInfo", false);
        showDamageNumbers = PropertiesFile.getBoolean(properties, "showDamageNumbers", false);
        enabled = PropertiesFile.getBoolean(properties, "enabled", true);

        String seedJson = properties.getProperty("serverSeeds", "{}");
        serverSeeds = GSON.fromJson(seedJson, SERVER_SEEDS_TYPE);
        if (serverSeeds == null) {
            serverSeeds = new HashMap<>();
        }
    }

    public void saveConfig() {
        Properties properties = new Properties();
        properties.setProperty("showFPS", Boolean.toString(showFPS));
        properties.setProperty("showTimeAndDays", Boolean.toString(showTimeAndDays));
        properties.setProperty("showSlimeChunk", Boolean.toString(showSlimeChunk));
        properties.setProperty("showCoordinates", Boolean.toString(showCoordinates));
        properties.setProperty("showNetherCoordinates", Boolean.toString(showNetherCoordinates));
        properties.setProperty("showBiome", Boolean.toString(showBiome));
        properties.setProperty("color", HexUtil.toHex(color));
        properties.setProperty("xPos", String.valueOf(xPos));
        properties.setProperty("yPos", String.valueOf(yPos));
        properties.setProperty("remark", Boolean.toString(remark));
        properties.setProperty("version", version);
        properties.setProperty("showEquipment", Boolean.toString(showEquipment));
        properties.setProperty("showFurnaceInfo", Boolean.toString(showFurnaceInfo));
        properties.setProperty("showEntityInfo", Boolean.toString(showEntityInfo));
        properties.setProperty("showBlockInfo", Boolean.toString(showBlockInfo));
        properties.setProperty("showDamageNumbers", Boolean.toString(showDamageNumbers));
        properties.setProperty("enabled", Boolean.toString(enabled));
        properties.setProperty("serverSeeds", GSON.toJson(serverSeeds));

        CONFIG_FILE.save(properties);
    }

    private static int parseColor(String raw) {
        try {
            return HexUtil.toDecimal(raw);
        } catch (NumberFormatException e) {
            return 0xFFFFFF00;
        }
    }
}
