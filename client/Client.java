import java.io.*;
import java.net.*;
import java.util.ArrayList;

public class Client
{
	private Socket socket = null;
	private PrintWriter socketOutput = null;
	private BufferedReader socketInput = null;

	public void sendCommand(String[] args) {
		try {
			// Try and create a socket and chain the reading and writing streams
			socket = new Socket("localhost", 9999);
			socketOutput = new PrintWriter(socket.getOutputStream(), true);
			socketInput = new BufferedReader(new InputStreamReader(socket.getInputStream()));
		}
		catch (UnknownHostException e) {
			System.err.println("Don't know about host.\n");
			System.exit(1);
		}
		catch (IOException e) {
			System.err.println("Couldn't get I/O for the connection to host.");
			System.exit(1);
		}


		// Check if no arguments
		if (args.length < 1) {
			System.err.println("No arguments\n");
			System.exit(1);
		}

		// Put arguments into a string, separated by spaces
		String argsString = "";
		for (String arg : args) {
			argsString += arg + " ";
		}

		if (args[0].equals("put")) {
			// Check if put command has valid number of arguments
			if (args.length < 2) {
				System.err.println("Too few arguments. Usage: java Client put fileName");
				System.exit(1);
			}

			if (args.length > 2) {
				System.err.println("Too many arguments. Usage: java Client put fileName");
				System.exit(1);
			}

			// Read file and store data in array
			ArrayList<String> fileData = new ArrayList<String>();
			try (BufferedReader br = new BufferedReader(new FileReader(args[1]))) {
				String line;
				while ((line = br.readLine()) != null) {
					fileData.add(line);
				}
			} catch (IOException e) {
				System.err.println("Cannot open local file '" + args[1] + "' for reading.");
				System.exit(1);
			}
			// Get number of lines in file
			int numFileLines = fileData.size();

			// Add number of lines and file data to argsString
			argsString += numFileLines + "\n";
			for (String line : fileData) {
				argsString += line + "\n";
			}
		} else if (args[0].equals("list")) {
			// Check if too many arguments
			if (args.length > 1) {
				System.err.println("Too many arguments. Usage: java Client list");
				System.exit(1);
			}
		} else {
			// Invalid command
			System.err.println("Invalid command. Usage: java Client list or java Client put fileName");
			System.exit(1);
		}

		String fromServer;
		String fromUser;
		// Try to send the string to the server
		try {
			fromUser = argsString;
			socketOutput.println(fromUser);

			// Read the response from the server
			while ((fromServer = socketInput.readLine()) != null) {
				System.out.println(fromServer);
			}

			// Close the streams and the socket
			socketOutput.close();
			socketInput.close();
			socket.close();
		} catch (IOException e) {
			System.err.println("I/O exception during execution");
		}


	}


	public static void main( String[] args ) {
		Client client = new Client();
		client.sendCommand(args);
	}
}

