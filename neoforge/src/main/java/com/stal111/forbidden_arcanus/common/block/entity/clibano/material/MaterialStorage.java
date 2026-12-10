package com.stal111.forbidden_arcanus.common.block.entity.clibano.material;

import com.mojang.serialization.Codec;
import it.unimi.dsi.fastutil.objects.Object2IntLinkedOpenHashMap;
import net.minecraft.core.Holder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.Mth;

import java.util.List;

public class MaterialStorage {

    public static final Codec<MaterialStorage> CODEC = MoltenMaterial.CODEC.listOf().xmap(
            list -> {
                var map = new Object2IntLinkedOpenHashMap<Holder<MoltenMaterialType>>();
                for (var material : list) {
                    map.put(material.type(), material.amount());
                }
                return new MaterialStorage(map);
            },
            MaterialStorage::getAll
    );

    public static final StreamCodec<RegistryFriendlyByteBuf, MaterialStorage> STREAM_CODEC = ByteBufCodecs.map(
            Object2IntLinkedOpenHashMap::new,
            MoltenMaterialType.STREAM_CODEC,
            ByteBufCodecs.INT
    ).map(MaterialStorage::new, storage -> storage.map);

    private final Object2IntLinkedOpenHashMap<Holder<MoltenMaterialType>> map;
    private int revision;

    public MaterialStorage(Object2IntLinkedOpenHashMap<Holder<MoltenMaterialType>> map) {
        this.map = map;
    }

    public static MaterialStorage createEmpty() {
        return new MaterialStorage(new Object2IntLinkedOpenHashMap<>());
    }

    public void insert(Holder<MoltenMaterialType> material, int amount) {
        int newAmount = Mth.clamp(this.map.getInt(material) + amount, 0, material.value().maxAmount());

        this.map.put(material, newAmount);
        this.revision++;
    }

    public void insert(MoltenMaterial material) {
        this.insert(material.type(), material.amount());
    }

    public void copyFrom(MaterialStorage other) {
        this.map.clear();
        this.map.putAll(other.map);
        this.revision++;
    }

    public int getRevision() {
        return this.revision;
    }

    public boolean canFit(MoltenMaterial material) {
        return this.map.getInt(material.type()) + material.amount() <= material.type().value().maxAmount();
    }

    public int getAmount(Holder<MoltenMaterialType> type) {
        return this.map.getInt(type);
    }

    public List<MoltenMaterial> getAll() {
        return map.object2IntEntrySet().stream()
                .map(entry -> new MoltenMaterial(entry.getKey(), entry.getIntValue()))
                .toList();
    }
}
