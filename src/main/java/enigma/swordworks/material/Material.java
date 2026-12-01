package enigma.swordworks.material;

import java.util.Map;
import java.util.function.ToDoubleFunction;

public record Material(Map<MaterialType, Double> comp, double purity, double amount, String name) {
    public Material {
        comp = Map.copyOf(comp);
        if (!Double.isFinite(purity) || purity < 0 || purity > 1) {
            throw new IllegalArgumentException("Purity must be between 0 and 1");
        }
        if (!Double.isFinite(amount) || amount <= 0) {
            throw new IllegalArgumentException("Batch amount must be positive and finite");
        }
    }

    public AlloyType alloyType() {
        return AlloyRegistry.find(comp);
    }

    public String name() {
        AlloyType alloy = alloyType();
        if (alloy != null) {
            return alloy.name();
        }
        if (comp.size() == 1) {
            return comp.keySet().iterator().next().name();
        }
        return name;
    }

    public double hardness() {
        AlloyType alloy = alloyType();
        double base = alloy == null ? weightedAverage(MaterialType::hardness) : alloy.hardness();
        return base * purity;
    }

    public double density() {
        AlloyType alloy = alloyType();
        return alloy == null ? weightedAverage(MaterialType::density) : alloy.density();
    }

    public double toughness() {
        AlloyType alloy = alloyType();
        double base = alloy == null ? weightedAverage(MaterialType::toughness) : alloy.toughness();
        return base * purity;
    }

    public double corrosionResistance() {
        AlloyType alloy = alloyType();
        double base = alloy == null ? weightedAverage(MaterialType::corrosionResistance) : alloy.corrosionResistance();
        return base * purity;
    }

    private double weightedAverage(ToDoubleFunction<MaterialType> property) {
        double result = 0;
        for (var ingredient : comp.entrySet()) {
            result += property.applyAsDouble(ingredient.getKey()) * ingredient.getValue();
        }
        return result;
    }
}
