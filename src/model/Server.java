package model;

import businesslogic.SimulationManager;
import java.util.ArrayList;
import java.util.List;

public class Server implements Runnable {
    private final List<Task> tasks;
    private int waitingPeriod;
    private boolean running;

    public Server() {
        tasks = new ArrayList<>();
        waitingPeriod = 0;
        running = true;
    }

    public synchronized void addTask(Task task) {
        tasks.add(task);
        waitingPeriod += task.getServiceTime();
        notify();
    }

    public synchronized int getTaskCount() {
        return tasks.size();
    }

    public synchronized int getWaitingPeriod() {
        return waitingPeriod;
    }

    public synchronized String getTasksAsString() {
        if (tasks.isEmpty()) {
            return "closed";
        }
        StringBuilder sb = new StringBuilder();
        for (Task t : tasks) {
            sb.append(t.toString()).append("; ");
        }
        return sb.toString();
    }

    public synchronized void stopServer() {
        running = false;
        notify();
    }

    @Override
    public void run() {
        while (running) {
            Task currentTask;
            synchronized (this) {
                while (tasks.isEmpty() && running) {
                    try {
                        wait();
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        return;
                    }
                }
                if (!running) break;
                currentTask = tasks.get(0);
            }
            if (currentTask != null) {
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
                synchronized (this) {
                    int remaining = currentTask.getServiceTime();
                    if (remaining > 0) {
                        currentTask.setServiceTime(remaining - 1);
                        waitingPeriod--;
                    }
                    if (currentTask.getServiceTime() == 0) {
                        int finishTime = SimulationManager.currentSimTime;
                        currentTask.setFinishTime(finishTime);
                        SimulationManager.addWaitingTime(finishTime - currentTask.getArrivalTime());
                        tasks.remove(0);
                    }
                }
            }
        }
    }
}
