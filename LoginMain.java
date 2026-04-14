package placementpack;
import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class LoginMain extends JFrame {
    private JComboBox<String> roleBox;
    private JTextField usernameField;
    private JPasswordField passwordField;

    public LoginMain() {
        setUndecorated(true);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JLabel bg = new JLabel(BackgroundHelper.loadBgFullScreen());
        setContentPane(bg);
        bg.setLayout(null);

        Dimension d = Toolkit.getDefaultToolkit().getScreenSize();
        int cx = d.width/2 - 300;

        JLabel title = new JLabel("Placement Management System", SwingConstants.CENTER);
        title.setFont(new Font("Serif", Font.BOLD, 40));
        title.setForeground(Color.WHITE);
        title.setBounds(cx, 40, 600, 50);
        bg.add(title);

        JLabel roleLabel = new JLabel("Role:"); roleLabel.setForeground(Color.WHITE);
        roleLabel.setBounds(cx, 160, 120, 30); bg.add(roleLabel);
        roleBox = new JComboBox<>(new String[]{"Student", "Company Representative", "Placement Officer"});
        roleBox.setBounds(cx+120,160,320,30); bg.add(roleBox);

        JLabel userLabel = new JLabel("Username:"); userLabel.setForeground(Color.WHITE);
        userLabel.setBounds(cx,210,120,30); bg.add(userLabel);
        usernameField = new JTextField(); usernameField.setBounds(cx+120,210,320,30); bg.add(usernameField);

        JLabel passLabel = new JLabel("Password:"); passLabel.setForeground(Color.WHITE);
        passLabel.setBounds(cx,260,120,30); bg.add(passLabel);
        passwordField = new JPasswordField(); passwordField.setBounds(cx+120,260,320,30); bg.add(passwordField);

        JButton loginBtn = new JButton("Login"); loginBtn.setBounds(cx+120,320,140,36); bg.add(loginBtn);
        JButton regBtn = new JButton("Student Register"); regBtn.setBounds(cx+280,320,160,36); bg.add(regBtn);
        JButton exitBtn = new JButton("Exit"); exitBtn.setBounds(d.width-110,20,90,30); bg.add(exitBtn);

        loginBtn.addActionListener(e -> authenticate());
        regBtn.addActionListener(e -> {
            new StudentRegistrationPage(this);
            setVisible(false);
        });
        exitBtn.addActionListener(e -> System.exit(0));

        setVisible(true);
        
        
    }

    private void authenticate() {
        String role = (String) roleBox.getSelectedItem();
        String user = usernameField.getText().trim();
        String pass = new String(passwordField.getPassword()).trim();

        if (user.isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter username and password");
            return;
        }

        String sql = "SELECT role FROM USERLOGIN WHERE username=? AND password=?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, user);
            ps.setString(2, pass);
            ps.executeQuery();
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String dbRole = rs.getString(1);
                    if (!dbRole.equals(role)) {
                        JOptionPane.showMessageDialog(this, "Please select the correct role");
                        return;
                    }
                    // redirect by role
                    switch (dbRole) {
                        case "Student":
                            new StudentDashboard(user);
                            break;
                        case "Company Representative":
                            new CompanyRepresentativeDashboard(user, this);
                            break;
                      case "Placement Officer":
                            new PlacementOfficerDashboard(user);
                            break;
                        default:
                            JOptionPane.showMessageDialog(this, "Unknown role");
                            return;
                    }
                    setVisible(false);
                } else {
                    JOptionPane.showMessageDialog(this, "Invalid credentials");
                }
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "DB error: " + ex.getMessage());
        }
    }
}
