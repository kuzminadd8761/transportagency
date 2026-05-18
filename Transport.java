public abstract class Transport {
    protected String type;
    protected double baseSpeed;
    protected double baseCostPerTonKm;
    protected double accidentProbability;
    public Transport(String type, double baseSpeed, double baseCostPerTonKm, double accidentProbability) {
        this.type = type;
        this.baseSpeed = baseSpeed;
        this.baseCostPerTonKm = baseCostPerTonKm;
        this.accidentProbability = accidentProbability;
    }
    public String getType() { return type; }
    public double getBaseSpeed() { return baseSpeed; }
    public double getBaseCostPerTonKm() { return baseCostPerTonKm; }
    public double getAccidentProbability() { return accidentProbability; }
    public double calculateDeliveryTime(double distance, Connection connection) {
        double speed = baseSpeed;
        if (type.equals(TransportType.road) && connection.hasHighway()) speed = speed * connection.getHighwayFactor();
        else if (type.equals(TransportType.rail) && connection.hasRailwayHighway()) speed = speed * connection.getRailwayHighwayFactor();
        return distance / speed;
    }
    public double calculateCost(double weight, double distance) { return weight * distance * baseCostPerTonKm; }
    public double getAccidentProbabilityForConnection(Connection connection) {
        double prob = accidentProbability;
        if (type.equals(TransportType.road) && connection.hasHighway()) prob = prob * 0.7;
        else if (type.equals(TransportType.rail) && connection.hasRailwayHighway()) prob = prob * 0.8;
        return prob;
    }
    public abstract boolean canOperate(City fromCity, City toCity, Connection connection);
}