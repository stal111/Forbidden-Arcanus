package com.stal111.forbidden_arcanus.common.item.mundabitur;

import com.stal111.forbidden_arcanus.common.block.properties.ModBlockStateProperties;
import com.stal111.forbidden_arcanus.core.init.ModBlocks;
import com.stal111.forbidden_arcanus.core.init.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.pattern.BlockPattern;
import net.valhelsia.valhelsia_core.api.common.block.pattern.UpwardsBlockPattern;

import java.util.function.Predicate;

/**
 * @author stal111
 * @since 05.11.2023
 */
public class CreateForgeInteraction extends TransformPatternInteraction {

    public CreateForgeInteraction(Predicate<BlockState> predicate, UpwardsBlockPattern pattern) {
        super(predicate, pattern);
    }

    @Override
    protected void transform(TransformPatternContext context, BlockPattern.BlockPatternMatch match) {
        Level level = context.level();
        BlockPos pos = context.pos();

        this.placeBlock(level, pos, ModBlocks.HEPHAESTUS_FORGE.get().defaultBlockState().setValue(ModBlockStateProperties.ACTIVATED, true));

        createLightning(level, pos);
    }

    public static void createLightning(Level level, BlockPos pos) {
        LightningBolt entity = ModEntities.CRIMSON_LIGHTNING_BOLT.get().create(level, EntitySpawnReason.EVENT);

        if (entity != null) {
            entity.snapTo(pos.getX() + 0.5D, pos.getY() + 1.0D, pos.getZ() + 0.5D);
            entity.setVisualOnly(true);

            level.addFreshEntity(entity);
        }
    }
}
