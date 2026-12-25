package github.catchaos8.levelup.networking.packets;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record SyncS2CPacket(int level, double xp, double freepoints, int[] base, int[] limited, String username)
        implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<SyncS2CPacket> TYPE =
            new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath("levelup", "stats_data"));

    @Override
    public CustomPacketPayload.Type<SyncS2CPacket> type() {
        return TYPE;
    }

    public static final StreamCodec<FriendlyByteBuf, SyncS2CPacket> STREAM_CODEC = StreamCodec.of(
            (buf, p) -> {
                buf.writeInt(p.level);
                buf.writeDouble(p.xp);
                buf.writeDouble(p.freepoints);
                buf.writeVarIntArray(p.base);
                buf.writeVarIntArray(p.limited);
                buf.writeUtf(p.username);
            },
            buf -> new SyncS2CPacket(buf.readInt(), buf.readDouble(), buf.readDouble(),
                    buf.readVarIntArray(), buf.readVarIntArray(), buf.readUtf()));
}
