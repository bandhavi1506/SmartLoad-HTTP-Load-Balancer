
import com.sun.net.httpserver.HttpServer;
import java.net.InetSocketAddress;
import java.io.OutputStream;

public class BackendServer {

    public static void main(String[] args) throws Exception {

        int port = Integer.parseInt(args[0]);
        String serverName = args[1];

        HttpServer server = HttpServer.create(
            new InetSocketAddress(port), 0
        );

        server.createContext("/",
            exchange -> {

                String response = "Hello from " + serverName;

                exchange.sendResponseHeaders(200, response.length());

                OutputStream os = exchange.getResponseBody();
                os.write(response.getBytes());
                os.close();
            }
        );

        server.start();

        System.out.println(serverName + " running on port " + port);
    }
}
