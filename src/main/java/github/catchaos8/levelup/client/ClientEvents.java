package github.catchaos8.levelup.client;

import github.catchaos8.levelup.networking.packets.RequestSyncC2SPacket;
import github.catchaos8.levelup.networking.packets.SyncS2CPacket;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.neoforged.neoforge.client.network.event.RegisterClientPayloadHandlersEvent;

@EventBusSubscriber(modid = "levelup", value = Dist.CLIENT)
public class ClientEvents {
    @SubscribeEvent
    public static void onRegisterKeyMappings(RegisterKeyMappingsEvent event) {
        event.registerCategory(ModKeybindings.CATEGORY);
        event.register(ModKeybindings.OPEN_STATS_SCREEN);
    }

    @SubscribeEvent
    public static void onRegisterPayloads(RegisterClientPayloadHandlersEvent event) {
        event.register(SyncS2CPacket.TYPE, (packet, context) -> context.enqueueWork(() -> {
            ClientData.setBase(packet.base());
            ClientData.setLimited(packet.limited());
            ClientData.setFreepoints(packet.freepoints());
            ClientData.setLevel(packet.level());
            ClientData.setXp(packet.xp());
            ClientData.setUsername(packet.username());
            if (Minecraft.getInstance().screen instanceof StatsScreen screen) screen.updateData();
        }));
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        while (ModKeybindings.OPEN_STATS_SCREEN.consumeClick()) {
            if (mc.player != null && mc.screen == null) {
                mc.setScreen(new StatsScreen());
                ClientPacketDistributor.sendToServer(new RequestSyncC2SPacket());
            }
        }
    }
}
