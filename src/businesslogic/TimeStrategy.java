package businesslogic;

import model.Server;
import model.Task;
import java.util.List;

public class TimeStrategy implements Strategy {

    @Override
    public void addTask(List<Server> servers, Task task) {
        if (servers == null || servers.isEmpty()) return;
        Server bestServer = servers.get(0);
        for (Server s : servers) {
            if (s.getWaitingPeriod() < bestServer.getWaitingPeriod()) {
                bestServer = s;
            }
        }
        bestServer.addTask(task);
    }
}
