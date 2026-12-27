Name: Prateek Thakur
Roll Number: 2025391

2. COMPILATION COMMAND
Class files are placed in a separate bin folder:
    mkdir bin
    javac -d bin *.java
(If bin already exists, skip the mkdir.)

3. EXECUTION COMMAND
    java -cp bin Main

4. PACKAGE / WORKING DIRECTORY
No packages are used. Compile and run from the EmergencyDispatch directory (the one containing the
.java files and the sample_*.csv files), not from inside bin. Save/Load use paths relative to this
directory.

5. CLASS IMPLEMENTING Runnable
IncidentResponseTask (IncidentResponseTask.java). It holds the DispatchManager, the AppController, the
incident ID and the delay in milliseconds. It does not choose a unit and does not copy resolveIncident().

6. WHAT HAPPENS INSIDE run()
    1. SwingUtilities.invokeLater(...) shows "Incident X is being handled..." in the status label.
    2. Thread.sleep(delay) simulates the handling time (background thread only).
    3. synchronized (manager) { manager.resolveIncident(id); } calls the existing model logic: the incident
       becomes RESOLVED, the unit becomes available, its assigned incident is cleared, its completed
       count increases and its resources are updated.
    4. SwingUtilities.invokeLater(...) refreshes the GUI with the result message. This happens after
       success, after an interrupt and after an error.

7. HOW A RESPONSE SIMULATION IS STARTED
The user enters an incident ID, clicks Dispatch Incident (incident becomes ASSIGNED, unit unavailable),
then clicks Start Response. AppController.startResponse() checks that the incident exists, is ASSIGNED and
has no running simulation (OPEN or RESOLVED incidents are rejected). It then runs:
    Runnable task = new IncidentResponseTask(...);
    Thread thread = new Thread(task, "response-<id>");
    thread.start();
run() is never called directly. Dispatch (dispatchBestUnit) is separate and unchanged; the thread only
represents what happens after a successful dispatch.

8. SIMULATED DELAY RULE
3000 ms + 500 ms x incident severity (3.5 s for severity 1 up to 5.5 s for severity 5).
Computed in IncidentResponseTask.delayFor(incident).

9. SYNCHRONIZATION: WHERE AND WHY
The DispatchManager object is the lock. Short synchronized (manager) blocks surround every access to the
model's shared state: addUnit, addIncident, dispatchBestUnit, resolveIncident (called from both the Swing
thread and the background threads), save/load, and the display/report/status reads in AppController.
resolveIncident changes several related things together (incident status, unit availability, assigned
incident ID, completed count, resources). The lock makes this one step for other threads, so no thread can
see a half-updated state, and the HashMaps are never read while another thread changes them.
Not every method is synchronized, only these short blocks. Thread.sleep() is outside the lock, so two
simulations never block each other and the Swing thread is never blocked for the whole delay.

10. PREVENTING DUPLICATE SIMULATIONS
AppController keeps a TreeSet<String> (activeResponses) of incident IDs with a running simulation.
startResponse() rejects an ID already in the set. The ID is added before the thread starts and removed in
onResponseFinished(), which always runs when the task ends (success, interrupt or error). The set is only
used on the Swing thread. The manual Resolve Incident button is also refused for a running incident.

11. HOW THE BACKGROUND THREAD REFRESHES THE SWING GUI
The background thread never touches Swing components. It calls SwingUtilities.invokeLater(...), which runs
AppController.onResponseStarted and onResponseFinished on the Event Dispatch Thread. These update the
response-status label, the results text area and the status bars (StatusPanel repaint).

12. InterruptedException
It is caught in run() and the interrupt flag is restored with Thread.currentThread().interrupt(). The
sleep happens before resolveIncident, so the model is unchanged: the incident stays ASSIGNED and the unit
stays busy. The GUI shows "Response simulation for X was interrupted. The incident remains ASSIGNED." and
the simulation can be started again. If resolveIncident throws an exception, the error is shown as a
message and the application keeps running.

13. SAVE/LOAD POLICY WHILE THREADS ARE ACTIVE
File > Save and File > Load are refused with a message while any response simulation is running. They work
again once all simulations have finished.

14. REPRODUCING THE TWO-CONCURRENT-RESPONSE TEST
    1. Register Ambulance U01 and Fire Engine U02 (Add Response Unit form).
       Report Medical incident I01 and Fire incident I02 (Report Incident form, default values are fine).
    2. Enter I01 in the Incident ID box and click Dispatch Incident. Do the same for I02.
       I01 -> U01 and I02 -> U02 are ASSIGNED; both units are unavailable.
    3. Enter I01 and click Start Response; within a few seconds enter I02 and click Start Response.
       The status label shows both IDs as running.
    4. While they run, click All Response Units, All Incidents or System Report. The GUI stays responsive.
    5. After a few seconds both incidents show RESOLVED, U01 and U02 are available again with one
       completed incident each, and the text area and status bars show the updated state.