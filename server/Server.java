import java.io.*;
import java.net.*;
import java.util.concurrent.*;

public class Server {
	public static void main( String[] args ) throws IOException {

		ServerSocket serverSocket = null;
		ExecutorService service = null;

		// Try to open up the listening port
		try {
			serverSocket = new ServerSocket(9999);
		} catch (IOException e) {
			System.err.println("Could not listen on port: 9999.");
			System.exit(-1);
		}

		// Initialize the executor
		service = Executors.newFixedThreadPool(20);

		// For each new client, submit a new handler to the thread pool.
		while (true) {
			Socket clientSocket = serverSocket.accept();
			service.submit(new ClientHandler(clientSocket));
		}
	}
}