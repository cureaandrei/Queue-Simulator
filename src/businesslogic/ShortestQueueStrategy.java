package businesslogic;

import model.Server;
import model.Task;
import java.util.List;

public class ShortestQueueStrategy implements Strategy {

    @Override
    public void addTask(List<Server> servers, Task task) {
        if (servers == null || servers.isEmpty()) return;
        Server bestServer = servers.get(0);
        for (Server s : servers) {
            if (s.getTaskCount() < bestServer.getTaskCount()) {
                bestServer = s;
            }
        }
        bestServer.addTask(task);
    }
}
