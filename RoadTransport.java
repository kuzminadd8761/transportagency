public class RoadTransport extends Transport {
    public RoadTransport() { super(TransportType.road, 80.0, 2.5, 0.15); }
    public boolean canOperate(City fromCity, City toCity, Connection connection) { return true; }
}