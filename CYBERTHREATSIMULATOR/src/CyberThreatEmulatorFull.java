import javax.swing.*;
import javax.swing.text.*;
import java.awt.*;
import java.io.*;
import java.net.*;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.concurrent.*;

// Cyber Threat Emulator with MySQL + Concurrent Simulations + Colored Dark UI
public class CyberThreatEmulatorFull extends JFrame {

    // ==== Database Logger (MySQL) ====
    static class DBLogger {
        public static final String DB_URL = "jdbc:mysql://localhost:3306/threat_emulator";
        public static final String USER = "root";
        public static final String PASS = "mysql_sql";

        static {
            try {
                Class.forName("com.mysql.cj.jdbc.Driver"); // Load MySQL Driver
                try (Connection conn = DriverManager.getConnection(DB_URL, USER, PASS);
                     Statement stmt = conn.createStatement()) {
                    stmt.executeUpdate("""
                        CREATE TABLE IF NOT EXISTS threat_logs(
                            id INT AUTO_INCREMENT PRIMARY KEY,
                            timestamp VARCHAR(50),
                            module VARCHAR(50),
                            message TEXT
                        );
                    """);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        public static void log(String module, String message) {
            String timestamp = LocalDateTime.now().toString();
            System.out.println("[" + module + "] " + message);

            // File log
            try (FileWriter fw = new FileWriter("threat_log.txt", true)) {
                fw.write("[" + timestamp + "] [" + module + "] " + message + "\n");
            } catch (IOException e) {
                e.printStackTrace();
            }

            // DB log
            try (Connection conn = DriverManager.getConnection(DB_URL, USER, PASS);
                 PreparedStatement ps = conn.prepareStatement(
                         "INSERT INTO threat_logs(timestamp, module, message) VALUES (?, ?, ?)")) {
                ps.setString(1, timestamp);
                ps.setString(2, module);
                ps.setString(3, message);
                ps.executeUpdate();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    // ==== Utility for thread-safe colored output with auto-scroll ====
    public static void appendColored(JTextPane pane, String module, String text) {
        SwingUtilities.invokeLater(() -> {
            StyledDocument doc = pane.getStyledDocument();
            Style style = pane.addStyle("ModuleStyle", null);

            // Assign colors based on module
            Color color;
            switch (module) {
                case "Recon" -> color = Color.GREEN;
                case "BruteForce" -> color = Color.ORANGE;
                case "DoS" -> color = Color.RED;
                case "Honeypot" -> color = Color.CYAN;
                case "Phishing" -> color = Color.YELLOW;
                case "Malware" -> color = Color.MAGENTA;
                case "WebVuln" -> color = Color.PINK;
                case "Keylogger" -> color = Color.LIGHT_GRAY;
                case "Ransomware" -> color = Color.RED.darker();
                case "SocialEng" -> color = Color.ORANGE.darker();
                case "VirusSpread" -> color = Color.RED.brighter();
                case "WiFiSniff" -> color = Color.BLUE.brighter();
                default -> color = Color.WHITE;
            }
            StyleConstants.setForeground(style, color);

            try {
                doc.insertString(doc.getLength(), text + "\n", style);
                pane.setCaretPosition(doc.getLength());
            } catch (BadLocationException e) {
                e.printStackTrace();
            }
        });
    }

    // ==== Recon Simulation ====
    static class ReconSimulation {
        public static void run(String host, JTextPane output) {
            DBLogger.log("Recon", "Starting scan on " + host);
            ExecutorService pool = Executors.newFixedThreadPool(50);
            for (int port = 20; port <= 1024; port++) {
                final int p = port;
                pool.execute(() -> {
                    try (Socket socket = new Socket()) {
                        socket.connect(new InetSocketAddress(host, p), 100);
                        appendColored(output, "Recon", "Port open: " + p);
                        DBLogger.log("Recon", "Port open: " + p);
                    } catch (IOException ignored) {}
                });
            }
            pool.shutdown();
            DBLogger.log("Recon", "Completed scanning on " + host);
        }
    }

    // ==== Brute Force Simulation ====
    static class BruteForceSimulation {
        public static void run(String host, JTextPane output) {
            DBLogger.log("BruteForce", "Simulating brute-force attack on " + host);
            String[] passwords = {"1234", "admin", "password", "letmein"};
            for (String pwd : passwords) {
                appendColored(output, "BruteForce", "Trying password: " + pwd);
                DBLogger.log("BruteForce", "Tried password: " + pwd);
                try { Thread.sleep(100); } catch (InterruptedException ignored) {}
            }
            appendColored(output, "BruteForce", "Brute-force simulation complete.");
            DBLogger.log("BruteForce", "Simulation complete.");
        }
    }

    // ==== DoS Simulation ====
    static class DoSSimulation {
        public static void run(String host, int port, JTextPane output) {
            DBLogger.log("DoS", "Simulating DoS attack on " + host + ":" + port);
            ExecutorService exec = Executors.newFixedThreadPool(20);
            for (int i = 0; i < 100; i++) {
                exec.execute(() -> {
                    try (Socket s = new Socket()) {
                        s.connect(new InetSocketAddress(host, port), 200);
                        s.getOutputStream().write("PING".getBytes());
                    } catch (IOException ignored) {}
                });
            }
            exec.shutdown();
            appendColored(output, "DoS", "DoS simulation complete.");
            DBLogger.log("DoS", "Simulation complete.");
        }
    }

    // ==== Honeypot Simulation ====
    static class HoneypotSimulation {
        public static void run(int port, JTextPane output) {
            DBLogger.log("Honeypot", "Starting honeypot on port " + port);
            new Thread(() -> {
                try (ServerSocket server = new ServerSocket(port)) {
                    while (true) {
                        Socket client = server.accept();
                        String ip = client.getInetAddress().getHostAddress();
                        appendColored(output, "Honeypot", "Intruder connected: " + ip);
                        DBLogger.log("Honeypot", "Connection detected from " + ip);
                        client.close();
                    }
                } catch (IOException e) {
                    appendColored(output, "Honeypot", "Error: " + e.getMessage());
                }
            }).start();
        }
    }

    // ==== Phishing Simulation ====
    static class PhishingSimulation {
        public static void run(String target, JTextPane output) {
            DBLogger.log("Phishing", "Simulating phishing email to " + target);
            appendColored(output, "Phishing", "Sending fake phishing email simulation to " + target);
            appendColored(output, "Phishing", "Email content: 'Your account has been compromised, click link!'");
            DBLogger.log("Phishing", "Simulation complete.");
        }
    }

    // ==== Malware Simulation ====
    static class MalwareSimulation {
        public static void run(String host, JTextPane output) {
            DBLogger.log("Malware", "Simulating malware on " + host);
            String[] actions = {"Dropping payload...", "Modifying registry...", "Encrypting files..."};
            for (String a : actions) {
                appendColored(output, "Malware", a);
                DBLogger.log("Malware", a);
                try { Thread.sleep(200); } catch (InterruptedException ignored) {}
            }
            appendColored(output, "Malware", "Malware simulation complete.");
            DBLogger.log("Malware", "Simulation complete.");
        }
    }

    // ==== Web Vulnerability Simulation ====
    static class WebVulnSimulation {
        public static void run(String url, JTextPane output) {
            DBLogger.log("WebVuln", "Checking web vulnerabilities for " + url);
            String[] vulns = {"SQL Injection", "XSS", "CSRF"};
            for (String v : vulns) {
                appendColored(output, "WebVuln", "Vulnerability check: " + v + " - Not exploitable in simulation.");
                DBLogger.log("WebVuln", "Checked: " + v);
            }
            appendColored(output, "WebVuln", "Web vulnerability simulation complete.");
            DBLogger.log("WebVuln", "Simulation complete.");
        }
    }

    // ==== Other Simulations ====
    static class KeyloggerSimulation {
        public static void run(JTextPane output) {
            DBLogger.log("Keylogger", "Simulating keylogger...");
            String[] keys = {"a","b","Enter","c","Shift","d"};
            for (String k : keys) {
                appendColored(output, "Keylogger", "Key pressed: " + k);
                DBLogger.log("Keylogger", "Key pressed: " + k);
                try { Thread.sleep(150); } catch (InterruptedException ignored) {}
            }
            appendColored(output, "Keylogger", "Keylogger simulation complete.");
        }
    }

    static class RansomwareSimulation {
        public static void run(JTextPane output) {
            DBLogger.log("Ransomware", "Simulating ransomware attack...");
            String[] files = {"document.docx","photo.jpg","data.xlsx"};
            for (String f : files) {
                appendColored(output, "Ransomware", "Encrypting file: " + f);
                DBLogger.log("Ransomware", "Encrypted: " + f);
                try { Thread.sleep(200); } catch (InterruptedException ignored) {}
            }
            appendColored(output, "Ransomware", "Ransomware simulation complete.");
        }
    }

    static class SocialEngSimulation {
        public static void run(JTextPane output) {
            DBLogger.log("SocialEng", "Simulating social engineering attack...");
            String[] tricks = {"Fake IT support call", "Impersonation email", "USB drop trick"};
            for (String t : tricks) {
                appendColored(output, "SocialEng", "Attempted: " + t);
                DBLogger.log("SocialEng", "Attempted: " + t);
                try { Thread.sleep(300); } catch (InterruptedException ignored) {}
            }
            appendColored(output, "SocialEng", "Social engineering simulation complete.");
        }
    }

    static class VirusSpreadSimulation {
        public static void run(JTextPane output) {
            DBLogger.log("VirusSpread", "Simulating virus spread...");
            String[] machines = {"PC-1","PC-2","PC-3","PC-4"};
            for (String m : machines) {
                appendColored(output, "VirusSpread", "Virus reached: " + m);
                DBLogger.log("VirusSpread", "Virus reached: " + m);
                try { Thread.sleep(250); } catch (InterruptedException ignored) {}
            }
            appendColored(output, "VirusSpread", "Virus spread simulation complete.");
        }
    }

    static class WiFiSniffSimulation {
        public static void run(JTextPane output) {
            DBLogger.log("WiFiSniff", "Simulating Wi-Fi sniffing...");
            String[] packets = {"Packet 1: 192.168.0.2 -> 192.168.0.1",
                                "Packet 2: 192.168.0.3 -> 192.168.0.1"};
            for (String p : packets) {
                appendColored(output, "WiFiSniff", "Captured: " + p);
                DBLogger.log("WiFiSniff", "Captured: " + p);
                try { Thread.sleep(200); } catch (InterruptedException ignored) {}
            }
            appendColored(output, "WiFiSniff", "Wi-Fi sniffing simulation complete.");
        }
    }

    // ==== GUI Constructor ====
    public CyberThreatEmulatorFull() {
        setTitle("Cyber Threat Emulator Full");
        setSize(1200, 850);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        JTabbedPane tabs = new JTabbedPane();

        // Add all simulation tabs
        addSimulationTab(tabs, "Recon", ReconSimulation::run, "127.0.0.1");
        addSimulationTab(tabs, "BruteForce", BruteForceSimulation::run, "127.0.0.1");
        addSimulationTab(tabs, "DoS", (host, output) -> DoSSimulation.run(host, 80, output), "127.0.0.1");
        addSimulationTab(tabs, "Honeypot", (host, output) -> HoneypotSimulation.run(2222, output), "");
        addSimulationTab(tabs, "Phishing", PhishingSimulation::run, "user@example.com");
        addSimulationTab(tabs, "Malware", MalwareSimulation::run, "127.0.0.1");
        addSimulationTab(tabs, "WebVuln", WebVulnSimulation::run, "http://localhost");
        addSimulationTab(tabs, "Keylogger", (h,o) -> KeyloggerSimulation.run(o), "");
        addSimulationTab(tabs, "Ransomware", (h,o) -> RansomwareSimulation.run(o), "");
        addSimulationTab(tabs, "SocialEng", (h,o) -> SocialEngSimulation.run(o), "");
        addSimulationTab(tabs, "VirusSpread", (h,o) -> VirusSpreadSimulation.run(o), "");
        addSimulationTab(tabs, "WiFiSniff", (h,o) -> WiFiSniffSimulation.run(o), "");

        // DB Logs Tab
        JTextPane dbOutput = new JTextPane();
        dbOutput.setEditable(false);
        dbOutput.setBackground(new Color(40,40,40));
        dbOutput.setForeground(Color.WHITE);
        dbOutput.setFont(new Font("Consolas", Font.PLAIN, 14));
        JButton loadLogs = new JButton("Load Logs from DB");
        loadLogs.setBackground(new Color(0,122,204));
        loadLogs.setForeground(Color.WHITE);
        loadLogs.setToolTipText("Fetch last 100 log records from DB");
        loadLogs.addActionListener(e -> {
            dbOutput.setText("");
            try (Connection conn = DriverManager.getConnection(DBLogger.DB_URL, DBLogger.USER, DBLogger.PASS);
                 Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery("SELECT * FROM threat_logs ORDER BY id DESC LIMIT 100")) {
                while (rs.next()) {
                    appendColored(dbOutput, rs.getString("module"),
                            String.format("[%s] %s", rs.getString("timestamp"), rs.getString("message")));
                }
            } catch (SQLException ex) {
                dbOutput.setText("DB Error: " + ex.getMessage());
            }
        });
        JPanel dbPanel = new JPanel(new BorderLayout());
        dbPanel.setBackground(new Color(30,30,30));
        dbPanel.add(loadLogs, BorderLayout.NORTH);
        dbPanel.add(new JScrollPane(dbOutput), BorderLayout.CENTER);
        tabs.add("DB Logs", dbPanel);

        add(tabs);
    }

    private void addSimulationTab(JTabbedPane tabs, String title, BiSimulation sim, String defaultTarget) {
        JTextPane output = new JTextPane();
        output.setEditable(false);
        output.setBackground(new Color(40,40,40));
        output.setForeground(Color.WHITE);
        output.setFont(new Font("Consolas", Font.PLAIN, 14));

        JTextField targetField = new JTextField(defaultTarget, 15);
        targetField.setBackground(new Color(60,60,60));
        targetField.setForeground(Color.WHITE);
        targetField.setCaretColor(Color.WHITE);

        JButton runBtn = new JButton("Run " + title);
        runBtn.setBackground(new Color(0,122,204));
        runBtn.setForeground(Color.WHITE);
        runBtn.setToolTipText("Execute " + title + " simulation");
        runBtn.addActionListener(e -> new Thread(() -> sim.run(targetField.getText(), output)).start());

        JPanel top = new JPanel();
        top.setBackground(new Color(30,30,30));
        if (!defaultTarget.isEmpty()) top.add(targetField);
        top.add(runBtn);

        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(30,30,30));
        panel.add(top, BorderLayout.NORTH);
        panel.add(new JScrollPane(output), BorderLayout.CENTER);

        tabs.add(title, panel);
    }

    @FunctionalInterface
    interface BiSimulation {
        void run(String target, JTextPane output);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new CyberThreatEmulatorFull().setVisible(true));
    }
}
