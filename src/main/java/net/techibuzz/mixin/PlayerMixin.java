package net.techibuzz.mixin;

import com.mojang.authlib.GameProfile;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.level.Level;
import net.techibuzz.Unified;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Player.class)
public class PlayerMixin {
    @Shadow
    protected FoodData foodData;

    @Inject(method="<init>", at=@At("TAIL"))
    public void commonFoodData(Level level, GameProfile gameProfile, CallbackInfo ci) {
        this.foodData = Unified.commonFoodData;
    }
}
