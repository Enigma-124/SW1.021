package enigma.swordworks.material;

import java.util.Map;
import com.mojang.serialization.JsonOps;

public class AlloyCheck {
    static void main() {
        Material bronze = new Material(Map.of(MaterialRegistry.COPPER, 0.90, MaterialRegistry.TIN, 0.10), 1.0, 10.0, "Bronze");
        Material brass = new Material(Map.of(MaterialRegistry.COPPER, 0.70, MaterialRegistry.ZINC, 0.30), 1.0, 10.0, "Brass");
        Material steel = new Material(Map.of(MaterialRegistry.IRON, 0.98, MaterialRegistry.CARBON, 0.02), 1.0, 10.0, "Steel");
        Material custom = new Material(Map.of(MaterialRegistry.COPPER, 0.80, MaterialRegistry.TIN, 0.20), 1.0, 10.0, "4Cu 1Sn");

        check(bronze, "Bronze", 3.5);
        check(brass, "Brass", 3.0);
        check(steel, "Steel", 6.0);
        check(custom, "4Cu 1Sn", 2.7);

        Material lowerPurity = new Material(bronze.comp(), 0.80, bronze.amount(), bronze.name());
        check(lowerPurity, "Bronze", 2.8);

        var mix = new AlloyFurnace();
        mix.add(MaterialRegistry.COPPER, 0.1);
        mix.add(MaterialRegistry.COPPER, 0.2);
        mix.add(MaterialRegistry.IRON, 0.1);

        String name = mix.alloyName();
        if (!"3Cu 1Fe".equals(name)) {
            throw new AssertionError("Expected 3Cu 1Fe, got " + name);
        }

        var furnace = new AlloyFurnace();
        furnace.add(MaterialRegistry.COPPER, 9);
        furnace.add(MaterialRegistry.TIN, 1);
        furnace.start(20);
        while (furnace.progress() < 0.5) {
            double heat = furnace.temp() < furnace.targetTemp() ? 1.0 : 0.0;
            furnace.tick(heat, 0.0);
        }

        var saved = AlloyFurnace.CODEC.encodeStart(JsonOps.INSTANCE, furnace).getOrThrow();
        var loaded = AlloyFurnace.CODEC.parse(JsonOps.INSTANCE, saved).getOrThrow();

        if (!saved.equals(AlloyFurnace.CODEC.encodeStart(JsonOps.INSTANCE, loaded).getOrThrow())) {
            throw new AssertionError("Furnace state changed during reload");
        }

        furnace = loaded;

        while (furnace.progress() < 1.0) {
            double heat = furnace.temp() < furnace.targetTemp() ? 1.0 : 0.0;
            furnace.tick(heat, 0.0);
        }

        Material smelted = furnace.finish();
        check(smelted, "Bronze", 3.5 * smelted.purity());

        System.out.printf("Furnace purity: %.1f%%%n", smelted.purity() * 100);

        System.out.println("Test Successful");
    }

    private static void check(Material material, String name, double hardness) {
        if (!material.name().equals(name) || Math.abs(material.hardness() - hardness) > 0.000001) {
            throw new AssertionError("Expected " + name + "with hardness " + hardness + ", got " + material.name() + " with hardness " + material.hardness());
        }

        System.out.printf("%s | hardness=%.2f | density=%.2f | toughness=%.2f | corrosion resistance=%.2f%n", material.name(), material.hardness(), material.density(), material.toughness(), material.corrosionResistance());
    }
}
