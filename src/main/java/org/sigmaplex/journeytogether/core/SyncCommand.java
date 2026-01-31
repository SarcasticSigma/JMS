package org.sigmaplex.journeytogether.core;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.logging.LogUtils;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;

import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.PacketDistributor;
import org.sigmaplex.journeytogether.networking.JourneyTogetherPacketHandler;
import org.sigmaplex.journeytogether.networking.SyncPacket;
import org.sigmaplex.journeytogether.networking.SyncServer;
import org.slf4j.Logger;

import java.net.InetSocketAddress;


/*Thank you forestry CE for showing me how to make a command https://github.com/thedarkcolour/ForestryCE/blob/1.20.1/src/main/java/forestry/core/commands/DumpCommand.java*/
public class SyncCommand {
    private static final Logger LOGGER = LogUtils.getLogger();

    public static LiteralArgumentBuilder<CommandSourceStack> register() {
        LiteralArgumentBuilder<CommandSourceStack> literal = Commands.literal("journeytogether");
        return literal.then(Commands.literal("sync").executes(SyncCommand::sync));
    }


    private static int sync(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer player = ctx.getSource().getPlayerOrException();
        LOGGER.info("Sending Client Sync Packet...");
        try{
            String ipAddress = ctx.getSource().getServer().getLocalIp();
            JourneyTogetherPacketHandler.INSTANCE.send(PacketDistributor.PLAYER.with(() -> player), new SyncPacket(new InetSocketAddress(SyncServer.IP, SyncServer.PORT), "TESTING"));
        }catch(Exception e){
            e.printStackTrace();
        }
        return 1;
    }
}
