
public class RoundRobin {

    private int currentIndex = 0;

    public synchronized int getNextServer(int totalServers) {

        int selectedServer = currentIndex;

        currentIndex = (currentIndex + 1) % totalServers;

        return selectedServer;
    }
}
