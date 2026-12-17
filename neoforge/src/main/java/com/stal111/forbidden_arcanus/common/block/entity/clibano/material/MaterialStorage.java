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

    public static final Codec<MaterialStorage> CODEC = MoltenMaterial.CODEC.listOf().xmap(list -> {
        Object2IntLinkedOpenHashMap<Holder<MoltenMaterialType>> map = new Object2IntLinkedOpenHashMap<>();
        for (MoltenMaterial material : list) {
            map.put(material.type(), material.amount());
        }
        return new MaterialStorage(map);
    }, MaterialStorage::getAll);

    public static final StreamCodec<RegistryFriendlyByteBuf, MaterialStorage> STREAM_CODEC = ByteBufCodecs.map(
            Object2IntLinkedOpenHashMap::new, MoltenMaterialType.STREAM_CODEC, ByteBufCodecs.INT
    ).map(MaterialStorage::new, storage -> storage.map);

    private final Object2IntLinkedOpenHashMap<Holder<MoltenMaterialType>> map;

    public MaterialStorage(Object2IntLinkedOpenHashMap<Holder<MoltenMaterialType>> map) {
        this.map = map;
    }

    public static MaterialStorage createEmpty() {
        return new MaterialStorage(new Object2IntLinkedOpenHashMap<>());
    }

    public void insert(MoltenMaterial material) {
        int newAmount = Mth.clamp(this.map.getInt(material.type()) + material.amount(), 0, material.type().value().maxAmount());
        if (newAmount == 0) {
            this.map.removeInt(material.type());
        } else {
            this.map.put(material.type(), newAmount);
        }
    }

    public boolean canFit(MoltenMaterial material) {
        return this.map.getInt(material.type()) + material.amount() <= material.type().value().maxAmount();
    }

    public int getAmount(Holder<MoltenMaterialType> type) {
        return this.map.getInt(type);
    }

    public void replaceWith(MaterialStorage other) {
        this.map.clear();
        this.map.putAll(other.map);
    }

    public List<MoltenMaterial> getAll() {
        return this.map.object2IntEntrySet().stream().map(entry -> new MoltenMaterial(entry.getKey(), entry.getIntValue())).toList();
    }
}
