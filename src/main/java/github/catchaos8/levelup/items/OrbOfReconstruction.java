package github.catchaos8.levelup.items;

import github.catchaos8.levelup.networking.PacketFunctions;
import github.catchaos8.levelup.registries.ModAttachments;
import github.catchaos8.levelup.util.MakeAttributeModifiers;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class OrbOfReconstruction extends Item {
    public OrbOfReconstruction(Item.Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player user, InteractionHand hand) {
        ItemStack item = user.getItemInHand(hand);
        user.getCooldowns().addCooldown(item, 200);
        if (!(user instanceof ServerPlayer player)) return InteractionResult.SUCCESS;

        ModAttachments.ProgressData old = player.getData(ModAttachments.PROGRESS);
        int total = 0;
        int[] base = player.getData(ModAttachments.STATS).clone();
        for (int value : base) total += value;

        player.setData(ModAttachments.STATS, new int[base.length]);
        player.setData(ModAttachments.LIMITED_STATS, new int[base.length]);
        player.setData(ModAttachments.PROGRESS, new ModAttachments.ProgressData(old.level(), old.xp(), old.freePoints() + total));
        MakeAttributeModifiers.makeModifiers(player);
        PacketFunctions.syncToPlayer(player);
        player.heal(0.1f);

        if (total <= 0) {
            player.sendSystemMessage(Component.translatable("item.levelup.used_orb_of_reconstruction_fail"));
            return InteractionResult.FAIL;
        }
        player.sendSystemMessage(Component.translatable("item.levelup.used_orb_of_reconstruction"));
        item.shrink(1);
        return InteractionResult.SUCCESS;
    }
}
