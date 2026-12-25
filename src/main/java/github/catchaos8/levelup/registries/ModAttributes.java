package github.catchaos8.levelup.registries;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModAttributes
{
    public static final DeferredRegister<Attribute> ATTRIBUTES;
    public static final DeferredHolder<Attribute, Attribute> CONSTITUTION;
    public static final DeferredHolder<Attribute, Attribute> DEXTERITY;
    public static final DeferredHolder<Attribute, Attribute> STRENGTH;
    public static final DeferredHolder<Attribute, Attribute> VITALITY;
    public static final DeferredHolder<Attribute, Attribute> WISDOM;
    public static final DeferredHolder<Attribute, Attribute> INTELLIGENCE;
    public static final DeferredHolder<Attribute, Attribute> PASSIVE_REGEN;
    public static final DeferredHolder<Attribute, Attribute> HEALING_MULTIPLIER;
    public static final DeferredHolder<Attribute, Attribute> HUNGER_COST_REDUCTION;
    public static final DeferredHolder<Attribute, Attribute> LEVELING_SPEED;
    public static final DeferredHolder<Attribute, Attribute> ITEM_DURABILITY_DAMAGE_REDUCTION;
    public static final DeferredHolder<Attribute, Attribute> POTION_DURATION_MULTI;
    public static final DeferredHolder<Attribute, Attribute> PROJECTILE_DAMAGE;
    
    static {
        ATTRIBUTES = DeferredRegister.create(Registries.ATTRIBUTE, "levelup");
        CONSTITUTION = ModAttributes.ATTRIBUTES.register("constitution", () -> new RangedAttribute("attribute.levelup.constitution", 0.0, 0.0, 2.147483647E9).setSyncable(true));
        DEXTERITY = ModAttributes.ATTRIBUTES.register("dexterity", () -> new RangedAttribute("attribute.levelup.dexterity", 0.0, 0.0, 2.147483647E9).setSyncable(true));
        STRENGTH = ModAttributes.ATTRIBUTES.register("strength", () -> new RangedAttribute("attribute.levelup.strength", 0.0, 0.0, 2.147483647E9).setSyncable(true));
        VITALITY = ModAttributes.ATTRIBUTES.register("vitality", () -> new RangedAttribute("attribute.levelup.vitality", 0.0, 0.0, 2.147483647E9).setSyncable(true));
        WISDOM = ModAttributes.ATTRIBUTES.register("wisdom", () -> new RangedAttribute("attribute.levelup.wisdom", 0.0, 0.0, 2.147483647E9).setSyncable(true));
        INTELLIGENCE = ModAttributes.ATTRIBUTES.register("intelligence", () -> new RangedAttribute("attribute.levelup.intelligence", 0.0, 0.0, 2.147483647E9).setSyncable(true));
        PASSIVE_REGEN = ModAttributes.ATTRIBUTES.register("passive_regen", () -> new RangedAttribute("attribute.levelup.passive_regen", 0.0, 0.0, 2.147483647E9));
        HEALING_MULTIPLIER = ModAttributes.ATTRIBUTES.register("healing_multi", () -> new RangedAttribute("attribute.levelup.healing_multi", 1.0, 0.001, 2.147483647E9));
        HUNGER_COST_REDUCTION = ModAttributes.ATTRIBUTES.register("hunger_cost_reduction", () -> new RangedAttribute("attribute.levelup.hunger_cost_reduction", 0.0, 0.0, 2.147483647E9));
        LEVELING_SPEED = ModAttributes.ATTRIBUTES.register("leveling_speed", () -> new RangedAttribute("attribute.levelup.leveling_speed", 1.0, 0.0, 2.147483647E9));
        ITEM_DURABILITY_DAMAGE_REDUCTION = ModAttributes.ATTRIBUTES.register("item_durability_damage_reduction", () -> new RangedAttribute("attribute.levelup.item_durability_damage_reduction", 0.0, 0.0, 2.147483647E9));
        POTION_DURATION_MULTI = ModAttributes.ATTRIBUTES.register("potion_duration_multi", () -> new RangedAttribute("attribute.levelup.potion_duration_multi", 1.0, 0.0, 2.147483647E9));
        PROJECTILE_DAMAGE = ModAttributes.ATTRIBUTES.register("projectile_damage_increase", () -> new RangedAttribute("attribute.levelup.projectile_damage_increase", 0.0, 0.0, 2.147483647E9));
    }
}
