package com.stal111.forbidden_arcanus.core.init.world;

import net.minecraft.world.level.levelgen.feature.configurations.BlockStateConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.SimpleBlockConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.RandomPatchConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.RandomBooleanFeatureConfiguration;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;
import com.stal111.forbidden_arcanus.ForbiddenArcanus;
import com.stal111.forbidden_arcanus.common.world.feature.config.BigFungyssFeatureConfig;
import com.stal111.forbidden_arcanus.common.world.feature.config.MeteoriteConfiguration;
import com.stal111.forbidden_arcanus.core.init.ModBlocks;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.data.worldgen.placement.PlacementUtils;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.random.SimpleWeightedRandomList;
import net.minecraft.util.valueproviders.ConstantInt;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HugeMushroomBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.*;
import net.minecraft.world.level.levelgen.feature.featuresize.TwoLayersFeatureSize;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FancyFoliagePlacer;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.feature.stateproviders.SimpleStateProvider;
import net.minecraft.world.level.levelgen.feature.stateproviders.WeightedStateProvider;
import net.minecraft.world.level.levelgen.feature.trunkplacers.FancyTrunkPlacer;
import net.minecraft.world.level.levelgen.structure.templatesystem.BlockMatchTest;
import net.minecraft.world.level.levelgen.structure.templatesystem.RuleTest;
import net.minecraft.world.level.levelgen.structure.templatesystem.TagMatchTest;
import net.valhelsia.valhelsia_core.api.common.registry.helper.datapack.DatapackRegistryClass;
import net.valhelsia.valhelsia_core.api.common.registry.helper.datapack.DatapackRegistryHelper;

import java.util.List;
import java.util.OptionalInt;
import java.util.function.Supplier;

/**
 * Mod Configured Features <br>
 * Forbidden Arcanus - com.stal111.forbidden_arcanus.init.world.ModConfiguredFeatures
 *
 * @author stal111
 */
public class ModConfiguredFeatures extends DatapackRegistryClass<ConfiguredFeature<?, ?>> {

    public static final DatapackRegistryHelper<ConfiguredFeature<?, ?>> HELPER = ForbiddenArcanus.REGISTRY_MANAGER.getHelper(Registries.CONFIGURED_FEATURE);

    public static final ResourceKey<ConfiguredFeature<?, ?>> ARCANE_CRYSTAL_ORE = HELPER.createKey("ore_arcane_crystal");
    public static final ResourceKey<ConfiguredFeature<?, ?>> RUNIC_STONE = HELPER.createKey("ore_rune");
    public static final ResourceKey<ConfiguredFeature<?, ?>> RUNIC_STONE_LOWER = HELPER.createKey("ore_rune_lower");
    public static final ResourceKey<ConfiguredFeature<?, ?>> DARKSTONE = HELPER.createKey("ore_darkstone");
    public static final ResourceKey<ConfiguredFeature<?, ?>> STELLA_ARCANUM = HELPER.createKey("ore_stella_arcanum");

    public static final ResourceKey<ConfiguredFeature<?, ?>> AURUM = HELPER.createKey("aurum");
    public static final ResourceKey<ConfiguredFeature<?, ?>> YELLOW_ORCHID = HELPER.createKey("flower_yellow_orchid");
    public static final ResourceKey<ConfiguredFeature<?, ?>> FUNGYSS_PATCH = HELPER.createKey("patch_fungyss");
    public static final ResourceKey<ConfiguredFeature<?, ?>> CAVE_BIG_FUNGYSS = HELPER.createKey("cave_big_fungyss");

    public static final ResourceKey<ConfiguredFeature<?, ?>> EDELWOOD = HELPER.createKey("edelwood");
    public static final ResourceKey<ConfiguredFeature<?, ?>> METEORITE = HELPER.createKey("meteorite");

    public static final ResourceKey<ConfiguredFeature<?, ?>> BIG_FUNGYSS_0 = HELPER.createKey("big_fungyss_0");
    public static final ResourceKey<ConfiguredFeature<?, ?>> BIG_FUNGYSS_1 = HELPER.createKey("big_fungyss_1");
    public static final ResourceKey<ConfiguredFeature<?, ?>> MEGA_FUNGYSS_0 = HELPER.createKey("mega_fungyss_0");
    public static final ResourceKey<ConfiguredFeature<?, ?>> MEGA_FUNGYSS_1 = HELPER.createKey("mega_fungyss_1");

    public ModConfiguredFeatures(BootstrapContext<ConfiguredFeature<?, ?>> context) {
        super(context);
    }

    private static SimpleWeightedRandomList.Builder<BlockState> weightedBlockStateBuilder() {
        return SimpleWeightedRandomList.builder();
    }

    @Override
    public void bootstrap(BootstrapContext<ConfiguredFeature<?, ?>> context) {
        RuleTest stoneOreReplaceables = new TagMatchTest(BlockTags.STONE_ORE_REPLACEABLES);
        RuleTest deepslateOreReplaceables = new TagMatchTest(BlockTags.DEEPSLATE_ORE_REPLACEABLES);

        List<OreConfiguration.TargetBlockState> arcaneCrystalTargetList = List.of(OreConfiguration.target(stoneOreReplaceables, States.ARCANE_CRYSTAL_ORE.get()), OreConfiguration.target(deepslateOreReplaceables, States.DEEPSLATE_ARCANE_CRYSTAL_ORE.get()));
        List<OreConfiguration.TargetBlockState> runicStoneTargetList = List.of(OreConfiguration.target(stoneOreReplaceables, States.RUNIC_STONE.get()), OreConfiguration.target(deepslateOreReplaceables, States.RUNIC_DEEPSLATE.get()), OreConfiguration.target(new BlockMatchTest(ModBlocks.DARKSTONE.get()), States.RUNIC_DARKSTONE.get()));
        List<OreConfiguration.TargetBlockState> darkstoneTargetList = List.of(OreConfiguration.target(stoneOreReplaceables, States.DARKSTONE.get()), OreConfiguration.target(deepslateOreReplaceables, States.DARKSTONE.get()));
        List<OreConfiguration.TargetBlockState> stellaArcanumTargetList = List.of(OreConfiguration.target(stoneOreReplaceables, States.STELLA_ARCANUM.get()), OreConfiguration.target(deepslateOreReplaceables, States.STELLA_ARCANUM.get()));

        context.register(ARCANE_CRYSTAL_ORE, new ConfiguredFeature<>(Feature.ORE, new OreConfiguration(arcaneCrystalTargetList, 5)));
        context.register(RUNIC_STONE, new ConfiguredFeature<>(Feature.ORE, new OreConfiguration(runicStoneTargetList, 5, 0.5F)));
        context.register(RUNIC_STONE_LOWER, new ConfiguredFeature<>(Feature.ORE, new OreConfiguration(runicStoneTargetList, 7, 0.3F)));
        context.register(DARKSTONE, new ConfiguredFeature<>(Feature.ORE, new OreConfiguration(darkstoneTargetList, 20)));
        context.register(STELLA_ARCANUM, new ConfiguredFeature<>(Feature.ORE, new OreConfiguration(stellaArcanumTargetList, 3)));
        context.register(AURUM, new ConfiguredFeature<>(Feature.TREE, new TreeConfiguration.TreeConfigurationBuilder(BlockStateProvider.simple(ModBlocks.AURUM_LOG.get()), new FancyTrunkPlacer(3, 11, 0), new WeightedStateProvider(weightedBlockStateBuilder().add(States.MYSTERYWOOD_LEAVES.get(), 4).add(States.NUGGETY_MYSTERYWOOD_LEAVES.get(), 1)), new FancyFoliagePlacer(ConstantInt.of(2), ConstantInt.of(4), 4), new TwoLayersFeatureSize(0, 0, 0, OptionalInt.of(4))).ignoreVines().build()));
        context.register(FUNGYSS_PATCH, new ConfiguredFeature<>(Feature.RANDOM_PATCH, new RandomPatchConfiguration(32, 5, 2, PlacementUtils.filtered(Feature.SIMPLE_BLOCK,
                new SimpleBlockConfiguration(BlockStateProvider.simple(ModBlocks.FUNGYSS.get())),
                BlockPredicate.allOf(BlockPredicate.ONLY_IN_AIR_PREDICATE, BlockPredicate.wouldSurvive(ModBlocks.FUNGYSS.get().defaultBlockState(), BlockPos.ZERO))))));
        HolderGetter<ConfiguredFeature<?, ?>> configured = context.lookup(Registries.CONFIGURED_FEATURE);
        BlockStateProvider meteoriteBlocks = new WeightedStateProvider(weightedBlockStateBuilder().add(ModBlocks.DARKSTONE.get().defaultBlockState(), 3).add(ModBlocks.ASTERITE_DEBRIS.get().defaultBlockState(), 1));
        context.register(METEORITE, new ConfiguredFeature<>(Feature.SIMPLE_RANDOM_SELECTOR, new SimpleRandomFeatureConfiguration(net.minecraft.core.HolderSet.direct(
                PlacementUtils.inlinePlaced(ModFeatures.METEORITE.get(), new MeteoriteConfiguration(2, meteoriteBlocks, 8, 0.4F, 0.3F, 3, 0.12F)),
                PlacementUtils.inlinePlaced(ModFeatures.METEORITE.get(), new MeteoriteConfiguration(3, meteoriteBlocks, 12, 0.45F, 0.3F, 4, 0.12F)),
                PlacementUtils.inlinePlaced(ModFeatures.METEORITE.get(), new MeteoriteConfiguration(4, meteoriteBlocks, 15, 0.45F, 0.3F, 5, 0.12F))))));
        context.register(CAVE_BIG_FUNGYSS, new ConfiguredFeature<>(Feature.RANDOM_BOOLEAN_SELECTOR, new RandomBooleanFeatureConfiguration(
                PlacementUtils.inlinePlaced(configured.getOrThrow(BIG_FUNGYSS_0)), PlacementUtils.inlinePlaced(configured.getOrThrow(BIG_FUNGYSS_1)))));
        context.register(YELLOW_ORCHID, new ConfiguredFeature<>(Feature.FLOWER, new RandomPatchConfiguration(64, 6, 2, PlacementUtils.onlyWhenEmpty(Feature.SIMPLE_BLOCK, new SimpleBlockConfiguration(BlockStateProvider.simple(ModBlocks.YELLOW_ORCHID.get()))))));
        context.register(EDELWOOD, new ConfiguredFeature<>(ModFeatures.EDELWOOD.get(), NoneFeatureConfiguration.INSTANCE));
        context.register(BIG_FUNGYSS_0, new ConfiguredFeature<>(ModFeatures.BIG_FUNGYSS.get(), new BigFungyssFeatureConfig(SimpleStateProvider.simple(States.FUNGYSS_BLOCK.get()), SimpleStateProvider.simple(States.FUNGYSS_STEM.get()), SimpleStateProvider.simple(States.FUNGYSS_HYPHAE.get()), 0)));
        context.register(BIG_FUNGYSS_1, new ConfiguredFeature<>(ModFeatures.BIG_FUNGYSS.get(), new BigFungyssFeatureConfig(SimpleStateProvider.simple(States.FUNGYSS_BLOCK.get()), SimpleStateProvider.simple(States.FUNGYSS_STEM.get()), SimpleStateProvider.simple(States.FUNGYSS_HYPHAE.get()), 1)));
        context.register(MEGA_FUNGYSS_0, new ConfiguredFeature<>(ModFeatures.MEGA_FUNGYSS.get(), new BigFungyssFeatureConfig(SimpleStateProvider.simple(States.FUNGYSS_BLOCK.get()), SimpleStateProvider.simple(States.FUNGYSS_STEM.get()), SimpleStateProvider.simple(States.FUNGYSS_HYPHAE.get()), 0)));
        context.register(MEGA_FUNGYSS_1, new ConfiguredFeature<>(ModFeatures.MEGA_FUNGYSS.get(), new BigFungyssFeatureConfig(SimpleStateProvider.simple(States.FUNGYSS_BLOCK.get()), SimpleStateProvider.simple(States.FUNGYSS_STEM.get()), SimpleStateProvider.simple(States.FUNGYSS_HYPHAE.get()), 1)));

    }

    public static final class FillerBlockTypes {
        private static final RuleTest DARKSTONE = new BlockMatchTest(ModBlocks.DARKSTONE.get());
    }

    public static final class States {
        private static final BlockState GRASS_BLOCK = Blocks.GRASS_BLOCK.defaultBlockState();
        private static final BlockState STONE = Blocks.STONE.defaultBlockState();
        private static final Supplier<BlockState> ARCANE_CRYSTAL_ORE = () -> ModBlocks.ARCANE_CRYSTAL_ORE.get().defaultBlockState();
        private static final Supplier<BlockState> DEEPSLATE_ARCANE_CRYSTAL_ORE = () -> ModBlocks.DEEPSLATE_ARCANE_CRYSTAL_ORE.get().defaultBlockState();
        private static final Supplier<BlockState> RUNIC_STONE = () -> ModBlocks.RUNIC_STONE.get().defaultBlockState();
        private static final Supplier<BlockState> RUNIC_DEEPSLATE = () -> ModBlocks.RUNIC_DEEPSLATE.get().defaultBlockState();
        private static final Supplier<BlockState> RUNIC_DARKSTONE = () -> ModBlocks.RUNIC_DARKSTONE.get().defaultBlockState();
        private static final Supplier<BlockState> DARKSTONE = () -> ModBlocks.DARKSTONE.get().defaultBlockState();
        private static final Supplier<BlockState> STELLA_ARCANUM = () -> ModBlocks.STELLA_ARCANUM.get().defaultBlockState();
        private static final Supplier<BlockState> MYSTERYWOOD_LOG = () -> ModBlocks.AURUM_LOG.get().defaultBlockState();
        private static final Supplier<BlockState> MYSTERYWOOD_LEAVES = () -> ModBlocks.AURUM_LEAVES.get().defaultBlockState();
        private static final Supplier<BlockState> NUGGETY_MYSTERYWOOD_LEAVES = () -> ModBlocks.NUGGETY_AURUM_LEAVES.get().defaultBlockState();
        private static final Supplier<BlockState> MYSTERYWOOD_SAPLING = () -> ModBlocks.AURUM_SAPLING.get().defaultBlockState();
        private static final Supplier<BlockState> YELLOW_ORCHID = () -> ModBlocks.YELLOW_ORCHID.get().defaultBlockState();
        private static final Supplier<BlockState> EDELWOOD_LOG = () -> ModBlocks.EDELWOOD_LOG.get().defaultBlockState();
        private static final Supplier<BlockState> FUNGYSS_BLOCK = () -> ModBlocks.FUNGYSS_BLOCK.get().defaultBlockState().setValue(HugeMushroomBlock.DOWN, false);
        private static final Supplier<BlockState> FUNGYSS_STEM = () -> ModBlocks.FUNGYSS_STEM.get().defaultBlockState();
        private static final Supplier<BlockState> FUNGYSS_HYPHAE = () -> ModBlocks.FUNGYSS_HYPHAE.get().defaultBlockState();
    }
}
