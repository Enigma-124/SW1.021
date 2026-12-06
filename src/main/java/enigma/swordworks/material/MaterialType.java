package enigma.swordworks.material;

public record MaterialType(String id, String name, double hardness,
                           double density, double toughness) {
    public MaterialType {
        if (id == null || id.isBlank() || name == null || name.isBlank()) {
            throw new IllegalArgumentException("Material ID and name are required");
        }

        if (!Double.isFinite(hardness) || hardness <= 0
                || !Double.isFinite(density) || density <= 0
                || !Double.isFinite(toughness) || toughness < 0) {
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

    public int color() {
        return switch (id) {
            case "iron"      -> 0xD8DCE2;
            case "copper"    -> 0xE58350;
            case "gold"      -> 0xFFD34D;
            case "tin"       -> 0xC3D5DD;
            case "zinc"      -> 0x96A8B8;
            case "carbon"    -> 0x39363E;
            case "diamond"   -> 0x52E3D5;
            case "netherite" -> 0x685767;
            default          -> 0xAAAAAA;
        };
    }
}
