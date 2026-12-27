package me.ramidzkh.mekae2.integration.jei;

import org.jetbrains.annotations.Nullable;

import me.ramidzkh.mekae2.ae2.MekanismKey;
import mekanism.api.IMekanismAccess;
import mekanism.api.chemical.ChemicalStack;
import mezz.jei.api.ingredients.IIngredientType;

import appeng.api.stacks.GenericStack;
import appeng.client.api.integrations.jei.IngredientConverter;

public class ChemicalIngredientConverter implements IngredientConverter<ChemicalStack> {
    private final IIngredientType<ChemicalStack> ingredientType;

    public ChemicalIngredientConverter() {
        this.ingredientType = IMekanismAccess.INSTANCE.jeiHelper().getChemicalIngredientType();
    }

    @Override
    public IIngredientType<ChemicalStack> getIngredientType() {
        return ingredientType;
    }

    @Override
    public @Nullable ChemicalStack getIngredientFromStack(GenericStack genericStack) {
        if (genericStack.what() instanceof MekanismKey key) {
            return key.withAmount(Math.max(1, genericStack.amount()));
        }
        return null;
    }

    @Override
    public @Nullable GenericStack getStackFromIngredient(ChemicalStack chemicalStack) {
        var what = MekanismKey.of(chemicalStack);
        if (what == null) {
            return null;
        }
        return new GenericStack(what, chemicalStack.amount());
    }
}
