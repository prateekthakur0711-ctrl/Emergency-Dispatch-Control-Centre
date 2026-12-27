class Incident {
    public static final String statusOpen = "OPEN";
    public static final String statusAssigned = "ASSIGNED";
    public static final String statusResolved = "RESOLVED";

    private String id;
    private String description;
    private double distanceFromBase;
    private int severity;
    private String status;
    private String assignedUnitId;

    public Incident(String id, String description, double distanceFromBase, int severity) throws InvalidOperationException {
        if (id == null || id.trim().isEmpty())
            throw new InvalidOperationException("Incident ID cannot be null or empty.");
        if (description == null || description.trim().isEmpty())
            throw new InvalidOperationException("Incident description cannot be null or empty.");
        if (distanceFromBase < 0)
            throw new InvalidOperationException("Distance from base cannot be negative.");
        if (severity < 1 || severity > 5)
            throw new InvalidOperationException("Severity must be between 1 and 5.");

        this.id = id;
        this.description = description;
        this.distanceFromBase = distanceFromBase;
        this.severity = severity;
        this.status = statusOpen;
        this.assignedUnitId = null;
    }

    protected Incident(String id, String description, double distanceFromBase, int severity,
                       String status, String assignedUnitId) throws InvalidOperationException {
        if (id == null || id.trim().isEmpty())
            throw new InvalidOperationException("Incident ID cannot be null or empty.");
        if (description == null || description.trim().isEmpty())
            throw new InvalidOperationException("Incident description cannot be null or empty.");
        if (distanceFromBase < 0)
            throw new InvalidOperationException("Distance from base cannot be negative.");
        if (severity < 1 || severity > 5)
            throw new InvalidOperationException("Severity must be between 1 and 5.");
        if (!statusOpen.equals(status) && !statusAssigned.equals(status) && !statusResolved.equals(status))
            throw new InvalidOperationException("Invalid incident status: " + status);

        this.id = id;
        this.description = description;
        this.distanceFromBase = distanceFromBase;
        this.severity = severity;
        this.status = status;
        this.assignedUnitId = assignedUnitId;
    }

    public String getRequiredCapability() { return "GENERAL"; }
    public double getPriorityWeight() { return severity * 5; }
    public double getWorkload() { return severity; }

    public void assignUnit(String unitId) throws InvalidOperationException {
        if (!statusOpen.equals(status))
            throw new InvalidOperationException("Incident " + id + " is not open, cannot assign.");
        this.assignedUnitId = unitId;
        this.status = statusAssigned;
    }

    public void resolve() throws InvalidOperationException {
        if (!statusAssigned.equals(status))
            throw new InvalidOperationException("Incident " + id + " must be assigned to resolve.");
        this.status = statusResolved;
    }

    public String getId() { return id; }
    public String getDescription() { return description; }
    public double getDistanceFromBase() { return distanceFromBase; }
    public int getSeverity() { return severity; }
    public String getStatus() { return status; }
    public String getAssignedUnitId() { return assignedUnitId; }

    public void display() {
        System.out.println("ID: " + id);
        System.out.println("Description: " + description);
        System.out.println("Distance from Base: " + distanceFromBase);
        System.out.println("Severity: " + severity);
        System.out.println("Priority Weight: " + getPriorityWeight());
        System.out.println("Required Capability: " + getRequiredCapability());
        System.out.println("Status: " + status);
        System.out.println("Assigned Unit ID: " + (assignedUnitId == null ? "None" : assignedUnitId));
    }
}

class MedicalIncident extends Incident {
    private int patientCount;
    private int criticalPatients;

    public MedicalIncident(String id, String description, double distanceFromBase, int severity,
                           int patientCount, int criticalPatients) throws InvalidOperationException {
        super(id, description, distanceFromBase, severity);

        if (patientCount < 0)
            throw new InvalidOperationException("Patient count cannot be negative.");
        if (criticalPatients < 0 || criticalPatients > patientCount)
            throw new InvalidOperationException("Critical patients must be between 0 and patientCount.");

        this.patientCount = patientCount;
        this.criticalPatients = criticalPatients;
    }

    public MedicalIncident(String id, String description, double distanceFromBase, int severity,
                           String status, String assignedUnitId, int patientCount, int criticalPatients) throws InvalidOperationException {
        super(id, description, distanceFromBase, severity, status, assignedUnitId);

        if (patientCount < 0)
            throw new InvalidOperationException("Patient count cannot be negative.");
        if (criticalPatients < 0 || criticalPatients > patientCount)
            throw new InvalidOperationException("Critical patients must be between 0 and patientCount.");

        this.patientCount = patientCount;
        this.criticalPatients = criticalPatients;
    }

    @Override
    public void display() {
        super.display();
        System.out.println("Patient Count: " + patientCount);
        System.out.println("Critical Patients: " + criticalPatients);
    }

    @Override
    public String getRequiredCapability() { return "MEDICAL"; }

    @Override
    public double getPriorityWeight() { return 6 * getSeverity() + 3 * criticalPatients; }

    @Override
    public double getWorkload() { return patientCount; }

    public int getPatientCount() { return patientCount; }
    public int getCriticalPatients() { return criticalPatients; }
}

class FireIncident extends Incident {
    private double affectedArea;
    private boolean hazardousMaterial;

    public FireIncident(String id, String description, double distanceFromBase, int severity,
                        double affectedArea, boolean hazardousMaterial) throws InvalidOperationException {
        super(id, description, distanceFromBase, severity);

        if (affectedArea < 0)
            throw new InvalidOperationException("Affected area cannot be negative.");

        this.affectedArea = affectedArea;
        this.hazardousMaterial = hazardousMaterial;
    }

    public FireIncident(String id, String description, double distanceFromBase, int severity,
                        String status, String assignedUnitId, double affectedArea, boolean hazardousMaterial) throws InvalidOperationException {
        super(id, description, distanceFromBase, severity, status, assignedUnitId);

        if (affectedArea < 0)
            throw new InvalidOperationException("Affected area cannot be negative.");

        this.affectedArea = affectedArea;
        this.hazardousMaterial = hazardousMaterial;
    }

    @Override
    public String getRequiredCapability() { return "FIRE"; }

    @Override
    public double getPriorityWeight() {
        double weight = 7 * getSeverity();
        if (hazardousMaterial) weight += 15;
        return weight;
    }

    @Override
    public void display() {
        super.display();
        System.out.println("Affected Area: " + affectedArea);
        System.out.println("Hazardous Material: " + hazardousMaterial);
    }

    @Override
    public double getWorkload() { return 300 * getSeverity() + 0.2 * affectedArea; }

    public double getAffectedArea() { return affectedArea; }
    public boolean isHazardousMaterial() { return hazardousMaterial; }
}

class InfrastructureIncident extends Incident {
    private int affectedUsers;
    private boolean criticalService;

    public InfrastructureIncident(String id, String description, double distanceFromBase, int severity,
                                  int affectedUsers, boolean criticalService) throws InvalidOperationException {
        super(id, description, distanceFromBase, severity);

        if (affectedUsers < 0)
            throw new InvalidOperationException("Affected users cannot be negative.");

        this.affectedUsers = affectedUsers;
        this.criticalService = criticalService;
    }

    public InfrastructureIncident(String id, String description, double distanceFromBase, int severity,
                                  String status, String assignedUnitId, int affectedUsers, boolean criticalService) throws InvalidOperationException {
        super(id, description, distanceFromBase, severity, status, assignedUnitId);

        if (affectedUsers < 0)
            throw new InvalidOperationException("Affected users cannot be negative.");

        this.affectedUsers = affectedUsers;
        this.criticalService = criticalService;
    }

    @Override
    public String getRequiredCapability() { return "REPAIR"; }

    @Override
    public double getPriorityWeight() {
        double weight = 5 * getSeverity();
        if (criticalService) weight += 10;
        double serviceAffected = Math.min(10, affectedUsers / 100.0);
        return weight + serviceAffected;
    }

    @Override
    public void display() {
        super.display();
        System.out.println("Affected Users: " + affectedUsers);
        System.out.println("Critical Service: " + criticalService);
    }

    @Override
    public double getWorkload() { return Math.ceil(getSeverity() + affectedUsers / 500.0); }

    public int getAffectedUsers() { return affectedUsers; }
    public boolean isCriticalService() { return criticalService; }
}

class SearchIncident extends Incident {
    private int missingPersons;
    private double searchArea;

    public SearchIncident(String id, String description, double distanceFromBase, int severity,
                          int missingPersons, double searchArea) throws InvalidOperationException {
        super(id, description, distanceFromBase, severity);

        if (missingPersons < 0)
            throw new InvalidOperationException("Missing persons cannot be negative.");
        if (searchArea < 0)
            throw new InvalidOperationException("Search area cannot be negative.");

        this.missingPersons = missingPersons;
        this.searchArea = searchArea;
    }

    public SearchIncident(String id, String description, double distanceFromBase, int severity,
                          String status, String assignedUnitId, int missingPersons, double searchArea) throws InvalidOperationException {
        super(id, description, distanceFromBase, severity, status, assignedUnitId);

        if (missingPersons < 0)
            throw new InvalidOperationException("Missing persons cannot be negative.");
        if (searchArea < 0)
            throw new InvalidOperationException("Search area cannot be negative.");

        this.missingPersons = missingPersons;
        this.searchArea = searchArea;
    }

    @Override
    public void display() {
        super.display();
        System.out.println("Missing Persons: " + missingPersons);
        System.out.println("Search Area: " + searchArea);
    }

    @Override
    public String getRequiredCapability() { return "SEARCH"; }

    @Override
    public double getPriorityWeight() { return 4 * getSeverity() + 2 * missingPersons; }

    @Override
    public double getWorkload() { return 1.5 * searchArea; }

    public int getMissingPersons() { return missingPersons; }
    public double getSearchArea() { return searchArea; }
}

class FloodIncident extends Incident {
    private int stranded;
    private int waterLevel;

    public FloodIncident(String id, String description, double distanceFromBase, int severity,
                         int stranded, int waterLevel) throws InvalidOperationException {
        super(id, description, distanceFromBase, severity);

        if (stranded < 0) {
            throw new InvalidOperationException("Stranded persons cannot be negative.");
        }
        if (waterLevel < 0) {
            throw new InvalidOperationException("Water level cannot be negative.");
        }

        this.stranded = stranded;
        this.waterLevel = waterLevel;
    }

    public FloodIncident(String id, String description, double distanceFromBase, int severity,
                         int stranded, int waterLevel, String status, String assignedUnitId) throws InvalidOperationException {
        super(id, description, distanceFromBase, severity, status, assignedUnitId);

        if (stranded < 0) {
            throw new InvalidOperationException("Stranded persons cannot be negative.");
        }
        if (waterLevel < 0) {
            throw new InvalidOperationException("Water level cannot be negative.");
        }

        this.stranded = stranded;
        this.waterLevel = waterLevel;
    }

    @Override
    public void display() {
        super.display();
        System.out.println("Stranded Persons: " + stranded);
        System.out.println("Water Level: " + waterLevel);
    }

    @Override
    public String getRequiredCapability() { return "FLOOD"; }

    @Override
    public double getPriorityWeight() { return 5 * getSeverity() + 5 * stranded; }

    @Override
    public double getWorkload() { return 2 * waterLevel + stranded; }

    public int getStrandedCountr() { return stranded; }
    public double getWaterLevel() { return waterLevel; }
}