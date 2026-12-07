package enigma.swordworks.material;

public enum Fuel {
    NONE(0.0),
    BASIC(0.85),
    COAL(0.92),
    LAVA(1.0),
    BLAZE(1.0);

    final double quality;

    Fuel(double quality){
        this.quality=quality;
    }

}
