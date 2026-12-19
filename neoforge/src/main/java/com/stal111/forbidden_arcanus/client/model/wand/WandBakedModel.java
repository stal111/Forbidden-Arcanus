package com.stal111.forbidden_arcanus.client.model.wand;

import com.stal111.forbidden_arcanus.common.item.wand.WandMaterial;
import com.stal111.forbidden_arcanus.core.init.ModDataComponents;
import com.stal111.forbidden_arcanus.core.registry.FARegistries;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.BlockModelRotation;
import net.minecraft.client.resources.model.Material;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.BakedModelWrapper;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.neoforged.neoforge.client.model.geometry.UnbakedGeometryHelper;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class WandBakedModel extends BakedModelWrapper<BakedModel> {

    private final Overrides overrides = new Overrides();

    public WandBakedModel(BakedModel base) {
        super(base);
    }

    @Override
    public @NotNull ItemOverrides getOverrides() {
        return this.overrides;
    }

    private class Overrides extends ItemOverrides {

        private final Map<List<ResourceLocation>, BakedModel> cache = new HashMap<>();

        @Override
        public @Nullable BakedModel resolve(@NotNull BakedModel model, @NotNull ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity entity, int seed) {
            BakedModel base = WandBakedModel.this.originalModel.getOverrides().resolve(WandBakedModel.this.originalModel, stack, level, entity, seed);
            if (base == null) {
                base = WandBakedModel.this.originalModel;
            }
            if (level == null && Minecraft.getInstance().level == null) {
                return base;
            }
            ClientLevel clientLevel = level != null ? level : Minecraft.getInstance().level;
            List<ResourceLocation> textures = new ArrayList<>();
            texture(clientLevel, stack.get(ModDataComponents.POMMEL_MATERIAL)).ifPresent(textures::add);
            texture(clientLevel, stack.get(ModDataComponents.TRANSITION_MATERIAL)).ifPresent(textures::add);
            if (textures.isEmpty()) {
                return base;
            }
            BakedModel finalBase = base;
            return this.cache.computeIfAbsent(textures, key -> new Layered(finalBase, bakeLayers(key)));
        }

        private static Optional<ResourceLocation> texture(ClientLevel level, @Nullable ResourceKey<WandMaterial> key) {
            if (key == null) {
                return Optional.empty();
            }
            return level.registryAccess().registry(FARegistries.WAND_MATERIAL).flatMap(registry -> registry.getOptional(key)).map(WandMaterial::texture);
        }

        private static List<BakedQuad> bakeLayers(List<ResourceLocation> textures) {
            List<BakedQuad> quads = new ArrayList<>();
            for (ResourceLocation texture : textures) {
                TextureAtlasSprite sprite = Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS).apply(texture);
                quads.addAll(UnbakedGeometryHelper.bakeElements(UnbakedGeometryHelper.createUnbakedItemElements(0, sprite), Material::sprite, BlockModelRotation.X0_Y0));
            }
            return quads;
        }
    }

    private static class Layered extends BakedModelWrapper<BakedModel> {

        private final List<BakedQuad> layers;

        Layered(BakedModel base, List<BakedQuad> layers) {
            super(base);
            this.layers = layers;
        }

        @Override
        public @NotNull List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, @NotNull RandomSource rand) {
            List<BakedQuad> quads = super.getQuads(state, side, rand);
            if (side != null) {
                return quads;
            }
            List<BakedQuad> result = new ArrayList<>(quads);
            result.addAll(this.layers);
            return result;
        }

        @Override
        public @NotNull List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, @NotNull RandomSource rand, @NotNull ModelData data, @Nullable net.minecraft.client.renderer.RenderType renderType) {
            return this.getQuads(state, side, rand);
        }

        @Override
        public @NotNull ItemOverrides getOverrides() {
            return ItemOverrides.EMPTY;
        }

        @Override
        public @NotNull List<BakedModel> getRenderPasses(@NotNull ItemStack stack, boolean fabulous) {
            return List.of(this);
        }
    }
}
