package enigma.swordworks.material;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import enigma.swordworks.SwordWorks;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.Locale;

public final class AlloyBillet extends Item {

    private static final Codec<MaterialType> TYPE_CODEC = Codec.STRING.comapFlatMap(
            id -> {
                MaterialType type  = MaterialRegistry.get(id);
                return type == null
                        ? DataResult.error(() -> "Unknown SwordWorks material: " + id)
                        : DataResult.success(type);
            },
            MaterialType::id
    );
    private static final Codec<Material> MATERIAL_CODEC =
            RecordCodecBuilder.create(instance -> instance.group(
                    Codec.unboundedMap(TYPE_CODEC, Codec.doubleRange(0.0, 1.0)).fieldOf("composition").forGetter(Material::comp),
                    Codec.doubleRange(0.0, 1.0).fieldOf("purity").forGetter(Material::purity),
                    Codec.DOUBLE.fieldOf("amount").forGetter(Material::amount),
                    Codec.STRING.optionalFieldOf("name", "Alloy").forGetter(Material::name)
            ).apply(instance, Material::new));

    public static final DataComponentType<Material> ALLOY = Registry.register(
            BuiltInRegistries.DATA_COMPONENT_TYPE,
            SwordWorks.id("alloy"),
            DataComponentType.<Material>builder().persistent(MATERIAL_CODEC).build()
    );

    private static final ResourceKey<Item> KEY = ResourceKey.create(Registries.ITEM, SwordWorks.id("alloy_billet"));

    public static final AlloyBillet ITEM = Registry.register(
            BuiltInRegistries.ITEM,
            KEY,
            new AlloyBillet(new Item.Properties().setId(KEY).stacksTo(1))
    );

    private AlloyBillet(Item.Properties properties){
        super(properties);
    }

    public ItemStack cast(Material batch){
        ItemStack stack = new ItemStack(ITEM);
        stack.set(ALLOY, batch);
        return stack;
    }

    @Override
    public Component getName(ItemStack stack){
        Material batch = stack.get(ALLOY);
        if(batch == null){
            return super.getName(stack);
        }
        String purity = String.format(Locale.ROOT, "%.1f", batch.purity()*100);
        return Component.translatable("item.swordworks.alloy_billet.named", batch.name(), purity);
    }
}
