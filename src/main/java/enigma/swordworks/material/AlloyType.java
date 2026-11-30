package enigma.swordworks.material;

import java.util.Map;

public record AlloyType(String id, String name, Map<MaterialType, Double> composition, double hardness, double density,
                        double toughness, double corrosionResistance) {
    public AlloyType {
        composition = Map.copyOf(composition);
    }

}
