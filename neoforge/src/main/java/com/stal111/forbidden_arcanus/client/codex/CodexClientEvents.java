package com.stal111.forbidden_arcanus.client.codex;

import com.mojang.blaze3d.systems.RenderSystem;
import com.stal111.forbidden_arcanus.ForbiddenArcanus;
import com.stal111.forbidden_arcanus.client.gui.screen.ForbiddenmiconScreen;
import com.stal111.forbidden_arcanus.core.init.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

import java.util.Optional;

@EventBusSubscriber(modid = ForbiddenArcanus.MOD_ID, value = Dist.CLIENT)
public final class CodexClientEvents {

    private static final float LOOKUP_TICKS = 10.0F;
    private static float lookupTime;

    private CodexClientEvents() {
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        HeldForbiddenomicon.tick();
    }

    @SubscribeEvent
    public static void onRenderHand(net.neoforged.neoforge.client.event.RenderHandEvent event) {
        if (!event.getItemStack().is(ModItems.FORBIDDENMICON.get())) {
            return;
        }
        Player player = Minecraft.getInstance().player;
        if (player == null) {
            return;
        }
        boolean mainHand = event.getHand() == InteractionHand.MAIN_HAND;
        boolean rightHand = mainHand == (player.getMainArm() == net.minecraft.world.entity.HumanoidArm.RIGHT);
        HeldForbiddenomicon.renderInHand(event.getPoseStack(), event.getMultiBufferSource(), event.getPackedLight(), rightHand, event.getEquipProgress(), event.getPartialTick());
        event.setCanceled(true);
    }

    private static ItemStack hoveredStack(Screen screen, int mouseX, int mouseY) {
        if (screen instanceof AbstractContainerScreen<?> container) {
            Slot slot = container.getSlotUnderMouse();
            if (slot != null && slot.hasItem()) {
                return slot.getItem();
            }
        }
        return RecipeViewerLookup.hoveredStack(screen, mouseX, mouseY);
    }

    private static int bookSlot(Player player) {
        for (int i = 0; i < Inventory.getSelectionSize(); i++) {
            if (player.getInventory().getItem(i).is(ModItems.FORBIDDENMICON.get())) {
                return i;
            }
        }
        return -1;
    }

    @SubscribeEvent
    public static void onScreenRender(ScreenEvent.Render.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || event.getScreen() instanceof ForbiddenmiconScreen) {
            lookupTime = 0;
            return;
        }
        int bookSlot = bookSlot(mc.player);
        ItemStack hovered = bookSlot >= 0 ? hoveredStack(event.getScreen(), event.getMouseX(), event.getMouseY()) : ItemStack.EMPTY;
        Optional<CodexEntry> entry = hovered.isEmpty() ? Optional.empty() : CodexData.findEntry(hovered);
        if (entry.isEmpty()) {
            lookupTime = 0;
            return;
        }
        GuiGraphics graphics = event.getGuiGraphics();
        int x = event.getMouseX() - 30;
        int y = event.getMouseY() - 4;

        graphics.pose().pushPose();
        graphics.pose().translate(0, 0, 500);
        RenderSystem.disableDepthTest();
        graphics.fill(x - 3, y - 3, x + 19, y + 25, 0x66000000);
        if (Screen.hasControlDown()) {
            lookupTime += mc.getTimer().getRealtimeDeltaTicks();
            int filled = (int) Math.min(22, 22 * lookupTime / LOOKUP_TICKS);
            graphics.fill(x - 3, y + 25 - filled, x + 19, y + 25, 0x9933AA33);
            if (lookupTime >= LOOKUP_TICKS) {
                lookupTime = 0;
                mc.player.getInventory().selected = bookSlot;
                ForbiddenmiconScreen.openEntry(entry.get());
            }
        } else {
            lookupTime = 0;
        }
        graphics.renderItem(new ItemStack(ModItems.FORBIDDENMICON.get()), x, y);
        graphics.pose().scale(0.5F, 0.5F, 1.0F);
        Component key = Component.literal(Minecraft.ON_OSX ? "Cmd" : "Ctrl").withStyle(ChatFormatting.BOLD);
        graphics.drawString(mc.font, key, (x + 8) * 2 - mc.font.width(key) / 2, (y + 18) * 2, 0xFFFFFFFF, true);
        RenderSystem.enableDepthTest();
        graphics.pose().popPose();
    }

    private static Optional<CodexEntry> lookedAtEntry() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null || !mc.player.getMainHandItem().is(ModItems.FORBIDDENMICON.get())) {
            return Optional.empty();
        }
        if (mc.hitResult instanceof BlockHitResult hit && hit.getType() == HitResult.Type.BLOCK) {
            BlockPos pos = hit.getBlockPos();
            BlockState state = mc.level.getBlockState(pos);
            return CodexData.findEntry(state.getCloneItemStack(hit, mc.level, pos, mc.player));
        }
        return Optional.empty();
    }

    public static void renderLookHud(GuiGraphics graphics, DeltaTracker deltaTracker) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.screen != null || mc.options.hideGui) {
            return;
        }
        lookedAtEntry().ifPresent(entry -> {
            int x = graphics.guiWidth() / 2 + 3;
            int y = graphics.guiHeight() / 2 + 3;
            graphics.renderItem(entry.icon(), x, y);
            graphics.drawString(mc.font, entry.title(), x + 18, y + 2, 0xFFFFFF, true);
            graphics.pose().pushPose();
            graphics.pose().scale(0.75F, 0.75F, 1.0F);
            Component hint = Component.translatable("forbiddenmicon." + ForbiddenArcanus.MOD_ID + (mc.player.isShiftKeyDown() ? ".look.open" : ".look.sneak")).withStyle(ChatFormatting.ITALIC);
            graphics.drawString(mc.font, hint, (int) ((x + 18) / 0.75F), (int) ((y + 12) / 0.75F), 0xBBBBBB, true);
            graphics.pose().popPose();
        });
    }

    @SubscribeEvent
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (!event.getLevel().isClientSide() || event.getHand() != InteractionHand.MAIN_HAND || !event.getEntity().isShiftKeyDown()) {
            return;
        }
        lookedAtEntry().ifPresent(entry -> {
            ForbiddenmiconScreen.openEntry(entry);
            event.setCancellationResult(InteractionResult.SUCCESS);
            event.setCanceled(true);
        });
    }
}
