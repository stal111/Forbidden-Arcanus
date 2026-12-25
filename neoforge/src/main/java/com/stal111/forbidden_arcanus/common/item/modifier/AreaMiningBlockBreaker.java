package com.stal111.forbidden_arcanus.common.item.modifier;

import com.mojang.datafixers.util.Pair;
import com.stal111.forbidden_arcanus.common.item.modifier.effect.AreaMiningEffect;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.protocol.game.ClientboundBlockDestructionPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import java.util.*;

/**
 * Manages multi-block crack overlays and target selection for {@link AreaMiningEffect}.
 *
 * @author stal111
 */
public class AreaMiningBlockBreaker {

    private static final Map<UUID, AreaMiningBlockBreaker> ACTIVE_BREAKERS = new HashMap<>();
    private static final Map<UUID, AreaMiningBlockBreaker> ACTIVE_CLIENT_BREAKERS = new HashMap<>();

    private final Level level;
    private final BlockPos pos;
    private final BlockState state;
    private final Direction facing;
    private final Player player;
    private final AreaMiningEffect effect;
    private final Map<BlockPos, Integer> idFromPos;

    private AreaMiningBlockBreaker(Level level, BlockPos pos, BlockState state, Direction facing, Player player, AreaMiningEffect effect, List<BlockPos> positions) {
        this.level = level;
        this.pos = pos.immutable();
        this.state = state;
        this.facing = facing;
        this.player = player;
        this.effect = effect;

        Map<BlockPos, Integer> ids = new LinkedHashMap<>(positions.size());
        int baseId = player.getId() * 64 + 1;
        for (int i = 0; i < positions.size(); i++) {
            ids.put(positions.get(i), -(baseId + i));
        }
        this.idFromPos = ids;
    }

    public static AreaMiningBlockBreaker getOrCreate(Level level, BlockPos pos, BlockState state, Direction facing, Player player, AreaMiningEffect effect) {
        UUID uuid = player.getUUID();
        Map<UUID, AreaMiningBlockBreaker> map = getBreakerMap(level);
        AreaMiningBlockBreaker existing = map.get(uuid);

        if (existing != null && existing.matches(level, pos, facing, effect)) {
            return existing;
        }

        if (existing != null) {
            existing.stop();
        }

        List<BlockPos> positions = findTargetPositions(level, pos, state, facing, effect);
        AreaMiningBlockBreaker created = new AreaMiningBlockBreaker(level, pos, state, facing, player, effect, positions);
        map.put(uuid, created);

        return created;
    }

    public static List<BlockPos> findTargetPositions(Level level, BlockPos centerPos, BlockState centerState, Direction facing, AreaMiningEffect effect) {
        int radius = effect.radius();
        int data3d = facing.get3DDataValue();
        Direction first = Direction.from3DDataValue(data3d + 2);
        Direction second = Direction.from3DDataValue(data3d + 4);

        Pair<BlockPos, BlockPos> corners = Pair.of(
                centerPos.relative(first, radius).relative(second, radius),
                centerPos.relative(first, -radius).relative(second, -radius)
        );

        return BlockPos.betweenClosedStream(corners.getFirst(), corners.getSecond())
                .filter(candidatePos -> !candidatePos.equals(centerPos))
                .filter(candidatePos -> effect.matchesBlock(centerState, level.getBlockState(candidatePos)))
                .map(BlockPos::immutable)
                .toList();
    }

    public static Optional<AreaMiningBlockBreaker> get(Level level, Player player) {
        return Optional.ofNullable(getBreakerMap(level).get(player.getUUID()));
    }

    public static void stop(Level level, Player player) {
        AreaMiningBlockBreaker breaker = getBreakerMap(level).get(player.getUUID());
        if (breaker != null) {
            breaker.stop();
        }
    }

    public static void clearServer() {
        List.copyOf(ACTIVE_BREAKERS.values()).forEach(AreaMiningBlockBreaker::stop);
        ACTIVE_BREAKERS.clear();
    }

    public static void clearClient() {
        List.copyOf(ACTIVE_CLIENT_BREAKERS.values()).forEach(AreaMiningBlockBreaker::stop);
        ACTIVE_CLIENT_BREAKERS.clear();
    }

    private static Map<UUID, AreaMiningBlockBreaker> getBreakerMap(Level level) {
        return level.isClientSide() ? ACTIVE_CLIENT_BREAKERS : ACTIVE_BREAKERS;
    }

    private boolean matches(Level level, BlockPos pos, Direction facing, AreaMiningEffect effect) {
        return this.level == level && this.pos.equals(pos) && this.facing == facing && this.effect.equals(effect);
    }

    public void update(int destroyProgress) {
        if (destroyProgress >= 10 || !this.checkPositions()) {
            return;
        }

        for (BlockPos offsetPos : this.idFromPos.keySet()) {
            this.updateBreakingProgress(offsetPos, destroyProgress);
        }
    }

    private boolean checkPositions() {
        Iterator<Map.Entry<BlockPos, Integer>> iterator = this.idFromPos.entrySet().iterator();

        while (iterator.hasNext()) {
            Map.Entry<BlockPos, Integer> entry = iterator.next();
            BlockPos targetPos = entry.getKey();

            if (!this.effect.matchesBlock(this.state, this.level.getBlockState(targetPos))) {
                this.updateBreakingProgress(targetPos, -1);
                iterator.remove();
            }
        }

        if (this.idFromPos.isEmpty()) {
            this.stop();
            return false;
        }

        return true;
    }

    public void stop() {
        this.idFromPos.keySet().forEach(offsetPos -> this.updateBreakingProgress(offsetPos, -1));
        getBreakerMap(this.level).remove(this.player.getUUID(), this);
    }

    private void updateBreakingProgress(BlockPos pos, int progress) {
        Integer id = this.idFromPos.get(pos);

        if (id == null) {
            return;
        }

        if (this.level instanceof ServerLevel serverLevel) {
            for (ServerPlayer serverPlayer : serverLevel.getServer().getPlayerList().getPlayers()) {
                if (serverPlayer.level() == serverLevel && serverPlayer.getId() != this.player.getId()) {
                    double dx = (double) pos.getX() - serverPlayer.getX();
                    double dy = (double) pos.getY() - serverPlayer.getY();
                    double dz = (double) pos.getZ() - serverPlayer.getZ();

                    if (dx * dx + dy * dy + dz * dz < 1024.0D) {
                        serverPlayer.connection.send(new ClientboundBlockDestructionPacket(id, pos, progress));
                    }
                }
            }
            return;
        }

        this.level.destroyBlockProgress(id, pos, progress);
    }
}
