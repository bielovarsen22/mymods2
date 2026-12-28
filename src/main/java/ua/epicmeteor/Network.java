package ua.epicmeteor;

import java.util.Optional;
import java.util.function.Supplier;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

public final class Network {
    private static final String VERSION = "1";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            EpicMeteor.id("main"), () -> VERSION, VERSION::equals, VERSION::equals);

    /** Client -> server: "I pressed the meteor key". Carries no data, the server does the aiming itself. */
    public record Cast() {
        static void encode(Cast message, FriendlyByteBuf buffer) {
        }

        static Cast decode(FriendlyByteBuf buffer) {
            return new Cast();
        }

        static void handle(Cast message, Supplier<NetworkEvent.Context> context) {
            ServerPlayer player = context.get().getSender();
            context.get().enqueueWork(() -> {
                if (player != null) {
                    MeteorSkill.cast(player);
                }
            });
            context.get().setPacketHandled(true);
        }
    }

    static void register() {
        CHANNEL.registerMessage(0, Cast.class, Cast::encode, Cast::decode, Cast::handle,
                Optional.of(NetworkDirection.PLAY_TO_SERVER));
    }
}
