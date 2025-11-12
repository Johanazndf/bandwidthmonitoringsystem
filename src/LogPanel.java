import javax.swing.*;
import java.awt.*;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;

public class LogPanel extends JPanel {
    private JTextArea textArea;
    private PrintWriter writer;

    public LogPanel(String logFile) {
        setLayout(new BorderLayout());
        textArea = new JTextArea(8, 30);
        textArea.setEditable(false);
        JScrollPane scrollPane = new JScrollPane(textArea);
        add(scrollPane, BorderLayout.CENTER);

        try {
            writer = new PrintWriter(new FileWriter(logFile, true), true);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void log(String message) {
        textArea.append(message + "\n");
        writer.println(message);
    }

    public void clearLog() {
        textArea.setText("");
    }
}