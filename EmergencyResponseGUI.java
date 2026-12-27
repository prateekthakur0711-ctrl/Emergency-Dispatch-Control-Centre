import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JSlider;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.JOptionPane;

public class EmergencyResponseGUI extends JFrame {
    JComboBox<String> unitType;
    JTextField unitId;
    JTextField unitName;
    JTextField unitSpeed;
    JTextField trafficFactor;
    JButton addUnitButton;
    JButton clearUnitButton;

    JComboBox<String> incidentType;
    JTextField incidentId;
    JTextField incidentDescription;
    JTextField incidentDistance;
    JSlider severitySlider;
    JLabel severityLabel;
    JLabel detailOneLabel;
    JLabel detailTwoLabel;
    JTextField detailOne;
    JTextField detailTwo;
    JCheckBox incidentFlag;
    JPanel incidentForm;
    JButton addIncidentButton;
    JButton clearIncidentButton;

    JTextField operationIncidentId;
    JButton previewButton;
    JButton dispatchButton;
    JButton resolveButton;

    JButton startResponseButton;
    JButton allUnitsButton;
    JButton allIncidentsButton;
    JButton availableButton;
    JButton statusButton;
    JButton reportButton;
    JButton refreshButton;

    JRadioButton openButton;
    JRadioButton assignedButton;
    JRadioButton resolvedButton;

    JMenuItem saveItem;
    JMenuItem loadItem;
    JMenuItem exitItem;

    JTextArea outputArea;
    StatusPanel statusPanel;

    JLabel responseStatusLabel;

    public EmergencyResponseGUI() {
        setTitle("Emergency Response Control Centre");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1250, 800);

        outputArea = new JTextArea(7, 55);
        outputArea.setEditable(false);
        outputArea.setFont(new Font("Monospaced", Font.PLAIN, 12));

        JPanel formsPanel = new JPanel(new GridLayout(1, 2, 8, 8));
        formsPanel.add(createUnitPanel());
        formsPanel.add(createIncidentPanel());

        JPanel mainPanel = new JPanel(new GridLayout(1, 2, 8, 8));
        mainPanel.add(formsPanel);
        mainPanel.add(createOperationsPanel());

        JScrollPane outputScroll = new JScrollPane(outputArea);

        statusPanel = new StatusPanel();

        JPanel bottomPanel = new JPanel(new BorderLayout());
        responseStatusLabel = new JLabel("Response simulations: none running");
        JPanel titlePanel = new JPanel(new GridLayout(2, 1));
        titlePanel.add(new JLabel("Results and System Information"));
        titlePanel.add(responseStatusLabel);
        bottomPanel.add(titlePanel, BorderLayout.NORTH);
        bottomPanel.add(outputScroll, BorderLayout.CENTER);
        bottomPanel.add(statusPanel, BorderLayout.SOUTH);

        getContentPane().setLayout(new BorderLayout(8, 8));

        getContentPane().add(new JLabel("Emergency Response Control Centre"), BorderLayout.NORTH);

        getContentPane().add(mainPanel, BorderLayout.CENTER);
        getContentPane().add(bottomPanel, BorderLayout.SOUTH);

        setJMenuBar(createMenuBar());
    }

    private JPanel createUnitPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.add(new JLabel("Add Response Unit"), BorderLayout.NORTH);
        JPanel form = new JPanel(new GridLayout(0, 2, 5, 5));
        unitType = new JComboBox<String>(new String[] {
                "Ambulance",
                "Fire Engine",
                "Repair Van",
                "Search Drone",
                "Flood Rescue Boat"
        });
        unitId = new JTextField();
        unitName = new JTextField();
        unitSpeed = new JTextField("60");
        trafficFactor = new JTextField("1.0");

        addRow(form, "Unit type", unitType);
        addRow(form, "Unit ID", unitId);
        addRow(form, "Unit name", unitName);
        addRow(form, "Maximum speed (km/h)", unitSpeed);
        addRow(form, "Traffic factor (ground units)", trafficFactor);

        addUnitButton = new JButton("Register Unit");
        clearUnitButton = new JButton("Clear Form");

        addRow(form, addUnitButton, clearUnitButton);

        panel.add(new JScrollPane(form), BorderLayout.CENTER);

        return panel;
    }

    private JPanel createIncidentPanel() {

        JPanel panel = new JPanel(new BorderLayout());

        panel.add(new JLabel("Report Incident"), BorderLayout.NORTH);

        incidentForm = new JPanel(new GridLayout(0, 2, 5, 5));

        incidentType = new JComboBox<String>(new String[] {
                "Medical",
                "Fire",
                "Infrastructure",
                "Search",
                "Flood"
        });

        incidentId = new JTextField();
        incidentDescription = new JTextField();
        incidentDistance = new JTextField("5");

        severitySlider = new JSlider(1, 5, 3);
        severitySlider.setMajorTickSpacing(1);
        severitySlider.setPaintTicks(true);
        severitySlider.setPaintLabels(true);

        severityLabel = new JLabel("Severity: 3");

        detailOneLabel = new JLabel("Patient count");
        detailTwoLabel = new JLabel("Critical patients");

        detailOne = new JTextField("1");
        detailTwo = new JTextField("0");

        incidentFlag = new JCheckBox("Hazardous material present");

        addRow(incidentForm, "Incident type", incidentType);
        addRow(incidentForm, "Incident ID", incidentId);
        addRow(incidentForm, "Description", incidentDescription);
        addRow(incidentForm, "Distance from base (km)", incidentDistance);
        addRow(incidentForm, severityLabel, severitySlider);
        addRow(incidentForm, detailOneLabel, detailOne);
        addRow(incidentForm, detailTwoLabel, detailTwo);
        addRow(incidentForm, new JLabel(""), incidentFlag);

        addIncidentButton = new JButton("Report Incident");
        clearIncidentButton = new JButton("Clear Form");

        addRow(incidentForm, addIncidentButton, clearIncidentButton);

        panel.add(new JScrollPane(incidentForm), BorderLayout.CENTER);

        return panel;
    }

    private JPanel createOperationsPanel() {

        JPanel panel = new JPanel(new BorderLayout());

        panel.add(new JLabel("View and Manage System"), BorderLayout.NORTH);

        JPanel contents = new JPanel(new GridLayout(0, 1, 6, 6));

        JPanel dispatchPanel = new JPanel(new GridLayout(0, 2, 5, 5));

        dispatchPanel.add(new JLabel("Incident ID"));

        operationIncidentId = new JTextField();
        dispatchPanel.add(operationIncidentId);

        previewButton = new JButton("Preview Dispatch");
        dispatchButton = new JButton("Dispatch Incident");
        resolveButton = new JButton("Resolve Incident");
        startResponseButton = new JButton("Start Response");

        dispatchPanel.add(previewButton);
        dispatchPanel.add(dispatchButton);
        dispatchPanel.add(resolveButton);
        dispatchPanel.add(startResponseButton);

        JPanel viewPanel = new JPanel(new GridLayout(0, 2, 5, 5));

        allUnitsButton = new JButton("All Response Units");
        allIncidentsButton = new JButton("All Incidents");
        availableButton = new JButton("Available Units");
        statusButton = new JButton("Incidents by Status");
        reportButton = new JButton("System Report");
        refreshButton = new JButton("Refresh All");

        viewPanel.add(allUnitsButton);
        viewPanel.add(allIncidentsButton);
        viewPanel.add(availableButton);
        viewPanel.add(reportButton);
        viewPanel.add(statusButton);
        viewPanel.add(refreshButton);

        openButton = new JRadioButton("OPEN", true);
        assignedButton = new JRadioButton("ASSIGNED");
        resolvedButton = new JRadioButton("RESOLVED");

        javax.swing.ButtonGroup statusGroup = new javax.swing.ButtonGroup();

        statusGroup.add(openButton);
        statusGroup.add(assignedButton);
        statusGroup.add(resolvedButton);

        JPanel statusChoices = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT));

        statusChoices.add(openButton);
        statusChoices.add(assignedButton);
        statusChoices.add(resolvedButton);

        viewPanel.add(new JLabel("Incident status"));
        viewPanel.add(statusChoices);

        contents.add(dispatchPanel);
        contents.add(viewPanel);

        panel.add(new JScrollPane(contents), BorderLayout.CENTER);

        return panel;
    }

    private JMenuBar createMenuBar() {

        JMenuBar menuBar = new JMenuBar();
        JMenu fileMenu = new JMenu("File");

        saveItem = new JMenuItem("Save");
        loadItem = new JMenuItem("Load");
        exitItem = new JMenuItem("Exit");

        fileMenu.add(saveItem);
        fileMenu.add(loadItem);
        fileMenu.addSeparator();
        fileMenu.add(exitItem);

        menuBar.add(fileMenu);

        return menuBar;
    }

    private void addRow(JPanel panel, String label, Component component) {
        panel.add(new JLabel(label));
        panel.add(component);
    }

    private void addRow(JPanel panel, Component left, Component right) {
        panel.add(left);
        panel.add(right);
    }

    public void showOutput(String text) {
        outputArea.setText(text);
        outputArea.setCaretPosition(0);
    }

    public void setResponseStatus(String text) {
        responseStatusLabel.setText(text);
    }

    public void updateStatus(int available, int busy, int open) {
        statusPanel.setValues(available, busy, open);
        statusPanel.repaint();
    }

    public String askForPrefix(String message, String defaultValue) {
        return JOptionPane.showInputDialog(this, message, defaultValue);
    }
}