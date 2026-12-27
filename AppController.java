import java.util.ArrayList;
import java.util.TreeSet;

public class AppController {
    private DispatchManager manager;
    private EmergencyResponseGUI view;
    private String selectedStatus;
    private TreeSet<String> activeResponses = new TreeSet<String>();

    public AppController(DispatchManager manager, EmergencyResponseGUI view) {
        this.manager = manager;
        this.view = view;
        selectedStatus = Incident.statusOpen;
        addListeners();
        updateUnitFields();
        updateIncidentFields();
        showCurrentState("Welcome. Add units and incidents, then use the operations panel.");
    }

    private void addListeners() {

        view.addUnitButton.addActionListener(e -> addUnit());
        view.clearUnitButton.addActionListener(e -> clearUnitForm());

        view.addIncidentButton.addActionListener(e -> addIncident());
        view.clearIncidentButton.addActionListener(e -> clearIncidentForm());

        view.previewButton.addActionListener(e -> previewDispatch());
        view.dispatchButton.addActionListener(e -> dispatchIncident());
        view.resolveButton.addActionListener(e -> resolveIncident());
        view.startResponseButton.addActionListener(e -> startResponse());

        view.allUnitsButton.addActionListener(e -> displayAllUnits());
        view.allIncidentsButton.addActionListener(e -> displayAllIncidents());
        view.availableButton.addActionListener(e -> displayAvailableUnits());
        view.statusButton.addActionListener(e -> displayIncidentsByStatus());
        view.reportButton.addActionListener(e -> displaySystemReport());

        view.refreshButton.addActionListener(e -> showCurrentState("Current system state refreshed."));

        view.unitType.addActionListener(e -> updateUnitFields());
        view.incidentType.addActionListener(e -> updateIncidentFields());

        view.severitySlider.addChangeListener(e -> view.severityLabel.setText("Severity: " + view.severitySlider.getValue()));

        view.openButton.addActionListener(e -> {
            selectedStatus = Incident.statusOpen;
            view.showOutput("OPEN selected. Press Incidents by Status to display them.");
        });

        view.assignedButton.addActionListener(e -> {
            selectedStatus = Incident.statusAssigned;
            view.showOutput("ASSIGNED selected. Press Incidents by Status to display them.");
        });

        view.resolvedButton.addActionListener(e -> {
            selectedStatus = Incident.statusResolved;
            view.showOutput("RESOLVED selected. Press Incidents by Status to display them.");
        });

        view.saveItem.addActionListener(e -> saveState());
        view.loadItem.addActionListener(e -> loadState());
        view.exitItem.addActionListener(e -> System.exit(0));
    }

    private void updateUnitFields() {
        String type = (String) view.unitType.getSelectedItem();
        boolean groundUnit = type.equals("Ambulance") || type.equals("Fire Engine") || type.equals("Repair Van");
        view.trafficFactor.setEnabled(groundUnit);
        if (!groundUnit) {
            view.trafficFactor.setText("1.0");
        }
    }


    private void updateIncidentFields() {
        String type = (String) view.incidentType.getSelectedItem();
        view.detailTwoLabel.setVisible(true);
        view.detailTwo.setVisible(true);
        view.incidentFlag.setVisible(false);
        if (type.equals("Medical")) {
            view.detailOneLabel.setText("Patient count");
            view.detailTwoLabel.setText("Critical patients");
            view.detailOne.setText("1");
            view.detailTwo.setText("0");

        } else if (type.equals("Fire")) {
            view.detailOneLabel.setText("Affected area");
            view.detailTwoLabel.setVisible(false);
            view.detailTwo.setVisible(false);
            view.incidentFlag.setText("Hazardous material present");
            view.incidentFlag.setVisible(true);
            view.detailOne.setText("10");

        } else if (type.equals("Infrastructure")) {
            view.detailOneLabel.setText("Affected users");
            view.detailTwoLabel.setVisible(false);
            view.detailTwo.setVisible(false);
            view.incidentFlag.setText("Critical service affected");
            view.incidentFlag.setVisible(true);
            view.detailOne.setText("100");

        } else if (type.equals("Search")) {
            view.detailOneLabel.setText("Missing persons");
            view.detailTwoLabel.setText("Search area");
            view.detailOne.setText("1");
            view.detailTwo.setText("10");

        } else {
            view.detailOneLabel.setText("Stranded persons");
            view.detailTwoLabel.setText("Water level");
            view.detailOne.setText("1");
            view.detailTwo.setText("1");
        }
        view.incidentFlag.setSelected(false);
        view.incidentForm.revalidate();
        view.incidentForm.repaint();
    }

    private void addUnit() {
        try {
            String id = view.unitId.getText().trim();
            String name = view.unitName.getText().trim();
            double speed = readDouble(view.unitSpeed, "Maximum speed");
            double traffic = 1.0;
            if (view.trafficFactor.isEnabled()) {
                traffic = readDouble(view.trafficFactor, "Traffic factor");
            }
            ResponseUnit unit;
            String type = (String) view.unitType.getSelectedItem();
            if (type.equals("Ambulance")) {
                unit = new Ambulance(id, name, speed, traffic);
            } else if (type.equals("Fire Engine")) {
                unit = new FireEngine(id, name, speed, traffic);

            } else if (type.equals("Repair Van")) {
                unit = new RepairVan(id, name, speed, traffic);

            } else if (type.equals("Search Drone")) {
                unit = new SearchDrone(id, name, speed);

            } else {
                unit = new FloodRescueBoat(id, name, speed);
            }
            synchronized (manager) {
                manager.addUnit(unit);
            }
            clearUnitForm();
            showCurrentState("Response unit " + id + " registered successfully.");
        } catch (Exception error) {
            showError(error.getMessage());
        }
    }

    private void addIncident() {
        try {
            String id = view.incidentId.getText().trim();
            String description = view.incidentDescription.getText().trim();
            double distance = readDouble(view.incidentDistance, "Distance from base");
            int severity = view.severitySlider.getValue();
            String type = (String) view.incidentType.getSelectedItem();
            Incident incident;
            if (type.equals("Medical")) {
                int patients = readInt(view.detailOne, "Patient count");
                int criticalPatients = readInt(view.detailTwo, "Critical patients");
                incident = new MedicalIncident(id, description, distance, severity, patients, criticalPatients);
            } else if (type.equals("Fire")) {
                incident = new FireIncident(id, description, distance, severity,
                        readDouble(view.detailOne, "Affected area"), view.incidentFlag.isSelected());
            } else if (type.equals("Infrastructure")) {
                incident = new InfrastructureIncident(id, description, distance, severity,
                        readInt(view.detailOne, "Affected users"), view.incidentFlag.isSelected());
            } else if (type.equals("Search")) {
                int missingPersons = readInt(
                        view.detailOne, "Missing persons");
                incident = new SearchIncident(id, description, distance, severity,
                        missingPersons, readDouble(view.detailTwo, "Search area"));
            } else {
                int strandedPersons = readInt(view.detailOne, "Stranded persons");
                int waterLevel = readInt(view.detailTwo, "Water level");
                incident = new FloodIncident(id, description, distance, severity, strandedPersons, waterLevel);
            }
            synchronized (manager) {
                manager.addIncident(incident);
            }
            clearIncidentForm();
            showCurrentState("Incident " + id + " reported successfully.");
        } catch (Exception error) {
            showError(error.getMessage());
        }
    }

    private double readDouble(javax.swing.JTextField field, String fieldName) {
        double value;
        try {
            value = Double.parseDouble(field.getText().trim());
        } catch (NumberFormatException error) {
            throw new IllegalArgumentException(fieldName + " must be a number.");
        }
        if (Double.isNaN(value) || Double.isInfinite(value)) {
            throw new IllegalArgumentException(fieldName + " must be a finite number.");
        }
        return value;
    }

    private int readInt(javax.swing.JTextField field, String fieldName) {
        try {
            return Integer.parseInt(field.getText().trim());
        } catch (NumberFormatException error) {
            throw new IllegalArgumentException(fieldName + " must be a whole number.");
        }
    }

    private void previewDispatch() {
        try {
            String id = view.operationIncidentId.getText().trim();
            String report;
            synchronized (manager) {
                report = manager.getDispatchCandidatesReport(id);
            }
            view.showOutput("=== Dispatch Preview ===\n" + report);
        } catch (Exception error) {
            showError(error.getMessage());
        }
    }

    private void dispatchIncident() {
        try {
            String id = view.operationIncidentId.getText().trim();
            ResponseUnit unit;
            synchronized (manager) {
                unit = manager.dispatchBestUnit(id);
            }
            showCurrentState("Dispatched unit " + unit.getId() + " to incident " + id + ".");
        } catch (Exception error) {
            showError(error.getMessage());
        }
    }

    private void resolveIncident() {
        try {
            String id = view.operationIncidentId.getText().trim();
            if (activeResponses.contains(id)) {
                showError("Incident " + id + " is being handled by a response simulation.");
                return;
            }
            synchronized (manager) {
                manager.resolveIncident(id);
            }
            showCurrentState("Incident " + id + " resolved successfully.");
        } catch (Exception error) {
            showError(error.getMessage());
        }
    }

    private void startResponse() {
        String id = view.operationIncidentId.getText().trim();
        String error = null;
        int delay = 0;
        synchronized (manager) {
            Incident incident = manager.findIncident(id);
            if (incident == null) {
                error = "No incident exists with ID " + id;
            } else if (!Incident.statusAssigned.equals(incident.getStatus())) {
                error = "Incident " + id + " is " + incident.getStatus()
                        + "; it must be dispatched (ASSIGNED) before a response can start.";
            } else if (activeResponses.contains(id)) {
                error = "A response simulation for " + id + " is already running.";
            } else {
                delay = IncidentResponseTask.delayFor(incident);
            }
        }
        if (error != null) {
            showError(error);
            return;
        }
        activeResponses.add(id);
        Runnable task = new IncidentResponseTask(manager, this, id, delay);
        Thread thread = new Thread(task, "response-" + id);
        thread.start();
        showCurrentState("Response simulation for " + id + " started.");
        updateResponseStatus("Response simulation for " + id + " started.");
    }

    public void onResponseStarted(String incidentId) {
        updateResponseStatus("Incident " + incidentId + " is being handled...");
    }

    public void onResponseFinished(String incidentId, String message) {
        activeResponses.remove(incidentId);
        showCurrentState(message);
        updateResponseStatus(message);
    }

    private void updateResponseStatus(String lastMessage) {
        String running = activeResponses.isEmpty() ? "none running" : "running " + activeResponses;
        view.setResponseStatus("Response simulations: " + running + "  |  " + lastMessage);
    }

    private void displayAllUnits() {
        String text;
        synchronized (manager) {
            text = formatUnits(manager.getAllUnits(), "All Response Units");
        }
        view.showOutput(text);
    }

    private void displayAvailableUnits() {
        String text;
        synchronized (manager) {
            text = formatUnits(manager.getAvailableUnits(), "Available Response Units");
        }
        view.showOutput(text);
    }

    private void displayAllIncidents() {
        String text;
        synchronized (manager) {
            text = formatIncidents(manager.getAllIncidents(), "All Incidents");
        }
        view.showOutput(text);
    }

    private void displayIncidentsByStatus() {
        String text;
        synchronized (manager) {
            text = formatIncidents(manager.getIncidentsByStatus(selectedStatus), selectedStatus + " Incidents");
        }
        view.showOutput(text);
    }

    private void displaySystemReport() {
        String text;
        synchronized (manager) {
            text = manager.generateReport();
        }
        view.showOutput(text);
    }

    private String formatUnits(ArrayList<ResponseUnit> units, String title) {
        StringBuilder text = new StringBuilder("=== " + title + " ===\n\n");
        if (units.isEmpty()) {
            text.append("No response units found.\n");
        }
        for (ResponseUnit unit : units) {
            text.append("ID: ").append(unit.getId()).append("\n");
            text.append("Name: ").append(unit.getName()).append("\n");
            text.append("Capability: ").append(unit.getCapability()).append("\n");
            text.append("Available: ").append(unit.isAvailable()).append("\n");
            text.append("Distance travelled: ")
                    .append(unit.getTotalDistanceTravelled())
                    .append(" km\n");
            text.append("Completed incidents: ")
                    .append(unit.getCompletedIncidents())
                    .append("\n");
            text.append("Assigned incident: ")
                    .append(unit.getAssignedIncidentId() == null ? "-" : unit.getAssignedIncidentId())
                    .append("\n");
            text.append("----------------------------------------\n");
        }
        return text.toString();
    }

    private String formatIncidents(ArrayList<Incident> incidents, String title) {
        StringBuilder text = new StringBuilder("=== " + title + " ===\n\n");
        if (incidents.isEmpty()) {
            text.append("No incidents found.\n");
        }
        for (Incident incident : incidents) {
            text.append("ID: ").append(incident.getId()).append("\n");
            text.append("Type / capability: ")
                    .append(incident.getRequiredCapability())
                    .append("\n");
            text.append("Description: ")
                    .append(incident.getDescription())
                    .append("\n");
            text.append("Distance from base: ")
                    .append(incident.getDistanceFromBase())
                    .append(" km\n");
            text.append("Severity: ").append(incident.getSeverity()).append("\n");
            text.append("Status: ").append(incident.getStatus()).append("\n");
            text.append("Assigned unit: ")
                    .append(incident.getAssignedUnitId() == null ? "-" : incident.getAssignedUnitId())
                    .append("\n");
            text.append("----------------------------------------\n");
        }
        return text.toString();
    }

    private void showCurrentState(String message) {
        StringBuilder text = new StringBuilder(message).append("\n\n");
        synchronized (manager) {
            text.append(formatUnits(manager.getAllUnits(), "Response Units"));
            text.append("\n");
            text.append(formatIncidents(manager.getAllIncidents(), "Incidents"));
        }
        view.showOutput(text.toString());
        updateStatusPanel();
    }

    private void updateStatusPanel() {
        int available;
        int busy;
        int open;
        synchronized (manager) {
            available = manager.getAvailableUnits().size();
            busy = manager.getUnitCount() - available;
            open = manager.getIncidentsByStatus(Incident.statusOpen).size();
        }
        view.updateStatus(available, busy, open);
    }

    private void clearUnitForm() {
        view.unitId.setText("");
        view.unitName.setText("");
        view.unitSpeed.setText("60");
        view.trafficFactor.setText("1.0");
    }

    private void clearIncidentForm() {
        view.incidentId.setText("");
        view.incidentDescription.setText("");
        view.incidentDistance.setText("5");
        view.severitySlider.setValue(3);
        updateIncidentFields();
    }

    private void showError(String message) {
        if (message == null || message.trim().isEmpty()) {
            message = "Please check the entered values and try again.";
        }
        view.showOutput("Error: " + message);
        updateStatusPanel();
    }

    private boolean responsesRunning() {
        if (activeResponses.isEmpty()) {
            return false;
        }
        showError("Save/Load is not allowed while response simulations are running: " + activeResponses
                + ". Wait until they finish.");
        return true;
    }

    private void saveState() {
        if (responsesRunning()) {
            return;
        }
        String prefix = view.askForPrefix("Enter a file prefix to save (example: gui_state):", "gui_state");
        if (prefix == null) {
            return;
        }
        prefix = prefix.trim();
        if (prefix.isEmpty()) {
            showError("File prefix cannot be empty.");
            return;
        }
        try {
            synchronized (manager) {
                manager.saveState(prefix);
            }
            view.showOutput("State saved successfully.\nFiles created:\n" + prefix + "_units.csv\n" + prefix + "_incidents.csv");

        } catch (Exception error) {

            showError(error.getMessage());
        }
    }

    private void loadState() {
        if (responsesRunning()) {
            return;
        }

        String prefix = view.askForPrefix("Enter a file prefix to load. Type 'sample' for the supplied sample CSV files:", "sample");

        if (prefix == null) {
            return;
        }
        prefix = prefix.trim();
        if (prefix.isEmpty()) {
            showError("File prefix cannot be empty.");
            return;
        }
        try {
            synchronized (manager) {
                manager.loadState(prefix);
            }
            showCurrentState("State loaded successfully from prefix '" + prefix + "'.");
        } catch (Exception error) {
            showError(error.getMessage());
        }
    }
}