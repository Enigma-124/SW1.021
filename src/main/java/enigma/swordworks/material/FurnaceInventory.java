package enigma.swordworks.material;

import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;

public final class FurnaceInventory extends SimpleContainer {

    public static final int INPUT = 0;
    public static final int OUTPUT = 1;

    private final AlloyFurnace furnace = new AlloyFurnace();

    public FurnaceInventory(){
        super(2);
    }
    @Override
    public boolean canPlaceItem(int slot, ItemStack stack){
        return slot == INPUT && MaterialInputs.get(stack) != null;
    }

    public boolean load(int count){
        if (!MaterialInputs.load(furnace, getItem(INPUT), count)) {
            return false;
        }

        setChanged();
        return true;
    }

    public boolean start(int requiredTicks){
        if(furnace.canStart() || requiredTicks <=0){
            return false;
        }
        furnace.start(requiredTicks);
        setChanged();
        return true;
    }

    public void tick(double heat, double cooling){
        furnace.tick(heat, cooling);
    }
    public boolean collect(){
        return AlloyBillet.ITEM.collect(furnace, this, OUTPUT);
    }
}
