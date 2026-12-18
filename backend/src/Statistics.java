import java.util.concurrent.atomic.AtomicInteger;

public class Statistics {

    private static AtomicInteger totalRequests = new AtomicInteger(0);

    private static AtomicInteger[] serverRequests = {
        new AtomicInteger(0),
        new AtomicInteger(0),
        new AtomicInteger(0)
    };

    public static void recordRequest(int serverIndex) {

        totalRequests.incrementAndGet();

        serverRequests[serverIndex].incrementAndGet();
    }

    public static int getTotalRequests() {

        return totalRequests.get();
    }

    public static int getServerRequests(int serverIndex) {

        return serverRequests[serverIndex].get();
    }
}