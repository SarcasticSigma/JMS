package org.sigmaplex.journeytogether.networking;

import com.mojang.logging.LogUtils;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;
import org.slf4j.Logger;

import java.net.InetSocketAddress;
import java.util.Objects;
import java.util.function.Supplier;

public class SyncPacket {
    private final String token;
    private final InetSocketAddress address;
    private static final Logger LOGGER = LogUtils.getLogger();

    public SyncPacket(InetSocketAddress address, String token) {
        this.address = address;
        this.token = token;
    }


    public static void encode(SyncPacket msg, FriendlyByteBuf buf) {
        buf.writeUtf(msg.address.getHostName() + ":" + msg.address.getPort());
        buf.writeUtf(msg.token);
    }

    public static SyncPacket decode(FriendlyByteBuf buf) {
        String ipString = buf.readUtf();
        String token = buf.readUtf();

        return new SyncPacket(new InetSocketAddress(ipString.split(":")[0], Integer.parseInt(ipString.split(":")[1])), token);
    }

    public static void handle(SyncPacket msg, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            try {
                LOGGER.info("Received address: {}", msg.address);
                LOGGER.info("Received token: {}", msg.token);

                SyncClient sc = new SyncClient(msg.address);
                if (sc.clientNeedsSync(msg.token)) {
                    LOGGER.info("Client needs sync, syncing");
                    // sc.syncData(msg.token);
                } else {
                    LOGGER.info("Client is up to date.");
                }
            } catch (Exception ex) {
                ex.printStackTrace();
                LOGGER.error(ex.getMessage());
            }
        });
        ctx.get().setPacketHandled(true);
    }
}
