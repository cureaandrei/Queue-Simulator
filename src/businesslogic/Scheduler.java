package businesslogic;

import model.Server;
import model.Task;
import java.util.ArrayList;
import java.util.List;

public class Scheduler {
    private List<Server> servers;
    private Strategy strategy;

    public Scheduler(int maxServers) {
        servers = new ArrayList<>();
        for (int i = 0; i < maxServers; i++) {
            Server s = new Server();
            servers.add(s);
            Thread t = new Thread(s);
            t.start();
        }
    }

    public void changeStrategy(SelectionPolicy policy) {
        switch (policy) {
            case SHORTEST_TIME:
                this.strategy = new TimeStrategy();
                break;
            case SHORTEST_QUEUE:
                this.strategy = new ShortestQueueStrategy();
                break;
        }
    }

    public void dispatchTask(Task task) {
        if (strategy != null) {
            strategy.addTask(servers, task);
        }
    }

    public List<Server> getServers() {
        return servers;
    }

    public void stopAllServers() {
        for (Server s : servers) {
            s.stopServer();
        }
    }
}
