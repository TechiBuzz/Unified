package net.techibuzz.mixin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.LocalCapture;

@Mixin(FoodData.class)
public class FoodDataMixin {
    @Inject(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerPlayer;heal(F)V", ordinal = 0, shift = At.Shift.AFTER), locals = LocalCapture.CAPTURE_FAILHARD)
    public void healAll1(ServerPlayer player, CallbackInfo ci, ServerLevel level, Difficulty difficulty, boolean naturalRegen, float saturationSpent) {
        for (ServerPlayer otherPlayer : level.getPlayers(Player::isAlive)) {
            if (!otherPlayer.getUUID().equals(player.getUUID())) {
                otherPlayer.heal(saturationSpent / 6.0F);
            }
        }
    }

    @Inject(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerPlayer;heal(F)V", ordinal = 1, shift = At.Shift.AFTER), locals = LocalCapture.CAPTURE_FAILHARD)
    public void healAll2(ServerPlayer player, CallbackInfo ci, ServerLevel level) {
        for (ServerPlayer otherPlayer : level.getPlayers(Player::isAlive)) {
            if (!otherPlayer.getUUID().equals(player.getUUID())) {
                otherPlayer.heal(1.0F);
            }
        }
    }

    @Inject(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerPlayer;hurtServer(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/damagesource/DamageSource;F)Z", shift = At.Shift.AFTER), locals = LocalCapture.CAPTURE_FAILHARD)
    public void hurtAll(ServerPlayer player, CallbackInfo ci, ServerLevel level) {
        for (ServerPlayer otherPlayer : level.getPlayers(Player::isAlive)) {
            if (!otherPlayer.getUUID().equals(player.getUUID())) {
                otherPlayer.hurtServer(level, player.damageSources().starve(), 1.0F);
            }
        }
    }
}
