package com.stal111.forbidden_arcanus.common.block.entity;

import com.stal111.forbidden_arcanus.common.block.NipaBlock;
import com.stal111.forbidden_arcanus.common.block.entity.forge.essence.EssenceType;
import com.stal111.forbidden_arcanus.common.essence.EssenceHelper;
import com.stal111.forbidden_arcanus.core.init.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class NipaBlockEntity extends BlockEntity {

    public static final int SPECK_GROW_TICKS = 3600;
    private static final int AUREAL_SECONDS = 30;

    private int lastSpeck;
    private int speckHeight = 10;
    private int cachedPower;
    private Map<UUID, Integer> players = new HashMap<>();

    public NipaBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.NIPA.get(), pos, state);
    }

    public static void clientTick(Level level, BlockPos pos, BlockState state, NipaBlockEntity blockEntity) {
        if (blockEntity.speckHeight < 75) {
            blockEntity.speckHeight++;
        }
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, NipaBlockEntity blockEntity) {
        if (!state.getValue(NipaBlock.SPECK)) {
            blockEntity.lastSpeck++;
            if (blockEntity.lastSpeck >= SPECK_GROW_TICKS) {
                level.setBlockAndUpdate(pos, state.setValue(NipaBlock.SPECK, true));
                blockEntity.lastSpeck = 0;
            }
            blockEntity.setChanged();
        }

        if (level.getGameTime() % 20 == 0) {
            Map<UUID, Integer> players = new HashMap<>();
            for (Player player : level.getEntitiesOfClass(Player.class, new AABB(pos).inflate(3))) {
                UUID uuid = player.getUUID();
                int seconds = blockEntity.players.getOrDefault(uuid, 0) + 1;
                if (seconds >= AUREAL_SECONDS) {
                    EssenceHelper.getEssenceProvider(player).ifPresent(provider -> provider.updateAmount(EssenceType.AUREAL, amount -> amount + 1));
                } else {
                    players.put(uuid, seconds);
                }
            }
            blockEntity.players = players;
        }
    }

    public double getSpeckHeight() {
        return this.speckHeight / 100.0D;
    }

    public void resetSpeckHeight() {
        this.speckHeight = 10;
    }

    public int getCachedPower() {
        return this.cachedPower;
    }

    public void setCachedPower(int cachedPower) {
        this.cachedPower = cachedPower;
    }

    @Override
    protected void loadAdditional(@NotNull CompoundTag tag, HolderLookup.@NotNull Provider registries) {
        super.loadAdditional(tag, registries);
        this.lastSpeck = tag.getInt("LastSpeck");
    }

    @Override
    protected void saveAdditional(@NotNull CompoundTag tag, HolderLookup.@NotNull Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("LastSpeck", this.lastSpeck);
    }
}
