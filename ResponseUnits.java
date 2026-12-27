class ResponseUnit {
    private String id;
    private String name;
    private double maxSpeed;
    private double totalDistanceTravelled;
    private boolean available;
    private String assignedIncidentId;
    private int completedIncidents;

    public ResponseUnit(String id, String name, double maxSpeed) throws InvalidOperationException {
        if (id == null || id.trim().isEmpty())
            throw new InvalidOperationException("Unit ID cannot be null or empty.");
        if (name == null || name.trim().isEmpty())
            throw new InvalidOperationException("Unit name cannot be null or empty.");
        if (maxSpeed <= 0)
            throw new InvalidOperationException("Max speed must be greater than zero.");
        this.id = id;
        this.name = name;
        this.maxSpeed = maxSpeed;
        this.totalDistanceTravelled = 0;
        this.available = true;
        this.assignedIncidentId = null;
        this.completedIncidents = 0;
    }

    protected ResponseUnit(String id, String name, double maxSpeed, double totalDistanceTravelled,
                           boolean available, String assignedIncidentId, int completedIncidents) throws InvalidOperationException {
        if (id == null || id.trim().isEmpty())
            throw new InvalidOperationException("Unit ID cannot be null or empty.");
        if (name == null || name.trim().isEmpty())
            throw new InvalidOperationException("Unit name cannot be null or empty.");
        if (maxSpeed <= 0)
            throw new InvalidOperationException("Max speed must be greater than zero.");
        this.id = id;
        this.name = name;
        this.maxSpeed = maxSpeed;
        this.totalDistanceTravelled = totalDistanceTravelled;
        this.available = available;
        this.assignedIncidentId = assignedIncidentId;
        this.completedIncidents = completedIncidents;
    }

    public void move(double distance) throws InvalidOperationException {
        if (distance < 0) throw new InvalidOperationException("Distance cannot be negative.");
        totalDistanceTravelled += distance;
        System.out.println("Unit " + id + " travelling " + distance + " km.");
    }

    public double estimateArrivalTime(double distance) { return distance / maxSpeed; }

    public String getCapability() { return "GENERAL"; }

    public boolean canHandle(Incident incident) {
        if (incident == null) return false;
        return "GENERAL".equals(incident.getRequiredCapability())
                || getCapability().equals(incident.getRequiredCapability());
    }

    public boolean hasResourcesFor(Incident incident) { return true; }

    public double calculateDispatchScore(Incident incident, DispatchPolicy policy) {
        return estimateArrivalTime(incident.getDistanceFromBase()) * 60 - incident.getPriorityWeight();
    }

    public void assignIncident(String incidentId) throws InvalidOperationException {
        if (!available) throw new InvalidOperationException("Unit " + id + " is already assigned.");
        this.assignedIncidentId = incidentId;
        this.available = false;
    }

    public void releaseIncident() {
        this.assignedIncidentId = null;
        this.available = true;
    }

    public boolean isAvailable() { return available; }

    public void incrementCompletedIncidents() { completedIncidents++; }

    public String getId() { return id; }
    public String getName() { return name; }
    public double getMaxSpeed() { return maxSpeed; }
    public double getTotalDistanceTravelled() { return totalDistanceTravelled; }
    public String getAssignedIncidentId() { return assignedIncidentId; }
    public int getCompletedIncidents() { return completedIncidents; }

    public void display() {
        System.out.println("ID: " + id);
        System.out.println("Name: " + name);
        System.out.println("Capability: " + getCapability());
        System.out.println("Available: " + available);
        System.out.println("Distance Travelled: " + totalDistanceTravelled + " km");
        System.out.println("Completed Incidents: " + completedIncidents);
        System.out.println("Assigned Incident ID: " + (assignedIncidentId == null ? "-" : assignedIncidentId));
    }

    protected void addDistance(double distance) {
        this.totalDistanceTravelled += distance;
    }
}

class GroundResponseUnit extends ResponseUnit {
    private double trafficFactor;

    public GroundResponseUnit(String id, String name, double maxSpeed, double trafficFactor) throws InvalidOperationException {
        super(id, name, maxSpeed);
        if (trafficFactor < 1.0) throw new InvalidOperationException("Traffic factor must be >= 1.0.");
        this.trafficFactor = trafficFactor;
    }

    protected GroundResponseUnit(String id, String name, double maxSpeed, double trafficFactor,
                                 double totalDistanceTravelled, boolean available, String assignedIncidentId,
                                 int completedIncidents) throws InvalidOperationException {
        super(id, name, maxSpeed, totalDistanceTravelled, available, assignedIncidentId, completedIncidents);
        if (trafficFactor < 1.0) throw new InvalidOperationException("Traffic factor must be >= 1.0.");
        this.trafficFactor = trafficFactor;
    }

    @Override
    public double estimateArrivalTime(double distance) {
        return (distance / getMaxSpeed()) * trafficFactor;
    }

    @Override
    public void move(double distance) throws InvalidOperationException {
        if (distance < 0) throw new InvalidOperationException("Distance cannot be negative.");
        addDistance(distance);
        System.out.println("Ground unit " + getId() + " driving " + distance + " km.");
    }

    @Override
    public void display() {
        super.display();
        System.out.println("Traffic Factor: " + trafficFactor);
    }

    public double getTrafficFactor() { return trafficFactor; }
}

class Ambulance extends GroundResponseUnit implements FuelPowered, PatientCarrier {
    public static final double fuelCapacity = 80;
    public static final double fuelEfficiency = 12;
    public static final int patientCapacity = 4;

    private double fuelLevel;
    private int currentPatients;

    public Ambulance(String id, String name, double maxSpeed, double trafficFactor) throws InvalidOperationException {
        super(id, name, maxSpeed, trafficFactor);
        this.fuelLevel = fuelCapacity;
        this.currentPatients = 0;
    }

    public Ambulance(String id, String name, double maxSpeed, double trafficFactor,
                     double totalDistanceTravelled, boolean available, String assignedIncidentId, int completedIncidents,
                     double fuelLevel, int currentPatients) throws InvalidOperationException {
        super(id, name, maxSpeed, trafficFactor, totalDistanceTravelled, available, assignedIncidentId, completedIncidents);
        this.fuelLevel = fuelLevel;
        this.currentPatients = currentPatients;
    }

    @Override
    public String getCapability() { return "MEDICAL"; }

    @Override
    public void move(double distance) throws InvalidOperationException {
        if (distance < 0) throw new InvalidOperationException("Distance cannot be negative.");
        try {
            consumeFuel(distance);
        } catch (InsufficientResourceException e) {
            throw new InvalidOperationException(e.getMessage());
        }
        super.move(distance);
    }

    @Override
    public double consumeFuel(double distance) throws InsufficientResourceException {
        double req = distance / fuelEfficiency;
        if (req > fuelLevel) throw new InsufficientResourceException("Ambulance " + getId() + " has insufficient fuel.");
        fuelLevel -= req;
        return req;
    }

    @Override
    public boolean hasResourcesFor(Incident incident) {
        if (incident == null) return false;
        double dis = incident.getDistanceFromBase();
        if ("GENERAL".equals(incident.getRequiredCapability())) return hasFuelFor(dis * 2);
        if (!(incident instanceof MedicalIncident)) return false;
        MedicalIncident m = (MedicalIncident) incident;
        if ((patientCapacity - currentPatients) < m.getPatientCount()) return false;
        return hasFuelFor(dis * 2);
    }

    @Override
    public boolean hasFuelFor(double distance) { return (distance / fuelEfficiency) <= fuelLevel; }

    @Override
    public double calculateDispatchScore(Incident incident, DispatchPolicy policy) {
        double score = super.calculateDispatchScore(incident, policy);
        score += 3 * currentPatients;
        if (policy.isLow(fuelLevel, fuelCapacity, policy.getLowFuelThreshold())) {
            score += policy.getLowFuelPenalty();
        }
        return score;
    }

    @Override
    public void refuel(double amount) throws InvalidOperationException {
        if (amount <= 0) throw new InvalidOperationException("Refuel amount must be positive.");
        fuelLevel = Math.min(fuelCapacity, fuelLevel + amount);
    }

    @Override
    public double getFuelLevel() { return fuelLevel; }

    @Override
    public double getFuelCapacity() { return fuelCapacity; }

    @Override
    public void boardPatients(int number) throws InvalidOperationException, InsufficientResourceException {
        if (number < 0) throw new InvalidOperationException("Number of patients cannot be negative.");
        if (currentPatients + number > patientCapacity)
            throw new InsufficientResourceException("Ambulance " + getId() + " exceeds patient capacity.");
        currentPatients += number;
    }

    @Override
    public void releasePatients(int number) throws InvalidOperationException {
        if (number < 0 || number > currentPatients)
            throw new InvalidOperationException("Invalid number of patients to release.");
        currentPatients -= number;
    }

    @Override
    public void display() {
        super.display();
        System.out.println("Fuel: " + fuelLevel + "/" + fuelCapacity);
        System.out.println("Patients: " + currentPatients + "/" + patientCapacity);
    }

    @Override
    public int getPatientCapacity() { return patientCapacity; }

    @Override
    public int getCurrentPatients() { return currentPatients; }
}

class FireEngine extends GroundResponseUnit implements FuelPowered, WaterCarrier {
    public static final double fuelCapacity = 150;
    public static final double fuelEfficiency = 5;
    public static final double waterCapacity = 3000;

    private double fuelLevel;
    private double waterLevel;

    public FireEngine(String id, String name, double maxSpeed, double trafficFactor) throws InvalidOperationException {
        super(id, name, maxSpeed, trafficFactor);
        this.fuelLevel = fuelCapacity;
        this.waterLevel = waterCapacity;
    }

    public FireEngine(String id, String name, double maxSpeed, double trafficFactor,
                      double totalDistanceTravelled, boolean available, String assignedIncidentId, int completedIncidents,
                      double fuelLevel, double waterLevel) throws InvalidOperationException {
        super(id, name, maxSpeed, trafficFactor, totalDistanceTravelled, available, assignedIncidentId, completedIncidents);
        this.fuelLevel = fuelLevel;
        this.waterLevel = waterLevel;
    }

    @Override
    public String getCapability() { return "FIRE"; }

    @Override
    public void move(double distance) throws InvalidOperationException {
        if (distance < 0) throw new InvalidOperationException("Distance cannot be negative.");
        try {
            consumeFuel(distance);
        } catch (InsufficientResourceException e) {
            throw new InvalidOperationException(e.getMessage());
        }
        super.move(distance);
    }

    @Override
    public double consumeFuel(double distance) throws InsufficientResourceException {
        double required = distance / fuelEfficiency;
        if (required > fuelLevel) throw new InsufficientResourceException("FireEngine " + getId() + " has insufficient fuel.");
        fuelLevel -= required;
        return required;
    }

    @Override
    public boolean hasResourcesFor(Incident incident) {
        boolean distanceCheck = hasFuelFor(incident.getDistanceFromBase() * 2);
        if (!distanceCheck) return false;
        return waterLevel >= incident.getWorkload();
    }

    @Override
    public double calculateDispatchScore(Incident incident, DispatchPolicy policy) {
        double score = super.calculateDispatchScore(incident, policy);
        if (policy.isLow(fuelLevel, fuelCapacity, policy.getLowFuelThreshold())) score += policy.getLowFuelPenalty();
        if (policy.isLow(waterLevel, waterCapacity, policy.getLowWaterThreshold())) score += policy.getLowWaterPenalty();
        return score;
    }

    @Override
    public void refuel(double amount) throws InvalidOperationException {
        if (amount <= 0) throw new InvalidOperationException("Refuel amount must be positive.");
        fuelLevel = Math.min(fuelCapacity, fuelLevel + amount);
    }

    @Override
    public double getFuelLevel() { return fuelLevel; }

    @Override
    public double getFuelCapacity() { return fuelCapacity; }

    @Override
    public boolean hasFuelFor(double distance) { return (distance / fuelEfficiency) <= fuelLevel; }

    @Override
    public void refillWater(double amount) throws InvalidOperationException {
        if (amount <= 0) throw new InvalidOperationException("Refill amount must be positive.");
        waterLevel = Math.min(waterCapacity, waterLevel + amount);
    }

    @Override
    public void useWater(double amount) throws InsufficientResourceException {
        if (amount > waterLevel) throw new InsufficientResourceException("FireEngine " + getId() + " has insufficient water.");
        waterLevel -= amount;
    }

    @Override
    public void display() {
        super.display();
        System.out.println("Fuel: " + fuelLevel + "/" + fuelCapacity);
        System.out.println("Water: " + waterLevel + "/" + waterCapacity);
    }

    @Override
    public double getWaterLevel() { return waterLevel; }

    @Override
    public double getWaterCapacity() { return waterCapacity; }
}

class RepairVan extends GroundResponseUnit implements FuelPowered, SupplyCarrier {
    public static final double fuelCapacity = 100;
    public static final double fuelEfficiency = 10;
    public static final int supplyCapacity = 30;

    private double fuelLevel;
    private int supplyLevel;

    public RepairVan(String id, String name, double maxSpeed, double trafficFactor) throws InvalidOperationException {
        super(id, name, maxSpeed, trafficFactor);
        this.fuelLevel = fuelCapacity;
        this.supplyLevel = supplyCapacity;
    }

    public RepairVan(String id, String name, double maxSpeed, double trafficFactor,
                     double totalDistanceTravelled, boolean available, String assignedIncidentId, int completedIncidents,
                     double fuelLevel, int supplyLevel) throws InvalidOperationException {
        super(id, name, maxSpeed, trafficFactor, totalDistanceTravelled, available, assignedIncidentId, completedIncidents);
        this.fuelLevel = fuelLevel;
        this.supplyLevel = supplyLevel;
    }

    @Override
    public String getCapability() { return "REPAIR"; }

    @Override
    public void move(double distance) throws InvalidOperationException {
        if (distance < 0) throw new InvalidOperationException("Distance cannot be negative.");
        try {
            consumeFuel(distance);
        } catch (InsufficientResourceException e) {
            throw new InvalidOperationException(e.getMessage());
        }
        super.move(distance);
    }

    @Override
    public double consumeFuel(double distance) throws InsufficientResourceException {
        double required = distance / fuelEfficiency;
        if (required > fuelLevel) throw new InsufficientResourceException("RepairVan " + getId() + " has insufficient fuel.");
        fuelLevel -= required;
        return required;
    }

    @Override
    public boolean hasResourcesFor(Incident incident) {
        boolean distanceCheck = hasFuelFor(incident.getDistanceFromBase() * 2);
        if (!distanceCheck) return false;
        return supplyLevel >= incident.getWorkload();
    }

    @Override
    public double calculateDispatchScore(Incident incident, DispatchPolicy policy) {
        double score = super.calculateDispatchScore(incident, policy);
        if (policy.isLow(fuelLevel, fuelCapacity, policy.getLowFuelThreshold())) score += policy.getLowFuelPenalty();
        if (policy.isLow(supplyLevel, supplyCapacity, policy.getLowSupplyThreshold())) score += policy.getLowSupplyPenalty();
        return score;
    }

    @Override
    public void refuel(double amount) throws InvalidOperationException {
        if (amount <= 0) throw new InvalidOperationException("Refuel amount must be positive.");
        fuelLevel = Math.min(fuelCapacity, fuelLevel + amount);
    }

    @Override
    public double getFuelLevel() { return fuelLevel; }

    @Override
    public double getFuelCapacity() { return fuelCapacity; }

    @Override
    public boolean hasFuelFor(double distance) { return (distance / fuelEfficiency) <= fuelLevel; }

    @Override
    public void loadSupplies(int number) throws InvalidOperationException {
        if (number < 0) throw new InvalidOperationException("Cannot load a negative number of supplies.");
        supplyLevel = Math.min(supplyCapacity, supplyLevel + number);
    }

    @Override
    public void useSupplies(int number) throws InsufficientResourceException {
        if (number > supplyLevel) throw new InsufficientResourceException("RepairVan " + getId() + " has insufficient supplies.");
        supplyLevel -= number;
    }

    @Override
    public void display() {
        super.display();
        System.out.println("Fuel: " + fuelLevel + "/" + fuelCapacity);
        System.out.println("Supplies: " + supplyLevel + "/" + supplyCapacity);
    }

    @Override
    public int getSupplyLevel() { return supplyLevel; }

    @Override
    public int getSupplyCapacity() { return supplyCapacity; }
}

class SearchDrone extends ResponseUnit implements BatteryPowered {
    public static final double batteryCapacity = 100;
    public static final double travelConsumption = 0.6;

    private double batteryLevel;

    public SearchDrone(String id, String name, double maxSpeed) throws InvalidOperationException {
        super(id, name, maxSpeed);
        this.batteryLevel = batteryCapacity;
    }

    public SearchDrone(String id, String name, double maxSpeed,
                       double totalDistanceTravelled, boolean available, String assignedIncidentId, int completedIncidents,
                       double batteryLevel) throws InvalidOperationException {
        super(id, name, maxSpeed, totalDistanceTravelled, available, assignedIncidentId, completedIncidents);
        this.batteryLevel = batteryLevel;
    }

    @Override
    public String getCapability() { return "SEARCH"; }

    @Override
    public double estimateArrivalTime(double distance) { return super.estimateArrivalTime(distance) * 0.85; }

    @Override
    public void move(double distance) throws InvalidOperationException {
        if (distance < 0) throw new InvalidOperationException("Distance cannot be negative.");
        try {
            consumeBattery(distance * travelConsumption);
        } catch (InsufficientResourceException e) {
            throw new InvalidOperationException(e.getMessage());
        }
        addDistance(distance);
        System.out.println("Drone " + getId() + " flying " + distance + " km.");
    }

    @Override
    public double consumeBattery(double amount) throws InsufficientResourceException {
        if (amount > batteryLevel) throw new InsufficientResourceException("Drone " + getId() + " has insufficient battery.");
        batteryLevel -= amount;
        return amount;
    }

    @Override
    public boolean hasResourcesFor(Incident incident) {
        if (incident == null) return false;
        if (!(incident instanceof SearchIncident)
                && !"GENERAL".equals(incident.getRequiredCapability())) return false;
        double d = incident.getDistanceFromBase();
        double required = 2 * (d * travelConsumption) + incident.getWorkload();
        return required <= batteryLevel;
    }

    @Override
    public double calculateDispatchScore(Incident incident, DispatchPolicy policy) {
        double score = super.calculateDispatchScore(incident, policy);
        if (policy.isLow(batteryLevel, batteryCapacity, policy.getLowBatteryThreshold())) score += policy.getLowBatteryPenalty();
        return score;
    }

    @Override
    public void recharge(double amount) throws InvalidOperationException {
        if (amount <= 0) throw new InvalidOperationException("Recharge amount must be positive.");
        batteryLevel = Math.min(batteryCapacity, batteryLevel + amount);
    }

    @Override
    public void display() {
        super.display();
        System.out.println("Battery: " + batteryLevel + "/" + batteryCapacity);
    }

    @Override
    public double getBatteryLevel() { return batteryLevel; }

    @Override
    public double getBatteryCapacity() { return batteryCapacity; }

    @Override
    public boolean hasBatteryFor(double amount) { return amount <= batteryLevel; }
}

class FloodRescueBoat extends ResponseUnit implements PatientCarrier, FuelPowered {
    public static final double fuelCapacity = 60;
    public static final double fuelEfficiency = 8;
    public static final int patientCapacity = 8;

    private double fuelLevel;
    private int patientCount;

    public FloodRescueBoat(String id, String name, double maxSpeed) throws InvalidOperationException {
        super(id, name, maxSpeed);
        this.fuelLevel = fuelCapacity;
        this.patientCount = 0;
    }

    public FloodRescueBoat(String id, String name, double maxSpeed,
                           double totalDistanceTravelled, boolean available, String assignedIncidentId, int completedIncidents,
                           double fuelLevel, int currentPatients) throws InvalidOperationException {
        super(id, name, maxSpeed, totalDistanceTravelled, available, assignedIncidentId, completedIncidents);
        this.fuelLevel = fuelLevel;
        this.patientCount = currentPatients;
    }

    @Override
    public String getCapability() { return "FLOOD"; }

    @Override
    public void move(double distance) throws InvalidOperationException {
        if (distance < 0) throw new InvalidOperationException("Distance cannot be negative.");
        try {
            consumeFuel(distance);
        } catch (InsufficientResourceException e) {
            throw new InvalidOperationException(e.getMessage());
        }
        addDistance(distance);
        System.out.println("Boat " + getId() + " navigating " + distance + " km.");
    }

    @Override
    public double consumeFuel(double distance) throws InsufficientResourceException {
        double required = distance / fuelEfficiency;
        if (required > fuelLevel) throw new InsufficientResourceException("FloodRescueBoat " + getId() + " has insufficient fuel.");
        fuelLevel -= required;
        return required;
    }

    @Override
    public boolean hasResourcesFor(Incident incident) {
        if (incident == null) return false;
        if ("GENERAL".equals(incident.getRequiredCapability())) {
            return hasFuelFor(incident.getDistanceFromBase() * 2);
        }
        if (!(incident instanceof FloodIncident)) return false;
        FloodIncident f = (FloodIncident) incident;
        if ((patientCapacity - patientCount) < f.getStrandedCountr()) return false;
        return hasFuelFor(incident.getDistanceFromBase() * 2);
    }

    @Override
    public boolean hasFuelFor(double distance) { return (distance / fuelEfficiency) <= fuelLevel; }

    @Override
    public double calculateDispatchScore(Incident incident, DispatchPolicy policy) {
        double score = super.calculateDispatchScore(incident, policy);
        score += 2 * patientCount;
        if (policy.isLow(fuelLevel, fuelCapacity, policy.getLowFuelThreshold())) {
            score += policy.getLowFuelPenalty();
        }
        return score;
    }

    @Override
    public void refuel(double amount) throws InvalidOperationException {
        if (amount <= 0) throw new InvalidOperationException("Refuel amount must be positive.");
        fuelLevel = Math.min(fuelCapacity, fuelLevel + amount);
    }

    @Override
    public double getFuelLevel() { return fuelLevel; }

    @Override
    public double getFuelCapacity() { return fuelCapacity; }

    @Override
    public void boardPatients(int number) throws InvalidOperationException, InsufficientResourceException {
        if (number < 0) throw new InvalidOperationException("Number of passengers cannot be negative.");
        if (patientCount + number > patientCapacity)
            throw new InsufficientResourceException("FloodRescueBoat " + getId() + " has insufficient passenger capacity.");
        patientCount += number;
    }

    @Override
    public void releasePatients(int number) throws InvalidOperationException {
        if (number < 0 || number > patientCount)
            throw new InvalidOperationException("Invalid number of passengers to release.");
        patientCount -= number;
    }

    @Override
    public void display() {
        super.display();
        System.out.println("Fuel: " + fuelLevel + "/" + fuelCapacity);
        System.out.println("Passengers: " + patientCount + "/" + patientCapacity);
    }

    @Override
    public int getPatientCapacity() { return patientCapacity; }

    @Override
    public int getCurrentPatients() { return patientCount; }
}