package enigma.swordworks.material;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

public record MaterialComposition(Map<String, Double> components) {

    private static final double TOLERANCE = 0.000001;

    public MaterialComposition(Map<String, Double> components) {
        Objects.requireNonNull(components, "Components cannot be null");
        if (components.isEmpty()) {
            throw new IllegalArgumentException("Composisition cannot be empty");
        }

        Map<String, Double> validated = new LinkedHashMap<>();
        double total = 0.0;

        for (Map.Entry<String, Double> entry : components.entrySet()) {
            String id = Objects.requireNonNull(entry.getKey(), "Component ID cannot be Null ");
            Double fraction = Objects.requireNonNull(entry.getValue(), "Component fraction must be between 0 and 1");

            if (!Double.isFinite(fraction) || fraction <= 0.0 || fraction > 1.0) {
                throw new IllegalArgumentException("Component fraction must be between 0 and 1");
            }

            validated.put(id, fraction);
            total += fraction;
        }

        if (Math.abs(total - 1.0) > TOLERANCE) {
            throw new IllegalArgumentException("Comosition fractions must add up to 1");
        }

        Map<String, Double> normalized = new LinkedHashMap<>();

        for (Map.Entry<String, Double> entry : validated.entrySet()) {
            normalized.put(entry.getKey(), entry.getValue() / total);
        }

        this.components = Collections.unmodifiableMap(normalized);
    }

    public static MaterialComposition single(String materialId) {
        return new MaterialComposition(Map.of(materialId, 1.0));
    }

    public double getFraction(String materialId) {
        return components.getOrDefault(materialId, 0.0);
    }

    public boolean contains(String materialId) {
        return components.containsKey(materialId);
    }

    public boolean isSingleMaterial() {
        return components.size() == 1;
    }

    public String getSingleMaterialId() {
        if (!isSingleMaterial()) {
            throw new IllegalStateException("Composition contains multiple materials");
        }
        return components.keySet().iterator().next();
    }
}
