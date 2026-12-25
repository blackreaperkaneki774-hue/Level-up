package github.catchaos8.levelup.client;

import github.catchaos8.levelup.networking.packets.SetLimitedStatsC2SPacket;
import net.minecraft.client.gui.components.AbstractSliderButton;
import github.catchaos8.levelup.registries.ModAttributes;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.renderer.RenderPipelines;
import github.catchaos8.levelup.networking.packets.SpendPointsC2SPacket;
import java.util.Iterator;
import net.minecraft.core.registries.BuiltInRegistries;
import java.util.ArrayList;
import java.util.Objects;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.resources.Identifier;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.Button;
import github.catchaos8.levelup.util.FormulaParser;
import github.catchaos8.levelup.Config;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.common.ModConfigSpec;
import java.util.List;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.core.Holder;
import net.minecraft.client.gui.screens.Screen;

public class StatsScreen extends Screen
{
    private static final Holder<Attribute>[] attributes;
    private List<ModConfigSpec.ConfigValue<List<? extends String>>> lists;
    private static final String[] STAT_NAMES;
    private int level;
    private double freePoints;
    private double xp;
    private int[] stats;
    private int[] limitedStats;
    private String name;
    private static final int LOWER_PANEL_WIDTH = 190;
    private static final int LOWER_PANEL_HEIGHT = 156;
    private static final int UPPER_PANEL_WIDTH = 190;
    private static final int UPPER_PANEL_HEIGHT = 50;
    private static final int PANEL_GAP = 1;
    private static final int step = 22;
    private int spendIndex;
    private final int[] spendIncrements;
    private StatSlider[] sliders;
    private String formula;
    private int xpRequired;
    
    public StatsScreen() {
        super(Component.translatable("gui.levelup.level_gui"));
        this.lists = List.of(Config.CONSTITUTION_ATTRIBUTES, Config.DEXTERITY_ATTRIBUTES, Config.STRENGTH_ATTRIBUTES, Config.VITALITY_ATTRIBUTES, Config.WISDOM_ATTRIBUTES, Config.INTELLIGENCE_ATTRIBUTES);
        this.level = 0;
        this.freePoints = 0.0;
        this.xp = 0.0;
        this.stats = new int[StatsScreen.STAT_NAMES.length];
        this.limitedStats = new int[StatsScreen.STAT_NAMES.length];
        this.name = "Unknown";
        this.spendIndex = 0;
        this.spendIncrements = new int[] { 1, 3, 5, 10, 15, 20, 25, 50, 100, 250, 500, 1000 };
        this.sliders = new StatSlider[StatsScreen.STAT_NAMES.length];
        this.formula = (String)Config.XP_FORMULA.get();
        this.xpRequired = (int)Math.round(FormulaParser.evaluate(this.formula, this.level));
    }
    
    protected void init() {
        final int upperPanelY = this.height / 2 - 78 - 25;
        final int upperPanelX = this.width / 2 - 95;
        final int lowerPanelY = this.height / 2 - 78 + 25 + 1;
        final int lowerPanelX = this.width / 2 - 95;
        final int sliderSize = 12;
        for (int i = 0; i < StatsScreen.STAT_NAMES.length; ++i) {
            final int statIndex = i;
            final int rowY = lowerPanelY + 24 + i * 22;
            this.addRenderableWidget(Button.builder(Component.translatable("gui.levelup.plus"), btn -> ClientPacketDistributor.sendToServer(new SpendPointsC2SPacket(statIndex, this.spendIncrements[this.spendIndex]))).pos(lowerPanelX + 190 - 80 - sliderSize, rowY).tooltip(Tooltip.create(Component.translatable("gui.levelup." + StatsScreen.STAT_NAMES[i].toLowerCase() + "_upgrade"))).size(sliderSize, sliderSize).build());
            final StatSlider slider = new StatSlider(lowerPanelX + 190 - 70, rowY, 60, sliderSize, statIndex);
            this.addRenderableWidget((this.sliders[i] = slider));
        }
        this.addRenderableWidget(Button.builder(Component.translatable("gui.levelup.plus"), btn -> this.spendIndex = (this.spendIndex + 1) % this.spendIncrements.length).pos(upperPanelX + 190 - 36, upperPanelY + 30).tooltip(Tooltip.create(Component.translatable("gui.levelup.step_description"))).size(sliderSize, sliderSize).build());
        this.addRenderableWidget(Button.builder(Component.translatable("gui.levelup.minus"), btn -> this.spendIndex = (this.spendIndex - 1 + this.spendIncrements.length) % this.spendIncrements.length).pos(upperPanelX + 190 - 77, upperPanelY + 30).tooltip(Tooltip.create(Component.translatable("gui.levelup.step_description"))).size(sliderSize, sliderSize).build());
        this.refreshSliders();
    }
    
    private void refreshSliders() {
        for (int i = 0; i < StatsScreen.STAT_NAMES.length; ++i) {
            if (this.sliders[i] != null) {
                assert Minecraft.getInstance().player != null;
                this.sliders[i].updateRange((int)Minecraft.getInstance().player.getAttributeValue(StatsScreen.attributes[i]), this.limitedStats[i]);
            }
        }
    }
    
    private void drawXPBar(final GuiGraphicsExtractor graphics, final int x, final int y, final int width, final int height) {
        final double fillPercent = Math.round(100.0 * (this.xp / this.xpRequired)) / 100.0;
        final int filledWidth = (int)Math.min(width * fillPercent, width);
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, Identifier.fromNamespaceAndPath("levelup", "levelup/experience_bar_background"), x, y, width, height);
        if (fillPercent > 0.0) {
            graphics.blitSprite(RenderPipelines.GUI_TEXTURED, Identifier.fromNamespaceAndPath("levelup", "levelup/experience_bar_progress"), x, y, filledWidth, height);
        }
    }
    
    public void updateData() {
        this.level = ClientData.getLevel();
        this.xp = ClientData.getXp();
        this.freePoints = ClientData.getFreepoints();
        this.stats = ClientData.getBase();
        this.limitedStats = ClientData.getLimited();
        this.name = ClientData.getUsername();
        this.xpRequired = (int)Math.round(FormulaParser.evaluate(this.formula, this.level));
        this.refreshSliders();
    }
    
    public void extractRenderState(final GuiGraphicsExtractor graphics, final int mouseX, final int mouseY, final float partialTick) {
        final int upperPanelY = this.height / 2 - 78 - 25;
        final int upperPanelX = this.width / 2 - 95;
        final int lowerPanelY = this.height / 2 - 78 + 25 + 1;
        final int lowerPanelX = this.width / 2 - 95;
        graphics.text(this.font, Component.literal(this.name + Component.translatable("gui.levelup.username_stat").getString()), upperPanelX + 10, upperPanelY + 10, 0xFFFFFFFF);
        graphics.centeredText(this.font, Component.literal(this.xp + "/" + this.xpRequired + Component.translatable("gui.levelup.xp").getString()), upperPanelX + 190 - 50, upperPanelY + 21, 0xFFFFFFFF);
        this.drawXPBar(graphics, upperPanelX + 10, upperPanelY + 22, 85, 5);
        graphics.centeredText(this.font, Component.literal(Component.translatable("gui.levelup.level").getString() + this.level), upperPanelX + 190 - 50, upperPanelY + 10, 0xFFFFFFFF);
        graphics.text(this.font, Component.literal(Component.translatable("stat.levelup.fp").getString() + this.freePoints), upperPanelX + 10, upperPanelY + 32, 0xFFFFFFFF);
        graphics.centeredText(this.font, Component.literal(String.valueOf(this.spendIncrements[this.spendIndex])), upperPanelX + 190 - 50, upperPanelY + 32, 0xFFFFFFFF);
        graphics.text(this.font, Component.translatable("gui.levelup.stats"), lowerPanelX + 10, lowerPanelY + 10, 0xFFFFFFFF);
        graphics.text(this.font, Component.translatable("gui.levelup.total_stats"), lowerPanelX + 72, lowerPanelY + 10, 0xFFFFFFFF);
        graphics.text(this.font, Component.translatable("gui.levelup.limit"), lowerPanelX + 190 - 70, lowerPanelY + 10, 0xFFFFFFFF);
        for (int i = 0; i < StatsScreen.STAT_NAMES.length; ++i) {
            final int rowY = lowerPanelY + 26 + i * 22;
            graphics.text(this.font, Component.translatable("stat.levelup." + StatsScreen.STAT_NAMES[i].toLowerCase()), lowerPanelX + 10, rowY, 0xFFFFFFFF);
            if (ClientData.getBase() != null && Minecraft.getInstance().player != null) {
                final int amount = (int)Minecraft.getInstance().player.getAttributeValue(StatsScreen.attributes[i]);
                graphics.text(this.font, Component.literal(String.valueOf(amount)), lowerPanelX + 72, rowY, 0xFFFFFFFF);
            }
        }
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        for (int i = 0; i < StatsScreen.STAT_NAMES.length; ++i) {
            final int rowY = lowerPanelY + 26 + i * 22;
            final int textWidth = this.font.width(Component.translatable("stat.levelup." + StatsScreen.STAT_NAMES[i]));
            if (mouseX >= lowerPanelX + 10 && mouseX <= lowerPanelX + textWidth - 10 && mouseY >= rowY) {
                final int n = rowY;
                Objects.requireNonNull(this.font);
                if (mouseY <= n + 9) {
                    final List<Component> tooltip = this.buildStatTooltipList(i);
                    graphics.setComponentTooltipForNextFrame(this.font, tooltip, mouseX, mouseY);
                    break;
                }
            }
        }
        for (int i = 0; i < StatsScreen.STAT_NAMES.length; ++i) {
            final int rowY = lowerPanelY + 26 + i * 22;
            if (ClientData.getBase() != null && Minecraft.getInstance().player != null) {
                final double attributeValue = Minecraft.getInstance().player.getAttributeValue(StatsScreen.attributes[i]);
                final String displayText = String.format("%d", (int)attributeValue);
                final int textWidth2 = this.font.width(displayText);
                if (mouseX >= lowerPanelX + 72 && mouseX <= lowerPanelX + 72 + textWidth2 && mouseY >= rowY) {
                    final int n2 = rowY;
                    Objects.requireNonNull(this.font);
                    if (mouseY <= n2 + 9) {
                        final List<Component> tooltip2 = this.buildAttributeBreakdownTooltip(i);
                        graphics.setComponentTooltipForNextFrame(this.font, tooltip2, mouseX, mouseY);
                        break;
                    }
                }
            }
        }
    }
    
    public boolean keyPressed(final KeyEvent event) {
        if (Minecraft.getInstance().options.keyInventory.matches(event)
                || ModKeybindings.OPEN_STATS_SCREEN.matches(event)) {
            this.onClose();
            return true;
        }
        return super.keyPressed(event);
    }

    public boolean isPauseScreen() {
        return false;
    }
    
    @Override
    public void extractBackground(final GuiGraphicsExtractor graphics, final int mouseX, final int mouseY, final float partialTick) {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, Identifier.fromNamespaceAndPath("levelup", "levelup/panel"), this.width / 2 - 95, this.height / 2 - 78 + 25 + 1, 190, 156);
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, Identifier.fromNamespaceAndPath("levelup", "levelup/panel"), this.width / 2 - 95, this.height / 2 - 78 - 25, 190, 50);
    }

    private List<Component> buildStatTooltipList(final int statIndex) {
        final List<Component> tooltipLines = new ArrayList<Component>();
        if (ClientData.getBase() == null) {
            return tooltipLines;
        }
        final int statValue = ClientData.getBase()[statIndex];
        final List<? extends String> attributeList = (List<? extends String>)this.lists.get(statIndex).get();
        for (String entry : attributeList) {
            final String[] parts = entry.split(",");
            if (parts.length != 3) {
                continue;
            }
            final String attributeID = parts[0].trim().replace(":generic.", ":").replace(":player.", ":");
            final String operation = parts[1].trim();
            final double amountPerPoint = Double.parseDouble(parts[2].trim());
            final double totalBonus = amountPerPoint * statValue;
            final Identifier attrLocation = Identifier.parse(attributeID);
            final Holder<Attribute> attribute = BuiltInRegistries.ATTRIBUTE.get(attrLocation).orElse(null);
            String attributeName = "";
            if (attribute != null) {
                attributeName = Component.translatable(((Attribute)attribute.value()).getDescriptionId()).getString();
            }
            final String sign = (totalBonus >= 0.0) ? "+" : "";
            String valueString;
            if (operation.equals("multiplication")) {
                valueString = String.format("%s%.1f%%", sign, totalBonus * 100.0);
            }
            else {
                valueString = String.format("%s%.2f", sign, totalBonus);
            }
            tooltipLines.add(Component.literal(valueString + " " + attributeName));
        }
        return tooltipLines;
    }
    
    private List<Component> buildAttributeBreakdownTooltip(final int statIndex) {
        final List<Component> tooltipLines = new ArrayList<Component>();
        if (ClientData.getBase() == null || Minecraft.getInstance().player == null) {
            return tooltipLines;
        }
        final int baseStatValue = ClientData.getBase()[statIndex];
        final double totalAttributeValue = Minecraft.getInstance().player.getAttributeValue(StatsScreen.attributes[statIndex]);
        final double itemBonus = totalAttributeValue - baseStatValue;
        tooltipLines.add(Component.translatable("gui.levelup.base").append(": " + String.format("%d", baseStatValue)));
        tooltipLines.add(Component.translatable("gui.levelup.items").append(": " + String.format("%.0f", itemBonus)));
        tooltipLines.add(Component.translatable("gui.levelup.total").append(": " + String.format("%.0f", totalAttributeValue)));
        return tooltipLines;
    }
    
    static {
        attributes = new Holder[] { ModAttributes.CONSTITUTION, ModAttributes.DEXTERITY, ModAttributes.STRENGTH, ModAttributes.VITALITY, ModAttributes.WISDOM, ModAttributes.INTELLIGENCE };
        STAT_NAMES = new String[] { "CON", "DEX", "STR", "VIT", "WIS", "INT" };
    }
    
    private class StatSlider extends AbstractSliderButton
    {
        private int maxValue;
        private int statIndex;
        
        public StatSlider(final int x, final int y, final int width, final int height, final int statIndex) {
            super(x, y, width, height, Component.empty(), 1.0);
            this.maxValue = 1;
            this.statIndex = statIndex;
        }
        
        public void updateRange(final int maxValue, final int currentValue) {
            this.maxValue = maxValue;
            if (maxValue == 0) {
                this.value = 0.0;
                this.active = false;
            }
            else {
                this.active = true;
                this.value = currentValue / (double)maxValue;
            }
            this.updateMessage();
        }
        
        protected void updateMessage() {
            if (this.maxValue == 0) {
                this.setMessage(Component.literal("0"));
            }
            else {
                final int current = (int)Math.round(this.value * this.maxValue);
                this.setMessage(Component.literal(String.valueOf(current)));
            }
        }
        
        protected void applyValue() {
            final int newValue = (int)Math.round(this.value * this.maxValue);
            StatsScreen.this.limitedStats[this.statIndex] = newValue;
            ClientPacketDistributor.sendToServer(new SetLimitedStatsC2SPacket(StatsScreen.this.limitedStats));
        }
    }
}
