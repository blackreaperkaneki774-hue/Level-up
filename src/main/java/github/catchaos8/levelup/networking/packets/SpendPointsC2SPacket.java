package github.catchaos8.levelup.networking.packets;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import github.catchaos8.levelup.networking.PacketFunctions;
import github.catchaos8.levelup.registries.ModAttachments;
import github.catchaos8.levelup.util.MakeAttributeModifiers;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record SpendPointsC2SPacket(int index, int amount) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<SpendPointsC2SPacket> TYPE =
            new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath("levelup", "spend_free_points"));

    @Override
    public CustomPacketPayload.Type<SpendPointsC2SPacket> type() {
        return TYPE;
    }

    public static final StreamCodec<FriendlyByteBuf, SpendPointsC2SPacket> STREAM_CODEC = StreamCodec.of(
            (buf, packet) -> {
                buf.writeInt(packet.index);
                buf.writeInt(packet.amount);
            },
            buf -> new SpendPointsC2SPacket(buf.readInt(), buf.readInt()));

    public static void handle(SpendPointsC2SPacket packet, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer player)) return;
            int[] base = player.getData(ModAttachments.STATS).clone();
            int[] limited = player.getData(ModAttachments.LIMITED_STATS).clone();
            ModAttachments.ProgressData progress = player.getData(ModAttachments.PROGRESS);
            int i = packet.index;
            int increase = packet.amount;
            // pacotes adulterados: índice fora da lista ou quantidade negativa
            if (i < 0 || i >= base.length || increase <= 0) return;

            double freePoints = progress.freePoints();
            if (freePoints >= increase) {
                if (base[i] == limited[i]) limited[i] += increase;
                base[i] += increase;
                freePoints = Math.round(100.0 * (freePoints - increase)) / 100.0;
            }
            player.setData(ModAttachments.PROGRESS,
                    new ModAttachments.ProgressData(progress.level(), progress.xp(), freePoints));
            player.setData(ModAttachments.STATS, base);
            player.setData(ModAttachments.LIMITED_STATS, limited);
            MakeAttributeModifiers.makeModifiers(player);
            PacketFunctions.syncToPlayer(player);
        });
    }
}
