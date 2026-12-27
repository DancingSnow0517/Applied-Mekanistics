package me.ramidzkh.mekae2;

import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.RegisterEvent;

import appeng.api.implementations.menuobjects.IPortableTerminal;
import appeng.client.InitScreens;
import appeng.client.gui.me.common.MEStorageScreen;
import appeng.menu.implementations.MenuTypeBuilder;
import appeng.menu.me.common.MEStorageMenu;

public class AMMenus {

    public static final MenuType<MEStorageMenu> PORTABLE_CHEMICAL_CELL_TYPE = MenuTypeBuilder
            .create(MEStorageMenu::new, IPortableTerminal.class)
            .build(AppliedMekanistics.id("portable_chemical_cell"));

    public static void initialize(IEventBus bus) {
    }

    @SuppressWarnings("RedundantTypeArguments")
    public static void initializeClient(IEventBus bus) {
        bus.addListener((RegisterEvent event) -> {
            event.register(ClientRegistries.MENU_SCREEN, helper -> {
                InitScreens.<MEStorageMenu, MEStorageScreen<MEStorageMenu>>register(
                        (type, constructor) -> helper.register(BuiltInRegistries.MENU.getKey(type), constructor),
                        PORTABLE_CHEMICAL_CELL_TYPE,
                        MEStorageScreen::new,
                        "/screens/terminals/portable_chemical_cell.json");
            });
        });
    }
}
