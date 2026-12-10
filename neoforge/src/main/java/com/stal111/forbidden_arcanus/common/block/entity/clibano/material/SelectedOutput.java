package com.stal111.forbidden_arcanus.common.block.entity.clibano.material;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.crafting.Recipe;

public sealed interface SelectedOutput {

    Codec<SelectedOutput> CODEC = Codec.either(MoltenMaterialType.CODEC, ResourceKey.codec(Registries.RECIPE))
            .xmap(SelectedOutput::fromEither, SelectedOutput::toEither);

    StreamCodec<RegistryFriendlyByteBuf, SelectedOutput> STREAM_CODEC = ByteBufCodecs.either(
            MoltenMaterialType.STREAM_CODEC,
            ResourceKey.streamCodec(Registries.RECIPE)
    ).map(SelectedOutput::fromEither, SelectedOutput::toEither);

    private static SelectedOutput fromEither(Either<Holder<MoltenMaterialType>, ResourceKey<Recipe<?>>> either) {
        return either.map(Material::new, Alloy::new);
    }

    private Either<Holder<MoltenMaterialType>, ResourceKey<Recipe<?>>> toEither() {
        return switch (this) {
            case Material(var type) -> Either.left(type);
            case Alloy(var recipe) -> Either.right(recipe);
        };
    }

    record Material(Holder<MoltenMaterialType> type) implements SelectedOutput {
    }

    record Alloy(ResourceKey<Recipe<?>> recipe) implements SelectedOutput {
    }
}
