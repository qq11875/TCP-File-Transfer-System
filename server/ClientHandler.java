import java.io.*;
import java.net.*;
import java.util.*;
public class ClientHandler extends Thread {
    private Socket clientSocket = null;

    public ClientHandler(Socket clientSocket) {
        super("ClientHandler");
        this.clientSocket = clientSocket;
    }

    public void run() {
        try {
            // Input and output streams to/from the client.
            PrintWriter out = new PrintWriter(clientSocket.getOutputStream(), true);
            BufferedReader in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));

            InetAddress clientIp = clientSocket.getInetAddress();
            String inputLine, outputLine;
            SeverProtocol protocol = new SeverProtocol();

            // Reading from the client and processing the input.
            if ((inputLine = in.readLine()) != null) {
                outputLine = protocol.processInput(inputLine, clientIp, in);
                out.println(outputLine);
            }

            // Closing the streams and the socket.
            out.close();
            in.close();
            clientSocket.close();
        } catch (IOException e) {
            System.err.println("I/O Exception during client handling");
        }
    }


}
