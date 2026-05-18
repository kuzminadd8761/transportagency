import java.util.ArrayList;
import java.util.Random;
public class TransportAgency {
    private ArrayList<Branch> branches;
    private ArrayList<City> cities;
    private ArrayList<Order> orders;
    private ArrayList<Transport> availableTransports;
    private boolean isRunning;
    private Random random;
    private long lastOrderTime;
    private double totalIncome;
    private double incomeRoad;
    private double incomeRail;
    private double incomeAir;
    private double incomeMoscow;
    private double incomeSpb;
    private double incomeKazan;
    private double incomeTver;
    private ArrayList<Double> deliveryTimes;
    private ArrayList<Double> deliveryTimesRoad;
    private ArrayList<Double> deliveryTimesRail;
    private ArrayList<Double> deliveryTimesAir;
    private double weatherLosses;
    private double accidentLossesRoad;
    private double accidentLossesRail;
    private double accidentLossesAir;
    private double accidentLossesHighway;
    private double accidentLossesRegular;
    private double highwayIncome;
    private double highwayTonKm;
    private double regularRoadIncome;
    private double regularRoadTonKm;
    private TransportAgencyFX ui;
    public TransportAgency() {
        branches = new ArrayList<Branch>();
        cities = new ArrayList<City>();
        orders = new ArrayList<Order>();
        availableTransports = new ArrayList<Transport>();
        random = new Random();
        isRunning = false;
        totalIncome = 0;
        incomeRoad = 0;
        incomeRail = 0;
        incomeAir = 0;
        incomeMoscow = 0;
        incomeSpb = 0;
        incomeKazan = 0;
        incomeTver = 0;
        deliveryTimes = new ArrayList<Double>();
        deliveryTimesRoad = new ArrayList<Double>();
        deliveryTimesRail = new ArrayList<Double>();
        deliveryTimesAir = new ArrayList<Double>();
        weatherLosses = 0;
        accidentLossesRoad = 0;
        accidentLossesRail = 0;
        accidentLossesAir = 0;
        accidentLossesHighway = 0;
        accidentLossesRegular = 0;
        highwayIncome = 0;
        highwayTonKm = 0;
        regularRoadIncome = 0;
        regularRoadTonKm = 0;
        availableTransports.add(new RoadTransport());
        availableTransports.add(new RailTransport());
        availableTransports.add(new AirTransport());
    }
    public void setUI(TransportAgencyFX ui) { this.ui = ui; }
    private void log(String msg) { if (ui != null) ui.appendLog(msg); else System.out.println(msg); }
    public void addBranch(Branch branch) { branches.add(branch); }
    public void addCity(City city) { cities.add(city); }
    public void startSimulation() {
        isRunning = true;
        lastOrderTime = System.currentTimeMillis();
        log("транспортное агентство запущено");
        log("филиалов: " + branches.size());
        log("городов: " + cities.size());
        while (isRunning) {
            updateWeather();
            long now = System.currentTimeMillis();
            if (now - lastOrderTime > random.nextInt(3000) + 2000) {
                generateRandomOrder();
                lastOrderTime = now;
            }
            processPendingOrders();
        }
    }
    private void updateWeather() { for (City city : cities) city.updateWeather(); }
    private void generateRandomOrder() {
        if (branches.isEmpty() || cities.size() < 2) return;
        Branch randomBranch = branches.get(random.nextInt(branches.size()));
        City fromCity = cities.get(random.nextInt(cities.size()));
        City toCity = cities.get(random.nextInt(cities.size()));
        while (fromCity.equals(toCity)) toCity = cities.get(random.nextInt(cities.size()));
        double weight = 1 + random.nextDouble() * 20;
        boolean preferSpeed = random.nextBoolean();
        boolean preferCost = random.nextBoolean();
        Order order = new Order(randomBranch, fromCity, toCity, weight, preferSpeed, preferCost);
        orders.add(order);
        randomBranch.receiveOrder(order, ui);
        log(String.format("новый заказ #%d: %s -> %s, %.1f тонн", order.getId(), fromCity.getName(), toCity.getName(), weight));
        processOrder(order);
    }
    private void processPendingOrders() { for (Order order : orders) if (order.getStatus().equals(OrderStatus.pending)) processOrder(order); }
    private void processOrder(Order order) {
        ArrayList<Transport> suitable = findSuitableTransports(order);
        if (suitable.isEmpty()) {
            order.setStatus(OrderStatus.weatherDelay);
            weatherLosses += estimateLoss(order);
            log(String.format("заказ #%d задержан из-за погоды", order.getId()));
            return;
        }
        Transport selected = selectTransport(order, suitable);
        order.setTransport(selected);
        order.calculateCost();
        order.calculateDeliveryTime();
        order.setStatus(OrderStatus.inProgress);
        log(String.format("заказ #%d назначен на %s, стоимость: %.2f руб", order.getId(), selected.getType(), order.getCost()));
        simulateDelivery(order);
    }
    private ArrayList<Transport> findSuitableTransports(Order order) {
        ArrayList<Transport> suitable = new ArrayList<Transport>();
        for (Transport t : availableTransports) {
            Connection conn = findConnection(order.getFromCity(), order.getToCity());
            if (t.canOperate(order.getFromCity(), order.getToCity(), conn)) suitable.add(t);
        }
        return suitable;
    }
    private Transport selectTransport(Order order, ArrayList<Transport> transports) {
        if (transports.size() == 1) return transports.get(0);
        if (order.isPreferredSpeed()) {
            Transport fastest = transports.get(0);
            for (Transport t : transports) {
                double time = t.calculateDeliveryTime(findDistance(order), findConnection(order.getFromCity(), order.getToCity()));
                if (time < fastest.calculateDeliveryTime(findDistance(order), findConnection(order.getFromCity(), order.getToCity()))) fastest = t;
            }
            return fastest;
        } else if (order.isPreferredCost()) {
            Transport cheapest = transports.get(0);
            for (Transport t : transports) {
                double cost = t.calculateCost(order.getWeight(), findDistance(order));
                if (cost < cheapest.calculateCost(order.getWeight(), findDistance(order))) cheapest = t;
            }
            return cheapest;
        } else return transports.get(random.nextInt(transports.size()));
    }
    private void simulateDelivery(Order order) {
        if (order.processAccident()) {
            log(String.format("авария! заказ #%d разбился. компенсация: %.2f руб", order.getId(), order.getAccidentCompensation()));
            double loss = order.getAccidentCompensation();
            String type = order.getTransport().getType();
            if (type.equals(TransportType.road)) accidentLossesRoad += loss;
            else if (type.equals(TransportType.rail)) accidentLossesRail += loss;
            else if (type.equals(TransportType.air)) accidentLossesAir += loss;
            Connection conn = findConnection(order.getFromCity(), order.getToCity());
            if (conn.hasHighway()) accidentLossesHighway += loss;
            else accidentLossesRegular += loss;
            return;
        }
        order.completeDelivery();
        double income = order.getCost();
        totalIncome += income;
        String type = order.getTransport().getType();
        if (type.equals(TransportType.road)) incomeRoad += income;
        else if (type.equals(TransportType.rail)) incomeRail += income;
        else if (type.equals(TransportType.air)) incomeAir += income;
        String city = order.getBranch().getCity().getName();
        if (city.equals("Москва")) incomeMoscow += income;
        else if (city.equals("Санкт-Петербург")) incomeSpb += income;
        else if (city.equals("Казань")) incomeKazan += income;
        else if (city.equals("Тверь")) incomeTver += income;
        double time = order.getActualDeliveryTimeHours();
        deliveryTimes.add(time);
        if (type.equals(TransportType.road)) deliveryTimesRoad.add(time);
        else if (type.equals(TransportType.rail)) deliveryTimesRail.add(time);
        else if (type.equals(TransportType.air)) deliveryTimesAir.add(time);
        double distance = findDistance(order);
        double tonKm = order.getWeight() * distance;
        Connection conn = findConnection(order.getFromCity(), order.getToCity());
        if (type.equals(TransportType.road)) {
            if (conn.hasHighway()) { highwayIncome += income; highwayTonKm += tonKm; }
            else { regularRoadIncome += income; regularRoadTonKm += tonKm; }
        }
        log(String.format("заказ #%d доставлен! доход: %.2f руб", order.getId(), income));
    }
    private double findDistance(Order order) { return 100 + random.nextDouble() * 900; }
    private Connection findConnection(City from, City to) {
        double distance = 100 + random.nextDouble() * 900;
        Connection conn = new Connection(from, to, distance);
        conn.setHasRailway(random.nextBoolean());
        conn.setHasHighway(random.nextBoolean());
        conn.setHasRailwayHighway(random.nextBoolean());
        return conn;
    }
    private double estimateLoss(Order order) { return order.getWeight() * 500; }
    public void stopSimulation() { isRunning = false; log("симуляция остановлена"); printStatistics(); }
    public void printStatistics() {
        log("статистика");
        log("общий доход: " + totalIncome + " руб");
        log("доход по транспорту: авто: " + incomeRoad + " руб, жд: " + incomeRail + " руб, авиа: " + incomeAir + " руб");
        log("доход по городам: москва: " + incomeMoscow + " руб, спб: " + incomeSpb + " руб, казань: " + incomeKazan + " руб, тверь: " + incomeTver + " руб");
        double avg = deliveryTimes.isEmpty() ? 0 : deliveryTimes.stream().mapToDouble(Double::doubleValue).average().getAsDouble();
        log("среднее время доставки: " + avg + " часов");
        log("потери от погоды: " + weatherLosses + " руб");
        log("потери от аварий: авто: " + accidentLossesRoad + " руб, жд: " + accidentLossesRail + " руб, авиа: " + accidentLossesAir + " руб");
        log("потери от аварий по типу дорог: скоростные: " + accidentLossesHighway + " руб, обычные: " + accidentLossesRegular + " руб");
        double highwayPerTon = highwayTonKm > 0 ? highwayIncome / highwayTonKm : 0;
        double regularPerTon = regularRoadTonKm > 0 ? regularRoadIncome / regularRoadTonKm : 0;
        log("доход на тонно-км: скоростные: " + highwayPerTon + " руб/(т*км), обычные: " + regularPerTon + " руб/(т*км)");
    }
    public double getTotalIncome() { return totalIncome; }
    public double getIncomeRoad() { return incomeRoad; }
    public double getIncomeRail() { return incomeRail; }
    public double getIncomeAir() { return incomeAir; }
    public double getWeatherLosses() { return weatherLosses; }
    public double getAccidentLossesRoad() { return accidentLossesRoad; }
    public double getAccidentLossesRail() { return accidentLossesRail; }
    public double getAccidentLossesAir() { return accidentLossesAir; }
    public double getHighwayIncome() { return highwayIncome; }
    public double getHighwayTonKm() { return highwayTonKm; }
    public double getRegularRoadIncome() { return regularRoadIncome; }
    public double getRegularRoadTonKm() { return regularRoadTonKm; }
}