package ua.epicmeteor.client;

import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import ua.epicmeteor.EpicMeteor;
import ua.epicmeteor.Network;

@Mod.EventBusSubscriber(modid = EpicMeteor.MODID, value = Dist.CLIENT)
public final class ClientInput {
    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }

        while (ClientSetup.CAST_KEY.consumeClick()) {
            Minecraft minecraft = Minecraft.getInstance();

            if (minecraft.player != null && minecraft.screen == null) {
                Network.CHANNEL.sendToServer(new Network.Cast());
            }
        }
    }
}
