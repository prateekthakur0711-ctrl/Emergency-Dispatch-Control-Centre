interface FuelPowered {
    void refuel(double amount) throws InvalidOperationException;
    double getFuelLevel();
    double getFuelCapacity();
    double consumeFuel(double distance) throws InsufficientResourceException;
    boolean hasFuelFor(double distance);
}

interface BatteryPowered {
    void recharge(double amount) throws InvalidOperationException;
    double getBatteryLevel();
    double getBatteryCapacity();
    double consumeBattery(double amount) throws InsufficientResourceException;
    boolean hasBatteryFor(double amount);
}

interface PatientCarrier {
    void boardPatients(int number) throws InvalidOperationException, InsufficientResourceException;
    void releasePatients(int number) throws InvalidOperationException;
    int getPatientCapacity();
    int getCurrentPatients();
}

interface WaterCarrier {
    void refillWater(double amount) throws InvalidOperationException;
    void useWater(double amount) throws InsufficientResourceException;
    double getWaterLevel();
    double getWaterCapacity();
}

interface SupplyCarrier {
    void loadSupplies(int number) throws InvalidOperationException;
    void useSupplies(int number) throws InsufficientResourceException;
    int getSupplyLevel();
    int getSupplyCapacity();
}