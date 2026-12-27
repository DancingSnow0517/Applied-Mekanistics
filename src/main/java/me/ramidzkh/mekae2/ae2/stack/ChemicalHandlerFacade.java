package me.ramidzkh.mekae2.ae2.stack;

import com.google.common.primitives.Ints;

import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.transaction.Transaction;

import me.ramidzkh.mekae2.AMText;
import me.ramidzkh.mekae2.ae2.MekanismKey;
import mekanism.api.chemical.ChemicalResource;

import appeng.api.config.Actionable;
import appeng.api.networking.security.IActionSource;
import appeng.api.stacks.AEKey;
import appeng.api.stacks.KeyCounter;
import appeng.api.storage.MEStorage;
import appeng.core.localization.GuiText;

public record ChemicalHandlerFacade(ResourceHandler<ChemicalResource> handler, boolean extractableOnly,
        Runnable changeListener) implements MEStorage {

    /**
     * Clamp reported values to avoid overflows when amounts get too close to Long.MAX_VALUE.
     */
    private static final long MAX_REPORTED_AMOUNT = 1L << 42;

    @Override
    public long insert(AEKey what, long amount, Actionable mode, IActionSource source) {
        if (!(what instanceof MekanismKey key)) {
            return 0;
        }

        int inserted;
        try (var tx = Transaction.open(null)) {
            inserted = handler.insert(key.toResource(), Ints.saturatedCast(amount), tx);
            if (mode == Actionable.MODULATE) {
                tx.commit();
            }
        }

        if (inserted > 0 && mode == Actionable.MODULATE) {
            this.changeListener.run();
        }

        return inserted;
    }

    @Override
    public long extract(AEKey what, long amount, Actionable mode, IActionSource source) {
        if (!(what instanceof MekanismKey key)) {
            return 0;
        }

        int extracted;
        try (var tx = Transaction.open(null)) {
            extracted = handler.extract(key.toResource(), Ints.saturatedCast(amount), tx);
            if (mode == Actionable.MODULATE) {
                tx.commit();
            }
        }

        if (extracted > 0 && mode == Actionable.MODULATE) {
            this.changeListener.run();
        }

        return extracted;
    }

    @Override
    public Component getDescription() {
        return GuiText.ExternalStorage.text(AMText.CHEMICALS.formatted());
    }

    @Override
    public void getAvailableStacks(KeyCounter out) {
        for (var i = 0; i < handler.size(); i++) {
            var resource = handler.getResource(i);
            var key = MekanismKey.of(resource);
            var amount = handler.getAmountAsLong(i);

            if (key == null || amount <= 0) {
                continue;
            }

            // Skip resources that cannot be extracted if that filter was enabled
            if (extractableOnly) {
                try (var tx = Transaction.open(null)) {
                    if (handler.extract(i, resource, 1, tx) <= 0) {
                        continue;
                    }
                }
            }

            out.add(key, Math.min(amount, MAX_REPORTED_AMOUNT));
        }
    }
}
