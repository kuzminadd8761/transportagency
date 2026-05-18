public class Branch {
    private City city;
    private String address;
    public Branch(City city, String address) { this.city = city; this.address = address; }
    public City getCity() { return city; }
    public String getAddress() { return address; }
    public void receiveOrder(Order order, TransportAgencyFX ui) {
        if (ui != null) ui.appendLog("филиал в " + city.getName() + " принял заказ #" + order.getId());
    }
    public String getInfo() { return "филиал в " + city.getName() + ", " + address; }
}