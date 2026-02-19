package businesslogic;

import log.LogWriter;
import model.Server;
import model.Task;

import javax.swing.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class SimulationManager implements Runnable {
    private int maxServers;
    private int numberOfTasks;
    private int maxSimulationTime;

    private int minArrivalTime;
    private int maxArrivalTime;

    private int minServiceTime;
    private int maxServiceTime;

    private SelectionPolicy selectionPolicy;
    private Scheduler scheduler;
    private List<Task> generatedTasks;

    private JTextArea guiLogArea;

    private double sumInitialServiceTime = 0;
    private int dispatchedTasksCount = 0;

    private static double globalWaitingTime = 0;
    public static synchronized void addWaitingTime(double wt) {
        globalWaitingTime += wt;
    }

    private int peakHour = 0;
    private int maxLoad = 0;

    public static volatile int currentSimTime = 0;

    public SimulationManager(int maxServers, int numberOfTasks, int maxSimulationTime,
                             int minArrivalTime, int maxArrivalTime,
                             int minServiceTime, int maxServiceTime,
                             SelectionPolicy policy, JTextArea guiLogArea) {
        this.maxServers = maxServers;
        this.numberOfTasks = numberOfTasks;
        this.maxSimulationTime = maxSimulationTime;
        this.minArrivalTime = minArrivalTime;
        this.maxArrivalTime = maxArrivalTime;
        this.minServiceTime = minServiceTime;
        this.maxServiceTime = maxServiceTime;
        this.selectionPolicy = policy;
        this.guiLogArea = guiLogArea;

        scheduler = new Scheduler(maxServers);
        scheduler.changeStrategy(selectionPolicy);

        generatedTasks = generateRandomTasks(numberOfTasks);
        generatedTasks.sort((t1, t2) -> Integer.compare(t1.getArrivalTime(), t2.getArrivalTime()));
    }

    private List<Task> generateRandomTasks(int numberOfTasks) {
        List<Task> tasks = new ArrayList<>();
        Random rand = new Random();
        for (int i = 1; i <= numberOfTasks; i++) {
            int arrival = rand.nextInt(maxArrivalTime - minArrivalTime + 1) + minArrivalTime;
            int service = rand.nextInt(maxServiceTime - minServiceTime + 1) + minServiceTime;
            sumInitialServiceTime += service;
            tasks.add(new Task(i, arrival, service));
        }
        return tasks;
    }

    private void log(String message) {
        System.out.println(message);
        LogWriter.log(message);
        if (guiLogArea != null) {
            SwingUtilities.invokeLater(() -> guiLogArea.append(message + "\n"));
        }
    }

    private boolean allQueuesEmpty() {
        for (Server s : scheduler.getServers()) {
            if (s.getTaskCount() > 0) {
                return false;
            }
        }
        return true;
    }

    @Override
    public void run() {
        LogWriter.initializeFromUserChoice(null);
        log("Begin:");
        int currentTime = 0;
        while (currentTime <= maxSimulationTime) {
            currentSimTime = currentTime;

            List<Task> toDispatch = new ArrayList<>();
            for (Task t : generatedTasks) {
                if (t.getArrivalTime() == currentTime) {
                    toDispatch.add(t);
                }
            }
            generatedTasks.removeAll(toDispatch);
            for (Task t : toDispatch) {
                scheduler.dispatchTask(t);
                dispatchedTasksCount++;
            }

            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                e.printStackTrace();
                break;
            }

            int totalLoad = 0;
            for (Server s : scheduler.getServers()) {
                totalLoad += s.getTaskCount();
            }
            if (totalLoad > maxLoad) {
                maxLoad = totalLoad;
                peakHour = currentTime;
            }

            StringBuilder logBuilder = new StringBuilder();
            logBuilder.append("Time ").append(currentTime).append("\n");

            if (generatedTasks.isEmpty()) {
                logBuilder.append("Waiting clients: none\n");
            } else {
                logBuilder.append("Waiting clients: ");
                for (Task t : generatedTasks) {
                    logBuilder.append(t.toString()).append("; ");
                }
                logBuilder.append("\n");
            }

            int i = 1;
            for (Server s : scheduler.getServers()) {
                logBuilder.append("Queue ").append(i).append(": ")
                        .append(s.getTasksAsString()).append("\n");
                i++;
            }
            log(logBuilder.toString());

            if (generatedTasks.isEmpty() && allQueuesEmpty()) {
                log("Tasks have finished with the final time " + currentTime);
                break;
            }
            currentTime++;
        }
        scheduler.stopAllServers();
        log("Simulation has ended with the final time " + Math.min(currentTime, maxSimulationTime));


        double avgServiceTime = (numberOfTasks > 0) ? (sumInitialServiceTime / numberOfTasks) : 0;
        double avgWaitingTime = (dispatchedTasksCount > 0) ? (globalWaitingTime / dispatchedTasksCount) : 0;

        StringBuilder results = new StringBuilder();
        results.append("Results:\n")
                .append("Average service time: ").append(String.format("%.2f", avgServiceTime)).append("\n")
                .append("Average waiting time: ").append(String.format("%.2f", avgWaitingTime)).append("\n")
                .append("Peak hour: ").append(peakHour)
                .append(" (with ").append(maxLoad).append(" clients in queues)\n");

        log(results.toString());
        LogWriter.close();
    }
}
