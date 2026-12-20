package net.hyper.silliestlib;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.hyper.silliestlib.utils.delay.ClientTickDelayScheduler;
import net.hyper.silliestlib.utils.delay.TickDelayScheduler;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class SilliestLib implements ModInitializer, ClientModInitializer {
	public static final String MOD_ID = "silliestlib";
	public static String CURRENT_MOD_ID = "fallback";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	public static void init(String modId, String displayName) {
		CURRENT_MOD_ID = modId;
		LOGGER.info("Loading SilliestLib for {}", displayName);
	}
	public static void init(String modId) {
		init(modId, modId);
	}
	public static Identifier cid(String path) {
		return Identifier.fromNamespaceAndPath(CURRENT_MOD_ID, path);
	}

	@Override
	public void onInitialize() {
		ServerTickEvents.END_SERVER_TICK.register(server -> TickDelayScheduler.tick());
	}
	@Override
	public void onInitializeClient() {
		ClientTickEvents.END_CLIENT_TICK.register(client -> ClientTickDelayScheduler.tick());
	}
}
