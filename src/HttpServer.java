import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Date;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicLong;

public class HttpServer {
    private final ExecutorService threadPool;
    private final String WEB_ROOT = "./webroot";


    private final AtomicLong requestCounter = new AtomicLong(0);
    private final long startTime = System.currentTimeMillis();

    public HttpServer(int poolSize) {
        this.threadPool = Executors.newFixedThreadPool(poolSize);
    }

    public void handleHTTPRequest(Socket clientSocket) {

        long requestId = requestCounter.incrementAndGet();

        try (BufferedReader in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
             PrintWriter out = new PrintWriter(clientSocket.getOutputStream());
             BufferedOutputStream dataOut = new BufferedOutputStream(clientSocket.getOutputStream())) {


            String input = in.readLine();
            if (input == null || input.isEmpty()) return;


            System.out.println("Request #" + requestId + ": " + input);

            // Parse HTTP request: GET /path HTTP/1.1
            String[] tokens = input.split(" ");
            if (tokens.length < 2) return;

            String method = tokens[0].toUpperCase();
            String fileRequested = tokens[1].toLowerCase();


            if (fileRequested.startsWith("/api/")) {
                handleAPIRequest(fileRequested, method, out);
                System.out.println("API request #" + requestId + " handled: " + fileRequested);
                return;
            }


            if (fileRequested.endsWith("/")) {
                fileRequested += "index.html";
            }


            fileRequested = fileRequested.replaceAll("\\.\\.+", "");

            File file = new File(WEB_ROOT, fileRequested.substring(1)); // remove leading /

            if (method.equals("GET")) {
                if (file.exists() && !file.isDirectory()) {
                    // File exists - send it
                    int fileLength = (int) file.length();
                    String contentType = getContentType(fileRequested);

                    // Send HTTP headers
                    out.println("HTTP/1.1 200 OK");
                    out.println("Server: Java HTTP Server 1.0");
                    out.println("Date: " + new Date());
                    out.println("Content-type: " + contentType);
                    out.println("Content-length: " + fileLength);
                    out.println();
                    out.flush();


                    byte[] fileData = readFileData(file, fileLength);
                    dataOut.write(fileData, 0, fileLength);
                    dataOut.flush();

                    System.out.println("File " + fileRequested + " sent to " + clientSocket.getInetAddress());

                } else {
                    // 404 Not Found
                    String notFoundContent = "<!DOCTYPE html>\n" +
                            "<html><head><title>404 Not Found</title></head>\n" +
                            "<body style='font-family: Arial, sans-serif; text-align: center; padding: 50px;'>\n" +
                            "<h1>404 - File Not Found</h1>\n" +
                            "<p>The file <strong>" + fileRequested + "</strong> was not found on this server.</p>\n" +
                            "<p><a href='/'>Go to Home Page</a></p>\n" +
                            "</body></html>";

                    out.println("HTTP/1.1 404 File Not Found");
                    out.println("Server: Java HTTP Server 1.0");
                    out.println("Date: " + new Date());
                    out.println("Content-type: text/html");
                    out.println("Content-length: " + notFoundContent.length());
                    out.println();
                    out.println(notFoundContent);
                    out.flush();

                    System.out.println("404 sent for: " + fileRequested);
                }
            } else {
                // Method not supported
                String methodNotSupported = "<!DOCTYPE html>\n" +
                        "<html><head><title>Not Implemented</title></head>\n" +
                        "<body><h1>501 - Not Implemented</h1>\n" +
                        "<p>Method " + method + " is not supported by this server.</p>\n" +
                        "</body></html>";

                out.println("HTTP/1.1 501 Not Implemented");
                out.println("Server: Java HTTP Server 1.0");
                out.println("Date: " + new Date());
                out.println("Content-type: text/html");
                out.println("Content-length: " + methodNotSupported.length());
                out.println();
                out.println(methodNotSupported);
                out.flush();
            }

        } catch (IOException ex) {
            System.err.println("Error handling request #" + requestId + ": " + ex.getMessage());
        } finally {
            try {
                clientSocket.close();
            } catch (IOException e) {
                System.err.println("Error closing connection: " + e.getMessage());
            }
        }
    }

    private void handleAPIRequest(String path, String method, PrintWriter out) throws IOException {
        String jsonResponse = "";
        String status = "200 OK";

        switch (path) {
            case "/api/stats":
                jsonResponse = getServerStats();
                break;
            case "/api/time":
                jsonResponse = getCurrentTime();
                break;
            case "/api/echo":
                jsonResponse = "{\"message\": \"Hello from API!\", \"method\": \"" + method + "\", \"timestamp\": \"" + new Date() + "\"}";
                break;
            case "/api/health":
                jsonResponse = "{\"status\": \"healthy\", \"uptime\": \"" + getUptimeSeconds() + " seconds\"}";
                break;
            default:
                jsonResponse = "{\"error\": \"API endpoint not found\", \"path\": \"" + path + "\", \"availableEndpoints\": [\"/api/stats\", \"/api/time\", \"/api/echo\", \"/api/health\"]}";
                status = "404 Not Found";
        }

        out.println("HTTP/1.1 " + status);
        out.println("Server: Java HTTP Server 1.0");
        out.println("Date: " + new Date());
        out.println("Content-Type: application/json");
        out.println("Access-Control-Allow-Origin: *"); // Allow CORS for JavaScript
        out.println("Content-Length: " + jsonResponse.length());
        out.println(); // blank line
        out.println(jsonResponse);
        out.flush();
    }

    private String getServerStats() {
        long uptimeSeconds = getUptimeSeconds();
        int activeThreads = Thread.activeCount();
        Runtime runtime = Runtime.getRuntime();
        long totalMemory = runtime.totalMemory();
        long freeMemory = runtime.freeMemory();
        long usedMemory = totalMemory - freeMemory;

        return String.format(
                "{" +
                        "\"requests\": %d, " +
                        "\"uptime\": \"%d seconds\", " +
                        "\"activeThreads\": %d, " +
                        "\"startTime\": \"%s\", " +
                        "\"currentTime\": \"%s\", " +
                        "\"memoryUsed\": \"%d KB\", " +
                        "\"memoryTotal\": \"%d KB\"" +
                        "}",
                requestCounter.get(),
                uptimeSeconds,
                activeThreads,
                new Date(startTime),
                new Date(),
                usedMemory / 1024,
                totalMemory / 1024
        );
    }

    private String getCurrentTime() {
        Date now = new Date();
        return String.format(
                "{\"currentTime\": \"%s\", \"timestamp\": %d, \"timezone\": \"" + System.getProperty("user.timezone") + "\"}",
                now.toString(),
                now.getTime()
        );
    }


    private long getUptimeSeconds() {
        return (System.currentTimeMillis() - startTime) / 1000;
    }

    private byte[] readFileData(File file, int fileLength) throws IOException {
        FileInputStream fileIn = null;
        byte[] fileData = new byte[fileLength];

        try {
            fileIn = new FileInputStream(file);
            fileIn.read(fileData);
        } finally {
            if (fileIn != null)
                fileIn.close();
        }

        return fileData;
    }

    private String getContentType(String fileRequested) {
        if (fileRequested.endsWith(".html") || fileRequested.endsWith(".htm"))
            return "text/html";
        else if (fileRequested.endsWith(".css"))
            return "text/css";
        else if (fileRequested.endsWith(".js"))
            return "text/javascript";
        else if (fileRequested.endsWith(".png"))
            return "image/png";
        else if (fileRequested.endsWith(".jpg") || fileRequested.endsWith(".jpeg"))
            return "image/jpeg";
        else if (fileRequested.endsWith(".gif"))
            return "image/gif";
        else if (fileRequested.endsWith(".ico"))
            return "image/x-icon";
        else if (fileRequested.endsWith(".json"))  // NEW: Added JSON support
            return "application/json";
        else
            return "text/plain";
    }

    public void shutdown() {
        threadPool.shutdown();
    }

    public static void main(String[] args) {
        int port = 8080;
        int poolSize = 20;
        HttpServer server = new HttpServer(poolSize);

        try {

            ServerSocket serverSocket = new ServerSocket(port);
            System.out.println("=================================");
            System.out.println("HTTP Server started successfully!");
            System.out.println("Server running on port: " + port);
            System.out.println("Thread pool size: " + poolSize);
            System.out.println("Web root directory: ./webroot");
            System.out.println("=================================");
            System.out.println("Web Interface:");
            System.out.println("  http://localhost:" + port);
            System.out.println("API Endpoints:");
            System.out.println("  http://localhost:" + port + "/api/stats");
            System.out.println("  http://localhost:" + port + "/api/time");
            System.out.println("  http://localhost:" + port + "/api/echo");
            System.out.println("  http://localhost:" + port + "/api/health");
            System.out.println("=================================");
            System.out.println("Server is ready to accept connections...\n");

            while (true) {
                Socket clientSocket = serverSocket.accept();

                // Use thread pool to handle HTTP requests
                server.threadPool.execute(() -> server.handleHTTPRequest(clientSocket));
            }

        } catch (IOException ex) {
            System.err.println("Server error: " + ex.getMessage());
            ex.printStackTrace();
        } finally {
            server.shutdown();
        }
    }
}