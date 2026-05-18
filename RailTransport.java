public class RailTransport extends Transport {
    public RailTransport() { super(TransportType.rail, 60.0, 1.2, 0.08); }
    public boolean canOperate(City fromCity, City toCity, Connection connection) {
        if (!connection.hasRailway()) return false;
        return !fromCity.getSize().equals(CitySize.small) && !toCity.getSize().equals(CitySize.small);
    }
}