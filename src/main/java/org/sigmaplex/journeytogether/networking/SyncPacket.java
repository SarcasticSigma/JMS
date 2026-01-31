package org.sigmaplex.journeytogether.networking;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.Objects;
import java.util.function.Supplier;

public class SyncPacket {
    private final String token;

    public SyncPacket(String token) {
        this.token = token;
    }

    public static void encode(SyncPacket msg, FriendlyByteBuf buf) {
        buf.writeUtf(msg.token);
    }

    public static SyncPacket decode(FriendlyByteBuf buf) {
        return new SyncPacket(buf.readUtf());
    }

    public static void handle(SyncPacket msg, Supplier<NetworkEvent.Context> ctx) {
        if(ctx.get().getDirection().getReceptionSide().isServer()){
            throw new IllegalStateException("SyncPacket should never be received on the server");
        }

        ctx.get().enqueueWork(() -> {
            String ipAddress = Objects.requireNonNull(ctx.get().getSender()).getIpAddress();
            SyncClient sc = new SyncClient(ipAddress);

            System.out.println("Received token: " + msg.token);
            if(sc.clientNeedsSync(msg.token)){
//                sc.syncData(msg.token);
            }
        });
        ctx.get().setPacketHandled(true);
    }
}
