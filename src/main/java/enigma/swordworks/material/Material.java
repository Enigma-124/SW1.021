package enigma.swordworks.material;

import java.util.Map;
import java.util.function.ToDoubleFunction;

public record Material(Map<MaterialType, Double> comp, double purity, double amount, String name, double blazeShare) {
    public static final double MAX_BLAZE_BONUS = 0.10;

    public Material(Map<MaterialType, Double> comp, double purity, double amount, String name) {
        this(comp, purity, amount, name, 0.0);
    }

    public Material {
        comp = Map.copyOf(comp);

        if (!Double.isFinite(purity) || purity < 0 || purity > 1) {
            throw new IllegalArgumentException("Purity must be between 0 and 1");
        }
        if (!Double.isFinite(amount) || amount <= 0) {
            throw new IllegalArgumentException("Batch amount must be positive and finite");
        }
        if (!Double.isFinite(blazeShare) || blazeShare < 0 || blazeShare > 1) {
            throw new IllegalArgumentException("Blaze share must be between 0 and 1");
        }
    }

    public AlloyType alloyType() {
        return AlloyRegistry.find(comp);
    }

    public String name() {
        AlloyType alloy = alloyType();
        if (alloy != null){
            return alloy.name();
        }
        if (comp.size() == 1){
            return comp.keySet().iterator().next().name();
        }
        return name;
    }

    public double hardness() {
        AlloyType alloy = alloyType();
        double base;

        if (alloy != null) {
            base = alloy.hardness();
        } else {
            base = weightedAverage(MaterialType::hardness);

            if (comp.size() > 1) {
                double largestShare = comp.values().stream().mapToDouble(Double::doubleValue).max().orElseThrow();
                base *= 1.0 + (1.0 - largestShare);
            }
        }

        return base * statMultiplier();
    }

    public double density() {
        AlloyType alloy = alloyType();
        return alloy == null ? weightedAverage(MaterialType::density) : alloy.density();
    }

    public double toughness() {
        AlloyType alloy = alloyType();
        double base = alloy == null ? weightedAverage(MaterialType::toughness) : alloy.toughness();

        return base * statMultiplier();
    }

    private double statMultiplier() {
        return purity * (1.0 + MAX_BLAZE_BONUS * blazeShare);
    }

    private double weightedAverage(ToDoubleFunction<MaterialType> property) {
        double result = 0.0;
        for (var entry : comp.entrySet()) {
            result += property.applyAsDouble(entry.getKey()) * entry.getValue();
        }
        return result;
    }
}