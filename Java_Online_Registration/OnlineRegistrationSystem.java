import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Online Registration System - Java Swing implementation.
 * Registration records are saved locally in registrations.txt.
 */
public class OnlineRegistrationSystem extends JFrame {
    private static final Path DATA_FILE = Paths.get("registrations.txt");
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");
    private static final Pattern CONTACT_PATTERN = Pattern.compile("^\\+?[0-9]{10,15}$");
    private final JTextField nameField = new JTextField();
    private final JTextField emailField = new JTextField();
    private final JTextField contactField = new JTextField();
    private final JTextField usernameField = new JTextField();
    private final JPasswordField passwordField = new JPasswordField();
    private final DefaultTableModel tableModel = new DefaultTableModel(
        new String[]{"Registration ID", "Full Name", "Email", "Contact", "Username", "Date Registered"}, 0
    ) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable recordsTable = new JTable(tableModel);
    private final List<Registration> registrations = new ArrayList<>();

    public OnlineRegistrationSystem() {
        super("Online Registration System - Java");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 650);
        setMinimumSize(new Dimension(820, 560));
        setLocationRelativeTo(null);
        buildInterface();
        loadRecords();
        refreshTable();
    }

    private void buildInterface() {
        JPanel root = new JPanel(new BorderLayout(16, 16));
        root.setBorder(BorderFactory.createEmptyBorder(22, 24, 18, 24));
        root.setBackground(new Color(243, 246, 251));

        JLabel title = new JLabel("Online Registration System");
        title.setFont(new Font("SansSerif", Font.BOLD, 27));
        JLabel subtitle = new JLabel("Complete the form to create a registration record.");
        subtitle.setForeground(new Color(105, 115, 132));

        JPanel heading = new JPanel(new GridLayout(2, 1, 0, 5));
        heading.setOpaque(false);
        heading.add(title);
        heading.add(subtitle);
        root.add(heading, BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(0, 16));
        center.setOpaque(false);
        center.add(buildFormPanel(), BorderLayout.NORTH);
        center.add(buildRecordsPanel(), BorderLayout.CENTER);
        root.add(center, BorderLayout.CENTER);

        JLabel footer = new JLabel("Java Swing Implementation", SwingConstants.CENTER);
        footer.setForeground(new Color(145, 153, 166));
        root.add(footer, BorderLayout.SOUTH);
        setContentPane(root);
    }

    private JPanel buildFormPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 12));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(226, 232, 242)),
            BorderFactory.createEmptyBorder(18, 20, 16, 20)
        ));

        JLabel formTitle = new JLabel("Registration Form");
        formTitle.setFont(new Font("SansSerif", Font.BOLD, 18));
        JPanel fields = new JPanel(new GridLayout(3, 2, 14, 10));
        fields.setOpaque(false);
        fields.add(createField("Full Name", nameField));
        fields.add(createField("Email Address", emailField));
        fields.add(createField("Contact Number", contactField));
        fields.add(createField("Username", usernameField));
        fields.add(createField("Password", passwordField));

        JButton registerButton = new JButton("Register Now");
        registerButton.setBackground(new Color(49, 88, 201));
        registerButton.setForeground(Color.WHITE);
        registerButton.setFocusPainted(false);
        registerButton.addActionListener(e -> registerUser());

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setOpaque(false);
        bottom.add(registerButton, BorderLayout.WEST);

        panel.add(formTitle, BorderLayout.NORTH);
        panel.add(fields, BorderLayout.CENTER);
        panel.add(bottom, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel createField(String label, JComponent field) {
        JPanel wrapper = new JPanel(new BorderLayout(0, 5));
        wrapper.setOpaque(false);
        JLabel caption = new JLabel(label);
        caption.setFont(new Font("SansSerif", Font.BOLD, 12));
        field.setPreferredSize(new Dimension(200, 30));
        wrapper.add(caption, BorderLayout.NORTH);
        wrapper.add(field, BorderLayout.CENTER);
        return wrapper;
    }

    private JPanel buildRecordsPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(226, 232, 242)),
            BorderFactory.createEmptyBorder(18, 20, 18, 20)
        ));
        JLabel heading = new JLabel("Registered Users");
        heading.setFont(new Font("SansSerif", Font.BOLD, 18));
        recordsTable.setRowHeight(25);
        recordsTable.setFillsViewportHeight(true);
        recordsTable.setAutoCreateRowSorter(true);
        panel.add(heading, BorderLayout.NORTH);
        panel.add(new JScrollPane(recordsTable), BorderLayout.CENTER);
        return panel;
    }

    private void registerUser() {
        String name = nameField.getText().trim();
        String email = emailField.getText().trim().toLowerCase(Locale.ROOT);
        String contact = contactField.getText().trim();
        String username = usernameField.getText().trim();
        char[] passwordChars = passwordField.getPassword();
        String password = new String(passwordChars);

        if (name.length() < 2) { showError("Please enter a valid full name."); return; }
        if (!EMAIL_PATTERN.matcher(email).matches()) { showError("Please enter a valid email address."); return; }
        if (!CONTACT_PATTERN.matcher(contact).matches()) {
            showError("Contact number must contain 10 to 15 digits (an optional + is allowed)."); return;
        }
        if (username.length() < 4) { showError("Username must be at least 4 characters."); return; }
        if (password.length() < 8) { showError("Password must be at least 8 characters."); return; }

        for (Registration r : registrations) {
            if (r.email.equalsIgnoreCase(email)) { showError("That email address is already registered."); return; }
            if (r.username.equalsIgnoreCase(username)) { showError("That username is already taken."); return; }
        }

        try {
            String salt = generateSalt();
            String hash = hashPassword(passwordChars, salt);
            String id = createRegistrationId();
            String date = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
            Registration record = new Registration(id, name, email, contact, username, salt, hash, date);
            registrations.add(record);
            saveRecords();
            refreshTable();
            clearForm();
            JOptionPane.showMessageDialog(this, "Registration successful!\\nYour ID is " + id,
                "Success", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            showError("Could not save the registration: " + ex.getMessage());
        } finally {
            Arrays.fill(passwordChars, '\0');
        }
    }

    private String createRegistrationId() {
        String date = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String suffix = UUID.randomUUID().toString().substring(0, 5).toUpperCase(Locale.ROOT);
        return "REG-" + date + "-" + suffix;
    }

    private String generateSalt() {
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);
        return Base64.getEncoder().encodeToString(salt);
    }

    private String hashPassword(char[] password, String saltText) throws Exception {
        byte[] salt = Base64.getDecoder().decode(saltText);
        PBEKeySpec spec = new PBEKeySpec(password, salt, 120000, 256);
        try {
            byte[] hash = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                .generateSecret(spec).getEncoded();
            return Base64.getEncoder().encodeToString(hash);
        } finally {
            spec.clearPassword();
        }
    }

    // Each field is Base64-encoded so commas and special characters do not break the file format.
    private String encode(String value) {
        return Base64.getEncoder().encodeToString(value.getBytes(StandardCharsets.UTF_8));
    }
    private String decode(String value) {
        return new String(Base64.getDecoder().decode(value), StandardCharsets.UTF_8);
    }

    private void saveRecords() throws IOException {
        List<String> lines = new ArrayList<>();
        for (Registration r : registrations) {
            lines.add(String.join(",", encode(r.id), encode(r.name), encode(r.email), encode(r.contact),
                encode(r.username), encode(r.salt), encode(r.passwordHash), encode(r.date)));
        }
        Files.write(DATA_FILE, lines, StandardCharsets.UTF_8,
            StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
    }

    private void loadRecords() {
        if (!Files.exists(DATA_FILE)) return;
        try {
            for (String line : Files.readAllLines(DATA_FILE, StandardCharsets.UTF_8)) {
                String[] parts = line.split(",", -1);
                if (parts.length != 8) continue;
                registrations.add(new Registration(decode(parts[0]), decode(parts[1]), decode(parts[2]),
                    decode(parts[3]), decode(parts[4]), decode(parts[5]), decode(parts[6]), decode(parts[7])));
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Some saved records could not be loaded. " + ex.getMessage(),
                "File Warning", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void refreshTable() {
        tableModel.setRowCount(0);
        for (Registration r : registrations) {
            tableModel.addRow(new Object[]{r.id, r.name, r.email, r.contact, r.username, r.date});
        }
    }

    private void clearForm() {
        nameField.setText("");
        emailField.setText("");
        contactField.setText("");
        usernameField.setText("");
        passwordField.setText("");
        nameField.requestFocusInWindow();
    }

    private void showError(String text) {
        JOptionPane.showMessageDialog(this, text, "Registration Error", JOptionPane.ERROR_MESSAGE);
    }

    private static class Registration {
        final String id, name, email, contact, username, salt, passwordHash, date;
        Registration(String id, String name, String email, String contact, String username,
                     String salt, String passwordHash, String date) {
            this.id = id; this.name = name; this.email = email; this.contact = contact;
            this.username = username; this.salt = salt; this.passwordHash = passwordHash; this.date = date;
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new OnlineRegistrationSystem().setVisible(true));
    }
}
