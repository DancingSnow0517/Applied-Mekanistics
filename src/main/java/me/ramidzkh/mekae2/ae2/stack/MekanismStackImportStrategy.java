package me.ramidzkh.mekae2.ae2.stack;

import com.google.common.primitives.Ints;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.neoforge.capabilities.BlockCapabilityCache;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.transaction.Transaction;

import me.ramidzkh.mekae2.MekCapabilities;
import me.ramidzkh.mekae2.ae2.MekanismKey;
import me.ramidzkh.mekae2.ae2.MekanismKeyType;
import mekanism.api.chemical.ChemicalResource;

import appeng.api.behaviors.StackImportStrategy;
import appeng.api.behaviors.StackTransferContext;
import appeng.api.config.Actionable;
import appeng.core.AELog;

public class MekanismStackImportStrategy implements StackImportStrategy {

    private final BlockCapabilityCache<ResourceHandler<ChemicalResource>, Direction> cache;

    public MekanismStackImportStrategy(ServerLevel level, BlockPos fromPos, Direction fromSide) {
        this.cache = BlockCapabilityCache.create(MekCapabilities.CHEMICAL.block(), level, fromPos, fromSide);
    }

    @Override
    public boolean transfer(StackTransferContext context) {
        if (!context.isKeyTypeEnabled(MekanismKeyType.TYPE)) {
            return false;
        }

        var handler = cache.getCapability();

        if (handler == null) {
            return false;
        }

        var remainingTransferAmount = context.getOperationsRemaining()
                * (long) MekanismKeyType.TYPE.getAmountPerOperation();

        var inv = context.getInternalStorage();

        // Try to find an extractable resource that fits our filter
        for (var i = 0; i < handler.size() && remainingTransferAmount > 0; i++) {
            var chemicalResource = handler.getResource(i);
            var resource = MekanismKey.of(chemicalResource);

            if (resource == null
                    || handler.getAmountAsLong(i) <= 0
                    // Regard a filter that is set on the bus
                    || context.isInFilter(resource) == context.isInverted()) {
                continue;
            }

            // Check how much of *this* resource we can actually insert into the network, it might be 0
            // if the cells are partitioned or there's not enough types left, etc.
            var amountForThisResource = inv.getInventory().insert(resource, remainingTransferAmount,
                    Actionable.SIMULATE,
                    context.getActionSource());

            if (amountForThisResource <= 0) {
                continue;
            }

            long amount;
            try (var tx = Transaction.open(null)) {
                amount = handler.extract(i, chemicalResource, Ints.saturatedCast(amountForThisResource), tx);
                tx.commit();
            }

            if (amount > 0) {
                var inserted = inv.getInventory().insert(resource, amount, Actionable.MODULATE,
                        context.getActionSource());

                if (inserted < amount) {
                    // Be nice and try to give the overflow back
                    var leftover = amount - inserted;
                    try (var tx = Transaction.open(null)) {
                        leftover -= handler.insert(i, chemicalResource, Ints.saturatedCast(leftover), tx);
                        tx.commit();
                    }

                    if (leftover > 0) {
                        AELog.warn("Extracted %dx%s from adjacent storage and voided it because network refused insert",
                                leftover, resource);
                    }
                }

                var opsUsed = Math.max(1, inserted / MekanismKeyType.TYPE.getAmountPerOperation());
                context.reduceOperationsRemaining(opsUsed);
                remainingTransferAmount -= inserted;
            }
        }

        return false;
    }
}
