package dev.travelboy.handson_tfc;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.neoforge.network.ConfigSync;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.payload.ConfigFilePayload;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

/**
 * Sends the station switches again to every player when the server's config file changes while it runs. NeoForge sends a server
 * config only while a player logs in, and the stations decide on the client whether a click opens them: without this, a switch
 * turned off on a running server left joined clients taking the click for a station the server no longer opens, so the block did
 * nothing until they rejoined.
 */
final class ConfigResync {
    record Payload(String fileName, byte[] contents) implements CustomPacketPayload {
        static final Type<Payload> TYPE = new Type<>(HandsOnTFC.id("config"));
        static final StreamCodec<FriendlyByteBuf, Payload> CODEC = StreamCodec.composite(
                ByteBufCodecs.STRING_UTF8, Payload::fileName,
                ByteBufCodecs.BYTE_ARRAY, Payload::contents,
                Payload::new);

        @Override
        public Type<Payload> type() {
            return TYPE;
        }
    }

    private ConfigResync() {
    }

    static void register(IEventBus modBus) {
        modBus.addListener(ConfigResync::registerPayload);
        modBus.addListener(ConfigResync::onReload);
    }

    private static void registerPayload(RegisterPayloadHandlersEvent event) {
        // Optional: a client without the payload still joins; it simply keeps the switches it got at login.
        event.registrar("1").optional().playToClient(Payload.TYPE, Payload.CODEC,
                (payload, context) -> context.enqueueWork(() -> ConfigSync.receiveSyncedConfig(payload.contents(), payload.fileName())));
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
            for (ConfigFilePayload file : ConfigSync.syncConfigs()) {
                if (!file.fileName().equals(config.getFileName())) {
                    continue;
                }
                Payload payload = new Payload(file.fileName(), file.contents());
                for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                    // A singleplayer host shares the server's config already; a client without this mod's payload keeps its login copy.
                    if (!player.connection.getConnection().isMemoryConnection() && player.connection.hasChannel(Payload.TYPE)) {
                        PacketDistributor.sendToPlayer(player, payload);
                    }
                }
            }
        });
    }
}
