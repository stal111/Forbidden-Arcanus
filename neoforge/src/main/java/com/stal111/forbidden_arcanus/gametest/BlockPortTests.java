package com.stal111.forbidden_arcanus.gametest;

import com.stal111.forbidden_arcanus.ForbiddenArcanus;
import com.stal111.forbidden_arcanus.common.block.grower.FATreeGrower;
import com.stal111.forbidden_arcanus.core.init.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(ForbiddenArcanus.MOD_ID)
@PrefixGameTestTemplate(false)
public class BlockPortTests {

    private static void assertGrows(GameTestHelper helper, TreeGrower grower, Block sapling, Block log) {
        BlockPos ground = new BlockPos(7, 1, 7);
        for (int x = -3; x <= 3; x++) {
            for (int z = -3; z <= 3; z++) {
                helper.setBlock(ground.offset(x, 0, z), Blocks.GRASS_BLOCK);
            }
        }
        BlockPos pos = ground.above();
        helper.setBlock(pos, sapling);
        ServerLevel level = helper.getLevel();
        BlockPos absolute = helper.absolutePos(pos);

        boolean grown = grower.growTree(level, level.getChunkSource().getGenerator(), absolute, level.getBlockState(absolute), level.getRandom());
        helper.assertTrue(grown, "tree did not grow from " + sapling);
        helper.assertBlockPresent(log, pos);
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void candelabraKeepsCandleColour(GameTestHelper helper) {
        BlockPos pos = new BlockPos(0, 1, 0);
        helper.setBlock(pos, ModBlocks.STONE_CANDELABRA.get());
        net.minecraft.world.entity.player.Player player = helper.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL);
        player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.RED_CANDLE, 2));
        helper.useBlock(pos, player);
        var state = helper.getBlockState(pos);
        helper.assertTrue(state.getValue(com.stal111.forbidden_arcanus.common.block.candelabra.CandelabraBlock.CANDLES) == 1, "a red candle should be accepted");
        helper.assertTrue(state.getValue(com.stal111.forbidden_arcanus.common.block.candelabra.AbstractCandelabraBlock.COLOR) == com.stal111.forbidden_arcanus.common.block.candelabra.CandleColor.RED, "the candelabra should remember the red colour");
        player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.CANDLE));
        helper.useBlock(pos, player);
        helper.assertTrue(helper.getBlockState(pos).getValue(com.stal111.forbidden_arcanus.common.block.candelabra.CandelabraBlock.CANDLES) == 1, "colours must not mix");
        helper.succeed();
    }

    @GameTest(template = "empty_large")
    public static void bookStructuresMatchTheRealPatterns(GameTestHelper helper) {
        checkStructure(helper, com.stal111.forbidden_arcanus.client.codex.multiblock.CodexMultiblock.HEPHAESTUS_FORGE, com.stal111.forbidden_arcanus.common.block.ModBlockPatterns.HEPHAESTUS_PATTERN, new BlockPos(5, 1, 5));
        checkStructure(helper, com.stal111.forbidden_arcanus.client.codex.multiblock.CodexMultiblock.CLIBANO, com.stal111.forbidden_arcanus.common.block.ModBlockPatterns.CLIBANO_COMBUSTION_BASE, new BlockPos(5, 4, 5));
        checkStructure(helper, com.stal111.forbidden_arcanus.client.codex.multiblock.CodexMultiblock.ARCANE_CRYSTAL_OBELISK, com.stal111.forbidden_arcanus.common.block.ModBlockPatterns.ARCANE_CRYSTAL_OBELISK_PATTERN, new BlockPos(5, 8, 5));
        helper.succeed();
    }

    private static void checkStructure(GameTestHelper helper, com.stal111.forbidden_arcanus.client.codex.multiblock.CodexMultiblock multiblock, net.minecraft.world.level.block.state.pattern.BlockPattern pattern, BlockPos origin) {
        for (int x = -5; x <= 5; x++) for (int y = 0; y <= 3; y++) for (int z = -5; z <= 5; z++) {
            helper.setBlock(origin.offset(x, y, z), net.minecraft.world.level.block.Blocks.AIR);
        }
        BlockPos absolute = helper.absolutePos(origin);
        for (var placed : multiblock.blocks(-1)) {
            helper.getLevel().setBlock(multiblock.worldPos(absolute, placed.pos(), net.minecraft.world.level.block.Rotation.NONE), placed.part().display().get(), 2);
        }
        BlockPos centre = multiblock.worldPos(absolute, new BlockPos(multiblock.width() / 2, 0, multiblock.depth() / 2), net.minecraft.world.level.block.Rotation.NONE);
        boolean found = false;
        for (int dy = 0; dy < multiblock.height() && !found; dy++) {
            found = pattern.find(helper.getLevel(), centre.above(dy)) != null;
        }
        helper.assertTrue(found, multiblock.id() + " as drawn in the book is not accepted by its block pattern");
    }

    @GameTest(template = "empty_large")
    public static void fungyssGeneratesOnStone(GameTestHelper helper) {
        var level = helper.getLevel();
        for (int x = 0; x < 16; x++) for (int z = 0; z < 16; z++) {
            helper.setBlock(new BlockPos(x, 0, z), net.minecraft.world.level.block.Blocks.STONE);
        }
        var features = level.registryAccess().registryOrThrow(net.minecraft.core.registries.Registries.CONFIGURED_FEATURE);
        BlockPos patchCentre = helper.absolutePos(new BlockPos(4, 1, 4));
        features.getOrThrow(com.stal111.forbidden_arcanus.core.init.world.ModConfiguredFeatures.FUNGYSS_PATCH).place(level, level.getChunkSource().getGenerator(), level.random, patchCentre);
        int found = 0;
        for (BlockPos pos : BlockPos.betweenClosed(patchCentre.offset(-6, -1, -6), patchCentre.offset(6, 2, 6))) {
            if (level.getBlockState(pos).is(ModBlocks.FUNGYSS.get())) found++;
        }
        helper.assertTrue(found > 0, "the fungyss patch placed nothing on a stone floor");
        boolean grew = features.getOrThrow(com.stal111.forbidden_arcanus.core.init.world.ModConfiguredFeatures.CAVE_BIG_FUNGYSS).place(level, level.getChunkSource().getGenerator(), level.random, helper.absolutePos(new BlockPos(11, 1, 11)));
        helper.assertTrue(grew, "a giant fungyss should grow on stone with room above");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void spectralEyeAmuletTogglesVisionOffAtOnce(GameTestHelper helper) {
        net.minecraft.world.entity.player.Player player = helper.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL);
        var amulet = new net.minecraft.world.item.ItemStack(com.stal111.forbidden_arcanus.core.init.ModItems.SPECTRAL_EYE_AMULET.get());
        player.getInventory().add(amulet);
        var held = com.stal111.forbidden_arcanus.common.item.SpectralEyeAmuletItem.findAmulet(player);
        helper.assertTrue(!held.isEmpty(), "the carried amulet should be found");
        if (!com.stal111.forbidden_arcanus.common.item.SpectralEyeAmuletItem.isActive(held)) {
            com.stal111.forbidden_arcanus.common.item.SpectralEyeAmuletItem.toggle(held, player);
        }
        com.stal111.forbidden_arcanus.common.item.SpectralEyeAmuletItem.applyVision(held, player);
        var vision = net.minecraft.core.registries.BuiltInRegistries.MOB_EFFECT.wrapAsHolder(com.stal111.forbidden_arcanus.core.init.ModMobEffects.SPECTRAL_VISION.get());
        helper.assertTrue(player.hasEffect(vision), "an active amulet gives spectral vision");
        com.stal111.forbidden_arcanus.common.item.SpectralEyeAmuletItem.toggle(held, player);
        helper.assertFalse(player.hasEffect(vision), "switching the amulet off must end spectral vision at once");
        helper.succeed();
    }
}
