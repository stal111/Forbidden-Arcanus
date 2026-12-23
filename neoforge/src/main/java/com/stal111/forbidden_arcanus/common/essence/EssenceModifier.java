package com.stal111.forbidden_arcanus.common.essence;

import net.minecraft.world.level.storage.loot.LootContext;

/**
 * @author stal111
 * @since 2023-02-19
 */
public interface EssenceModifier {
    boolean matches(EssenceType essenceType);

    int modify(int originalValue, LootContext context);

    default int getPriority() {
        return 0;
    }
}
