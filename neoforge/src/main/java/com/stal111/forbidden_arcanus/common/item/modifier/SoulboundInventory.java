package com.stal111.forbidden_arcanus.common.item.modifier;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/**
 * @author stal111
 * @since 19.05.2024
 */
public record SoulboundInventory(List<Entry> entries) {

    public static final SoulboundInventory EMPTY = new SoulboundInventory(List.of());

    public static final MapCodec<SoulboundInventory> CODEC = Entry.CODEC.listOf().fieldOf("soulbound_inventory").xmap(SoulboundInventory::new, SoulboundInventory::entries);

    public SoulboundInventory {
        entries = List.copyOf(entries);
    }

    public static SoulboundInventory create() {
        return EMPTY;
    }

    public static SoulboundInventory of(List<Entry> entries) {
        return entries.isEmpty() ? EMPTY : new SoulboundInventory(entries);
    }

    public boolean isEmpty() {
        return this.entries.isEmpty();
    }

    public record Entry(int slot, ItemStack stack) {

        public static final Codec<Entry> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Codec.INT.fieldOf("slot").forGetter(Entry::slot),
                ItemStack.CODEC.fieldOf("stack").forGetter(Entry::stack)
        ).apply(instance, Entry::new));
    }
}
