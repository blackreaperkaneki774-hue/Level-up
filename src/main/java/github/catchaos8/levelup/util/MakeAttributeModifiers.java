package github.catchaos8.levelup.util;

import github.catchaos8.levelup.registries.ModAttributes;
import java.util.Iterator;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import github.catchaos8.levelup.LevelUP;
import net.minecraft.resources.Identifier;
import github.catchaos8.levelup.Config;
import java.util.List;
import github.catchaos8.levelup.registries.ModAttachments;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.core.Holder;

public class MakeAttributeModifiers
{
    private static final Holder<Attribute>[] attributes;
    
    public static void makeModifiers(final ServerPlayer player) {
        final int[] stats = player.getData(ModAttachments.LIMITED_STATS);
        applyStatBonuses(player, Config.CONSTITUTION_ATTRIBUTES.get(), stats[0], "constitution");
        applyStatBonuses(player, Config.DEXTERITY_ATTRIBUTES.get(), stats[1], "dexterity");
        applyStatBonuses(player, Config.STRENGTH_ATTRIBUTES.get(), stats[2], "strength");
        applyStatBonuses(player, Config.VITALITY_ATTRIBUTES.get(), stats[3], "vitality");
        applyStatBonuses(player, Config.WISDOM_ATTRIBUTES.get(), stats[4], "wisdom");
        applyStatBonuses(player, Config.INTELLIGENCE_ATTRIBUTES.get(), stats[5], "intelligence");
        for (int i = 0; i < MakeAttributeModifiers.attributes.length; ++i) {
            final String[] statNames = { "constitution", "dexterity", "strength", "vitality", "wisdom", "intelligence" };
            final Identifier id = Identifier.fromNamespaceAndPath("levelup", "base_" + statNames[i]);
            final AttributeInstance instance = player.getAttribute(MakeAttributeModifiers.attributes[i]);
            if (instance == null) {
                LevelUP.LOGGER.warn("Player doesn't have attribute: {}", statNames[i]);
            }
            else {
                final AttributeModifier modifier = new AttributeModifier(id, (double) player.getData(ModAttachments.STATS)[i], AttributeModifier.Operation.ADD_VALUE);
                instance.removeModifier(id);
                instance.addPermanentModifier(modifier);
            }
        }
    }
    
    private static void applyStatBonuses(final ServerPlayer player, final List<? extends String> bonusList, final int statValue, final String statName) {
        for (String entry : bonusList) {
            if (!validateAttributeEntry(entry)) {
                continue;
            }
            final String[] parts = entry.split(",");
            final String rawId = parts[0].trim();
            // configs antigas usam "minecraft:generic.x"
            final String attributeId = rawId.replace(":generic.", ":").replace(":player.", ":");
            final String operation = parts[1].trim().toLowerCase();
            final double amountPerPoint = Double.parseDouble(parts[2].trim());
            final Identifier attrLocation = Identifier.parse(attributeId);
            final Holder<Attribute> attribute = BuiltInRegistries.ATTRIBUTE.get(attrLocation).orElse(null);
            if (attribute == null) {
                LevelUP.LOGGER.warn("Unknown attribute: {}", attributeId);
            }
            else {
                final AttributeInstance instance = player.getAttribute(attribute);
                if (instance == null) {
                    LevelUP.LOGGER.warn("Player doesn't have attribute: {}", attributeId);
                }
                else {
                    final Identifier modifierId = Identifier.fromNamespaceAndPath("levelup", statName + "_" + attributeId.replace(":", "_"));
                    instance.removeModifier(modifierId);
                    final double totalBonus = amountPerPoint * statValue;
                    final AttributeModifier.Operation op = operation.equals("multiplication") ? AttributeModifier.Operation.ADD_MULTIPLIED_BASE : AttributeModifier.Operation.ADD_VALUE;
                    final AttributeModifier modifier = new AttributeModifier(modifierId, totalBonus, op);
                    instance.addPermanentModifier(modifier);
                }
            }
        }
    }
    
    private static boolean validateAttributeEntry(final Object entry) {
        if (!(entry instanceof String)) {
            return false;
        }
        final String s = (String)entry;
        final String[] parts = s.split(",");
        if (parts.length != 3) {
            return false;
        }
        try {
            Double.parseDouble(parts[2].trim());
            final String operation = parts[1].trim().toLowerCase();
            return (operation.equals("addition") || operation.equals("multiplication")) && parts[0].trim().contains(":");
        }
        catch (final NumberFormatException e) {
            return false;
        }
    }
    
    static {
        attributes = new Holder[] { ModAttributes.CONSTITUTION, ModAttributes.DEXTERITY, ModAttributes.STRENGTH, ModAttributes.VITALITY, ModAttributes.WISDOM, ModAttributes.INTELLIGENCE };
    }
}
