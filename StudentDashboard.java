package placementpack;
import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class StudentDashboard extends JFrame {

    private final String regno;

    // Update fields
    JTextField tfName, tfEmail, tfPhone, tfAddress, tfCollege;
    JPasswordField tfPassword;

    String photoPath, signPath, aadharPath, marksheetPath;

    public StudentDashboard(String regno) {
        this.regno = regno;

        setUndecorated(true);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JLabel bg = new JLabel(BackgroundHelper.loadBgFullScreen());
        setContentPane(bg);
        bg.setLayout(null);

        JLabel title = new JLabel("Student Dashboard - " + regno, SwingConstants.CENTER);
        title.setFont(new Font("Serif", Font.BOLD, 28));
        title.setBounds(200, 30, 800, 40);
        bg.add(title);

        JButton btnJobs = new JButton("View Jobs");
        btnJobs.setBounds(70, 120, 280, 55);
        bg.add(btnJobs);

        JButton btnApps = new JButton("My Applications");
        btnApps.setBounds(70, 190, 280, 55);
        bg.add(btnApps);

        JButton btnUpdate = new JButton("Update My Details");
        btnUpdate.setBounds(70, 260, 280, 55);
        bg.add(btnUpdate);

        JButton btnLogout = new JButton("Logout");
        btnLogout.setBounds(70, 330, 280, 55);
        bg.add(btnLogout);

        btnJobs.addActionListener(e -> {
            new JobViewer(this, regno, "Student");
            setVisible(false);
        });

        btnApps.addActionListener(e -> {
            new StudentMyApplications(regno, this);
            setVisible(false);
        });

        btnUpdate.addActionListener(e -> openUpdateForm());

        btnLogout.addActionListener(e -> {
            new LoginMain().setVisible(true);
            dispose();
        });

        setVisible(true);
    }

    // ========================= UPDATE FORM ======================

    private void openUpdateForm() {

        JFrame f = new JFrame("Update My Details");
        f.setSize(700, 650);
        f.setLocationRelativeTo(null);
        f.setLayout(null);

        int x = 40, y = 30, w = 250, h = 35, gap = 50;

        f.add(label("Name:", x, y));
        tfName = field(f, x + 150, y);
        y += gap;

        f.add(label("Email:", x, y));
        tfEmail = field(f, x + 150, y);
        y += gap;

        f.add(label("Phone:", x, y));
        tfPhone = field(f, x + 150, y);
        y += gap;

        f.add(label("Address:", x, y));
        tfAddress = field(f, x + 150, y);
        y += gap;

        f.add(label("College:", x, y));
        tfCollege = field(f, x + 150, y);
        y += gap;

        f.add(label("Password:", x, y));
        tfPassword = new JPasswordField();
        tfPassword.setBounds(x + 150, y, w, h);
        f.add(tfPassword);
        y += gap;

        JButton uploadPhoto = new JButton("Change Photo");
        uploadPhoto.setBounds(x, y, 160, 35);
        f.add(uploadPhoto);

        JButton uploadSign = new JButton("Change Signature");
        uploadSign.setBounds(x + 180, y, 160, 35);
        f.add(uploadSign);

        JButton uploadAadhar = new JButton("Change Aadhar");
        uploadAadhar.setBounds(x + 360, y, 160, 35);
        f.add(uploadAadhar);

        y += 50;

        JButton uploadMarksheet = new JButton("Change Marksheet");
        uploadMarksheet.setBounds(x, y, 200, 35);
        f.add(uploadMarksheet);

        JButton save = new JButton("Save Changes");
        save.setBounds(x + 220, y, 160, 35);
        f.add(save);

        JButton close = new JButton("Close");
        close.setBounds(x + 390, y, 120, 35);
        f.add(close);

        // Load current details
        loadStudentDetails();

        // Upload handlers
        uploadPhoto.addActionListener(e -> photoPath = chooseFile());
        uploadSign.addActionListener(e -> signPath = chooseFile());
        uploadAadhar.addActionListener(e -> aadharPath = chooseFile());
        uploadMarksheet.addActionListener(e -> marksheetPath = chooseFile());

        save.addActionListener(e -> updateStudent());
        close.addActionListener(e -> f.dispose());

        f.setVisible(true);
    }

    // ====================== LOAD STUDENT INFO ===========================

    private void loadStudentDetails() {
        String sql =
            "SELECT name, email, contact, address, college_name, password, photo, sign, aadhar, marksheet_ref " +
            "FROM Student WHERE regno = ?";

        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, regno);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                tfName.setText(rs.getString("name"));
                tfEmail.setText(rs.getString("email"));
                tfPhone.setText(rs.getString("contact"));
                tfAddress.setText(rs.getString("address"));
                tfCollege.setText(rs.getString("college_name"));
                tfPassword.setText(rs.getString("password"));

                photoPath = rs.getString("photo");
                signPath = rs.getString("sign");
                aadharPath = rs.getString("aadhar");

            }

            c.commit();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error loading details: " + ex.getMessage());
        }
    }

    // ========================= UPDATE STUDENT ===========================

    private void updateStudent() {

        String name = tfName.getText().trim();
        String email = tfEmail.getText().trim();
        String phone = tfPhone.getText().trim();
        String addr = tfAddress.getText().trim();
        String college = tfCollege.getText().trim();
        String pass = new String(tfPassword.getPassword()).trim();

        String sql =
            "UPDATE Student SET name=?, email=?, contact=?, address=?, college_name=?, password=?, " +
            "photo=?, sign=?, aadhar=? WHERE regno=?";

        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, name);
            ps.setString(2, email);
            ps.setString(3, phone);
            ps.setString(4, addr);
            ps.setString(5, college);
            ps.setString(6, pass);
            ps.setString(7, photoPath);
            ps.setString(8, signPath);
            ps.setString(9, aadharPath);
            ps.setString(10, regno);

            ps.executeUpdate();

            // Update password in login table
            PreparedStatement ps2 = c.prepareStatement(
                "UPDATE UserLogin SET password=? WHERE username=?");
            ps2.setString(1, pass);
            ps2.setString(2, regno);
            ps2.executeUpdate();

            c.commit();

            JOptionPane.showMessageDialog(this,
                "Details Updated Successfully!");

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Update error: " + ex.getMessage());
        }
    }

    // ======================= Helper UI Components =======================

    private JLabel label(String text, int x, int y) {
        JLabel l = new JLabel(text);
        l.setBounds(x, y, 140, 35);
        l.setFont(new Font("Serif", Font.PLAIN, 18));
        return l;
    }

    private JTextField field(JFrame f, int x, int y) {
        JTextField t = new JTextField();
        t.setBounds(x, y, 250, 35);
        f.add(t);
        return t;
    }

    private String chooseFile() {
        JFileChooser fc = new JFileChooser();
        if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION)
            return fc.getSelectedFile().getAbsolutePath();
        return null;
    }
}
