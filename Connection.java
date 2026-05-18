public class Connection {
    private City fromCity;
    private City toCity;
    private double distance;
    private boolean hasRailway;
    private boolean hasHighway;
    private boolean hasRailwayHighway;
    public Connection(City fromCity, City toCity, double distance) {
        this.fromCity = fromCity;
        this.toCity = toCity;
        this.distance = distance;
        this.hasRailway = true;
        this.hasHighway = false;
        this.hasRailwayHighway = false;
    }
    public City getFromCity() { return fromCity; }
    public City getToCity() { return toCity; }
    public double getDistance() { return distance; }
    public boolean hasRailway() { return hasRailway; }
    public boolean hasHighway() { return hasHighway; }
    public boolean hasRailwayHighway() { return hasRailwayHighway; }
    public void setHasRailway(boolean hasRailway) { this.hasRailway = hasRailway; }
    public void setHasHighway(boolean hasHighway) { this.hasHighway = hasHighway; }
    public void setHasRailwayHighway(boolean hasRailwayHighway) { this.hasRailwayHighway = hasRailwayHighway; }
    public double getRailwayHighwayFactor() { return hasRailwayHighway ? 1.5 : 1.0; }
    public double getHighwayFactor() { return hasHighway ? 1.3 : 1.0; }
    public String getInfo() { return fromCity.getName() + " -> " + toCity.getName() + " (" + distance + " km)"; }
}