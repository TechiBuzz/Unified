package net.techibuzz.event;

import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ModEvents {

    private static boolean takingDamage = false;

    public static void registerModEvents() {
        // Set everyone's health to lowest among all to prevent "cheating" using logout
        ServerPlayerEvents.JOIN.register(player -> {
            if (player.level() instanceof ServerLevel level) {
                MinecraftServer server = level.getServer();

                List<ServerPlayer> alivePlayers = server.getPlayerList().getPlayers().stream().filter(Player::isAlive).toList();
                if (alivePlayers.isEmpty()) return;

                List<Float> allPlayerHealths = new ArrayList<>();
                alivePlayers.forEach(serverPlayer -> allPlayerHealths.add(serverPlayer.getHealth()));

                float minHealth = Collections.min(allPlayerHealths);
                alivePlayers.forEach(serverPlayer -> serverPlayer.setHealth(minHealth));
            }
        });


        // Share damage taken
        ServerLivingEntityEvents.AFTER_DAMAGE.register((entity, source, _, damageTaken, _) -> {
            if (takingDamage) return;
            if (entity instanceof ServerPlayer player) {
                ServerLevel level = player.level();
                MinecraftServer server = level.getServer();

                takingDamage = true;
                for (ServerPlayer otherPlayer : server.getPlayerList().getPlayers()) {
                    if (otherPlayer.isAlive() && !otherPlayer.getUUID().equals(player.getUUID())) {
                        otherPlayer.hurtServer(level, source, damageTaken);
                    }
                }

                takingDamage = false;
            }
        });

        // Share death
        ServerLivingEntityEvents.AFTER_DEATH.register((entity, _) -> {
            if (entity instanceof ServerPlayer player) {
                ServerLevel level = player.level();
                MinecraftServer server = level.getServer();

                // Reset hunger manually cuz it doesn't automatically for some reason
                player.getFoodData().setFoodLevel(20);

                for (ServerPlayer otherPlayer : server.getPlayerList().getPlayers()) {
                    if (otherPlayer.isAlive() &&  !otherPlayer.getUUID().equals(player.getUUID())) {
                        otherPlayer.kill(level);
                    }
                }
            }
        });
    }
}