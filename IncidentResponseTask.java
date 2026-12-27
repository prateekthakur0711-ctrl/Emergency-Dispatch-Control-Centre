import javax.swing.SwingUtilities;
public class IncidentResponseTask implements Runnable {
    private final DispatchManager manager;
    private final AppController controller;
    private final String incidentId;
    private final int delayMillis;

    public IncidentResponseTask(DispatchManager manager, AppController controller, String incidentId, int delayMillis) {
        this.manager = manager;
        this.controller = controller;
        this.incidentId = incidentId;
        this.delayMillis = delayMillis;
    }

    public static int delayFor(Incident incident) {
        return 3000 + 500 * incident.getSeverity();
    }

    @Override
    public void run() {
        String message;
        try {
            SwingUtilities.invokeLater(() -> controller.onResponseStarted(incidentId));
            Thread.sleep(delayMillis);
            synchronized (manager) {
                manager.resolveIncident(incidentId);
            }
            message = "Incident " + incidentId + " resolved.";
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            message = "Response simulation for " + incidentId + " was interrupted. The incident remains ASSIGNED.";
        } catch (InvalidOperationException e) {
            message = "Incident " + incidentId + " could not be resolved: " + e.getMessage();
        } catch (RuntimeException e) {
            message = "Response simulation for " + incidentId + " failed: " + e;
        }
        final String finalMessage = message;
        SwingUtilities.invokeLater(() -> controller.onResponseFinished(incidentId, finalMessage));
    }
}