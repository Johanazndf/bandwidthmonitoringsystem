import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;

public class Main {
    private static Timer timer;
    private static boolean running = false;
    private static boolean downloadAlerted = false;
    private static boolean uploadAlerted = false;
    private static boolean demoMode = true; // starts in Demo Mode

    public static void main(String[] args) {
        JFrame frame = new JFrame("Bandwidth Monitoring System");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(500, 450);
        frame.setLayout(new BorderLayout());

        NetworkMonitor monitor = new NetworkMonitor();
        LogPanel logPanel = new LogPanel("log.txt");

        JProgressBar downloadBar = new JProgressBar(0, 100);
        downloadBar.setStringPainted(true);
        downloadBar.setForeground(Color.BLUE);

        JProgressBar uploadBar = new JProgressBar(0, 100);
        uploadBar.setStringPainted(true);
        uploadBar.setForeground(Color.GREEN);

        JPanel progressPanel = new JPanel(new GridLayout(2, 1, 10, 10));
        progressPanel.add(downloadBar);
        progressPanel.add(uploadBar);

        JButton startBtn = new JButton("Start");
        JButton stopBtn = new JButton("Stop");
        JButton clearBtn = new JButton("Clear Log");
        JButton switchModeBtn = new JButton("Switch Mode");

        JPanel buttonPanel = new JPanel();
        buttonPanel.add(startBtn);
        buttonPanel.add(stopBtn);
        buttonPanel.add(clearBtn);
        buttonPanel.add(switchModeBtn);

        // Interface / Mode label
        JLabel interfaceLabel = new JLabel();
        interfaceLabel.setFont(new Font("Arial", Font.BOLD, 14));
        interfaceLabel.setHorizontalAlignment(SwingConstants.CENTER);
        frame.add(interfaceLabel, BorderLayout.NORTH);

        updateLabel(interfaceLabel, monitor);

        frame.add(progressPanel, BorderLayout.CENTER);
        frame.add(logPanel, BorderLayout.SOUTH);
        frame.add(buttonPanel, BorderLayout.SOUTH);

        // Timer updates every 1 second
        timer = new Timer(1000, (ActionEvent e) -> {
            double downloadSpeed;
            double uploadSpeed;

            if (demoMode) {
                downloadSpeed = 6 * Math.random(); // 0–6 MB/s
                uploadSpeed = 4 * Math.random();   // 0–4 MB/s
            } else {
                downloadSpeed = monitor.getDownloadSpeed();
                uploadSpeed = monitor.getUploadSpeed();
            }

            int downloadValue = (int) Math.min(downloadSpeed * 10, 100);
            int uploadValue = (int) Math.min(uploadSpeed * 10, 100);

            downloadBar.setValue(downloadValue);
            downloadBar.setString(String.format("Download: %.2f MB/s", downloadSpeed));

            uploadBar.setValue(uploadValue);
            uploadBar.setString(String.format("Upload: %.2f MB/s", uploadSpeed));

            logPanel.log(String.format("Download: %.2f MB/s | Upload: %.2f MB/s", downloadSpeed, uploadSpeed));

            // Alerts
            if (downloadSpeed > 5 && !downloadAlerted) {
                JOptionPane.showMessageDialog(frame, "High Download Speed Alert!", "Alert", JOptionPane.WARNING_MESSAGE);
                downloadAlerted = true;
            } else if (downloadSpeed <= 5) {
                downloadAlerted = false;
            }

            if (uploadSpeed > 3 && !uploadAlerted) {
                JOptionPane.showMessageDialog(frame, "High Upload Speed Alert!", "Alert", JOptionPane.WARNING_MESSAGE);
                uploadAlerted = true;
            } else if (uploadSpeed <= 3) {
                uploadAlerted = false;
            }
        });

        startBtn.addActionListener(ae -> {
            if (!running) {
                timer.start();
                running = true;
                logPanel.log("Monitoring started...");
            }
        });

        stopBtn.addActionListener(ae -> {
            if (running) {
                timer.stop();
                running = false;
                logPanel.log("Monitoring stopped.");
            }
        });

        clearBtn.addActionListener(ae -> logPanel.clearLog());

        switchModeBtn.addActionListener(ae -> {
            demoMode = !demoMode;
            updateLabel(interfaceLabel, monitor);
            logPanel.log("Mode switched to " + (demoMode ? "Demo Mode" : "Real-Time Mode"));
        });

        frame.setVisible(true);
    }

    private static void updateLabel(JLabel label, NetworkMonitor monitor) {
        if (demoMode) {
            label.setText("Demo Mode: Random Speeds");
        } else {
            if (monitor.getNetworkInterfaceName() != null) {
                label.setText("Real-Time Monitoring: " + monitor.getNetworkInterfaceName());
            } else {
                label.setText("Real-Time Monitoring: No active network interface");
            }
        }
    }
}