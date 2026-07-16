package net.techibuzz;

import net.fabricmc.api.ModInitializer;

import net.minecraft.world.food.FoodData;
import net.techibuzz.event.ModEvents;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Unified implements ModInitializer {
	public static final String MOD_ID = "unified";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	public static FoodData commonFoodData = new FoodData();

	@Override
	public void onInitialize() {
		LOGGER.info("[Unified] -> Locked and Loaded!");

		ModEvents.registerModEvents();
		commonFoodData.setFoodLevel(5);
	}
}
