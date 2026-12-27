package me.ramidzkh.mekae2.ae2;

import java.util.List;
import java.util.Objects;

import com.google.common.primitives.Ints;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import org.jetbrains.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import mekanism.api.chemical.Chemical;
import mekanism.api.chemical.ChemicalInstance;
import mekanism.api.chemical.ChemicalResource;
import mekanism.api.chemical.ChemicalStack;
import mekanism.api.radiation.IRadiationManager;

import appeng.api.stacks.AEKey;
import appeng.api.stacks.AEKeyType;
import appeng.core.AELog;

public class MekanismKey extends AEKey {

    public static final MapCodec<MekanismKey> MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            ChemicalInstance.CHEMICAL_HOLDER_CODEC.fieldOf("id").forGetter(key -> key.resource.typeHolder()))
            .apply(instance, chemical -> MekanismKey.of(ChemicalResource.of(chemical))));
    public static final Codec<MekanismKey> CODEC = MAP_CODEC.codec();

    private final ChemicalResource resource;

    private MekanismKey(ChemicalResource resource) {
        this.resource = resource;
    }

    @Nullable
    public static MekanismKey of(ChemicalResource resource) {
        if (resource.isEmpty()) {
            return null;
        }

        return new MekanismKey(resource);
    }

    @Nullable
    public static MekanismKey of(ChemicalStack stack) {
        if (stack.isEmpty()) {
            return null;
        }

        return new MekanismKey(ChemicalResource.of(stack));
    }

    public ChemicalResource toResource() {
        return resource;
    }

    public ChemicalStack getStack() {
        return resource.toStack(1);
    }

    public ChemicalStack withAmount(long amount) {
        return resource.toStack(Ints.saturatedCast(amount));
    }

    @Override
    public AEKeyType getType() {
        return MekanismKeyType.TYPE;
    }

    @Override
    public AEKey dropSecondary() {
        return this;
    }

    @Nullable
    public static MekanismKey fromTag(ValueInput tag) {
        try {
            return tag.read(MAP_CODEC).orElseThrow();
        } catch (Exception e) {
            AELog.debug("Tried to load an invalid chemical key from NBT: %s", tag, e);
            return null;
        }
    }

    @Override
    public void toTag(ValueOutput tag) {
        tag.store(MAP_CODEC, this);
    }

    @Override
    public Object getPrimaryKey() {
        return resource.getChemical();
    }

    @Override
    public Identifier getId() {
        return resource.typeHolder().unwrapKey().orElseThrow().identifier();
    }

    @Override
    public void addDrops(long amount, List<ItemStack> drops, Level level, BlockPos pos) {
        IRadiationManager.INSTANCE.dumpRadiation(level, pos, resource, amount);
    }

    @Override
    protected Component computeDisplayName() {
        return Component.translatable(resource.getTranslationKey());
    }

    @SuppressWarnings("unchecked")
    @Override
    public boolean isTagged(TagKey<?> tag) {
        // This will just return false for incorrectly cast tags
        return resource.is((TagKey<Chemical>) tag);
    }

    @Override
    public <T> @Nullable T get(DataComponentType<T> type) {
        return null;
    }

    @Override
    public boolean hasComponents() {
        return false;
    }

    @Override
    public void writeToPacket(RegistryFriendlyByteBuf data) {
        ChemicalResource.STREAM_CODEC.encode(data, resource);
    }

    public static MekanismKey fromPacket(RegistryFriendlyByteBuf data) {
        return new MekanismKey(ChemicalResource.STREAM_CODEC.decode(data));
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (o == null || getClass() != o.getClass())
            return false;
        var that = (MekanismKey) o;
        return Objects.equals(resource, that.resource);
    }

    @Override
    public int hashCode() {
        return resource.hashCode();
    }

    @Override
    public String toString() {
        return "MekanismKey{" +
                "resource=" + resource +
                '}';
    }
}
