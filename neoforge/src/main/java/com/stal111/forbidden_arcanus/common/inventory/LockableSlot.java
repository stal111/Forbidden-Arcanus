package com.stal111.forbidden_arcanus.common.inventory;

import com.stal111.forbidden_arcanus.ForbiddenArcanus;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

import java.util.Optional;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;

/**
 * A {@link Slot} wrapper that can dynamically lock any underlying {@link Slot},
 * preventing item placement, extraction, and modification while locked.
 *
 * @author stal111
 * @since 2021-06-30
 */
public class LockableSlot extends Slot {

    public static final Identifier LOCKED_SLOT_SPRITE = ForbiddenArcanus.identifier("container/locked_slot");

    private final Slot delegate;
    private final BooleanSupplier locked;
    private final Supplier<Component> lockedDescription;

    public LockableSlot(Slot delegate, BooleanSupplier locked) {
        this(delegate, locked, Component::empty);
    }

    public LockableSlot(Slot delegate, BooleanSupplier locked, Component lockedDescription) {
        this(delegate, locked, () -> lockedDescription);
    }

    public LockableSlot(Slot delegate, BooleanSupplier locked, Supplier<Component> lockedDescription) {
        super(delegate.container, delegate.getContainerSlot(), delegate.x, delegate.y, delegate.getSection());
        this.delegate = delegate;
        this.locked = locked;
        this.lockedDescription = lockedDescription;
    }

    public Slot getDelegate() {
        return this.delegate;
    }

    public boolean isLocked() {
        return this.locked.getAsBoolean();
    }

    public Component getLockedDescription() {
        return this.lockedDescription.get();
    }

    @Override
    public void onQuickCraft(ItemStack picked, ItemStack original) {
        this.delegate.onQuickCraft(picked, original);
    }

    @Override
    public void onTake(Player player, ItemStack carried) {
        this.delegate.onTake(player, carried);
    }

    @Override
    public boolean mayPlace(ItemStack stack) {
        return !this.isLocked() && this.delegate.mayPlace(stack);
    }

    @Override
    public ItemStack getItem() {
        return this.delegate.getItem();
    }

    @Override
    public boolean hasItem() {
        return this.delegate.hasItem();
    }

    @Override
    public void setByPlayer(ItemStack stack) {
        this.delegate.setByPlayer(stack);
    }

    @Override
    public void setByPlayer(ItemStack stack, ItemStack previous) {
        this.delegate.setByPlayer(stack, previous);
    }

    @Override
    public void set(ItemStack stack) {
        this.delegate.set(stack);
    }

    @Override
    public void setChanged() {
        this.delegate.setChanged();
    }

    @Override
    public int getMaxStackSize() {
        return this.delegate.getMaxStackSize();
    }

    @Override
    public int getMaxStackSize(ItemStack stack) {
        return this.delegate.getMaxStackSize(stack);
    }

    @Override
    public @Nullable Identifier getNoItemIcon() {
        return this.delegate.getNoItemIcon();
    }

    @Override
    public @Nullable Component getNarrationName() {
        return this.delegate.getNarrationName();
    }

    @Override
    public ItemStack remove(int amount) {
        return this.delegate.remove(amount);
    }

    @Override
    public boolean mayPickup(Player player) {
        return !this.isLocked() && this.delegate.mayPickup(player);
    }

    @Override
    public boolean isActive() {
        return this.delegate.isActive();
    }

    @Override
    public Section getSection() {
        return this.delegate.getSection();
    }

    @Override
    public Optional<ItemStack> tryRemove(int amount, int maxAmount, Player player) {
        return this.isLocked() ? Optional.empty() : this.delegate.tryRemove(amount, maxAmount, player);
    }

    @Override
    public ItemStack safeTake(int amount, int maxAmount, Player player) {
        return this.isLocked() ? ItemStack.EMPTY : this.delegate.safeTake(amount, maxAmount, player);
    }

    @Override
    public ItemStack safeClone(Player player) {
        return this.isLocked() ? ItemStack.EMPTY : this.delegate.safeClone(player);
    }

    @Override
    public ItemStack safeInsert(ItemStack stack) {
        return this.isLocked() ? stack : this.delegate.safeInsert(stack);
    }

    @Override
    public ItemStack safeInsert(ItemStack inputStack, int inputAmount) {
        return this.isLocked() ? inputStack : this.delegate.safeInsert(inputStack, inputAmount);
    }

    @Override
    public boolean allowModification(Player player) {
        return !this.isLocked() && this.delegate.allowModification(player);
    }

    @Override
    public int getContainerSlot() {
        return this.delegate.getContainerSlot();
    }

    @Override
    public boolean isHighlightable() {
        return !this.isLocked() && this.delegate.isHighlightable();
    }

    @Override
    public boolean isFake() {
        return this.delegate.isFake();
    }

    @Override
    public int getSlotIndex() {
        return this.delegate.getSlotIndex();
    }

    @Override
    public boolean isSameInventory(Slot other) {
        return this.delegate.isSameInventory(other instanceof LockableSlot lockable ? lockable.delegate : other);
    }

    @Override
    public Slot setBackground(Identifier sprite) {
        this.delegate.setBackground(sprite);
        return this;
    }
}
