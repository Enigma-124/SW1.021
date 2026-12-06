package enigma.swordworks.material;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.NonNull;

import java.util.Optional;

public final class FurnaceInventory extends SimpleContainer {

    public static final int INPUT = 0;
    public static final int OUTPUT = 1;

    public static final Codec<FurnaceInventory> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    AlloyFurnace.CODEC.fieldOf("batch").forGetter(inv -> inv.furnace),
                    ItemStack.CODEC.optionalFieldOf("input").forGetter(inv -> inv.savedStack(INPUT)),
                    ItemStack.CODEC.optionalFieldOf("output").forGetter(inv -> inv.savedStack(OUTPUT))
            ).apply(instance, FurnaceInventory::new));

    private Optional<ItemStack> savedStack(int slot){
        ItemStack stack = getItem(slot);
        return stack.isEmpty()?Optional.empty():Optional.of(stack);
    }

    private final AlloyFurnace furnace;
    private Runnable onChange;

    public void onChange(Runnable action) {
        onChange = action;
    }

    @Override
    public void setChanged() {
        super.setChanged();
        if (onChange != null) {
            onChange.run();
        }
    }

    public FurnaceInventory(){
        this(new AlloyFurnace(), Optional.empty(), Optional.empty());
    }
    private FurnaceInventory(AlloyFurnace furnace, Optional<ItemStack> input, Optional<ItemStack> output){
        super(2);
        this.furnace = furnace;
        input.ifPresent(stack -> setItem(INPUT, stack));
        output.ifPresent(stack -> setItem(OUTPUT, stack));
    }
    @Override
    public boolean canPlaceItem(int slot, @NonNull ItemStack stack){
        return slot == INPUT && MaterialInputs.get(stack) != null;
    }

    public boolean load(int count){
        if (!MaterialInputs.load(furnace, getItem(INPUT), count)) {
            return false;
        }

        setChanged();
        return true;
    }
    public boolean loadOne(ItemStack held) {
        if (!MaterialInputs.load(furnace, held, 1)) {
            return false;
        }

        setChanged();
        return true;
    }

    public boolean isRunning() {
        return furnace.isRunning();
    }

    public boolean start(int requiredTicks){
        if(!furnace.canStart() || requiredTicks <=0){
            return false;
        }
        furnace.start(requiredTicks);
        setChanged();
        return true;
    }

    public void tick(Fuel fuel){
        if(furnace.tick(fuel)){
            setChanged();
        }
    }
    public boolean collect(){
        return AlloyBillet.ITEM.collect(furnace, this, OUTPUT);
    }
}
