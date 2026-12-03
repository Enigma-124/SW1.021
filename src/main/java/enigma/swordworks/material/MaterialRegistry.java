package enigma.swordworks.material;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;

import java.util.LinkedHashMap;
import java.util.Map;

public final class MaterialRegistry {
    private static final Map<String, MaterialType> TYPES = new LinkedHashMap<>();

    public static final MaterialType IRON = add("iron", "Iron", 5.0, 7.87, 5.0, 2.0, 1538);

    public static final MaterialType COPPER = add("copper", "Copper", 3.0, 8.96, 4.0, 4.0, 1085);

    public static final MaterialType GOLD = add("gold", "Gold", 2.5, 19.32, 3.0, 9.0, 1064);

    public static final MaterialType TIN = add("tin", "Tin", 1.5, 7.31, 2.0, 5.0, 232);

    public static final MaterialType ZINC = add("zinc", "Zinc", 2.5, 7.14, 3.0, 4.0, 419);

    public static final MaterialType CARBON = add("carbon", "Carbon", 1.0, 2.26, 2.0, 8.0, 1200);

    public static final MaterialType DIAMOND = add("diamond", "Diamond", 10.0, 3.51, 1.0, 10.0, 2200);

    public static final MaterialType NETHERITE = add("netherite", "Netherite", 9.0, 8.0, 8.0, 8.0, 1900);

    private MaterialRegistry() {
    }

    private static MaterialType add(String id, String name, double hardness, double density, double toughness, double corrosionResistance, double processTemp) {
        return register(new MaterialType(id, name, hardness, density, toughness, corrosionResistance, processTemp));
    }

    public static MaterialType get(String id) {
        return TYPES.get(id);
    }

    public static MaterialType register(MaterialType type) {
        TYPES.put(type.id(), type);
        return type;
    }
    public static final Codec<MaterialType> TYPE_CODEC = Codec.STRING.comapFlatMap(
            id -> {
                MaterialType type  = MaterialRegistry.get(id);
                return type == null
                        ? DataResult.error(() -> "Unknown SwordWorks material: " + id)
                        : DataResult.success(type);
            },
            MaterialType::id
    );
}
