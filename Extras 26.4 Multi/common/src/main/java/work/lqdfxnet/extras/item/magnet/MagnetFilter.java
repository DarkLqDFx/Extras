package work.lqdfxnet.extras.item.magnet;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import work.lqdfxnet.extras.block.filteredhopper.FilteredHopperBlockEntity;

/**
 * The Tier 3 magnet's filter: up to 9 items, used as a whitelist or a blacklist. Stored on the magnet.
 * Items match by the same rules as the Filtered Hopper (wear is ignored).
 */
public record MagnetFilter(ItemContainerContents items, boolean whitelist) {

    public static final int SIZE = 9;

    // An empty blacklist: picks up everything
    public static final MagnetFilter DEFAULT = new MagnetFilter(ItemContainerContents.EMPTY, false);

    public static final Codec<MagnetFilter> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            ItemContainerContents.CODEC.optionalFieldOf("items", ItemContainerContents.EMPTY).forGetter(MagnetFilter::items),
            Codec.BOOL.optionalFieldOf("whitelist", false).forGetter(MagnetFilter::whitelist)
    ).apply(instance, MagnetFilter::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, MagnetFilter> STREAM_CODEC = StreamCodec.composite(
            ItemContainerContents.STREAM_CODEC, MagnetFilter::items,
            ByteBufCodecs.BOOL, MagnetFilter::whitelist,
            MagnetFilter::new);

    /** The filter items as 9 stacks, with empty ones for the empty slots. */
    public NonNullList<ItemStack> toList() {
        NonNullList<ItemStack> stacks = NonNullList.withSize(SIZE, ItemStack.EMPTY);
        this.items.copyInto(stacks);
        return stacks;
    }

    /** Whether the magnet may pick this up. An empty whitelist allows nothing. */
    public boolean allows(ItemStack stack) {
        if (this.items.equals(ItemContainerContents.EMPTY)) return !this.whitelist;
        for (ItemStack filterItem : this.toList()) {
            if (FilteredHopperBlockEntity.matches(filterItem, stack)) return this.whitelist;
        }
        return !this.whitelist;
    }
}
