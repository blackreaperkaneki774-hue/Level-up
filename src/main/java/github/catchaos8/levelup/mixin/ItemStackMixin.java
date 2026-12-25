package github.catchaos8.levelup.mixin;

import github.catchaos8.levelup.registries.ModAttributes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(ItemStack.class)
public class ItemStackMixin {
    @ModifyVariable(
            method = "hurtAndBreak(ILnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/entity/EquipmentSlot;)V",
            at = @At("HEAD"), ordinal = 0, argsOnly = true)
    private int levelup$reduceDurabilityDamage(int value, int amount, LivingEntity entity, EquipmentSlot slot) {
        if (!(entity instanceof ServerPlayer player)) return value;
        int points = (int) player.getAttributeValue(ModAttributes.ITEM_DURABILITY_DAMAGE_REDUCTION);
        double chance = Math.pow(0.99, points);
        int result = (int) Math.ceil(value * chance);
        if (player.getRandom().nextDouble() > chance && result > 0) result--;
        return result;
    }
}
