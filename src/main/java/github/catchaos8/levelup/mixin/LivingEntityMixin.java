package github.catchaos8.levelup.mixin;

import github.catchaos8.levelup.registries.ModAttributes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(LivingEntity.class)
public class LivingEntityMixin {
    @ModifyVariable(
            method = "addEffect(Lnet/minecraft/world/effect/MobEffectInstance;Lnet/minecraft/world/entity/Entity;)Z",
            at = @At("HEAD"), argsOnly = true)
    private MobEffectInstance levelup$extendEffect(MobEffectInstance effect) {
        if (!((Object) this instanceof ServerPlayer player)
                || effect.isInfiniteDuration()
                || effect.getEffect().value().getCategory() != MobEffectCategory.BENEFICIAL) {
            return effect;
        }
        double multiplier = player.getAttributeValue(ModAttributes.POTION_DURATION_MULTI);
        if (multiplier == 1.0) return effect;
        return new MobEffectInstance(effect.getEffect(), (int) (effect.getDuration() * multiplier),
                effect.getAmplifier(), effect.isAmbient(), effect.isVisible(), effect.showIcon());
    }
}
