package com.example.blockwars.block;

import com.example.blockwars.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

public class FactionBlock extends Block {
    private static final int SPREAD_INTERVAL_TICKS = 20; // 20 ticks = 1 second

    public enum Faction {
        RED, BLUE
    }

    private final Faction faction;

    public FactionBlock(Faction faction, BlockBehaviour.Properties properties) {
        super(properties);
        this.faction = faction;
    }

    @Override
    public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean moving) {
        super.onPlace(state, level, pos, oldState, moving);

        // Start this block's repeating server-side spread timer.
        if (!level.isClientSide && !oldState.is(state.getBlock())) {
            level.scheduleTick(pos, this, SPREAD_INTERVAL_TICKS);
        }
    }

    @Override
    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        // Pick one of the six directly adjacent positions once per second.
        Direction direction = Direction.values()[random.nextInt(Direction.values().length)];
        BlockPos targetPos = pos.relative(direction);

        if (level.hasChunkAt(targetPos)) {
            BlockState target = level.getBlockState(targetPos);

            // Factions spread only onto non-air blocks and do not replace themselves.
            if (!target.isAir() && !target.is(this)) {
                Block red = ModBlocks.RED_BLOCK.get();
                Block blue = ModBlocks.BLUE_BLOCK.get();
                Block enemy = faction == Faction.RED ? blue : red;

                // Preserve the existing battle behavior: an enemy block has a
                // 50% chance to be converted; other non-air blocks are converted.
                if (!target.is(enemy) || random.nextBoolean()) {
                    level.setBlock(targetPos, defaultBlockState(), Block.UPDATE_ALL);
                }
            }
        }

        // Keep spreading every second while this block remains in the world.
        if (level.getBlockState(pos).is(this)) {
            level.scheduleTick(pos, this, SPREAD_INTERVAL_TICKS);
        }
    }
}
