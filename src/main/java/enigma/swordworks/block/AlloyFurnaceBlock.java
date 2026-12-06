package enigma.swordworks.block;

import enigma.swordworks.SwordWorks;
import enigma.swordworks.material.Fuel;
import enigma.swordworks.material.FurnaceInventory;
import enigma.swordworks.material.MaterialInputs;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jspecify.annotations.NonNull;
import enigma.swordworks.material.AlloyBillet;
import enigma.swordworks.material.Material;
import net.minecraft.world.Containers;

public final class AlloyFurnaceBlock extends Block implements EntityBlock {
    private static final int BATCH_TICKS = 200;

    public AlloyFurnaceBlock(Properties properties) {
        super(properties);
    }

    @Override
    public AlloyFurnaceEntity newBlockEntity(@NonNull BlockPos pos, @NonNull BlockState state) {
        return new AlloyFurnaceEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(
            Level level, @NonNull BlockState state, @NonNull BlockEntityType<T> type) {
        if (level.isClientSide() || type != SwordWorks.ALLOY_FURNACE_ENTITY) {
            return null;
        }

        return (world, pos, blockState, entity) -> {
            if (entity instanceof AlloyFurnaceEntity furnace) {
                furnace.tick();
            }
        };
    }

    @Override
    protected @NonNull InteractionResult useItemOn(
            @NonNull ItemStack held, @NonNull BlockState state, @NonNull Level level, @NonNull BlockPos pos,
            @NonNull Player player, @NonNull InteractionHand hand, @NonNull BlockHitResult hit) {

        Fuel fuel = fuelOf(held);

        if (fuel == Fuel.NONE && MaterialInputs.get(held) == null) {
            return super.useItemOn(held, state, level, pos, player, hand, hit);
        }

        if (level.isClientSide()) return InteractionResult.SUCCESS;

        if (!(level.getBlockEntity(pos) instanceof AlloyFurnaceEntity furnace)) {
            return InteractionResult.PASS;
        }

        if (fuel != Fuel.NONE) {
            if (!furnace.addFuel(fuel)) {
                message(player, "The furnace still has fuel.");
                return InteractionResult.SUCCESS;
            }

            if (!player.isCreative()) {
                if (fuel == Fuel.LAVA) {
                    player.setItemInHand(hand, new ItemStack(Items.BUCKET));
                } else {
                    held.shrink(1);
                }
            }

            message(player, "Fuel added.");
            return InteractionResult.SUCCESS;
        }

        String ingredientName = held.getHoverName().getString();
        ItemStack ingredient = player.isCreative() ? held.copy() : held;

        if (furnace.inventory().loadOne(ingredient)) {
            message(player, "Loaded 1 " + ingredientName + ".");
        } else {
            message(player, "Collect the current batch before loading more.");
        }

        return InteractionResult.SUCCESS;
    }

    @Override
    protected @NonNull InteractionResult useWithoutItem(
            @NonNull BlockState state, @NonNull Level level, @NonNull BlockPos pos,
            Player player, @NonNull BlockHitResult hit) {

        if (!player.getMainHandItem().isEmpty()) return InteractionResult.PASS;
        if (level.isClientSide()) return InteractionResult.SUCCESS;

        if (!(level.getBlockEntity(pos) instanceof AlloyFurnaceEntity furnace)) {
            return InteractionResult.PASS;
        }

        FurnaceInventory inventory = furnace.inventory();

        if (inventory.getItem(FurnaceInventory.OUTPUT).isEmpty()) {
            inventory.collect();
        }

        if (!inventory.getItem(FurnaceInventory.OUTPUT).isEmpty()) {
            ItemStack output = inventory.getItem(FurnaceInventory.OUTPUT);
            Material batch = output.get(AlloyBillet.ALLOY);
            if (batch == null) return InteractionResult.FAIL;

            int count = Math.max(1, (int) Math.floor(batch.amount() * 0.9));

            Material unit = new Material(
                    batch.comp(),
                    batch.purity(),
                    1.0,
                    batch.name(),
                    batch.blazeShare()
            );

            ItemStack billet = AlloyBillet.ITEM.cast(unit);
            inventory.removeItem(FurnaceInventory.OUTPUT, 1);

            int inHand = Math.min(count, billet.getMaxStackSize());
            player.setItemInHand(InteractionHand.MAIN_HAND, billet.copyWithCount(inHand));

            int remaining = count - inHand;
            while (remaining > 0) {
                int size = Math.min(remaining, billet.getMaxStackSize());
                ItemStack extra = billet.copyWithCount(size);

                player.getInventory().add(extra);
                if (!extra.isEmpty()) {
                    Containers.dropItemStack(level, player.getX(), player.getY(), player.getZ(), extra);
                }

                remaining -= size;
            }

            message(player, "Collected " + count + (count == 1 ? " billet." : " billets."));
        } else if (inventory.isRunning()) {
            message(player, "Batch unfinished. Add fuel if it has run out.");
        } else if (inventory.start(BATCH_TICKS)) {
            message(player, "Batch started.");
        } else {
            message(player, "Load at least one ingredient first.");
        }

        return InteractionResult.SUCCESS;
    }

    private static Fuel fuelOf(ItemStack stack) {
        if (stack.is(Items.COAL)) return Fuel.COAL;
        if (stack.is(Items.LAVA_BUCKET)) return Fuel.LAVA;
        if (stack.is(Items.BLAZE_ROD)) return Fuel.BLAZE;
        return Fuel.NONE;
    }

    private static void message(Player player, String text) {
        player.sendOverlayMessage(Component.literal(text));
    }
}