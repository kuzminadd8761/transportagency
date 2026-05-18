public class AirTransport extends Transport {
    public AirTransport() { super(TransportType.air, 800.0, 15.0, 0.02); }
    public boolean canOperate(City fromCity, City toCity, Connection connection) {
        return fromCity.getSize().equals(CitySize.large) && toCity.getSize().equals(CitySize.large) &&
                fromCity.getWeather().equals(Weather.good) && toCity.getWeather().equals(Weather.good);
    }
}