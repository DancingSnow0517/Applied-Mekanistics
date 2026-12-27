package me.ramidzkh.mekae2.integration.jei;

import net.minecraft.resources.Identifier;

import me.ramidzkh.mekae2.AppliedMekanistics;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.registration.IRecipeCategoryRegistration;

import appeng.client.api.integrations.jei.IngredientConverters;

@JeiPlugin
public class AMJeiPlugin implements IModPlugin {

    @Override
    public Identifier getPluginUid() {
        return AppliedMekanistics.id("jei_plugin");
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        IngredientConverters.register(new ChemicalIngredientConverter());
    }
}
