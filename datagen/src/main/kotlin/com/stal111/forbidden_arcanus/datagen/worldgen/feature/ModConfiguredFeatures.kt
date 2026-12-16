package com.stal111.forbidden_arcanus.datagen.worldgen.feature

import com.stal111.forbidden_arcanus.common.world.BuiltInBlockStateProviders
import com.stal111.forbidden_arcanus.common.world.feature.*
import com.stal111.forbidden_arcanus.core.init.ModBlocks
import net.minecraft.core.Holder
import net.minecraft.core.registries.Registries
import net.minecraft.data.worldgen.BlockStateProviders
import net.minecraft.data.worldgen.BootstrapContext
import net.minecraft.data.worldgen.placement.PlacementUtils
import net.minecraft.tags.BlockTags
import net.minecraft.util.random.Weighted
import net.minecraft.util.random.WeightedList
import net.minecraft.util.valueproviders.ConstantInt
import net.minecraft.util.valueproviders.UniformInt
import net.minecraft.world.level.block.HugeMushroomBlock
import net.minecraft.world.level.levelgen.feature.*
import net.minecraft.world.level.levelgen.feature.featuresize.TwoLayersFeatureSize
import net.minecraft.world.level.levelgen.feature.foliageplacers.FancyFoliagePlacer
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider
import net.minecraft.world.level.levelgen.feature.trunkplacers.FancyTrunkPlacer
import net.minecraft.world.level.levelgen.structure.templatesystem.BlockMatchTest
import net.minecraft.world.level.levelgen.structure.templatesystem.HeightMatchTest
import net.minecraft.world.level.levelgen.structure.templatesystem.RuleTest
import net.minecraft.world.level.levelgen.structure.templatesystem.TagMatchTest
import net.valhelsia.dataforge.RegistryDataProvider
import java.util.*
import java.util.function.Supplier

object ModConfiguredFeatures : RegistryDataProvider<Feature> {
    override fun bootstrap(context: BootstrapContext<Feature>) {
        val blockStateProviders = context.lookup(Registries.BLOCK_STATE_PROVIDER)

        val heightSpecificOreReplaceables = TagMatchTest(BlockTags.HEIGHT_SPECIFIC_ORE_REPLACEABLES)

        val stoneOreReplaceables = RuleTest.anyOf(
            RuleTest.allOf(heightSpecificOreReplaceables, HeightMatchTest.min(0)),
            RuleTest.allOf(RuleTest.not(heightSpecificOreReplaceables), TagMatchTest(BlockTags.STONE_ORE_REPLACEABLES))
        )

        val deepslateOreReplaceables = RuleTest.anyOf(
            RuleTest.allOf(heightSpecificOreReplaceables, HeightMatchTest.max(8)),
            RuleTest.allOf(RuleTest.not(heightSpecificOreReplaceables), TagMatchTest(BlockTags.DEEPSLATE_ORE_REPLACEABLES))
        )

        val darkstoneOreReplaceables = BlockMatchTest(ModBlocks.DARKSTONE.get())

        val arcaneCrystalTargetList = listOf(
            BlockReplacement.replace(stoneOreReplaceables, ModBlocks.ARCANE_CRYSTAL_ORE.get().defaultBlockState()),
            BlockReplacement.replace(deepslateOreReplaceables, ModBlocks.DEEPSLATE_ARCANE_CRYSTAL_ORE.get().defaultBlockState())
        )
        val runicStoneTargetList = listOf(
            BlockReplacement.replace(stoneOreReplaceables, ModBlocks.RUNIC_STONE.get().defaultBlockState()),
            BlockReplacement.replace(deepslateOreReplaceables, ModBlocks.RUNIC_DEEPSLATE.get().defaultBlockState()),
            BlockReplacement.replace(darkstoneOreReplaceables, ModBlocks.RUNIC_DARKSTONE.get().defaultBlockState())
        )
        val darkstoneTargetList = listOf(
            BlockReplacement.replace(stoneOreReplaceables, ModBlocks.DARKSTONE.get().defaultBlockState()),
            BlockReplacement.replace(deepslateOreReplaceables, ModBlocks.DARKSTONE.get().defaultBlockState()),
        )
        val stellaArcanumTargetList = listOf(
            BlockReplacement.replace(stoneOreReplaceables, ModBlocks.STELLA_ARCANUM.get().defaultBlockState()),
            BlockReplacement.replace(deepslateOreReplaceables, ModBlocks.STELLA_ARCANUM.get().defaultBlockState())
        )

        context.register(BuiltInFeatures.ARCANE_CRYSTAL_ORE, OreFeature(arcaneCrystalTargetList, 5))
        context.register(BuiltInFeatures.RUNIC_STONE, OreFeature(runicStoneTargetList, 5, 0.5F))
        context.register(BuiltInFeatures.RUNIC_STONE_LOWER, OreFeature(runicStoneTargetList, 7, 0.3F))
        context.register(BuiltInFeatures.DARKSTONE, OreFeature(darkstoneTargetList, 20))
        context.register(BuiltInFeatures.STELLA_ARCANUM, OreFeature(stellaArcanumTargetList, 3))

        val belowTrunkProvider: Holder<BlockStateProvider> =
            blockStateProviders.getOrThrow(BlockStateProviders.SOIL_BENEATH_TREE)

        context.register(
            BuiltInFeatures.AURUM, TreeFeature.Builder(
                Holder.direct(BlockStateProvider.of(ModBlocks.AURUM_LOG.get())),
                FancyTrunkPlacer(3, 11, 0),
                blockStateProviders.getOrThrow(BuiltInBlockStateProviders.AURUM_LEAVES),
                FancyFoliagePlacer(
                    ConstantInt.of(2), ConstantInt.of(4), 4
                ),
                Optional.empty(),
                TwoLayersFeatureSize(0, 0, 0, OptionalInt.of(4)),
                belowTrunkProvider
            ).ignoreVines().build()
        )

        context.register(
            BuiltInFeatures.YELLOW_ORCHID,
            SimpleBlockFeature(BlockStateProvider.of(ModBlocks.YELLOW_ORCHID.get()))

        )

        context.register(
            BuiltInFeatures.EDELWOOD,
            EdelwoodFeature(
                UniformInt.of(2, 4),
                0.65F,
                3
            )
        )

        context.register(
            BuiltInFeatures.BIG_FUNGYSS_0,
            BigFungyssFeature(
                UniformInt.of(4, 6),
                Holder.direct(BlockStateProvider.of(FUNGYSS_BLOCK.get())),
                Holder.direct(BlockStateProvider.of(FUNGYSS_STEM.get())),
                BigFungyssFeature.CapStyle.SMALL
            )
        )

        context.register(
            BuiltInFeatures.BIG_FUNGYSS_1,
            BigFungyssFeature(
                UniformInt.of(6, 7),
                Holder.direct(BlockStateProvider.of(FUNGYSS_BLOCK.get())),
                Holder.direct(BlockStateProvider.of(FUNGYSS_STEM.get())),
                BigFungyssFeature.CapStyle.LARGE
            )
        )

        context.register(
            BuiltInFeatures.MEGA_FUNGYSS_0,
            MegaFungyssFeature(
                UniformInt.of(11, 14),
                UniformInt.of(2, 3),
                Holder.direct(BlockStateProvider.of(FUNGYSS_BLOCK.get())),
                Holder.direct(BlockStateProvider.of(FUNGYSS_STEM.get())),
                Holder.direct(BlockStateProvider.of(FUNGYSS_HYPHAE.get())),
                MegaFungyssFeature.SideDecoration.SMALL_CAPS
            )
        )

        context.register(
            BuiltInFeatures.MEGA_FUNGYSS_1,
            MegaFungyssFeature(
                UniformInt.of(11, 14),
                UniformInt.of(2, 3),
                Holder.direct(BlockStateProvider.of(FUNGYSS_BLOCK.get())),
                Holder.direct(BlockStateProvider.of(FUNGYSS_STEM.get())),
                Holder.direct(BlockStateProvider.of(FUNGYSS_HYPHAE.get())),
                MegaFungyssFeature.SideDecoration.SMALL_FUNGYSS
            )
        )

        context.register(
            BuiltInFeatures.METEORITE,
            WeightedRandomSelectorFeature(
                WeightedList.of(
                    Weighted(
                        PlacementUtils.inlinePlaced(
                            MeteoriteFeature(
                                2,
                                blockStateProviders.getOrThrow(BuiltInBlockStateProviders.METEORITE),
                                8,
                                0.4F,
                                0.3F,
                                3,
                                0.12f
                            )
                        ), 1
                    ),
                    Weighted(
                        PlacementUtils.inlinePlaced(
                            MeteoriteFeature(
                                3,
                                blockStateProviders.getOrThrow(BuiltInBlockStateProviders.METEORITE),
                                12,
                                0.45F,
                                0.3F,
                                4,
                                0.12f
                            )
                        ), 2
                    ),
                    Weighted(
                        PlacementUtils.inlinePlaced(
                            MeteoriteFeature(
                                4,
                                blockStateProviders.getOrThrow(BuiltInBlockStateProviders.METEORITE),
                                15,
                                0.45F,
                                0.3F,
                                5,
                                0.12f
                            )
                        ), 1
                    )
                )
            )
        )
    }

    private val MYSTERYWOOD_LEAVES = Supplier { ModBlocks.AURUM_LEAVES.get().defaultBlockState() }
    private val NUGGETY_MYSTERYWOOD_LEAVES = Supplier { ModBlocks.NUGGETY_AURUM_LEAVES.get().defaultBlockState() }
    private val FUNGYSS_BLOCK = Supplier {
        ModBlocks.FUNGYSS_BLOCK.get().defaultBlockState().setValue(HugeMushroomBlock.DOWN, false)
    }
    private val FUNGYSS_STEM = Supplier { ModBlocks.FUNGYSS_STEM.get().defaultBlockState() }
    private val FUNGYSS_HYPHAE = Supplier { ModBlocks.FUNGYSS_HYPHAE.get().defaultBlockState() }
}
