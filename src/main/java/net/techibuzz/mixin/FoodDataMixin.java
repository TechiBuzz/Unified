package net.techibuzz.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FoodData.class)
public class FoodDataMixin {
    @Inject(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerPlayer;heal(F)V", ordinal = 0, shift = At.Shift.AFTER))
    public void healAll1(ServerPlayer player, CallbackInfo ci, @Local(name = "level") ServerLevel level, @Local(name = "saturationSpent") float saturationSpent) {
        level.getPlayers(Player::isAlive).forEach(otherPlayer -> {
            if (!otherPlayer.getUUID().equals(player.getUUID())) {
                otherPlayer.heal(saturationSpent / 6.0F);
            }
        });
    }

    @Inject(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerPlayer;heal(F)V", ordinal = 1, shift = At.Shift.AFTER))
    public void healAll2(ServerPlayer player, CallbackInfo ci, @Local(name = "level") ServerLevel level) {
        level.getPlayers(Player::isAlive).forEach(otherPlayer -> {
            if (!otherPlayer.getUUID().equals(player.getUUID())) {
                otherPlayer.heal(1.0F);
            }
        });
    }

    @Inject(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerPlayer;hurtServer(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/damagesource/DamageSource;F)Z", shift = At.Shift.AFTER))
    public void hurtAll(ServerPlayer player, CallbackInfo ci, @Local(name = "level") ServerLevel level) {
        level.getPlayers(Player::isAlive).forEach(otherPlayer -> {
            if (!otherPlayer.getUUID().equals(player.getUUID())) {
                otherPlayer.hurtServer(level, player.damageSources().starve(), 1.0F);
            }
        });
    }
}
