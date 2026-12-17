package com.stal111.forbidden_arcanus.common.block.entity.desk;

import com.stal111.forbidden_arcanus.common.block.entity.transfer.UnmodifiableSlotResourceHandler;
import com.stal111.forbidden_arcanus.common.inventory.wand.WandDeskMenu;
import com.stal111.forbidden_arcanus.core.init.ModBlockEntities;
import com.stal111.forbidden_arcanus.util.compat.ValueInput;
import com.stal111.forbidden_arcanus.util.compat.ValueOutput;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class WandDeskBlockEntity extends BlockEntity implements MenuProvider {

    private static final Component NAME = Component.translatable("container.forbidden_arcanus.wand_desk");

    private final UnmodifiableSlotResourceHandler wandHandler = new UnmodifiableSlotResourceHandler(true, stack -> this.onWandChanged());
    private int tickCount;

    public WandDeskBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.WAND_DESK.get(), pos, state);
    }

    public static void clientTick(Level level, BlockPos pos, BlockState state, WandDeskBlockEntity blockEntity) {
        blockEntity.tickCount++;
    }

    private void onWandChanged() {
        this.setChanged();
        if (this.level != null && !this.level.isClientSide()) {
            this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), Block.UPDATE_ALL);
        }
    }

    public void setItem(ItemStack stack) {
        this.wandHandler.setStack(stack);
    }

    public ItemStack getItem() {
        return this.wandHandler.getStack();
    }

    public int getTickCount() {
        return this.tickCount;
    }

    @Override
    protected void saveAdditional(@NotNull CompoundTag tag, HolderLookup.@NotNull Provider registries) {
        super.saveAdditional(tag, registries);
        this.wandHandler.serialize("item", ValueOutput.of(tag, registries));
    }

    @Override
    protected void loadAdditional(@NotNull CompoundTag tag, HolderLookup.@NotNull Provider registries) {
        super.loadAdditional(tag, registries);
        this.wandHandler.deserialize("item", ValueInput.of(tag, registries));
    }

    @Override
    public @Nullable Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public @NotNull CompoundTag getUpdateTag(HolderLookup.@NotNull Provider registries) {
        return this.saveCustomOnly(registries);
    }

    @Override
    public @NotNull Component getDisplayName() {
        return NAME;
    }

    @Override
    public @Nullable AbstractContainerMenu createMenu(int containerId, @NotNull Inventory inventory, @NotNull Player player) {
        return new WandDeskMenu(containerId, inventory, ContainerLevelAccess.create(this.level, this.worldPosition), this.wandHandler);
    }
}
