package enigma.swordworks.material;

public record MaterialType(String id, String name, double hardness, double density, double toughness,
                           double corrosionResistance, double processTemp) {
    public MaterialType {
        if (id == null || id.isBlank() || name == null || name.isBlank()) {
            throw new IllegalArgumentException("Material ID and name are required");
        }
        if (!Double.isFinite(hardness) || hardness <= 0 || !Double.isFinite(density) || density <= 0 || !Double.isFinite(toughness) || toughness < 0 || !Double.isFinite(corrosionResistance) || corrosionResistance < 0 || !Double.isFinite(processTemp) || processTemp <= 0) {
            throw new IllegalArgumentException("Invalid material properties");
        }
    }

    public String symbol(){
        return switch(id){
            case "iron" -> "Fe";
            case "copper" -> "Cu";
            case "gold" -> "Au";
            case "tin" -> "Sn";
            case "zinc" -> "Zn";
            case "carbon" -> "C";
            case "diamond" -> "DI";
            case "netherite" -> "NT";
            default ->  id;
        };
    }
}
