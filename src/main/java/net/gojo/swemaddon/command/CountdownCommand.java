package net.gojo.swemaddon.command;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.RegisterCommandsEvent;

import net.minecraft.commands.Commands;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

import java.util.concurrent.atomic.AtomicInteger;

@Mod.EventBusSubscriber
public class CountdownCommand {

    private static boolean countdownActive = false;

    @SubscribeEvent
    public static void registerCommand(RegisterCommandsEvent event) {
        event.getDispatcher().register(
                Commands.literal("countdown")
                        .requires(src -> src.hasPermission(2))
                        .executes(args -> executeCountdown(args.getSource())));
    }

    private static int executeCountdown(CommandSourceStack source) {
        if (countdownActive) {
            source.sendFailure(Component.literal("§cA countdown is already in progress!"));
            return 0;
        }

        MinecraftServer server = source.getServer();
        countdownActive = true;

        final AtomicInteger stage = new AtomicInteger(0);
        final long startTick = server.overworld().getGameTime();

        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(new Object() {
            @SubscribeEvent
            public void onServerTick(net.minecraftforge.event.TickEvent.ServerTickEvent event) {
                if (event.phase != net.minecraftforge.event.TickEvent.Phase.END)
                    return;

                long elapsed = server.overworld().getGameTime() - startTick;
                int currentStage = stage.get();

                if (currentStage == 0 && elapsed >= 0) {
                    broadcastBold(server, "§e§l3");
                    stage.set(1);
                } else if (currentStage == 1 && elapsed >= 20) {
                    broadcastBold(server, "§e§l2");
                    stage.set(2);
                } else if (currentStage == 2 && elapsed >= 40) {
                    broadcastBold(server, "§e§l1");
                    stage.set(3);
                } else if (currentStage == 3 && elapsed >= 60) {
                    broadcastBold(server, "§6§lGO!!");
                    stage.set(4);
                    countdownActive = false;

                    net.minecraftforge.common.MinecraftForge.EVENT_BUS.unregister(this);
                }
            }
        });

        source.sendSuccess(() -> Component.literal("§eCountdown started!"), false);
        return 1;
    }

    private static void broadcastBold(MinecraftServer server, String message) {
        Component component = Component.literal(message);
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            player.sendSystemMessage(component);
        }
    }
}
