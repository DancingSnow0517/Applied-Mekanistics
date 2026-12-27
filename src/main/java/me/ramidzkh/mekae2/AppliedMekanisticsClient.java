package me.ramidzkh.mekae2;

import net.neoforged.bus.api.IEventBus;

import me.ramidzkh.mekae2.ae2.AMChemicalStackRenderer;

public class AppliedMekanisticsClient {

    public static void initialize(IEventBus bus) {
        AMMenus.initializeClient(bus);
        AMChemicalStackRenderer.initialize(bus);
    }
}
