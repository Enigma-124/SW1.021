package enigma.swordworks.block;

import enigma.swordworks.SwordWorks;
import enigma.swordworks.material.Fuel;
import enigma.swordworks.material.FurnaceInventory;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.NonNull;

public final class AlloyFurnaceEntity extends BlockEntity {
    private static final int TICKS_PER_FUEL = 100;

    private FurnaceInventory inventory = new FurnaceInventory();
    private Fuel fuel = Fuel.NONE;
    private int fuelTicks;

    public AlloyFurnaceEntity(BlockPos pos, BlockState state) {
        super(SwordWorks.ALLOY_FURNACE_ENTITY, pos, state);
        inventory.onChange(this::setChanged);
    }

    public FurnaceInventory inventory() {
        return inventory;
    }

    public boolean addFuel(Fuel next) {
        if (next == Fuel.NONE || fuelTicks > 0) {
            return false;
        }

        fuel = next;
        fuelTicks = TICKS_PER_FUEL;
        setChanged();
        return true;
    }

    public void tick() {
        if (fuelTicks == 0 || !inventory.isRunning()) {
            return;
        }

        fuelTicks--;
        inventory.tick(fuel);

        if (fuelTicks == 0) {
            fuel = Fuel.NONE;
        }
    }

    @Override
    protected void saveAdditional(@NonNull ValueOutput output) {
        super.saveAdditional(output);
        output.store("inventory", FurnaceInventory.CODEC, inventory);
        output.putString("fuel", fuel.name());
        output.putInt("fuel_ticks", fuelTicks);
    }

    @Override
    protected void loadAdditional(@NonNull ValueInput input) {
        super.loadAdditional(input);

        inventory = input.read("inventory", FurnaceInventory.CODEC)
                .orElseGet(FurnaceInventory::new);
        inventory.onChange(this::setChanged);

        fuel = switch (input.getStringOr("fuel", "NONE")) {
            case "COAL" -> Fuel.COAL;
            case "LAVA" -> Fuel.LAVA;
            case "BLAZE" -> Fuel.BLAZE;
            default -> Fuel.NONE;
        };

        fuelTicks = fuel == Fuel.NONE
                ? 0
                : Math.clamp(input.getIntOr("fuel_ticks", 0), 0, TICKS_PER_FUEL);
    }
}