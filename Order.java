import java.util.Random;
public class Order {
    private static int nextId = 1;
    private int id;
    private Branch branch;
    private City fromCity;
    private City toCity;
    private double weight;
    private boolean preferredSpeed;
    private boolean preferredCost;
    private Transport transport;
    private String status;
    private double cost;
    private double deliveryTime;
    private double accidentCompensation;
    private long createdAt;
    private long deliveredAt;
    private Random random;
    public Order(Branch branch, City fromCity, City toCity, double weight, boolean preferredSpeed, boolean preferredCost) {
        this.id = nextId++;
        this.branch = branch;
        this.fromCity = fromCity;
        this.toCity = toCity;
        this.weight = weight;
        this.preferredSpeed = preferredSpeed;
        this.preferredCost = preferredCost;
        this.status = OrderStatus.pending;
        this.createdAt = System.currentTimeMillis();
        this.random = new Random();
    }
    public int getId() { return id; }
    public Branch getBranch() { return branch; }
    public City getFromCity() { return fromCity; }
    public City getToCity() { return toCity; }
    public double getWeight() { return weight; }
    public Transport getTransport() { return transport; }
    public String getStatus() { return status; }
    public double getCost() { return cost; }
    public double getDeliveryTime() { return deliveryTime; }
    public double getAccidentCompensation() { return accidentCompensation; }
    public boolean isPreferredSpeed() { return preferredSpeed; }
    public boolean isPreferredCost() { return preferredCost; }
    public void setTransport(Transport transport) { this.transport = transport; }
    public void setStatus(String status) { this.status = status; }
    public void calculateCost() { if (transport != null) { double distance = getDistance(); cost = transport.calculateCost(weight, distance); } }
    public void calculateDeliveryTime() { if (transport != null) { double distance = getDistance(); deliveryTime = transport.calculateDeliveryTime(distance, findConnection()); } }
    private double getDistance() { return 100 + random.nextDouble() * 900; }
    private Connection findConnection() { return new Connection(fromCity, toCity, getDistance()); }
    public boolean processAccident() {
        if (transport == null) return false;
        if (random.nextDouble() < transport.getAccidentProbabilityForConnection(findConnection())) {
            status = OrderStatus.accident;
            accidentCompensation = cost * 2;
            return true;
        }
        return false;
    }
    public void completeDelivery() { status = OrderStatus.delivered; deliveredAt = System.currentTimeMillis(); }
    public double getActualDeliveryTimeHours() { return deliveredAt > 0 ? (deliveredAt - createdAt) / (1000.0 * 3600.0) : 0; }
    public String getInfo() { return "заказ #" + id + ": " + fromCity.getName() + " -> " + toCity.getName() + ", " + weight + " тонн, " + (transport != null ? transport.getType() : "нет") + ", " + status + ", стоимость: " + cost + " руб"; }
}