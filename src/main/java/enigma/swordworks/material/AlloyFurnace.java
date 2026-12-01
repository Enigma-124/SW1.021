
package enigma.swordworks.material;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.StringJoiner;

public final class AlloyFurnace {

    private static final double ROOM_TEMP = 20;
    private static final double MAX_TEMP = 3000;
    private static final double HEAT_RATE = 20;
    private static final double TEMP_WINDOW = 0.10;
    private static final double PASSIVE_COOLING = 0.002;

    private final Map<MaterialType, Double> input = new LinkedHashMap<>();

    private double temp = ROOM_TEMP;
    private double targetTemp;
    private double amount;

    private double tempScore;
    private double stableScore;
    private double lastTemp = ROOM_TEMP;

    private int ticks;
    private int requiredTicks;

    private boolean running;

    public void add(MaterialType type, double amount) {
        if (running) {
            throw new IllegalStateException("Furnace is running");
        }
        Objects.requireNonNull(type, "Material Type is required");
        double total = this.amount + amount;

        if (amount <= 0 || !Double.isFinite(total)) {
            throw new IllegalArgumentException("Amount must be positive");
        }

        input.merge(type, amount, Double::sum);
        this.amount = total;
    }

    public void start(int requiredTicks) {
        if (running || input.isEmpty() || requiredTicks <= 0) {
            throw new IllegalStateException("Invalid furnace input");
        }

        this.requiredTicks = requiredTicks;

        for (var entry : input.entrySet()) {
            double fraction = entry.getValue()/amount;
            targetTemp += entry.getKey().processTemp()*fraction;
        }

        running = true;
        lastTemp = temp;
    }

    public void tick(double heat, double cooling) {
        if (!Double.isFinite(heat) || heat < 0 || !Double.isFinite(cooling) || cooling<0){
            throw new IllegalArgumentException("Heat and cooling must be finite and nonnegative");
        }

        double heated = (heat-cooling)*HEAT_RATE*(1-PASSIVE_COOLING);
        temp += heated-(temp-ROOM_TEMP)*PASSIVE_COOLING;
        temp = Math.clamp(temp, ROOM_TEMP, MAX_TEMP);

        if(!running){
            return;
        }

        double difference = Math.abs(temp - targetTemp);
        double tolerance = targetTemp * TEMP_WINDOW;

        if (difference <= tolerance) {
            ticks++;
            tempScore += 1.0 - difference / tolerance;
            stableScore += 1.0 - Math.min(Math.abs(temp - lastTemp) / HEAT_RATE, 1.0);
        }

        lastTemp = temp;
    }

    public Material finish() {

        if (!running || ticks < requiredTicks) {
            throw new IllegalStateException("Alloy has not been processed");
        }

        double tempAccuracy = tempScore / ticks;
        double stability = stableScore / ticks;
        double time = 1.0 - Math.min(Math.abs(ticks - requiredTicks) / (double) requiredTicks, 1.0);
        double purity = tempAccuracy * 0.50 + stability * 0.30 + time * 0.20;

        Map<MaterialType, Double> comp = new LinkedHashMap<>();

        for (var entry : input.entrySet()) {
            comp.put(entry.getKey(), entry.getValue() / amount);
        }

        Material result = new Material(comp, purity, amount, alloyName());
        reset();
        return result;
    }

    public double temp() {
        return temp;
    }

    public double targetTemp() {
        return targetTemp;
    }

    public double progress() {
        if (requiredTicks == 0) return 0;
        return Math.min(1.0, ticks / (double) requiredTicks);
    }

    private void reset() {
        input.clear();

        amount = 0;
        targetTemp = 0;
        tempScore = 0;
        stableScore = 0;
        ticks = 0;
        requiredTicks = 0;
        running = false;
        lastTemp = temp;
    }

    public String alloyName(){
        if(input.isEmpty()) return "";

        var parts = new LinkedHashMap<MaterialType, BigDecimal>();
        int scale = 0;

        for(var entry : input.entrySet()){
            var value = BigDecimal.valueOf(entry.getValue()).stripTrailingZeros();
            parts.put(entry.getKey(), value);
            scale = Math.max(scale, value.scale());
        }

        var units = new LinkedHashMap<MaterialType, BigInteger>();
        var divisor = BigInteger.ZERO;

        for(var entry : parts.entrySet()){
            var count = entry.getValue().movePointRight(scale).toBigIntegerExact();
            units.put(entry.getKey(), count);
            divisor = divisor.gcd(count);
        }

        var sorted = units.entrySet().stream()
                .sorted(Map.Entry.<MaterialType, BigInteger>comparingByValue().reversed().
                        thenComparing(entry -> entry.getKey().id()))
                .toList();

        var name = new StringJoiner(" ");
        for(var entry : sorted){
            name.add(entry.getValue().divide(divisor)+entry.getKey().symbol());
        }
        return name.toString();
    }
}