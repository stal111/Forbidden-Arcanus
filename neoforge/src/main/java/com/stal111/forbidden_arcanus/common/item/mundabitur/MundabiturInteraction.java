package com.stal111.forbidden_arcanus.common.item.mundabitur;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

/**
 * An interaction that can be done with {@link MundabiturDustItem}.
 *
 * @see EntityInteraction
 * @see TransformPatternInteraction
 * @author stal111
 * @since 05.11.2023
 */
public interface MundabiturInteraction<T extends MundabiturInteraction.Context> {

    Result prepare(T context);

    sealed interface Result {

        Pass PASS = new Pass();

        static Success success(Runnable action) {
            return new Success(action);
        }

        static Fail fail(Runnable onFail) {
            return new Fail(onFail);
        }

        record Success(Runnable action) implements Result {
        }

        record Fail(Runnable onFail) implements Result {
        }

        record Pass() implements Result {
        }
    }

    interface Context {
        Level getLevel();

        @Nullable
        Player getPlayer();

        BlockPos getPos();
    }
}
