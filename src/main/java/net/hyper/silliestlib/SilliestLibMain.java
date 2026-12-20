package net.hyper.silliestlib;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.hyper.silliestlib.utils.delay.ClientTickDelayScheduler;
import net.hyper.silliestlib.utils.delay.TickDelayScheduler;

public class SilliestLibMain implements ModInitializer, ClientModInitializer {
    @Override
    public void onInitialize() {
        ServerTickEvents.END_SERVER_TICK.register(server -> TickDelayScheduler.tick());
    }
    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> ClientTickDelayScheduler.tick());
    }
}
