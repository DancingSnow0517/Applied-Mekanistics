package me.ramidzkh.mekae2.ae2;

import com.google.common.primitives.Ints;

import org.jetbrains.annotations.Nullable;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.transaction.Transaction;

import me.ramidzkh.mekae2.MekCapabilities;
import mekanism.api.chemical.ChemicalResource;

import appeng.api.behaviors.ContainerItemStrategy;
import appeng.api.config.Actionable;
import appeng.api.stacks.GenericStack;

public class ChemicalContainerItemStrategy
        implements ContainerItemStrategy<MekanismKey, ResourceHandler<ChemicalResource>> {

    @Override
    @Nullable
    public GenericStack getContainedStack(ItemStack stack) {
        if (stack.isEmpty()) {
            return null;
        }

        var handler = ItemAccess.forStack(stack).getCapability(MekCapabilities.CHEMICAL.item());
        if (handler != null) {
            return getExtractableContent(handler);
        }

        return null;
    }

    @Override
    @Nullable
    public ResourceHandler<ChemicalResource> findCarriedContext(Player player, AbstractContainerMenu menu) {
        return ItemAccess.forPlayerCursor(player, menu).getCapability(MekCapabilities.CHEMICAL.item());
    }

    @Override
    @Nullable
    public ResourceHandler<ChemicalResource> findPlayerSlotContext(Player player, int slot) {
        return ItemAccess.forPlayerSlot(player, slot).getCapability(MekCapabilities.CHEMICAL.item());
    }

    @Override
    public long extract(ResourceHandler<ChemicalResource> context, MekanismKey what, long amount, Actionable mode) {
        try (var tx = Transaction.open(null)) {
            int extracted = context.extract(what.toResource(), Ints.saturatedCast(amount), tx);
            if (mode == Actionable.MODULATE) {
                tx.commit();
            }
            return extracted;
        }
    }

    @Override
    public long insert(ResourceHandler<ChemicalResource> context, MekanismKey what, long amount, Actionable mode) {
        try (var tx = Transaction.open(null)) {
            int inserted = context.insert(what.toResource(), Ints.saturatedCast(amount), tx);
            if (mode == Actionable.MODULATE) {
                tx.commit();
            }
            return inserted;
        }
    }

    @Override
    public void playFillSound(Player player, MekanismKey what) {
        player.playSound(SoundEvents.BUCKET_FILL);
    }

    @Override
    public void playEmptySound(Player player, MekanismKey what) {
        player.playSound(SoundEvents.BUCKET_EMPTY);
    }

    @Override
    @Nullable
    public GenericStack getExtractableContent(ResourceHandler<ChemicalResource> context) {
        try (var tx = Transaction.open(null)) {
            for (int i = 0; i < context.size(); i++) {
                var resource = context.getResource(i);
                var key = MekanismKey.of(resource);
                if (key == null) {
                    continue;
                }

                int extracted = context.extract(i, resource, Integer.MAX_VALUE, tx);
                if (extracted > 0) {
                    return new GenericStack(key, extracted);
                }
            }
        }

        return null;
    }
}
