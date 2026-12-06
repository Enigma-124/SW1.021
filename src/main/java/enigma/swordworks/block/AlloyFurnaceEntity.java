package enigma.swordworks.block;

import enigma.swordworks.SwordWorks;
import enigma.swordworks.material.FurnaceInventory;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.NonNull;

public final class AlloyFurnaceEntity extends BlockEntity {
    private FurnaceInventory inventory = new FurnaceInventory();

    public AlloyFurnaceEntity(BlockPos pos, BlockState state) {
        super(SwordWorks.ALLOY_FURNACE_ENTITY, pos, state);
        watchInventory();
    }

    public FurnaceInventory inventory() {
        return inventory;
    }

    private void watchInventory() {
        inventory.onChange(this::setChanged);
    }

    @Override
    protected void saveAdditional(@NonNull ValueOutput output) {
        super.saveAdditional(output);
        output.store("inventory", FurnaceInventory.CODEC, inventory);
    }

    @Override
    protected void loadAdditional(@NonNull ValueInput input) {
        super.loadAdditional(input);
        inventory = input.read("inventory", FurnaceInventory.CODEC).orElseGet(FurnaceInventory::new);
        watchInventory();
    }
}