package github.catchaos8.levelup.mixin;

import github.catchaos8.levelup.registries.ModAttributes;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(Player.class)
public class HungerMixin {
    @ModifyVariable(method = "causeFoodExhaustion", at = @At("HEAD"), argsOnly = true)
    private float levelup$reduceExhaustion(float exhaustion) {
        double points = ((Player) (Object) this).getAttributeValue(ModAttributes.HUNGER_COST_REDUCTION);
        return points > 0 ? (float) (exhaustion * Math.pow(0.99, points)) : exhaustion;
    }
}
