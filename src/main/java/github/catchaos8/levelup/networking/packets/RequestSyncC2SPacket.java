package github.catchaos8.levelup.networking.packets;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import github.catchaos8.levelup.networking.PacketFunctions;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record RequestSyncC2SPacket() implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<RequestSyncC2SPacket> TYPE =
            new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath("levelup", "request_stats"));

    @Override
    public CustomPacketPayload.Type<RequestSyncC2SPacket> type() {
        return TYPE;
    }

    public static final StreamCodec<FriendlyByteBuf, RequestSyncC2SPacket> STREAM_CODEC =
            StreamCodec.of((buf, packet) -> {}, buf -> new RequestSyncC2SPacket());

    public static void handle(RequestSyncC2SPacket packet, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player) PacketFunctions.syncToPlayer(player);
        });
    }
}
