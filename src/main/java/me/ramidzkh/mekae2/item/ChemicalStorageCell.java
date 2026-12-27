package me.ramidzkh.mekae2.item;

import net.minecraft.world.item.ItemStack;

import me.ramidzkh.mekae2.ae2.MekanismKey;
import me.ramidzkh.mekae2.ae2.MekanismKeyType;
import mekanism.api.chemical.ChemicalAttributeValidator;

import appeng.api.stacks.AEKey;
import appeng.items.storage.BasicStorageCell;
import appeng.items.storage.StorageTier;

public class ChemicalStorageCell extends BasicStorageCell {

    public static final int TOTAL_TYPES = 18;

    public ChemicalStorageCell(Properties properties, StorageTier tier) {
        super(properties, tier.idleDrain(), tier.bytes() / 1024, tier.bytes() / 128, TOTAL_TYPES, MekanismKeyType.TYPE);
    }

    @Override
    public boolean isBlackListed(ItemStack cellItem, AEKey requestedAddition) {
        if (requestedAddition instanceof MekanismKey key) {
            // Disallow storage cells to contain radioactive stuff
            return !ChemicalAttributeValidator.DEFAULT.process(key.toResource());
        }

        return true;
    }
}
