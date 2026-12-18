
import java.net.HttpURLConnection;
import java.net.URL;

public class HealthMonitor {

    static String[] servers = {
        "http://localhost:8091",
        "http://localhost:8092",
        "http://localhost:8093"
    };

    public static boolean isServerAlive(String server) {

        try {
            URL url = new URL(server);

            HttpURLConnection connection =
                (HttpURLConnection) url.openConnection();

            connection.setRequestMethod("GET");
            connection.setConnectTimeout(2000);
            connection.setReadTimeout(2000);

            int responseCode = connection.getResponseCode();

            connection.disconnect();

            return responseCode == 200;

        } catch (Exception e) {

            return false;
        }
    }

    public static void checkServers() {

        for (String server : servers) {

            boolean status = isServerAlive(server);

            if (status) {
                System.out.println(server + " : ONLINE");
            } else {
                System.out.println(server + " : OFFLINE");
            }
        }
    }

    public static void main(String[] args) {

        while (true) {

            System.out.println("\n--- Server Health Status ---");

            checkServers();

            try {
                Thread.sleep(5000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }
}
