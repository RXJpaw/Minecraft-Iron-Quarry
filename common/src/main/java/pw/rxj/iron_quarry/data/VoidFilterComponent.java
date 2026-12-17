package pw.rxj.iron_quarry.data;

import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.handler.codec.DecoderException;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.Util;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jetbrains.annotations.Nullable;
import pw.rxj.iron_quarry.types.VoidFilterMode;
import pw.rxj.iron_quarry.util.ItemTagHashes;
import pw.rxj.iron_quarry.util.ItemUtil;

import java.util.*;

public class VoidFilterComponent {
    //The size must be a multiple of 9 to fit the column size of 9 in the gui!
    public static final int SIZE = 27;
    public static final int COLUMNS = 9;
    public static final int ROWS = SIZE / COLUMNS;
    public static final VoidFilterComponent EMPTY = new VoidFilterComponent(Map.of(), VoidFilterMode.DESTROY_LISTED);

    private final Map<Integer, Entry> entries;
    private final VoidFilterMode mode;

    private VoidFilterComponent(Map<Integer, Entry> entries, VoidFilterMode mode) {
        this.entries = entries;
        this.mode = mode;
    }
    public static VoidFilterComponent of(Map<Integer, Entry> entries, VoidFilterMode mode) {
        return new VoidFilterComponent(Map.copyOf(entries), mode);
    }
    public static VoidFilterComponent from(ItemStack stack) {
        return stack.getOrDefault(ZComponents.VOID_FILTER, EMPTY);
    }

    @Override
    public boolean equals(Object o) {
        if(this == o) return true;
        return o instanceof VoidFilterComponent other && this.mode == other.mode && this.entries.equals(other.entries);
    }
    @Override
    public int hashCode() {
        return Objects.hash(this.entries, this.mode);
    }

    //Contents
    public @Nullable Entry getEntry(int slot) {
        return this.entries.get(slot);
    }
    public List<Entry> getSortedEntries() {
        return this.toEntries().stream().map(Pair::getSecond).toList();
    }
    public boolean isEmpty() {
        return this.entries.isEmpty();
    }
    public VoidFilterMode getMode() {
        return this.mode;
    }

    //Filtering
    public boolean hasUsableEntries() {
        return this.entries.values().stream().anyMatch(Entry::isUsable);
    }
    public boolean matches(ItemStack stack) {
        return this.entries.values().stream().anyMatch(entry -> entry.matches(stack));
    }

    //Tags
    public boolean hasChangedTags() {
        return this.entries.values().stream().anyMatch(Entry::isTagChanged);
    }
    public VoidFilterComponent withConfirmedTags() {
        Map<Integer, Entry> entries = new HashMap<>();
        this.entries.forEach((slot, entry) -> entries.put(slot, entry.withConfirmedTag()));

        return of(entries, this.mode);
    }

    //Editing
    public VoidFilterComponent withEntry(int slot, @Nullable Entry entry) {
        Map<Integer, Entry> entries = new HashMap<>(this.entries);

        if(entry == null) {
            entries.remove(slot);
        } else {
            entries.put(slot, entry);
        }

        return of(entries, this.mode);
    }
    public VoidFilterComponent withMode(VoidFilterMode mode) {
        return new VoidFilterComponent(this.entries, mode);
    }

    //Codecs
    private static VoidFilterComponent fromEntries(List<Pair<Integer, Entry>> entries, VoidFilterMode mode) {
        Map<Integer, Entry> slots = new HashMap<>();
        entries.stream()
                .filter(entry -> !entry.getSecond().isAir())
                .forEach(entry -> slots.put(entry.getFirst(), entry.getSecond()));

        return of(slots, mode);
    }
    private List<Pair<Integer, Entry>> toEntries() {
        return this.entries.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .map(entry -> Pair.of(entry.getKey(), entry.getValue()))
                .toList();
    }

    private static VoidFilterComponent read(RegistryFriendlyByteBuf buf) {
        Map<Integer, Entry> slots = new HashMap<>();
        int size = buf.readVarInt();
        if(size > SIZE) throw new DecoderException("Too many void filter entries: " + size);

        for (int i = 0; i < size; i++) {
            int slot = buf.readVarInt();
            if(slot < 0 || slot >= SIZE) throw new DecoderException("Invalid void filter slot: " + slot);

            Identifier itemId = Identifier.STREAM_CODEC.decode(buf);
            TagKey<Item> tag = buf.readBoolean() ? TagKey.create(Registries.ITEM, Identifier.STREAM_CODEC.decode(buf)) : null;
            Integer tagHash = null;
            if(tag != null && buf.readBoolean()) tagHash = buf.readInt();

            Entry entry = Entry.of(itemId, tag, tagHash);
            if(!entry.isAir()) slots.put(slot, entry);
        }

        return of(slots, VoidFilterMode.PACKET_CODEC.decode(buf));
    }
    private void write(RegistryFriendlyByteBuf buf) {
        List<Pair<Integer, Entry>> entries = this.toEntries();
        buf.writeVarInt(entries.size());

        for (Pair<Integer, Entry> entry : entries) {
            TagKey<Item> tag = entry.getSecond().getTag();
            Integer tagHash = entry.getSecond().getTagHash();

            buf.writeVarInt(entry.getFirst());
            Identifier.STREAM_CODEC.encode(buf, entry.getSecond().getItemId());
            buf.writeBoolean(tag != null);
            if(tag != null) {
                Identifier.STREAM_CODEC.encode(buf, tag.location());
                buf.writeBoolean(tagHash != null);
                if(tagHash != null) buf.writeInt(tagHash);
            }
        }

        VoidFilterMode.PACKET_CODEC.encode(buf, this.getMode());
    }

    private static final Codec<Pair<Integer, Entry>> ENTRY_CODEC = RecordCodecBuilder.create(instance -> instance.group(
            ExtraCodecs.intRange(0, SIZE - 1).fieldOf("slot").forGetter(Pair::getFirst),
            Identifier.CODEC.fieldOf("item").forGetter(entry -> entry.getSecond().getItemId()),
            TagKey.codec(Registries.ITEM).optionalFieldOf("tag").forGetter(entry -> Optional.ofNullable(entry.getSecond().getTag())),
            Codec.INT.optionalFieldOf("tag_hash").forGetter(entry -> Optional.ofNullable(entry.getSecond().getTagHash()))
            ).apply(instance, (slot, itemId, tag, tagHash) -> Pair.of(slot, Entry.of(itemId, tag.orElse(null), tagHash.orElse(null))))
    );
    public static final Codec<VoidFilterComponent> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            ENTRY_CODEC.listOf().fieldOf("entries").forGetter(VoidFilterComponent::toEntries),
            VoidFilterMode.CODEC.lenientOptionalFieldOf("mode", VoidFilterMode.DESTROY_LISTED).forGetter(VoidFilterComponent::getMode)
            ).apply(instance, VoidFilterComponent::fromEntries)
    );
    public static final StreamCodec<RegistryFriendlyByteBuf, VoidFilterComponent> PACKET_CODEC = StreamCodec.ofMember(VoidFilterComponent::write, VoidFilterComponent::read);

    public static class Entry {
        private final Identifier itemId;
        private final Holder<Item> item;
        private final @Nullable TagKey<Item> tag;
        private final @Nullable Integer tagHash;

        private Entry(Identifier itemId, @Nullable TagKey<Item> tag, @Nullable Integer tagHash) {
            this.itemId = itemId;
            this.item = BuiltInRegistries.ITEM.wrapAsHolder(BuiltInRegistries.ITEM.getValue(itemId));
            this.tag = tag;
            this.tagHash = tag == null ? null : tagHash;
        }
        public static Entry of(Holder<Item> item, @Nullable TagKey<Item> tag) {
            return new Entry(BuiltInRegistries.ITEM.getKey(item.value()), tag, tag == null ? null : ItemTagHashes.get(tag));
        }
        public static Entry of(Identifier itemId, @Nullable TagKey<Item> tag, @Nullable Integer tagHash) {
            return new Entry(itemId, tag, tagHash);
        }

        @Override
        public boolean equals(Object o) {
            if(this == o) return true;
            return o instanceof Entry other && this.itemId.equals(other.itemId) && Objects.equals(this.tag, other.tag) && Objects.equals(this.tagHash, other.tagHash);
        }
        @Override
        public int hashCode() {
            return Objects.hash(this.itemId, this.tag, this.tagHash);
        }

        public Identifier getItemId() {
            return this.itemId;
        }
        public Holder<Item> getItem() {
            return this.item;
        }
        public boolean isAir() {
            return this.itemId.equals(BuiltInRegistries.ITEM.getDefaultKey());
        }
        public boolean isMissingItem() {
            return this.item.value() == Items.AIR && !this.isAir();
        }

        //Tags
        public @Nullable TagKey<Item> getTag() {
            return this.tag;
        }
        public @Nullable Integer getTagHash() {
            return this.tagHash;
        }
        public boolean hasTag() {
            return this.tag != null;
        }
        public boolean isTagChanged() {
            return this.hasTag() && !Objects.equals(this.tagHash, ItemTagHashes.get(this.tag));
        }
        public boolean isTagStale() {
            return this.hasTag() && !this.isMissingItem() && !this.item.is(this.tag);
        }
        public Entry withConfirmedTag() {
            return this.hasTag() ? of(this.itemId, this.tag, ItemTagHashes.get(this.tag)) : this;
        }

        //Filtering
        public boolean isUsable() {
            return this.hasTag() || !this.isMissingItem();
        }
        public boolean matches(ItemStack stack) {
            return this.hasTag() ? stack.is(this.tag) : stack.is(this.item);
        }

        //Display
        public ItemStack getStack() {
            return this.isMissingItem() ? Items.BARRIER.getDefaultInstance() : this.item.value().getDefaultInstance();
        }
        public ItemStack getDisplayStack() {
            if(!this.hasTag() || this.isMissingItem()) return this.getStack();

            List<Item> tagItems = ItemUtil.getItemsIn(this.tag);
            if(tagItems.isEmpty()) return this.getStack();

            int index = (int) (Util.getMillis() / 1000 % tagItems.size());

            return tagItems.get(index).getDefaultInstance();
        }
    }
}
