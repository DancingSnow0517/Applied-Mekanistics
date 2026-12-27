package me.ramidzkh.mekae2.ae2;

import java.util.ArrayList;
import java.util.List;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.data.AtlasIds;
import net.minecraft.network.chat.Component;
import net.minecraft.util.ARGB;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;

import appeng.client.api.AEKeyRenderer;
import appeng.client.api.AEKeyRendering;
import appeng.client.gui.style.Blitter;
import appeng.util.Platform;

public class AMChemicalStackRenderer implements AEKeyRenderer<MekanismKey, AMChemicalStackRenderer.RenderState> {

    public static void initialize(IEventBus bus) {
        bus.addListener((FMLClientSetupEvent event) -> event.enqueueWork(() -> {
            AEKeyRendering.register(MekanismKeyType.TYPE, MekanismKey.class, new AMChemicalStackRenderer());
        }));
    }

    private static TextureAtlasSprite getSprite(MekanismKey what) {
        return Minecraft.getInstance().getAtlasManager().getAtlasOrThrow(AtlasIds.BLOCKS)
                .getSprite(what.toResource().getChemical().icon());
    }

    @Override
    public void drawInGui(Minecraft minecraft, GuiGraphicsExtractor guiGraphics, int x, int y, MekanismKey what) {
        var chemical = what.toResource().getChemical();

        Blitter.sprite(getSprite(what))
                .colorRgb(chemical.tint())
                // Most fluid/chemical textures have transparency, but we want an opaque slot
                .blending(false)
                .dest(x, y, 16, 16)
                .blit(guiGraphics);
    }

    @Override
    public Class<RenderState> stateClass() {
        return RenderState.class;
    }

    @Override
    public RenderState createState() {
        return new RenderState();
    }

    @Override
    public void extract(RenderState state, MekanismKey what, Level level, int combinedLight) {
        state.color = what.toResource().getChemical().tint();
        state.sprite = getSprite(what);
    }

    @Override
    public void submit(PoseStack poseStack, RenderState state, SubmitNodeCollector collector, int combinedLight) {
        if (state.sprite == null) {
            return;
        }

        poseStack.pushPose();
        // Push it out of the block face a bit to avoid z-fighting
        poseStack.translate(0, 0, 0.01f);

        // y is flipped here
        var x0 = -0.5f;
        var y0 = 0.5f;
        var x1 = 0.5f;
        var y1 = -0.5f;

        var color = ARGB.opaque(state.color);
        var sprite = state.sprite;

        collector.submitCustomGeometry(poseStack, RenderTypes.entitySolid(sprite.atlasLocation()), (pose, buffer) -> {
            buffer.addVertex(pose, x0, y1, 0)
                    .setColor(color)
                    .setUv(sprite.getU0(), sprite.getV1())
                    .setOverlay(OverlayTexture.NO_OVERLAY)
                    .setLight(combinedLight)
                    .setNormal(0, 0, 1);
            buffer.addVertex(pose, x1, y1, 0)
                    .setColor(color)
                    .setUv(sprite.getU1(), sprite.getV1())
                    .setOverlay(OverlayTexture.NO_OVERLAY)
                    .setLight(combinedLight)
                    .setNormal(0, 0, 1);
            buffer.addVertex(pose, x1, y0, 0)
                    .setColor(color)
                    .setUv(sprite.getU1(), sprite.getV0())
                    .setOverlay(OverlayTexture.NO_OVERLAY)
                    .setLight(combinedLight)
                    .setNormal(0, 0, 1);
            buffer.addVertex(pose, x0, y0, 0)
                    .setColor(color)
                    .setUv(sprite.getU0(), sprite.getV0())
                    .setOverlay(OverlayTexture.NO_OVERLAY)
                    .setLight(combinedLight)
                    .setNormal(0, 0, 1);
        });
        poseStack.popPose();
    }

    @Override
    public List<Component> getTooltip(MekanismKey stack) {
        var minecraft = Minecraft.getInstance();
        var context = minecraft.level != null ? Item.TooltipContext.of(minecraft.level) : Item.TooltipContext.EMPTY;
        var tooltip = new ArrayList<>(
                stack.getStack().getTooltipLines(context, minecraft.player, TooltipFlag.NORMAL));

        if (tooltip.isEmpty()) {
            tooltip.add(stack.getDisplayName());
        }

        // Heuristic: If the last line doesn't include the modname, add it ourselves
        var modName = Platform.formatModName(stack.getModId());
        if (!tooltip.getLast().getString().equals(modName)) {
            tooltip.add(Component.literal(modName));
        }

        return tooltip;
    }

    public static final class RenderState {
        public int color;
        public TextureAtlasSprite sprite;
    }
}
