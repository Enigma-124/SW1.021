package enigma.swordworks.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.NonNull;

public final class AlloyFurnaceBlock extends Block implements EntityBlock {
    public AlloyFurnaceBlock(Properties properties) {
        super(properties);
    }

    @Override
    public AlloyFurnaceEntity newBlockEntity(@NonNull BlockPos pos, @NonNull BlockState state) {
        return new AlloyFurnaceEntity(pos, state);
    }
}