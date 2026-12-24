package com.stal111.forbidden_arcanus.common.item.enhancer;

import com.stal111.forbidden_arcanus.common.essence.EssenceModifier;
import com.stal111.forbidden_arcanus.common.item.enhancer.effect.ModifyEctoplasmDurationEffect;
import com.stal111.forbidden_arcanus.core.init.ModDataComponents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.context.ContextKeySet;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Optional;

/**
 * @author stal111
 * @since 14.05.2024
 */
public class EnhancerHelper {

    public static final ContextKeySet CONTEXT_PARAM_SET = new ContextKeySet.Builder()
            .required(LootContextParams.ORIGIN)
            .optional(LootContextParams.BLOCK_STATE)
            .optional(LootContextParams.BLOCK_ENTITY)
            .build();

    public static LootContext createContext(ServerLevel level, BlockPos pos) {
        LootParams params = new LootParams.Builder(level)
                .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(pos))
                .withOptionalParameter(LootContextParams.BLOCK_STATE, level.getBlockState(pos))
                .withOptionalParameter(LootContextParams.BLOCK_ENTITY, level.getBlockEntity(pos))
                .create(CONTEXT_PARAM_SET);

        return new LootContext.Builder(params).create(Optional.empty());
    }

    public static Optional<EnhancerDefinition> getEnhancer(ItemStack stack) {
        return getEnhancerHolder(stack).map(Holder::value);
    }

    public static Optional<Holder<EnhancerDefinition>> getEnhancerHolder(ItemStack stack) {
        return Optional.ofNullable(stack.get(ModDataComponents.ENHANCER));
    }

    public static List<EssenceModifier> getEssenceModifiers(HolderSet<EnhancerDefinition> enhancers, EnhancerTarget target, LootContext context) {
        return enhancers.stream()
                .flatMap(enhancerDefinition -> enhancerDefinition.value().getEffects(target, context))
                .filter(effect -> effect instanceof EssenceModifier)
                .map(effect -> (EssenceModifier) effect)
                .toList();
    }

    public static List<ModifyEctoplasmDurationEffect> getSoulDurationModifiers(HolderSet<EnhancerDefinition> enhancers, EnhancerTarget target, LootContext context) {
        return enhancers.stream()
                .flatMap(enhancerDefinition -> enhancerDefinition.value().getEffects(target, context))
                .filter(effect -> effect instanceof ModifyEctoplasmDurationEffect)
                .map(effect -> (ModifyEctoplasmDurationEffect) effect)
                .toList();
    }

    public static int getModifiedEctoplasmDuration(HolderSet<EnhancerDefinition> enhancers, EnhancerTarget target, LootContext context, int base) {
        int current = base;
        for (ModifyEctoplasmDurationEffect effect : getSoulDurationModifiers(enhancers, target, context)) {
            current = effect.modifier().apply(current, context);
        }
        return current;
    }
}
