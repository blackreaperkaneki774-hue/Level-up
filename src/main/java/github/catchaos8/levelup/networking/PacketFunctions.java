package github.catchaos8.levelup.networking;

import github.catchaos8.levelup.networking.packets.SyncS2CPacket;
import github.catchaos8.levelup.registries.ModAttachments;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;

public class PacketFunctions {
    public static void syncToPlayer(ServerPlayer player) {
        ModAttachments.ProgressData progress = player.getData(ModAttachments.PROGRESS);
        PacketDistributor.sendToPlayer(player, new SyncS2CPacket(progress.level(), progress.xp(), progress.freePoints(),
                player.getData(ModAttachments.STATS).clone(), player.getData(ModAttachments.LIMITED_STATS).clone(),
                player.getName().getString()));
    }
}
