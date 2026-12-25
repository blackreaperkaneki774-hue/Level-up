package github.catchaos8.levelup.networking.packets;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import github.catchaos8.levelup.networking.PacketFunctions;
import github.catchaos8.levelup.registries.ModAttachments;
import github.catchaos8.levelup.registries.ModAttributes;
import github.catchaos8.levelup.util.MakeAttributeModifiers;
import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record SetLimitedStatsC2SPacket(int[] stats) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<SetLimitedStatsC2SPacket> TYPE =
            new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath("levelup", "set_limited_stat"));

    @Override
    public CustomPacketPayload.Type<SetLimitedStatsC2SPacket> type() {
        return TYPE;
    }

    public static final StreamCodec<FriendlyByteBuf, SetLimitedStatsC2SPacket> STREAM_CODEC = StreamCodec.of(
            (buf, packet) -> buf.writeVarIntArray(packet.stats),
            buf -> new SetLimitedStatsC2SPacket(buf.readVarIntArray()));

    public static void handle(SetLimitedStatsC2SPacket packet, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer player)) return;
            List<Holder<Attribute>> attributes = List.of(ModAttributes.CONSTITUTION, ModAttributes.DEXTERITY,
                    ModAttributes.STRENGTH, ModAttributes.VITALITY, ModAttributes.WISDOM, ModAttributes.INTELLIGENCE);
            int[] limited = player.getData(ModAttachments.LIMITED_STATS).clone();
            for (int i = 0; i < Math.min(packet.stats.length, limited.length); i++) {
                limited[i] = (int) Math.max(Math.min(packet.stats[i], player.getAttributeValue(attributes.get(i))), 0.0);
            }
            player.setData(ModAttachments.LIMITED_STATS, limited);
            MakeAttributeModifiers.makeModifiers(player);
            PacketFunctions.syncToPlayer(player);
        });
    }
}
