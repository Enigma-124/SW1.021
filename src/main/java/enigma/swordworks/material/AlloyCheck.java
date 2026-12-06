package enigma.swordworks.material;

import com.mojang.serialization.JsonOps;

import java.util.Map;

public class AlloyCheck {
    public static void main(String[] args) {
        Material bronze = new Material(
                AlloyRegistry.BRONZE.composition(), 1.0, 10.0, "Bronze"
        );
        Material brass = new Material(
                AlloyRegistry.BRASS.composition(), 1.0, 10.0, "Brass"
        );
        Material steel = new Material(
                AlloyRegistry.STEEL.composition(), 1.0, 10.0, "Steel"
        );
        Material custom = new Material(
                Map.of(MaterialRegistry.COPPER, 0.80, MaterialRegistry.TIN, 0.20),
                1.0, 10.0, "4Cu 1Sn"
        );
        Material lowerPurity = new Material(
                bronze.comp(), 0.80, bronze.amount(), bronze.name()
        );

        check(bronze, "Bronze", 3.75);
        check(brass, "Brass", 3.75);
        check(steel, "Steel", 5.25);
        check(custom, "4Cu 1Sn", 3.75);
        check(lowerPurity, "Bronze", 3.0);

        var mix = new AlloyFurnace();
        mix.add(MaterialRegistry.COPPER, 0.1);
        mix.add(MaterialRegistry.COPPER, 0.2);
        mix.add(MaterialRegistry.IRON, 0.1);

        String name = mix.alloyName();
        if (!"3Cu 1Fe".equals(name)) {
            throw new AssertionError("Expected 3Cu 1Fe, got " + name);
        }

        var experiment = new AlloyFurnace();
        experiment.add(MaterialRegistry.COPPER, 8);
        experiment.add(MaterialRegistry.IRON, 1);
        experiment.add(MaterialRegistry.TIN, 1);
        experiment.start(20);

        for (int i = 0; i < 20; i++) {
            experiment.tick(Fuel.LAVA);
        }

        Material invented = experiment.finish();
        check(invented, "8Cu 1Fe 1Sn", 6.25);

        var furnace = new AlloyFurnace();
        furnace.add(MaterialRegistry.COPPER, 9);
        furnace.add(MaterialRegistry.TIN, 1);
        furnace.start(20);

        for (int i = 0; i < 10; i++) {
            furnace.tick(Fuel.BLAZE);
        }

        var saved = AlloyFurnace.CODEC.encodeStart(JsonOps.INSTANCE, furnace).getOrThrow();
        var loaded = AlloyFurnace.CODEC.parse(JsonOps.INSTANCE, saved).getOrThrow();
        var savedAgain = AlloyFurnace.CODEC.encodeStart(JsonOps.INSTANCE, loaded).getOrThrow();

        if (!saved.equals(savedAgain)) {
            throw new AssertionError("Furnace state changed during reload");
        }

        for (int i = 0; i < 10; i++) {
            loaded.tick(Fuel.LAVA);
        }

        Material smelted = loaded.finish();
        check(smelted, "Bronze", 3.9375);

        if (smelted.purity() != 1.0 || smelted.blazeShare() != 0.5) {
            throw new AssertionError("Expected 100% purity and 50% blaze coverage");
        }

        System.out.printf("Furnace purity: %.1f%%%n", smelted.purity() * 100);
        System.out.println("Test Successful");
    }

    private static void check(Material material, String name, double hardness) {
        double actualHardness = material.hardness();

        if (!name.equals(material.name())
                || !(Math.abs(actualHardness - hardness) <= 0.000001)) {
            throw new AssertionError(
                    "Expected " + name + " with hardness " + hardness
                            + ", got " + material.name() + " with hardness " + actualHardness
            );
        }

        System.out.printf(
                "%s | hardness=%.4f | density=%.2f | toughness=%.2f%n",
                material.name(), actualHardness, material.density(), material.toughness()
        );
    }
}