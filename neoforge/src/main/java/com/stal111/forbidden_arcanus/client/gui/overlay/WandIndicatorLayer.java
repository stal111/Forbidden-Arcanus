package com.stal111.forbidden_arcanus.client.gui.overlay;

import com.stal111.forbidden_arcanus.ForbiddenArcanus;
import com.stal111.forbidden_arcanus.common.item.MagicWandItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.debug.DebugScreenEntries;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.GameType;
import net.neoforged.neoforge.client.gui.HudLayer;
import org.jetbrains.annotations.NotNull;

public class WandIndicatorLayer implements HudLayer {

    private static final Identifier CROSSHAIR_WAND_INDICATOR_FULL_SPRITE = ForbiddenArcanus.identifier("hud/crosshair_wand_indicator_full");
    private static final Identifier CROSSHAIR_WAND_INDICATOR_BACKGROUND_SPRITE = ForbiddenArcanus.identifier("hud/crosshair_wand_indicator_background");
    private static final Identifier CROSSHAIR_WAND_INDICATOR_PROGRESS_SPRITE = ForbiddenArcanus.identifier("hud/crosshair_wand_indicator_progress");

    @Override
    public void render(@NotNull GuiGraphicsExtractor guiGraphics) {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;

        if (player == null
                || minecraft.gui.hud.isHidden()
                || !minecraft.options.getCameraType().isFirstPerson()
                || (minecraft.gameMode != null && minecraft.gameMode.getPlayerMode() == GameType.SPECTATOR)
                || minecraft.debugEntries.isCurrentlyEnabled(DebugScreenEntries.THREE_DIMENSIONAL_CROSSHAIR)) {
            return;
        }

        if (!(player.getMainHandItem().getItem() instanceof MagicWandItem) && !(player.getOffhandItem().getItem() instanceof MagicWandItem)) {
            return;
        }

        int indicatorXPosition = guiGraphics.guiWidth() / 2 - 8;
        int indicatorYPosition = guiGraphics.guiHeight() / 2 - 7 + 16;

        float progressRatio = MagicWandItem.getUseProgress(player, guiGraphics.deltaTracker().getGameTimeDeltaPartialTick(false));

        if (progressRatio >= 1.0F) {
            guiGraphics.blitSprite(GuiPipeline.CROSSHAIR, CROSSHAIR_WAND_INDICATOR_FULL_SPRITE, indicatorXPosition, indicatorYPosition, 16, 16);
            return;
        }

        guiGraphics.blitSprite(GuiPipeline.CROSSHAIR, CROSSHAIR_WAND_INDICATOR_BACKGROUND_SPRITE, indicatorXPosition, indicatorYPosition, 16, 4);

        int progressWidth = (int)(progressRatio * 17.0F);
        guiGraphics.blitSprite(GuiPipeline.CROSSHAIR, CROSSHAIR_WAND_INDICATOR_PROGRESS_SPRITE, 16, 4, 0, 0, indicatorXPosition, indicatorYPosition, progressWidth, 4);
    }
}
