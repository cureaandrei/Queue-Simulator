package model;

public class Task {
    private int id;
    private int arrivalTime;
    private int serviceTime;
    private final int initialServiceTime;
    private int finishTime = -1;

    public Task(int id, int arrivalTime, int serviceTime) {
        this.id = id;
        this.arrivalTime = arrivalTime;
        this.serviceTime = serviceTime;
        this.initialServiceTime = serviceTime;
    }

    public int getArrivalTime() { return arrivalTime; }
    public int getServiceTime() { return serviceTime; }
    public void setServiceTime(int serviceTime) { this.serviceTime = serviceTime; }
    public void setFinishTime(int finishTime) { this.finishTime = finishTime; }
    @Override
    public String toString() {
        return "(" + id + "," + arrivalTime + "," + serviceTime + ")";
    }
}
