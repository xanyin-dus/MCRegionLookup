package com.xxx.ipregionplaceholder;

import com.mojang.brigadier.Command;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.message.v1.ServerMessageEvents;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class RegionLookupAndip2region implements ModInitializer {
    public static final String MOD_ID = "regionlookupandip2region";
    private final Set<UUID> optedInPlayers = ConcurrentHashMap.newKeySet();

    @Override
    public void onInitialize() {
        try {
            Ip2RegionUtil.init();
        } catch (IOException e) {
            throw new IllegalStateException("无法加载 ip2region 数据库", e);
        }

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
                dispatcher.register(CommandManager.literal("regionchat")
                        .then(CommandManager.literal("on").executes(context -> {
                            ServerPlayerEntity player = context.getSource().getPlayerOrThrow();
                            optedInPlayers.add(player.getUuid());
                            context.getSource().sendFeedback(
                                    () -> Text.literal("地区聊天已开启；你的 IP 推算地区会显示在公开聊天中。"),
                                    false
                            );
                            return Command.SINGLE_SUCCESS;
                        }))
                        .then(CommandManager.literal("off").executes(context -> {
                            ServerPlayerEntity player = context.getSource().getPlayerOrThrow();
                            optedInPlayers.remove(player.getUuid());
                            context.getSource().sendFeedback(
                                    () -> Text.literal("地区聊天已关闭。"),
                                    false
                            );
                            return Command.SINGLE_SUCCESS;
                        }))));

        ServerMessageEvents.ALLOW_CHAT_MESSAGE.register((message, sender, params) -> {
            if (sender == null || !optedInPlayers.contains(sender.getUuid())) {
                return true;
            }

            String ip = getPlayerIp(sender);
            String location = Ip2RegionUtil.search(ip);
            String time = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"));

            Text formattedMessage = Text.literal("[" + location + " " + time + "] ")
                    .append(sender.getDisplayName())
                    .append(Text.literal(": "))
                    .append(message.getContent());
            sender.getServer().getPlayerManager().broadcast(formattedMessage, false);
            return false;
        });
    }

    private String getPlayerIp(ServerPlayerEntity player) {
        SocketAddress address = player.networkHandler.getConnectionAddress();
        if (address instanceof InetSocketAddress inetAddress && inetAddress.getAddress() != null) {
            return inetAddress.getAddress().getHostAddress();
        }
        return null;
    }
}