package net.meatwo310.create_mochitsuki;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import vectorwing.farmersdelight.common.block.FeastBlock;

/** A feast that serves mochi. */
public class KagamiMochiBlock extends FeastBlock {
    private static final VoxelShape STAND = Shapes.or(box(3, 0, 3, 13, 3, 13), box(1, 3, 1, 15, 5, 15));
    private static final VoxelShape LOWER_MOCHI = Shapes.or(STAND, box(2, 5, 2, 14, 8, 14));

    /** Indexed by the remaining servings. */
    private static final VoxelShape[] SHAPES = {
            Shapes.or(STAND, box(6, 5, 6, 10, 9, 10)),
            LOWER_MOCHI,
            Shapes.or(LOWER_MOCHI, box(6, 8, 6, 10, 13, 10)),
            Shapes.or(LOWER_MOCHI, box(4, 8, 4, 12, 12, 12)),
            Shapes.or(LOWER_MOCHI, box(4, 8, 4, 12, 11, 12), box(6, 11, 6, 10, 16, 10))
    };

    public KagamiMochiBlock(Properties properties) {
        super(properties, ModContent.MOCHI, true);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES[state.getValue(SERVINGS)];
    }
}
