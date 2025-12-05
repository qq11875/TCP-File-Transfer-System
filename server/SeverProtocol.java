import java.io.*;
import java.net.*;
import java.util.ArrayList;

public class SeverProtocol {

    // Process the input from the client
    public String processInput(String input, InetAddress clientIp, BufferedReader in) {
        String output = null;
        String[] inputArray = input.split(" ");

        // Check the first word of the input
        if (inputArray[0].equals("list")) {
            output = listFiles(clientIp);
        } else if (inputArray[0].equals("put")) {
            output = putFile(clientIp, input, in);
        } else {
            output = "Error: Unknown command";
        }

        return output;
    }

    private String listFiles(InetAddress clientIp) {
        // List the files in the directory
        File dir = new File("serverFiles");
        File[] files = dir.listFiles();
        String output = "Listing " + files.length + " file(s):\n";
        // Add the file names to the output
        for (int i = 0; i < files.length; i++) {
            output += files[i].getName();
            if (i != files.length - 1) {
                output += "\n";
            }
        }

        // Log the request
        String request = "list";
        logRequest(clientIp.toString(), request);

        return output;
    }

    public String putFile(InetAddress clientIp, String input, BufferedReader in) {
        // Process the put command
        String output = null;
        // Put fileName numLines fileData
        String[] inputArray = input.split(" ", 4);

        // Get the file name and number of lines and the file data
        String fileName = inputArray[1];
        int numLines = Integer.parseInt(inputArray[2]);
        ArrayList<String> fileData = new ArrayList<String>();
        for (int i = 0; i < numLines; i++) {
            try {
                fileData.add(in.readLine());
            } catch (IOException e) {
                output = "Error: Could not read file data";
                return output;
            }
        }

        // Log the request
        String request = "put";
        logRequest(clientIp.toString(), request);

        File dir = new File("serverFiles");
        File newFile = new File(dir, fileName);

        // Check if file already exists
        if (newFile.exists()) {
            output = "Error: Cannot upload file '" + fileName + "'; already exists on server.";
        }

        // Try to create the file
        try {
            if (newFile.createNewFile()) {
                // Writing the file data into the file
                for (int i = 0; i < numLines; i++) {
                    try {
                        FileWriter fileWriter = new FileWriter(newFile, true);
                        BufferedWriter bufferedWriter = new BufferedWriter(fileWriter);
                        bufferedWriter.write(fileData.get(i));
                        if (i != numLines - 1) {
                            bufferedWriter.newLine();
                        }
                        bufferedWriter.close();
                    } catch (IOException e) {
                        output = "Error: Could not write to file";
                        return output;
                    }
                }
                // Success message
                output = "Uploaded file " + fileName;
            }
        } catch (IOException e) {
            output = "Error: Could not create file";
        }

        return output;
    }

    private void logRequest(String clientIP, String request) {
        // Log the request
        File logFile = new File("log.txt");
        // Log the request (format: data|time|clientIP|request)
        try {
            FileWriter fileWriter = new FileWriter(logFile, true);
            BufferedWriter bufferedWriter = new BufferedWriter(fileWriter);
            bufferedWriter.write(java.time.LocalDate.now() + "|" + java.time.LocalTime.now() + "|" + clientIP + "|" + request);
            bufferedWriter.newLine();
            bufferedWriter.close();
        } catch (IOException e) {
            System.err.println("Error: Could not write to log file");
        }
    }
}
