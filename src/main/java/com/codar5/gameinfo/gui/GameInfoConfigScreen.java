package com.codar5.gameinfo.gui;

import com.codar5.gameinfo.GameinfoClient;
import com.codar5.gameinfo.config.GameInfoConfig;
import com.codar5.gameinfo.keybind.KeybindHandler;
import com.codar5.gameinfo.network.WorldSeedStore;
import com.codar5.gameinfolib.api.ColorPickerTexts;
import com.codar5.gameinfolib.api.PonderKeySource;
import com.codar5.gameinfolib.api.PonderTexts;
import com.codar5.gameinfolib.api.PonderTopic;
import com.codar5.gameinfolib.impl.ColorPickerScreen;
import com.codar5.gameinfolib.impl.GuiHelper;
import com.codar5.gameinfolib.impl.PonderHoldController;
import com.codar5.gameinfolib.impl.ScrollPane;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;

public class GameInfoConfigScreen extends Screen {

    private static final int CONTENT_TOP = 46;
    private static final int CONTENT_BOTTOM_MARGIN = 56;
    private static final int COLUMN_WIDTH = 100;
    private static final int COLUMN_GAP = 24;
    private static final int ROW_HEIGHT = 24;
    private static final int SECTION_TITLE_H = 22;
    private static final int SECTION_GAP = 16;
    private static final int SCROLL_STEP = 18;

    private static final int BG_COLOR = 0xA0000000;
    private static final int TITLE_COLOR = 0xFFFFD700;
    private static final int SECTION_COLOR = 0xFFAAFFAA;
    private static final int LABEL_COLOR = 0xFFFFFFFF;
    private static final int DIVIDER_COLOR = 0x60FFD700;
    private static final int SUB_DIVIDER_COLOR = 0x40FFFFFF;
    private static final int SCROLLBAR_TRACK = 0x40000000;
    private static final int SCROLLBAR_THUMB = 0xFFFFD700;

    private static final int LABEL_GAP = 5;
    private static final int FIELD_WIDTH_SMALL = 60;
    private static final int SECOND_GROUP_GAP = 10;
    private static final int COLOR_BOX_SIZE = 20;
    private static final int COLOR_BOX_GAP = 4;
    private static final int COLOR_BTN_W = 100;

    private static final PonderTexts PONDER_TEXTS = PonderTexts.of("ponder.gameinfo.ui");
    private static final ColorPickerTexts COLOR_TEXTS = ColorPickerTexts.of("gameinfo.color_picker", "gameinfo.gui.button.cancel");
    private static final String HOLD_KEY = "ponder.gameinfo.ui.hold";

    private final Screen parent;
    private final GameInfoConfig config;
    private final GameInfoConfig backupConfig;

    private final ScrollPane scrollPane = new ScrollPane(CONTENT_TOP, 0, SCROLL_STEP);
    private final PonderHoldController ponder;

    private EditBox xPosField;
    private EditBox yPosField;
    private EditBox versionField;
    private EditBox seedField;
    private Button colorButton;
    private Button saveButton;
    private Button cancelButton;

    public GameInfoConfigScreen(Screen parent) {
        super(Component.translatable("gameinfo.gui.title"));
        this.parent = parent;
        this.config = GameinfoClient.config;
        this.backupConfig = new GameInfoConfig();
        this.backupConfig.copyFrom(this.config);
        this.ponder = new PonderHoldController(new PonderKeySource() {
            @Override
            public net.minecraft.client.KeyMapping ponderKey() {
                return KeybindHandler.ponderKeyBinding;
            }
        }, PONDER_TEXTS);
    }

    @Override
    protected void init() {
        GuiHelper.configureToggleTexts("gameinfo.gui.separator", "gameinfo.gui.toggle.on", "gameinfo.gui.toggle.off");

        this.clearWidgets();
        this.scrollPane.clear();
        this.ponder.clear();

        int viewHeight = this.height - CONTENT_TOP - CONTENT_BOTTOM_MARGIN;
        this.scrollPane.setViewHeight(viewHeight);
        this.scrollPane.setContentHeight(computeContentHeight());

        createBottomButtons();
        createContent();
    }

    @Override
    public void tick() {
        super.tick();
        this.ponder.tick(this.minecraft, this);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (this.ponder.keyPressed(event)) {
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    public boolean keyReleased(KeyEvent event) {
        if (this.ponder.keyReleased(event)) {
            return true;
        }
        return super.keyReleased(event);
    }

    @Override
    public void mouseMoved(double mouseX, double mouseY) {
        super.mouseMoved(mouseX, mouseY);
        this.ponder.updateHover(mouseX, mouseY);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
        if (this.scrollPane.scroll(vertical)) {
            this.ponder.updateHover(mouseX, mouseY);
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, horizontal, vertical);
    }

    private int computeContentHeight() {
        int h = 0;
        h += SECTION_TITLE_H + ROW_HEIGHT * 3 + SECTION_GAP;
        h += SECTION_TITLE_H + ROW_HEIGHT * 3 + SECTION_GAP;
        h += SECTION_TITLE_H + ROW_HEIGHT + SECTION_GAP;
        h += SECTION_TITLE_H + ROW_HEIGHT * 3;
        h += 20;
        return h;
    }

    private int basicSectionTitleBaseY() {
        return 0;
    }

    private int basicSectionContentBaseY() {
        return SECTION_TITLE_H;
    }

    private int advancedSectionTitleBaseY() {
        return SECTION_TITLE_H + ROW_HEIGHT * 3 + SECTION_GAP;
    }

    private int advancedSectionContentBaseY() {
        return advancedSectionTitleBaseY() + SECTION_TITLE_H;
    }

    private int combatSectionTitleBaseY() {
        return advancedSectionContentBaseY() + ROW_HEIGHT * 3 + SECTION_GAP;
    }

    private int combatSectionContentBaseY() {
        return combatSectionTitleBaseY() + SECTION_TITLE_H;
    }

    private int colorSectionTitleBaseY() {
        return combatSectionContentBaseY() + ROW_HEIGHT + SECTION_GAP;
    }

    private int colorSectionContentBaseY() {
        return colorSectionTitleBaseY() + SECTION_TITLE_H;
    }

    private int colorSectionTotalWidth() {
        int versionLabelWidth = this.font.width(Component.translatable("gameinfo.gui.label.version"));
        return FIELD_WIDTH_SMALL + SECOND_GROUP_GAP + versionLabelWidth + LABEL_GAP + COLOR_BTN_W;
    }

    private int colorSectionFieldLeft() {
        return this.width / 2 - colorSectionTotalWidth() / 2;
    }

    private int colorSectionSecondGroupLeft() {
        return colorSectionFieldLeft() + FIELD_WIDTH_SMALL + SECOND_GROUP_GAP;
    }

    private void addScrolled(AbstractWidget widget, int baseY) {
        this.scrollPane.register(widget, baseY);
        this.addRenderableWidget(widget);
    }

    private void addPonder(AbstractWidget widget, PonderTopic topic) {
        this.ponder.bind(widget, topic);
    }

    private void createContent() {
        int centerX = this.width / 2;
        int leftX = centerX - COLUMN_WIDTH - COLUMN_GAP / 2;
        int rightX = centerX + COLUMN_GAP / 2;

        int rowY = basicSectionContentBaseY();

        Button btnFps = GuiHelper.createToggleButton("gameinfo.gui.toggle.fps", () -> this.config.showFPS, v -> this.config.showFPS = v, leftX, rowY, COLUMN_WIDTH, 20);
        addScrolled(btnFps, rowY);
        addPonder(btnFps, PonderTopics.fps());

        Button btnNether = GuiHelper.createToggleButton("gameinfo.gui.toggle.nether", () -> this.config.showNetherCoordinates, v -> this.config.showNetherCoordinates = v, rightX, rowY, COLUMN_WIDTH, 20);
        addScrolled(btnNether, rowY);
        addPonder(btnNether, PonderTopics.nether());

        rowY += ROW_HEIGHT;

        Button btnTime = GuiHelper.createToggleButton("gameinfo.gui.toggle.time", () -> this.config.showTimeAndDays, v -> this.config.showTimeAndDays = v, leftX, rowY, COLUMN_WIDTH, 20);
        addScrolled(btnTime, rowY);
        addPonder(btnTime, PonderTopics.time());

        Button btnBiome = GuiHelper.createToggleButton("gameinfo.gui.toggle.biome", () -> this.config.showBiome, v -> this.config.showBiome = v, rightX, rowY, COLUMN_WIDTH, 20);
        addScrolled(btnBiome, rowY);
        addPonder(btnBiome, PonderTopics.biome());

        rowY += ROW_HEIGHT;

        Button btnCoord = GuiHelper.createToggleButton("gameinfo.gui.toggle.coordinates", () -> this.config.showCoordinates, v -> this.config.showCoordinates = v, leftX, rowY, COLUMN_WIDTH, 20);
        addScrolled(btnCoord, rowY);
        addPonder(btnCoord, PonderTopics.coordinates());

        Button btnEnabled = GuiHelper.createToggleButton("gameinfo.gui.toggle.enabled", () -> this.config.enabled, v -> {
            this.config.enabled = v;
            GameinfoClient.logger("Enable HUD: " + v);
        }, rightX, rowY, COLUMN_WIDTH, 20);
        addScrolled(btnEnabled, rowY);
        addPonder(btnEnabled, PonderTopics.enabled());

        rowY = advancedSectionContentBaseY();

        Button btnEquip = GuiHelper.createToggleButton("gameinfo.gui.toggle.equipment", () -> this.config.showEquipment, v -> this.config.showEquipment = v, leftX, rowY, COLUMN_WIDTH, 20);
        addScrolled(btnEquip, rowY);
        addPonder(btnEquip, PonderTopics.equipment());

        Button btnBlock = GuiHelper.createToggleButton("gameinfo.gui.toggle.block_info", () -> this.config.showBlockInfo, v -> this.config.showBlockInfo = v, rightX, rowY, COLUMN_WIDTH, 20);
        addScrolled(btnBlock, rowY);
        addPonder(btnBlock, PonderTopics.blockInfo());

        rowY += ROW_HEIGHT;

        Button btnRemark = GuiHelper.createToggleButton("gameinfo.gui.toggle.remark", () -> this.config.remark, v -> this.config.remark = v, leftX, rowY, COLUMN_WIDTH, 20);
        addScrolled(btnRemark, rowY);
        addPonder(btnRemark, PonderTopics.remark());

        Button btnFurnace = GuiHelper.createToggleButton("gameinfo.gui.toggle.furnace_info", () -> this.config.showFurnaceInfo, v -> this.config.showFurnaceInfo = v, rightX, rowY, COLUMN_WIDTH, 20);
        addScrolled(btnFurnace, rowY);
        addPonder(btnFurnace, PonderTopics.furnaceInfo());

        rowY += ROW_HEIGHT;

        Button btnEntity = GuiHelper.createToggleButton("gameinfo.gui.toggle.entity_info", () -> this.config.showEntityInfo, v -> this.config.showEntityInfo = v, leftX, rowY, COLUMN_WIDTH, 20);
        addScrolled(btnEntity, rowY);
        addPonder(btnEntity, PonderTopics.entityHealth());

        Button btnSlime = GuiHelper.createToggleButton("gameinfo.gui.toggle.slime_chunk", () -> this.config.showSlimeChunk, v -> this.config.showSlimeChunk = v, rightX, rowY, COLUMN_WIDTH, 20);
        addScrolled(btnSlime, rowY);
        addPonder(btnSlime, PonderTopics.slimeChunk());

        int combatTop = combatSectionContentBaseY();
        Button btnDamage = GuiHelper.createToggleButton("gameinfo.gui.toggle.damage_number", () -> this.config.showDamageNumbers, v -> this.config.showDamageNumbers = v, leftX, combatTop, COLUMN_WIDTH, 20);
        addScrolled(btnDamage, combatTop);
        addPonder(btnDamage, PonderTopics.damage());

        int colorTop = colorSectionContentBaseY();
        int fieldLeft = colorSectionFieldLeft();
        int secondGroupLeft = colorSectionSecondGroupLeft();
        int totalWidth = colorSectionTotalWidth();

        this.xPosField = GuiHelper.createNumberField(this.font, "gameinfo.gui.label.field.x_pos", () -> this.config.xPos, v -> this.config.xPos = v, fieldLeft, colorTop, FIELD_WIDTH_SMALL, 20);
        addScrolled(this.xPosField, colorTop);

        int colorBtnX = secondGroupLeft + COLOR_BOX_SIZE + COLOR_BOX_GAP;
        this.colorButton = Button.builder(Component.translatable("gameinfo.gui.button.select_color"),
                        b -> this.minecraft.gui.setScreen(new ColorPickerScreen(this, COLOR_TEXTS, this.config.color, color -> this.config.color = color)))
                .bounds(colorBtnX, colorTop, COLOR_BTN_W, 20).build();
        addScrolled(this.colorButton, colorTop);

        int yRowY = colorTop + ROW_HEIGHT;
        this.yPosField = GuiHelper.createNumberField(this.font, "gameinfo.gui.label.field.y_pos", () -> this.config.yPos, v -> this.config.yPos = v, fieldLeft, yRowY, FIELD_WIDTH_SMALL, 20);
        addScrolled(this.yPosField, yRowY);

        Component versionLabel = Component.translatable("gameinfo.gui.label.version");
        int versionFieldX = secondGroupLeft + this.font.width(versionLabel) + LABEL_GAP;
        this.versionField = GuiHelper.createTextField(this.font, "gameinfo.gui.label.field.version", () -> this.config.version, v -> this.config.version = v, versionFieldX, yRowY, COLOR_BTN_W, 20);
        addScrolled(this.versionField, yRowY);

        int seedRowY = colorTop + ROW_HEIGHT * 2;
        long currentSeed = WorldSeedStore.resolve();
        String seedStr = currentSeed == 0L ? "" : String.valueOf(currentSeed);
        this.seedField = new EditBox(this.font, fieldLeft, seedRowY, totalWidth, 20, Component.translatable("gameinfo.gui.label.field.seed"));
        this.seedField.setMaxLength(25);
        this.seedField.setValue(seedStr);
        this.seedField.setHint(Component.translatable("gameinfo.gui.label.field.seed"));

        if (Minecraft.getInstance().hasSingleplayerServer()) {
            this.seedField.setEditable(false);
            this.seedField.setValue("Auto (Singleplayer)");
        } else {
            this.seedField.setResponder(text -> {
                try {
                    if (text.trim().isEmpty()) {
                        WorldSeedStore.clearManual();
                    } else {
                        WorldSeedStore.setManual(Long.parseLong(text.trim()));
                    }
                } catch (NumberFormatException ignored) {
                }
            });
        }
        addScrolled(this.seedField, seedRowY);
    }

    private void createBottomButtons() {
        int centerX = this.width / 2;
        int bottomY = this.height - 36;

        this.saveButton = GuiHelper.createButton("gameinfo.gui.button.save", () -> {
            this.config.saveConfig();
            this.backupConfig.copyFrom(this.config);
            this.onClose();
        }, centerX - 55, bottomY, 50, 20);
        this.addRenderableWidget(this.saveButton);

        this.cancelButton = GuiHelper.createButton("gameinfo.gui.button.cancel", () -> {
            this.config.copyFrom(this.backupConfig);
            this.onClose();
        }, centerX + 5, bottomY, 50, 20);
        this.addRenderableWidget(this.cancelButton);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor context) {
        context.fill(0, 0, this.width, this.height, BG_COLOR);

        int centerX = this.width / 2;
        int scroll = this.scrollPane.offset();
        int maxScroll = this.scrollPane.maxScroll();

        context.centeredText(this.font, this.title, centerX, 18, TITLE_COLOR);
        context.fill(centerX - 100, 34, centerX + 100, 35, DIVIDER_COLOR);

        int contentBottom = this.height - CONTENT_BOTTOM_MARGIN;
        context.enableScissor(0, CONTENT_TOP - 4, this.width, contentBottom);

        super.extractRenderState(context);

        int basicTitleY = CONTENT_TOP + basicSectionTitleBaseY() + 6 - scroll;
        context.centeredText(this.font, Component.translatable("gameinfo.gui.section.basic_info"), centerX, basicTitleY, SECTION_COLOR);

        int advancedTitleY = CONTENT_TOP + advancedSectionTitleBaseY() + 6 - scroll;
        context.fill(centerX - 120, advancedTitleY - 6, centerX + 120, advancedTitleY - 5, SUB_DIVIDER_COLOR);
        context.centeredText(this.font, Component.translatable("gameinfo.gui.section.advanced_info"), centerX, advancedTitleY, SECTION_COLOR);

        int combatTitleY = CONTENT_TOP + combatSectionTitleBaseY() + 6 - scroll;
        context.fill(centerX - 120, combatTitleY - 6, centerX + 120, combatTitleY - 5, SUB_DIVIDER_COLOR);
        context.centeredText(this.font, Component.translatable("gameinfo.gui.section.combat_info"), centerX, combatTitleY, SECTION_COLOR);

        int colorTitleY = CONTENT_TOP + colorSectionTitleBaseY() + 6 - scroll;
        context.fill(centerX - 120, colorTitleY - 6, centerX + 120, colorTitleY - 5, SUB_DIVIDER_COLOR);
        context.centeredText(this.font, Component.translatable("gameinfo.gui.section.customize"), centerX, colorTitleY, SECTION_COLOR);

        int colorTop = CONTENT_TOP + colorSectionContentBaseY() - scroll;
        int fieldLeft = colorSectionFieldLeft();
        int secondGroupLeft = colorSectionSecondGroupLeft();
        int labelRight = fieldLeft - LABEL_GAP;

        Component xLabel = Component.translatable("gameinfo.gui.label.x_pos");
        context.text(this.font, xLabel, labelRight - this.font.width(xLabel), colorTop + 6, LABEL_COLOR);

        int colorBoxX = secondGroupLeft;
        context.fill(colorBoxX - 1, colorTop - 1, colorBoxX + COLOR_BOX_SIZE + 1, colorTop + COLOR_BOX_SIZE + 1, 0xFF000000);
        context.fill(colorBoxX, colorTop, colorBoxX + COLOR_BOX_SIZE, colorTop + COLOR_BOX_SIZE, this.config.color);

        int yRowY = colorTop + ROW_HEIGHT;
        Component yLabel = Component.translatable("gameinfo.gui.label.y_pos");
        context.text(this.font, yLabel, labelRight - this.font.width(yLabel), yRowY + 6, LABEL_COLOR);

        Component versionLabel = Component.translatable("gameinfo.gui.label.version");
        context.text(this.font, versionLabel, secondGroupLeft, yRowY + 6, LABEL_COLOR);

        int seedRowY = colorTop + ROW_HEIGHT * 2;
        Component seedLabel = Component.translatable("gameinfo.gui.label.seed");
        context.text(this.font, seedLabel, labelRight - this.font.width(seedLabel), seedRowY + 6, LABEL_COLOR);

        if (maxScroll > 0) {
            int barX = this.width - 10;
            int barTop = CONTENT_TOP;
            int barBottom = contentBottom;
            int barHeight = barBottom - barTop;
            context.fill(barX, barTop, barX + 4, barBottom, SCROLLBAR_TRACK);
            int thumbHeight = Math.max(20, barHeight * barHeight / (barHeight + maxScroll));
            int thumbTop = barTop + (barHeight - thumbHeight) * scroll / maxScroll;
            context.fill(barX, thumbTop, barX + 4, thumbTop + thumbHeight, SCROLLBAR_THUMB);
        }

        context.disableScissor();

        this.saveButton.extractRenderState(context);
        this.cancelButton.extractRenderState(context);

        this.ponder.render(context, this.font, HOLD_KEY);
    }

    @Override
    public void onClose() {
        this.minecraft.gui.setScreen(this.parent);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
