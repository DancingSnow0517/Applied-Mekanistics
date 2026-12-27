package me.ramidzkh.mekae2.ae2;

import org.jetbrains.annotations.Nullable;

import mekanism.api.chemical.ChemicalResource;

import appeng.api.behaviors.GenericInternalInventory;
import appeng.api.stacks.AEFluidKey;
import appeng.api.stacks.AEKey;
import appeng.api.stacks.AEKeyType;
import appeng.helpers.ResourceConversion;
import appeng.helpers.externalstorage.GenericStackInvHandler;

public class GenericStackChemicalStorage extends GenericStackInvHandler<ChemicalResource> {

    public static final ResourceConversion<ChemicalResource> CONVERSION = new ResourceConversion<>() {
        @Override
        public AEKeyType getKeyType() {
            return MekanismKeyType.TYPE;
        }

        @Override
        public ChemicalResource getVariant(@Nullable AEKey key) {
            return key instanceof MekanismKey mekanismKey ? mekanismKey.toResource() : ChemicalResource.EMPTY;
        }

        @Override
        @Nullable
        public AEKey getKey(ChemicalResource variant) {
            return MekanismKey.of(variant);
        }

        @Override
        public long getBaseSlotSize(ChemicalResource variant) {
            return 4L * AEFluidKey.AMOUNT_BUCKET;
        }
    };

    public GenericStackChemicalStorage(GenericInternalInventory inv) {
        super(CONVERSION, MekanismKeyType.TYPE, inv);
    }
}
