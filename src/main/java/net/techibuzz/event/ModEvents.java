package net.techibuzz.event;

import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ModEvents {

    public static void registerModEvents() {
        // Set everyone's health to lowest among all to prevent "cheating" using logout
        ServerPlayerEvents.JOIN.register(player -> {
            if (player.level() instanceof ServerLevel level) {
                List<Float> allPlayerHealths = new ArrayList<>();
                level.getPlayers(Player::isAlive).forEach(serverPlayer -> allPlayerHealths.add(serverPlayer.getHealth()));

                float minHealth = Collections.min(allPlayerHealths);
                level.getPlayers(Player::isAlive).forEach(serverPlayer -> serverPlayer.setHealth(minHealth));
            }
        });

        // Share damage taken
        ServerLivingEntityEvents.AFTER_DAMAGE.register((entity, source, baseDamageTaken, _, _) -> {
            if (entity instanceof ServerPlayer player) {
                ServerLevel level = player.level();

                for (ServerPlayer otherPlayer : level.getPlayers(Player::isAlive)) {
                    if (otherPlayer.getUUID() != player.getUUID()) {
                        otherPlayer.hurtServer(level, source, baseDamageTaken);
                    }
                }
            }
        });

        // Share death
        ServerLivingEntityEvents.AFTER_DEATH.register((entity, _) -> {
            if (entity instanceof ServerPlayer player) {
                ServerLevel level = player.level();

                // Reset hunger manually cuz it doesn't automatically for some reason
                player.getFoodData().setFoodLevel(20);

                for (ServerPlayer otherPlayer : level.getPlayers(Player::isAlive)) {
                    if (otherPlayer.getUUID() != player.getUUID()) {
                        otherPlayer.kill(level);
                    }
                }
            }
        });
    }
}