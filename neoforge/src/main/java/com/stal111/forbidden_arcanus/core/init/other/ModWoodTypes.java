package com.stal111.forbidden_arcanus.core.init.other;

import com.stal111.forbidden_arcanus.ForbiddenArcanus;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.WoodType;

/**
 * Mod Wood Types <br>
 * Forbidden Arcanus - com.stal111.forbidden_arcanus.init.other.ModWoodTypes
 *
 * @author stal111
 * @since 2021-11-22
 */
public class ModWoodTypes {

    public static final WoodType FUNGYSS = new WoodType(ForbiddenArcanus.identifier("fungyss").toString(), BlockSetType.DEFAULT_WOOD);
    public static final WoodType AURUM = new WoodType(ForbiddenArcanus.identifier("aurum").toString(), BlockSetType.DEFAULT_WOOD);
    public static final WoodType EDELWOOD = new WoodType(ForbiddenArcanus.identifier("edelwood").toString(), BlockSetType.DEFAULT_WOOD);

}
