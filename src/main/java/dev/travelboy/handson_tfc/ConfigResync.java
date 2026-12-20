package dev.travelboy.handson_tfc;

import java.io.IOException;
import java.nio.file.Files;
import java.util.function.Supplier;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.config.ConfigTracker;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.config.ModConfigEvent;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;
import net.minecraftforge.server.ServerLifecycleHooks;

/**
 * Sends the station switches again to every player when the server's config file changes while it runs. Forge sends a server
 * config only while a player logs in, and the stations decide on the client whether a click opens them: without this, a switch
 * turned off on a running server left joined clients taking the click for a station the server no longer opens, so the block did
 * nothing until they rejoined.
 */
final class ConfigResync {
    private static final String VERSION = "1";
    // Optional both ways: a client without this mod's channel still joins; it simply keeps the switches it got at login.
    private static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(HandsOnTFC.id("config"), () -> VERSION,
            NetworkRegistry.acceptMissingOr(VERSION), NetworkRegistry.acceptMissingOr(VERSION));

    record Payload(String fileName, byte[] contents) {
        static void encode(Payload payload, FriendlyByteBuf buf) {
            buf.writeUtf(payload.fileName());
            buf.writeByteArray(payload.contents());
        }

        static Payload decode(FriendlyByteBuf buf) {
            return new Payload(buf.readUtf(), buf.readByteArray());
        }

        static void handle(Payload payload, Supplier<NetworkEvent.Context> context) {
            context.get().enqueueWork(() -> {
                ModConfig config = ConfigTracker.INSTANCE.fileMap().get(payload.fileName());
                if (config != null) {
                    config.acceptSyncedConfig(payload.contents());
                }
            });
            context.get().setPacketHandled(true);
        }
    }

    private ConfigResync() {
    }

    static void register(IEventBus modBus) {
        CHANNEL.registerMessage(0, Payload.class, Payload::encode, Payload::decode, Payload::handle);
        modBus.addListener(ConfigResync::onReload);
    }

    private static void onReload(ModConfigEvent.Reloading event) {
        ModConfig config = event.getConfig();
        if (config.getSpec() != HandsOnConfig.SPEC) {
            return;
        }
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server == null) {
            return;
        }
        server.execute(() -> {
            byte[] contents;
            try {
                contents = Files.readAllBytes(config.getFullPath());
            } catch (IOException e) {
                return;
            }
            Payload payload = new Payload(config.getFileName(), contents);
            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                // A singleplayer host shares the server's config already; a client without this mod's channel keeps its login copy.
                if (!player.connection.connection.isMemoryConnection() && CHANNEL.isRemotePresent(player.connection.connection)) {
                    CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), payload);
                }
            }
        });
    }
}
