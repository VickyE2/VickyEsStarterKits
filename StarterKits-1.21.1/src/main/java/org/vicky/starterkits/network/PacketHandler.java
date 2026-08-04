package org.vicky.starterkits.network;

import com.mojang.logging.LogUtils;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import org.vicky.core.starterkits.PlatformStarterKits;
import org.vicky.core.starterkits.network.*;
import org.vicky.core.starterkits.platform.player.PlatformPlayer;
import org.vicky.starterkits.platform.NeoForgePlayer;

import java.util.*;

@EventBusSubscriber(modid = PlatformStarterKits.MOD_ID)
public class PacketHandler implements PlatformNetwork {
    private static final int PROTOCOL_VERSION = 2;

    public static final PacketHandler INSTANCE = new PacketHandler();

    private static List<PacketRegistration> packets = new ArrayList<>();
    private static final Map<Class<?>, CustomPacketPayload.Type<NeoForgePacket<NetworkPacket>>> KEPT_PACKET_REFERENCES = new HashMap<>();

    public PacketHandler() {
    }

    @SubscribeEvent
    @SuppressWarnings("unchecked")
    public static void registerPayloads(final RegisterPayloadHandlersEvent event) {
        final PayloadRegistrar registrar = event.registrar(PlatformStarterKits.MOD_ID)
                .versioned(PROTOCOL_VERSION + ".0"); // Protocol version check

        for (var packet : packets) {
            LogUtils.getLogger().info("[StarterKits::PacketHandler] Registering On NeoForge {}", packet.type.packetClass().getSimpleName());
            var type = new CustomPacketPayload.Type<NeoForgePacket<NetworkPacket>>(ResourceLocation.fromNamespaceAndPath(PlatformStarterKits.MOD_ID, packet.type.id()));
            KEPT_PACKET_REFERENCES.put(packet.type.packetClass(), type);

            switch (packet.type.direction()) {
                case CLIENT_TO_SERVER -> registrar.playToServer(
                        type,
                        new CodecAdapter<>(packet.codec, type),
                        (payload, context) ->
                                handlePacket(packet.receiver, payload, context, PacketDirection.CLIENT_TO_SERVER));
                case SERVER_TO_CLIENT -> registrar.playToClient(
                        type,
                        new CodecAdapter<>(packet.codec, type),
                        (payload, context) ->
                                handlePacket(packet.receiver, payload, context, PacketDirection.SERVER_TO_CLIENT));
            }
        }
    }

    private static <T extends NetworkPacket> void handlePacket(PacketReceiver<T> receiver, NeoForgePacket<T> payload, IPayloadContext context, PacketDirection direction) {
        receiver.receive(payload.packet(), new PacketContext() {
            @Override
            public PacketDirection direction() {
                return direction;
            }

            @Override
            public Optional<PlatformPlayer> sender() {
                context.player();
                return Optional.of(new NeoForgePlayer(context.player()));
            }

            @Override
            public void execute(Runnable task) {
                context.enqueueWork(task);
            }
        });
    }

    public record PacketRegistration<T extends NetworkPacket>(
            PacketType<T> type,
            PacketCodec<T> codec,
            PacketReceiver<T> receiver
    ) {
    }

    @Override
    public void build() {
        packets = Collections.unmodifiableList(packets);
    }

    @Override
    public <T extends NetworkPacket> void register(PacketType<T> type, PacketCodec<T> codec, PacketReceiver<T> receiver) {
        packets.add(new PacketRegistration<>(type, codec, receiver));
    }

    @Override
    public <T extends NetworkPacket> void sendToServer(T packet) {
        PacketDistributor.sendToServer(new NeoForgePacket<>(packet, KEPT_PACKET_REFERENCES.get(packet.getClass())));
    }

    @Override
    public <T extends NetworkPacket> void sendToPlayer(PlatformPlayer player, T packet) {
        if (player instanceof NeoForgePlayer(net.minecraft.world.entity.player.Player delegate))
            PacketDistributor.sendToPlayer((ServerPlayer) delegate,
                    new NeoForgePacket<>(packet, KEPT_PACKET_REFERENCES.get(packet.getClass())));
    }

    @Override
    public <T extends NetworkPacket> void sendToAll(T packet) {
        PacketDistributor.sendToAllPlayers(new NeoForgePacket<>(packet, KEPT_PACKET_REFERENCES.get(packet.getClass())));
    }
}