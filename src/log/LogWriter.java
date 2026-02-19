package log;

import javax.swing.*;
import java.awt.*;
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;

public class LogWriter {
    private static PrintWriter writer;

    public static void initialize(String filename) {
        try {
            writer = new PrintWriter(new BufferedWriter(new FileWriter(filename, true)));
        } catch (IOException e) {
            System.err.println(":ERROR:Unable to write the log info " + e.getMessage());
            e.printStackTrace();
        }
    }
    public static void initializeFromUserChoice(Component parent) {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Extract log info to a specified file");
        int userSelection = fileChooser.showSaveDialog(parent);
        if (userSelection == JFileChooser.APPROVE_OPTION) {
            String filename = fileChooser.getSelectedFile().getAbsolutePath();
            initialize(filename);
        } else {
            System.out.println("No file selected. Logging will be disabled.");
            writer = null;
        }
    }


    public static synchronized void log(String message) {
        if (writer != null) {
            writer.println(message);
            writer.flush();
        } else {
            System.err.println("ERROR:There is no writer to log.");
        }
    }

    public static void close() {
        if (writer != null) {
            writer.close();
        }
    }
}
