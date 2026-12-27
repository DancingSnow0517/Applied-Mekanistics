package me.ramidzkh.mekae2.data;

import java.util.Optional;

import net.minecraft.client.color.item.Constant;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.ModelProvider;
import net.minecraft.client.data.models.model.ItemModelUtils;
import net.minecraft.client.data.models.model.ModelTemplate;
import net.minecraft.client.data.models.model.ModelTemplates;
import net.minecraft.client.data.models.model.TextureMapping;
import net.minecraft.client.data.models.model.TextureSlot;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.registries.DeferredItem;

import me.ramidzkh.mekae2.AMItems;
import me.ramidzkh.mekae2.AppliedMekanistics;

import appeng.client.item.PortableCellColorTintSource;
import appeng.client.item.StorageCellStateTintSource;
import appeng.core.AppEng;

public class ItemModelProvider extends ModelProvider {

    private static final TextureSlot LAYER3 = TextureSlot.create("layer3");
    private static final TextureSlot TYPE = TextureSlot.create("type");

    private static final ModelTemplate FOUR_LAYERED_ITEM = new ModelTemplate(
            Optional.of(Identifier.withDefaultNamespace("item/generated")),
            Optional.empty(),
            TextureSlot.LAYER0, TextureSlot.LAYER1, TextureSlot.LAYER2, LAYER3);
    private static final ModelTemplate P2P_TUNNEL_BASE_ITEM = new ModelTemplate(
            Optional.of(AppEng.makeId("item/p2p_tunnel_base")),
            Optional.empty(),
            TYPE);
    private static final ModelTemplate P2P_TUNNEL_BASE_PART = new ModelTemplate(
            Optional.of(AppEng.makeId("part/p2p_tunnel_base")),
            Optional.empty(),
            TYPE);

    private static final Material STORAGE_CELL_LED = new Material(AppEng.makeId("item/storage_cell_led"));
    private static final Material PORTABLE_CELL_LED = new Material(AppEng.makeId("item/portable_cell_led"));
    private static final Material PORTABLE_CELL_FIELD = new Material(AppEng.makeId("item/portable_cell_screen"));
    private static final Material PORTABLE_CELL_HOUSING = new Material(
            AppliedMekanistics.id("item/portable_chemical_cell_housing"));
    private static final Material P2P_TUNNEL = new Material(AppliedMekanistics.id("part/p2p_tunnel_chemical"));

    public ItemModelProvider(PackOutput output) {
        super(output);
    }

    @Override
    protected void registerModels(BlockModelGenerators blockModels, ItemModelGenerators itemModels) {
        itemModels.generateFlatItem(AMItems.CHEMICAL_CELL_HOUSING.get(), ModelTemplates.FLAT_ITEM);

        for (var tier : AMItems.Tier.values()) {
            var cell = AMItems.get(tier);
            var portableCell = AMItems.getPortableCell(tier);
            cell(itemModels, cell, "item/" + cell.getId().getPath());
            portableCell(itemModels, portableCell, "item/" + portableCell.getId().getPath());
        }

        var p2pItemModel = P2P_TUNNEL_BASE_ITEM.create(
                AMItems.CHEMICAL_P2P_TUNNEL.get(),
                TextureMapping.singleSlot(TYPE, P2P_TUNNEL),
                itemModels.modelOutput);
        itemModels.itemModelOutput.accept(AMItems.CHEMICAL_P2P_TUNNEL.get(), ItemModelUtils.plainModel(p2pItemModel));

        P2P_TUNNEL_BASE_PART.create(
                AppliedMekanistics.id("part/chemical_p2p_tunnel"),
                TextureMapping.singleSlot(TYPE, P2P_TUNNEL),
                itemModels.modelOutput);
    }

    private void cell(ItemModelGenerators itemModels, DeferredItem<?> cell, String background) {
        var model = itemModels.generateLayeredItem(
                cell.get(),
                new Material(AppliedMekanistics.id(background)),
                STORAGE_CELL_LED);
        itemModels.itemModelOutput.accept(
                cell.get(),
                ItemModelUtils.tintedModel(
                        model,
                        new Constant(-1),
                        new StorageCellStateTintSource()));
    }

    private void portableCell(ItemModelGenerators itemModels, DeferredItem<?> portable, String background) {
        var model = FOUR_LAYERED_ITEM.create(
                portable.get(),
                TextureMapping.layered(
                        PORTABLE_CELL_HOUSING,
                        PORTABLE_CELL_LED,
                        PORTABLE_CELL_FIELD)
                        .put(LAYER3, new Material(AppliedMekanistics.id(background))),
                itemModels.modelOutput);
        itemModels.itemModelOutput.accept(
                portable.get(),
                ItemModelUtils.tintedModel(
                        model,
                        new Constant(-1),
                        new StorageCellStateTintSource(),
                        new PortableCellColorTintSource()));
    }
}
