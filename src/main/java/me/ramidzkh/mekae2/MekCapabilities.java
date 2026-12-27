package me.ramidzkh.mekae2;

import org.jetbrains.annotations.Nullable;

import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.capabilities.BlockCapability;
import net.neoforged.neoforge.capabilities.ItemCapability;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.access.ItemAccess;

import mekanism.api.MekanismAPI;
import mekanism.api.chemical.ChemicalResource;

public class MekCapabilities {

    private MekCapabilities() {
    }

    public static final CapSet<ResourceHandler<ChemicalResource>> CHEMICAL = new CapSet<>(rl("chemical_handler"),
            ResourceHandler.asClass());

    public record CapSet<T>(BlockCapability<T, @Nullable Direction> block, ItemCapability<T, ItemAccess> item) {
        public CapSet(Identifier name, Class<T> handlerClass) {
            this(BlockCapability.createSided(name, handlerClass),
                    ItemCapability.create(name, handlerClass, ItemAccess.class));
        }
    }

    private static Identifier rl(String path) {
        return Identifier.fromNamespaceAndPath(MekanismAPI.MEKANISM_MODID, path);
    }
}
