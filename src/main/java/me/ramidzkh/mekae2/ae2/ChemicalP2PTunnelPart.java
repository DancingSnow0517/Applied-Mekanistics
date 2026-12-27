package me.ramidzkh.mekae2.ae2;

import me.ramidzkh.mekae2.MekCapabilities;
import mekanism.api.chemical.ChemicalResource;

import appeng.api.parts.IPartItem;
import appeng.parts.p2p.ResourceHandlerP2PTunnelPart;

public class ChemicalP2PTunnelPart extends ResourceHandlerP2PTunnelPart<ChemicalP2PTunnelPart, ChemicalResource> {

    public ChemicalP2PTunnelPart(IPartItem<?> partItem) {
        super(partItem, MekCapabilities.CHEMICAL.block(), ChemicalResource.EMPTY, MekanismKeyType.TYPE);
    }
}
