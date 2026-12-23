package work.lqdfxnet.lqdfxsextras.block.stonecrusher;

import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

/*
 * A "window" onto chosen slots of one or more handlers, with insert/extract rules per slot.
 * This is what hoppers and ducts see on a given face of the block.
 *
 * The block entity's own code still uses inputSlots/outputSlots directly,
 * so these rules only apply to automation, not to the crusher itself.
 *
 * Usage:
 *   SlotAccessHandler.builder()
 *       .insert(inputSlots, this::isFuel, SLOT_FUEL)         // may put fuel in
 *       .extract(outputSlots, 0, 1, 2)                       // may take anything out
 *       .extract(inputSlots, r -> !isFuel(r), SLOT_FUEL)     // may take only non-fuel out
 *       .build();
 */
public class SlotAccessHandler implements ResourceHandler<ItemResource> {

    /** One exposed slot: which handler, which index, and what automation may do with it. */
    private record Entry(ResourceHandler<ItemResource> backing, int index,
                         @Nullable Predicate<ItemResource> insertFilter,   // null = no inserting
                         @Nullable Predicate<ItemResource> extractFilter) { // null = no extracting
    }

    private final Entry[] entries;

    private SlotAccessHandler(List<Entry> entries) {
        this.entries = entries.toArray(new Entry[0]);
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private final List<Entry> entries = new ArrayList<>();

        /** Automation may put items into these slots (only ones the filter accepts). */
        public Builder insert(ResourceHandler<ItemResource> backing, Predicate<ItemResource> filter, int... slots) {
            for (int slot : slots) entries.add(new Entry(backing, slot, filter, null));
            return this;
        }

        /** Automation may take anything out of these slots. */
        public Builder extract(ResourceHandler<ItemResource> backing, int... slots) {
            return extract(backing, resource -> true, slots);
        }

        /** Automation may take items out of these slots, but only ones the filter accepts. */
        public Builder extract(ResourceHandler<ItemResource> backing, Predicate<ItemResource> filter, int... slots) {
            for (int slot : slots) entries.add(new Entry(backing, slot, null, filter));
            return this;
        }

        public SlotAccessHandler build() {
            return new SlotAccessHandler(entries);
        }
    }

    @Override
    public int size() {
        return entries.length;
    }

    @Override
    public @NonNull ItemResource getResource(int index) {
        Entry e = entries[index];
        return e.backing().getResource(e.index());
    }

    @Override
    public long getAmountAsLong(int index) {
        Entry e = entries[index];
        return e.backing().getAmountAsLong(e.index());
    }

    @Override
    public long getCapacityAsLong(int index, @NonNull ItemResource resource) {
        Entry e = entries[index];
        return e.backing().getCapacityAsLong(e.index(), resource);
    }

    @Override
    public boolean isValid(int index, @NonNull ItemResource resource) {
        Entry e = entries[index];
        return e.insertFilter() != null && e.insertFilter().test(resource)
                && e.backing().isValid(e.index(), resource);
    }

    @Override
    public int insert(int index, @NonNull ItemResource resource, int amount, @NonNull TransactionContext transaction) {
        Entry e = entries[index];
        if (e.insertFilter() == null || !e.insertFilter().test(resource)) {
            return 0;
        }
        return e.backing().insert(e.index(), resource, amount, transaction);
    }

    @Override
    public int extract(int index, @NonNull ItemResource resource, int amount, @NonNull TransactionContext transaction) {
        Entry e = entries[index];
        if (e.extractFilter() == null || !e.extractFilter().test(resource)) {
            return 0;
        }
        return e.backing().extract(e.index(), resource, amount, transaction);
    }
}
