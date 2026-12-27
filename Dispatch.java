import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;

class DispatchPolicy {
    private double lowFuelThreshold, lowFuelPenalty;
    private double lowBatteryThreshold, lowBatteryPenalty;
    private double lowWaterThreshold, lowWaterPenalty;
    private double lowSupplyThreshold, lowSupplyPenalty;

    public DispatchPolicy() {
        this.lowFuelThreshold = 0.25;
        this.lowFuelPenalty = 12;
        this.lowBatteryThreshold = 0.30;
        this.lowBatteryPenalty = 15;
        this.lowWaterThreshold = 0.40;
        this.lowWaterPenalty = 20;
        this.lowSupplyThreshold = 0.25;
        this.lowSupplyPenalty = 10;
    }

    public DispatchPolicy(double lft, double lfp, double lbt, double lbp, double lwt, double lwp, double lst, double lsp) {
        lowFuelThreshold = lft;
        lowFuelPenalty = lfp;
        lowBatteryThreshold = lbt;
        lowBatteryPenalty = lbp;
        lowWaterThreshold = lwt;
        lowWaterPenalty = lwp;
        lowSupplyThreshold = lst;
        lowSupplyPenalty = lsp;
    }

    public double getLowFuelThreshold() { return lowFuelThreshold; }
    public void setLowFuelThreshold(double v) { lowFuelThreshold = v; }

    public double getLowFuelPenalty() { return lowFuelPenalty; }
    public void setLowFuelPenalty(double v) { lowFuelPenalty = v; }

    public double getLowBatteryThreshold() { return lowBatteryThreshold; }
    public void setLowBatteryThreshold(double v) { lowBatteryThreshold = v; }

    public double getLowBatteryPenalty() { return lowBatteryPenalty; }
    public void setLowBatteryPenalty(double v) { lowBatteryPenalty = v; }

    public double getLowWaterThreshold() { return lowWaterThreshold; }
    public void setLowWaterThreshold(double v) { lowWaterThreshold = v; }

    public double getLowWaterPenalty() { return lowWaterPenalty; }
    public void setLowWaterPenalty(double v) { lowWaterPenalty = v; }

    public double getLowSupplyThreshold() { return lowSupplyThreshold; }
    public void setLowSupplyThreshold(double v) { lowSupplyThreshold = v; }

    public double getLowSupplyPenalty() { return lowSupplyPenalty; }
    public void setLowSupplyPenalty(double v) { lowSupplyPenalty = v; }

    public boolean isLow(double level, double capacity, double thresholdFraction) {
        return capacity > 0 && level < thresholdFraction * capacity;
    }
}

class UnitDistanceComparator implements Comparator<ResponseUnit> {
    @Override
    public int compare(ResponseUnit a, ResponseUnit b) {
        int distanceOrder = Double.compare(b.getTotalDistanceTravelled(), a.getTotalDistanceTravelled());
        if (distanceOrder != 0) return distanceOrder;
        return a.getId().compareTo(b.getId());
    }
}

class IncidentPriorityComparator implements Comparator<Incident> {
    @Override
    public int compare(Incident a, Incident b) {
        int priorityOrder = Double.compare(b.getPriorityWeight(), a.getPriorityWeight());
        if (priorityOrder != 0) return priorityOrder;
        int distanceOrder = Double.compare(a.getDistanceFromBase(), b.getDistanceFromBase());
        if (distanceOrder != 0) return distanceOrder;
        return a.getId().compareTo(b.getId());
    }
}

class DispatchManager {
    private HashMap<String, ResponseUnit> units = new HashMap<>();
    private HashMap<String, Incident> incidents = new HashMap<>();
    private DispatchPolicy policy = new DispatchPolicy();

    public DispatchPolicy getPolicy() { return policy; }

    public void addUnit(ResponseUnit unit) throws InvalidOperationException, DuplicateIdException {
        if (unit == null) throw new InvalidOperationException("Unit cannot be null.");
        if (units.containsKey(unit.getId())) throw new DuplicateIdException("Unit ID already exists: " + unit.getId());
        units.put(unit.getId(), unit);
    }

    public void addIncident(Incident incident) throws InvalidOperationException, DuplicateIdException {
        if (incident == null) throw new InvalidOperationException("Incident cannot be null.");
        if (incidents.containsKey(incident.getId())) throw new DuplicateIdException("Incident ID already exists: " + incident.getId());
        incidents.put(incident.getId(), incident);
    }

    public ResponseUnit findUnit(String id) {
        return units.get(id);
    }

    public Incident findIncident(String id) {
        return incidents.get(id);
    }

    public void removeUnit(String id) throws InvalidOperationException {
        ResponseUnit unit = units.get(id);
        if (unit == null) throw new InvalidOperationException("Unit cannot be null.");
        if (!unit.isAvailable()) throw new InvalidOperationException("Unit is not available and currently assigned: " + unit.getId());
        units.remove(id);
    }

    public void removeIncident(String id) throws InvalidOperationException {
        Incident incident = incidents.get(id);
        if (incident == null) throw new InvalidOperationException("Incident cannot be null.");
        if (Incident.statusAssigned.equals(incident.getStatus())) {
            throw new InvalidOperationException("Incident is already assigned: " + incident.getId());
        }
        incidents.remove(id);
    }

    public void listUnits() {
        if (units.isEmpty()) {
            System.out.println("No response units found.");
            return;
        }
        int i = 0;
        for (ResponseUnit unit : units.values()) {
            System.out.println("Unit: " + i);
            i++;
            unit.display();
        }
    }

    public void listIncidents() {
        if (incidents.isEmpty()) {
            System.out.println("No incidents found.");
            return;
        }
        int i = 0;
        for (Incident incident : incidents.values()) {
            System.out.println("Incident: " + i);
            i++;
            incident.display();
        }
    }

    public ArrayList<ResponseUnit> getAllUnits(){
        return new ArrayList<>(units.values());
    }

    public ArrayList<Incident> getAllIncidents() {
        return new ArrayList<>(incidents.values());
    }

    public ArrayList<ResponseUnit> getAvailableUnits() {
        ArrayList<ResponseUnit> u = new ArrayList<>();
        for (ResponseUnit unit : units.values()) {
            if (unit.isAvailable()) u.add(unit);
        }
        return u;
    }

    public ArrayList<Incident> getIncidentsByStatus(String status) {
        ArrayList<Incident> i = new ArrayList<>();
        for (Incident incident : incidents.values()) {
            if (status != null && status.equals(incident.getStatus())) i.add(incident);
        }
        return i;
    }

    public HashSet<String> getDistinctCapabilities() {
        HashSet<String> s = new HashSet<>();
        for (ResponseUnit unit : units.values()) {
            s.add(unit.getCapability());
        }
        return s;
    }

    public ArrayList<ResponseUnit> getUnitsSortedByDistance() {
        ArrayList<ResponseUnit> res = new ArrayList<>(units.values());
        Collections.sort(res, new UnitDistanceComparator());
        return res;
    }

    public ArrayList<Incident> getIncidentsSortedByPriority() {
        ArrayList<Incident> res = new ArrayList<>(incidents.values());
        Collections.sort(res, new IncidentPriorityComparator());
        return res;
    }

    public ResponseUnit dispatchBestUnit(String incidentId) throws InvalidOperationException, NoSuitableUnitException {
        Incident incident = findIncident(incidentId);
        if (incident == null) {
            throw new InvalidOperationException("No incident exists with ID " + incidentId);
        }
        if (!Incident.statusOpen.equals(incident.getStatus())) {
            throw new InvalidOperationException("The incident " + incidentId + ", is not open");
        }

        ResponseUnit bestUnit = null;
        double bestScore = Double.MAX_VALUE;
        String reason = null;

        for (ResponseUnit currentUnit : units.values()) {
            if (!currentUnit.isAvailable()) {
                reason = currentUnit.getId() + ": Currently assigned";
                continue;
            }
            if (!currentUnit.canHandle(incident)) {
                reason = currentUnit.getId() + ": Capability mismatch";
                continue;
            }
            if (!currentUnit.hasResourcesFor(incident)) {
                reason = currentUnit.getId() + ": " + getRejectionReason(currentUnit, incident);
                continue;
            }

            double score = currentUnit.calculateDispatchScore(incident, policy);

            if (score == bestScore && bestUnit != null && currentUnit.getId().compareTo(bestUnit.getId()) < 0) {
                bestUnit = currentUnit;
            }
            if (score < bestScore) {
                bestScore = score;
                bestUnit = currentUnit;
            }
        }

        if (bestUnit == null) {
            throw new NoSuitableUnitException("Incident cannot be resolved with current units." + " ( " + ((reason != null) ? reason : "") + " )");
        }

        bestUnit.assignIncident(incidentId);
        incident.assignUnit(bestUnit.getId());
        bestUnit.move(incident.getDistanceFromBase());

        return bestUnit;
    }

    private String getRejectionReason(ResponseUnit unit, Incident incident) {
        if (unit instanceof PatientCarrier && incident instanceof MedicalIncident) {
            PatientCarrier pc = (PatientCarrier) unit;
            MedicalIncident mi = (MedicalIncident) incident;
            if ((pc.getPatientCapacity() - pc.getCurrentPatients()) < mi.getPatientCount()) {
                return "Insufficient patient capacity";
            }
        }

        if (unit instanceof PatientCarrier && incident instanceof FloodIncident) {
            PatientCarrier pc = (PatientCarrier) unit;
            FloodIncident fi = (FloodIncident) incident;
            if ((pc.getPatientCapacity() - pc.getCurrentPatients()) < fi.getStrandedCountr()) {
                return "Insufficient passenger capacity";
            }
        }

        if (unit instanceof FuelPowered) {
            FuelPowered fp = (FuelPowered) unit;
            if (!fp.hasFuelFor(incident.getDistanceFromBase() * 2)) {
                return "Insufficient fuel";
            }
        }

        if (unit instanceof WaterCarrier) {
            WaterCarrier wc = (WaterCarrier) unit;
            if (wc.getWaterLevel() < incident.getWorkload()) {
                return "Insufficient water";
            }
        }

        if (unit instanceof SupplyCarrier) {
            SupplyCarrier sc = (SupplyCarrier) unit;
            if (sc.getSupplyLevel() < incident.getWorkload()) {
                return "Insufficient supplies";
            }
        }

        if (unit instanceof BatteryPowered) {
            return "Insufficient battery";
        }

        return "Insufficient resources";
    }

    public String getDispatchCandidatesReport(String incidentId) throws InvalidOperationException {
        Incident incident = findIncident(incidentId);
        if (incident == null) {
            throw new InvalidOperationException("No incident exists with ID " + incidentId);
        }
        StringBuilder report = new StringBuilder();
        report.append("Incident: ").append(incidentId).append("\n");
        report.append("Description: ").append(incident.getDescription()).append("\n");
        report.append("Severity: ").append(incident.getSeverity()).append("\n\n");
        ResponseUnit bestUnit = null;
        double bestScore = Double.MAX_VALUE;
        for (ResponseUnit currentUnit : units.values()) {
            String reason = null;
            if (!currentUnit.isAvailable()) {
                reason = "Currently Assigned";
            } else if (!currentUnit.canHandle(incident)) {
                reason = "Capability mismatch";
            } else if (!currentUnit.hasResourcesFor(incident)) {
                reason = getRejectionReason(currentUnit, incident);
            }
            if (reason != null) {
                report.append(currentUnit.getId())
                        .append("  REJECTED  ")
                        .append(reason)
                        .append("\n");
            }
            else {
                double score = currentUnit.calculateDispatchScore(incident, policy);
                report.append(currentUnit.getId()).append("  ELIGIBLE Score  ")
                        .append(String.format("%.2f", score)).append("\n");
                if (bestUnit == null || score < bestScore) {
                    bestUnit = currentUnit;
                    bestScore = score;
                }
                if (score == bestScore &&
                        currentUnit.getId().compareTo(bestUnit.getId()) < 0) {
                    bestUnit = currentUnit;
                    bestScore = score;
                }
            }
        }
        report.append("\n");
        if (bestUnit == null) {
            report.append("Best candidate: NONE");
        } else {
            report.append("Best candidate: ").append(bestUnit.getId());
        }
        return report.toString();
    }

    public void displayDispatchCandidates(String incidentId) throws InvalidOperationException {
        System.out.println(getDispatchCandidatesReport(incidentId));
    }

    public void resolveIncident(String incidentId) throws InvalidOperationException {
        Incident incident = findIncident(incidentId);
        if (incident == null) {
            throw new InvalidOperationException("No incident exists with ID " + incidentId);
        }
        if (!Incident.statusAssigned.equals(incident.getStatus())) {
            throw new InvalidOperationException("The incident " + incidentId + " must be assigned to resolve.");
        }

        ResponseUnit unit = findUnit(incident.getAssignedUnitId());
        if (unit == null) {
            throw new InvalidOperationException("Assigned unit for incident " + incident.getId() + " not found.");
        }

        try {
            if (unit instanceof PatientCarrier && incident instanceof MedicalIncident) {
                PatientCarrier pc = (PatientCarrier) unit;
                MedicalIncident mi = (MedicalIncident) incident;
                pc.boardPatients(mi.getPatientCount());
                pc.releasePatients(mi.getPatientCount());
            }

            boolean generalIncident = "GENERAL".equals(incident.getRequiredCapability());

            if (unit instanceof WaterCarrier && (incident instanceof FireIncident || generalIncident)) {
                ((WaterCarrier) unit).useWater(incident.getWorkload());
            }

            if (unit instanceof SupplyCarrier && (incident instanceof InfrastructureIncident || generalIncident)) {
                ((SupplyCarrier) unit).useSupplies((int) Math.ceil(incident.getWorkload()));
            }

            if (unit instanceof BatteryPowered && (incident instanceof SearchIncident || generalIncident)) {
                ((BatteryPowered) unit).consumeBattery(incident.getWorkload());
            }

            if (unit instanceof PatientCarrier && incident instanceof FloodIncident) {
                PatientCarrier pc = (PatientCarrier) unit;
                FloodIncident fi = (FloodIncident) incident;
                pc.boardPatients(fi.getStrandedCountr());
                pc.releasePatients(fi.getStrandedCountr());
            }
        } catch (InsufficientResourceException e) {
            throw new InvalidOperationException(e.getMessage());
        }

        unit.move(incident.getDistanceFromBase());
        incident.resolve();
        unit.releaseIncident();
        unit.incrementCompletedIncidents();
    }

    public void refuelAll(double amount) throws InvalidOperationException {
        for (ResponseUnit u : units.values()) {
            if (u instanceof FuelPowered) ((FuelPowered) u).refuel(amount);
        }
    }

    public void rechargeAll(double amount) throws InvalidOperationException {
        for (ResponseUnit u : units.values()) {
            if (u instanceof BatteryPowered) ((BatteryPowered) u).recharge(amount);
        }
    }

    public void refillAllWater(double amount) throws InvalidOperationException {
        for (ResponseUnit u : units.values()) {
            if (u instanceof WaterCarrier) ((WaterCarrier) u).refillWater(amount);
        }
    }

    public void restockAllSupplies(int amount) throws InvalidOperationException {
        for (ResponseUnit u : units.values()) {
            if (u instanceof SupplyCarrier) ((SupplyCarrier) u).loadSupplies(amount);
        }
    }

    private boolean isServiceable(Incident incident) {
        for (ResponseUnit u : units.values()) {
            if (u.isAvailable() && u.canHandle(incident) && u.hasResourcesFor(incident)) {
                return true;
            }
        }
        return false;
    }

    public String generateReport() {
        int available = 0;
        double totalDistance = 0;
        int totalCompleted = 0;
        ResponseUnit topPerformer = null;
        ResponseUnit greatestDistanceUnit = null;

        for (ResponseUnit u : units.values()) {
            if (u.isAvailable()) available++;
            totalDistance += u.getTotalDistanceTravelled();
            totalCompleted += u.getCompletedIncidents();

            if (topPerformer == null || u.getCompletedIncidents() > topPerformer.getCompletedIncidents()
                    || (u.getCompletedIncidents() == topPerformer.getCompletedIncidents() && u.getId().compareTo(topPerformer.getId()) < 0)) {
                topPerformer = u;
            }

            if (greatestDistanceUnit == null
                    || u.getTotalDistanceTravelled() > greatestDistanceUnit.getTotalDistanceTravelled()
                    || (Double.compare(u.getTotalDistanceTravelled(), greatestDistanceUnit.getTotalDistanceTravelled()) == 0
                    && u.getId().compareTo(greatestDistanceUnit.getId()) < 0)) {
                greatestDistanceUnit = u;
            }
        }

        int busy = units.size() - available;
        int openCount = 0;
        int assignedCount = 0;
        int resolvedCount = 0;
        int highSeverityUnresolved = 0;
        int unserviceable = 0;
        Incident topPriorityOpen = null;

        for (Incident inc : incidents.values()) {
            String status = inc.getStatus();

            if (Incident.statusOpen.equals(status)) {
                openCount++;

                if (topPriorityOpen == null || inc.getPriorityWeight() > topPriorityOpen.getPriorityWeight()
                        || (inc.getPriorityWeight() == topPriorityOpen.getPriorityWeight() && inc.getId().compareTo(topPriorityOpen.getId()) < 0)) {
                    topPriorityOpen = inc;
                }

                if (!isServiceable(inc)) unserviceable++;
            } else if (Incident.statusAssigned.equals(status)) {
                assignedCount++;
            } else if (Incident.statusResolved.equals(status)) {
                resolvedCount++;
            }

            if (inc.getSeverity() >= 4 && !Incident.statusResolved.equals(status)) {
                highSeverityUnresolved++;
            }
        }

        StringBuilder sb = new StringBuilder();
        sb.append("========== SYSTEM REPORT ==========\n");
        sb.append("Total response units: ").append(units.size()).append("\n");
        sb.append("Available response units: ").append(available).append("\n");
        sb.append("Busy response units: ").append(busy).append("\n");
        sb.append("Total distance travelled: ").append(totalDistance).append(" km\n");
        sb.append("Total incidents completed: ").append(totalCompleted).append("\n");
        sb.append("Total incidents: ").append(incidents.size()).append("\n");
        sb.append("OPEN incidents: ").append(openCount).append("\n");
        sb.append("ASSIGNED incidents: ").append(assignedCount).append("\n");
        sb.append("RESOLVED incidents: ").append(resolvedCount).append("\n");
        sb.append("Unresolved severity-4/5 incidents: ").append(highSeverityUnresolved).append("\n");
        sb.append("Top performing unit: ")
                .append(topPerformer == null ? "None" : topPerformer.getId() + " (" + topPerformer.getCompletedIncidents() + " completed)")
                .append("\n");
        sb.append("Highest-priority OPEN incident: ")
                .append(topPriorityOpen == null ? "None" : topPriorityOpen.getId() + " (priority " + topPriorityOpen.getPriorityWeight() + ")")
                .append("\n");
        sb.append("Distinct response-unit capabilities: ").append(getDistinctCapabilities()).append("\n");
        sb.append("Response unit with greatest distance travelled: ")
                .append(greatestDistanceUnit == null ? "None"
                        : greatestDistanceUnit.getId() + " (" + greatestDistanceUnit.getTotalDistanceTravelled() + " km)")
                .append("\n");
        sb.append("Unserviceable OPEN incidents: ").append(unserviceable).append("\n");
        sb.append("===================================");

        String report = sb.toString();
        System.out.println(report);
        return report;
    }

    public void displayUnserviceableIncidents() {
        System.out.println("Currently Unserviceable Incidents");
        boolean anyUnserviceable = false;

        for (Incident incident : incidents.values()) {
            if (!Incident.statusOpen.equals(incident.getStatus())) {
                continue;
            }

            boolean capability = false;
            boolean serviceable = false;

            for (ResponseUnit u : units.values()) {
                if (!u.isAvailable()) {
                    continue;
                }

                if (u.canHandle(incident)) {
                    capability = true;
                    if (u.hasResourcesFor(incident)) {
                        serviceable = true;
                        break;
                    }
                }
            }

            if (!serviceable) {
                anyUnserviceable = true;
                String reason = capability ? "Insufficient resources" : "No suitable available unit";
                System.out.println(incident.getId() + " " + incident.getRequiredCapability() + " " + reason);
            }
        }

        if (!anyUnserviceable) {
            System.out.println("All open incidents are serviceable");
        }
    }

    public void saveState(String prefix) throws InvalidOperationException {
        try (java.io.PrintWriter w = new java.io.PrintWriter(new java.io.FileWriter(prefix + "_units.csv"))) {
            for (ResponseUnit u : units.values()) w.println(unitToCsv(u));
        } catch (java.io.IOException e) {
            throw new InvalidOperationException("Could not save units: " + e.getMessage());
        }

        try (java.io.PrintWriter w = new java.io.PrintWriter(new java.io.FileWriter(prefix + "_incidents.csv"))) {
            for (Incident inc : incidents.values()) w.println(incidentToCsv(inc));
        } catch (java.io.IOException e) {
            throw new InvalidOperationException("Could not save incidents: " + e.getMessage());
        }
    }

    private String unitToCsv(ResponseUnit u) {
        String traffic = (u instanceof GroundResponseUnit)
                ? String.valueOf(((GroundResponseUnit) u).getTrafficFactor())
                : "-";
        String assigned = u.getAssignedIncidentId() == null ? "-" : u.getAssignedIncidentId();

        String common = u.getId() + "," + u.getName() + "," + u.getMaxSpeed() + "," + traffic + ","
                + u.getTotalDistanceTravelled() + "," + u.isAvailable() + "," + assigned + "," + u.getCompletedIncidents();

        if (u instanceof Ambulance) {
            Ambulance a = (Ambulance) u;
            return "AMBULANCE," + common + "," + a.getFuelLevel() + "," + a.getCurrentPatients();
        }
        if (u instanceof FireEngine) {
            FireEngine f = (FireEngine) u;
            return "FIRE_ENGINE," + common + "," + f.getFuelLevel() + "," + f.getWaterLevel();
        }
        if (u instanceof RepairVan) {
            RepairVan r = (RepairVan) u;
            return "REPAIR_VAN," + common + "," + r.getFuelLevel() + "," + r.getSupplyLevel();
        }
        if (u instanceof SearchDrone) {
            SearchDrone s = (SearchDrone) u;
            return "SEARCH_DRONE," + common + "," + s.getBatteryLevel() + ",-";
        }
        if (u instanceof FloodRescueBoat) {
            FloodRescueBoat b = (FloodRescueBoat) u;
            return "FLOOD_BOAT," + common + "," + b.getFuelLevel() + "," + b.getCurrentPatients();
        }

        return "GENERAL," + common + ",-,-";
    }

    private String incidentToCsv(Incident inc) {
        String assigned = inc.getAssignedUnitId() == null ? "-" : inc.getAssignedUnitId();
        String common = inc.getId() + "," + inc.getDescription() + "," + inc.getDistanceFromBase() + ","
                + inc.getSeverity() + "," + inc.getStatus() + "," + assigned;

        if (inc instanceof MedicalIncident) {
            MedicalIncident m = (MedicalIncident) inc;
            return "MEDICAL," + common + "," + m.getPatientCount() + "," + m.getCriticalPatients();
        }
        if (inc instanceof FireIncident) {
            FireIncident f = (FireIncident) inc;
            return "FIRE," + common + "," + f.getAffectedArea() + "," + f.isHazardousMaterial();
        }
        if (inc instanceof InfrastructureIncident) {
            InfrastructureIncident r = (InfrastructureIncident) inc;
            return "INFRASTRUCTURE," + common + "," + r.getAffectedUsers() + "," + r.isCriticalService();
        }
        if (inc instanceof SearchIncident) {
            SearchIncident s = (SearchIncident) inc;
            return "SEARCH," + common + "," + s.getMissingPersons() + "," + s.getSearchArea();
        }
        if (inc instanceof FloodIncident) {
            FloodIncident fi = (FloodIncident) inc;
            return "FLOOD," + common + "," + fi.getStrandedCountr() + "," + fi.getWaterLevel();
        }

        return "GENERAL," + common + ",-,-";
    }

    public void loadState(String prefix) throws InvalidOperationException {
        DispatchManager loaded = new DispatchManager();

        try (java.io.BufferedReader r = new java.io.BufferedReader(new java.io.FileReader(prefix + "_units.csv"))) {
            String line;
            while ((line = r.readLine()) != null) {
                if (line.trim().isEmpty()) continue;

                try {
                    loaded.addUnit(parseUnit(line));
                } catch (Exception e) {
                    System.out.println("Skipping malformed unit record: " + line + " (" + e.getMessage() + ")");
                }
            }
        } catch (java.io.IOException e) {
            throw new InvalidOperationException("Could not load units: " + e.getMessage());
        }

        try (java.io.BufferedReader r = new java.io.BufferedReader(new java.io.FileReader(prefix + "_incidents.csv"))) {
            String line;
            while ((line = r.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                try {
                    loaded.addIncident(parseIncident(line));
                } catch (Exception e) {
                    System.out.println("Skipping malformed incident record: " + line + " (" + e.getMessage() + ")");
                }
            }
        } catch (java.io.IOException e) {
            throw new InvalidOperationException("Could not load incidents: " + e.getMessage());
        }
        units.clear();
        units.putAll(loaded.units);
        incidents.clear();
        incidents.putAll(loaded.incidents);
    }

    private boolean parseBooleanStrict(String value) {
        if ("true".equalsIgnoreCase(value.trim())) return true;
        if ("false".equalsIgnoreCase(value.trim())) return false;
        throw new IllegalArgumentException("Invalid Boolean value: " + value);
    }

    private ResponseUnit parseUnit(String line) throws InvalidOperationException {
        String[] f = line.split(",");
        String type = f[0];
        String id = f[1];
        String name = f[2];
        double maxSpeed = Double.parseDouble(f[3]);
        double distance = Double.parseDouble(f[5]);
        boolean available = parseBooleanStrict(f[6]);
        String assignedIncidentId = f[7].equals("-") ? null : f[7];
        int completed = Integer.parseInt(f[8]);

        switch (type) {
            case "AMBULANCE":
                return new Ambulance(id, name, maxSpeed, Double.parseDouble(f[4]), distance, available, assignedIncidentId, completed,
                        Double.parseDouble(f[9]), Integer.parseInt(f[10]));
            case "FIRE_ENGINE":
                return new FireEngine(id, name, maxSpeed, Double.parseDouble(f[4]), distance, available, assignedIncidentId, completed,
                        Double.parseDouble(f[9]), Double.parseDouble(f[10]));
            case "REPAIR_VAN":
                return new RepairVan(id, name, maxSpeed, Double.parseDouble(f[4]), distance, available, assignedIncidentId, completed,
                        Double.parseDouble(f[9]), Integer.parseInt(f[10]));
            case "SEARCH_DRONE":
                return new SearchDrone(id, name, maxSpeed, distance, available, assignedIncidentId, completed,
                        Double.parseDouble(f[9]));
            case "FLOOD_BOAT":
                return new FloodRescueBoat(id, name, maxSpeed, distance, available, assignedIncidentId, completed,
                        Double.parseDouble(f[9]), Integer.parseInt(f[10]));
            case "GENERAL":
                return new ResponseUnit(id, name, maxSpeed, distance, available, assignedIncidentId, completed);
            default:
                throw new InvalidOperationException("Unknown unit type: " + type);
        }
    }

    private Incident parseIncident(String line) throws InvalidOperationException {
        String[] f = line.split(",");
        String type = f[0];
        String id = f[1];
        String description = f[2];
        double distance = Double.parseDouble(f[3]);
        int severity = Integer.parseInt(f[4]);
        String status = f[5];
        String assignedUnitId = f[6].equals("-") ? null : f[6];

        switch (type) {
            case "MEDICAL":
                return new MedicalIncident(id, description, distance, severity, status, assignedUnitId,
                        Integer.parseInt(f[7]), Integer.parseInt(f[8]));
            case "FIRE":
                return new FireIncident(id, description, distance, severity, status, assignedUnitId,
                        Double.parseDouble(f[7]), parseBooleanStrict(f[8]));
            case "INFRASTRUCTURE":
                return new InfrastructureIncident(id, description, distance, severity, status, assignedUnitId,
                        Integer.parseInt(f[7]), parseBooleanStrict(f[8]));
            case "SEARCH":
                return new SearchIncident(id, description, distance, severity, status, assignedUnitId,
                        Integer.parseInt(f[7]), Double.parseDouble(f[8]));
            case "FLOOD":
                return new FloodIncident(id, description, distance, severity,
                        Integer.parseInt(f[7]), (int) Double.parseDouble(f[8]), status, assignedUnitId);
            case "GENERAL":
                return new Incident(id, description, distance, severity, status, assignedUnitId);
            default:
                throw new InvalidOperationException("Unknown incident type: " + type);
        }
    }

    public int getUnitCount() { return units.size(); }
    public int getIncidentCount() { return incidents.size(); }
}