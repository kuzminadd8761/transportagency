import java.util.Random;
public class City {
    private String name;
    private String size;
    private String weather;
    private Random random;
    public City(String name, String size) {
        this.name = name;
        this.size = size;
        this.random = new Random();
        this.weather = random.nextBoolean() ? Weather.good : Weather.bad;
    }
    public String getName() { return name; }
    public String getSize() { return size; }
    public String getWeather() { return weather; }
    public void setWeather(String weather) { this.weather = weather; }
    public void updateWeather() {
        if (random.nextDouble() < 0.3) {
            weather = weather.equals(Weather.good) ? Weather.bad : Weather.good;
        }
    }
    public String getInfo() { return name + " (" + size + ", " + weather + ")"; }
}