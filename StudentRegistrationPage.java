package placementpack;
import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.sql.*;

public class StudentRegistrationPage extends JFrame {

    private JTextField tfReg, tfName, tfGender, tfDOB, tfEmail, tfContact, tfAddress, tfCollege;
    private JPasswordField tfPassword;

    private String photoPath, signPath, aadharPath, marksheetPath;

    private final JFrame prev;

    public StudentRegistrationPage(JFrame prev) {
        this.prev = prev;

        setTitle("Student Registration");
        setUndecorated(true);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setLayout(null);

        JLabel bg = new JLabel(BackgroundHelper.loadBgFullScreen());
        setContentPane(bg);
        bg.setLayout(null);

        JLabel title = new JLabel("Student Registration Form", SwingConstants.CENTER);
        title.setBounds(350, 20, 700, 50);
        title.setFont(new Font("Serif", Font.BOLD, 36));
        bg.add(title);

        int x = 300, y = 100, w = 300, h = 35, gap = 55;

        bg.add(label("Register Number:", x, y));   tfReg   = field(x+200, y);   y += gap;
        bg.add(label("Name:", x, y));             tfName   = field(x+200, y);   y += gap;
        bg.add(label("Gender:", x, y));           tfGender = field(x+200, y);   y += gap;
        bg.add(label("DOB (YYYY-MM-DD):", x, y)); tfDOB    = field(x+200, y);   y += gap;
        bg.add(label("Email:", x, y));            tfEmail  = field(x+200, y);   y += gap;
        bg.add(label("Contact:", x, y));          tfContact= field(x+200, y);   y += gap;
        bg.add(label("Address:", x, y));          tfAddress= field(x+200, y);   y += gap;

        bg.add(label("College Name:", x, y));
        tfCollege = field(x+200, y);
        y += gap;

        bg.add(label("Password:", x, y));
        tfPassword = new JPasswordField();
        tfPassword.setBounds(x+200, y, w, h);
        bg.add(tfPassword);
        y += gap + 10;

        // Upload buttons
        JButton uploadPhoto = new JButton("Upload Photo");
        uploadPhoto.setBounds(x, y, 200, 35);
        bg.add(uploadPhoto);

        JButton uploadSign = new JButton("Upload Signature");
        uploadSign.setBounds(x+220, y, 200, 35);
        bg.add(uploadSign);

        y += gap;

        JButton uploadAadhar = new JButton("Upload Aadhar");
        uploadAadhar.setBounds(x, y, 200, 35);
        bg.add(uploadAadhar);

        JButton uploadMarksheet = new JButton("Upload Marksheet");
        uploadMarksheet.setBounds(x+220, y, 200, 35);
        bg.add(uploadMarksheet);

        y += gap + 20;

        JButton regBtn = new JButton("Register");
        regBtn.setBounds(x, y, 200, 45);
        bg.add(regBtn);

        JButton backBtn = new JButton("Back");
        backBtn.setBounds(x+220, y, 200, 45);
        bg.add(backBtn);

        // Upload Actions
        uploadPhoto.addActionListener(e -> photoPath = chooseFile());
        uploadSign.addActionListener(e -> signPath = chooseFile());
        uploadAadhar.addActionListener(e -> aadharPath = chooseFile());
        uploadMarksheet.addActionListener(e -> marksheetPath = chooseFile());

        backBtn.addActionListener(e -> {
            prev.setVisible(true);
            dispose();
        });

        regBtn.addActionListener(e -> registerStudent());

        setVisible(true);
    }

    // Field helper
    private JTextField field(int x, int y) {
        JTextField f = new JTextField();
        f.setBounds(x, y, 300, 35);
        add(f);
        return f;
    }

    // Label helper
    private JLabel label(String text, int x, int y) {
        JLabel l = new JLabel(text);
        l.setBounds(x, y, 180, 35);
        l.setFont(new Font("Serif", Font.PLAIN, 18));
        return l;
    }

    // File chooser
    private String chooseFile() {
        JFileChooser fc = new JFileChooser();
        if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            return fc.getSelectedFile().getAbsolutePath();
        }
        return null;
    }


    // 🔥 MAIN REGISTRATION LOGIC (FULLY REWORKED)
    private void registerStudent() {

        String reg = tfReg.getText().trim();
        String name = tfName.getText().trim();
        String gender = tfGender.getText().trim();
        String dob = tfDOB.getText().trim();
        String email = tfEmail.getText().trim();
        String contact = tfContact.getText().trim();
        String address = tfAddress.getText().trim();
        String college = tfCollege.getText().trim();
        String password = new String(tfPassword.getPassword()).trim();

        // Validation
        if (reg.isEmpty() || name.isEmpty() || gender.isEmpty() || dob.isEmpty() ||
                email.isEmpty() || contact.isEmpty() || address.isEmpty() ||
                college.isEmpty() || password.isEmpty()) {

            JOptionPane.showMessageDialog(this, "All fields are required.");
            return;
        }

        // Generate marksheet reference
        String refCode = "REF" + System.currentTimeMillis();

        // Auto-verification: check if marksheet filename contains college name
        boolean verified = false;
        if (marksheetPath != null && marksheetPath.toLowerCase().contains(college.toLowerCase())) {
            verified = true;
        }

        String sql =
            "INSERT INTO Student(regno, name, gender, dob, email, contact, address, password, " +
            "photo, sign, aadhar, college_name, marksheet_ref, verified_by_college) " +
            "VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?)";

        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             PreparedStatement psUser = c.prepareStatement(
                     "INSERT INTO UserLogin (username, password, role) VALUES (?, ?, 'Student')")) {

            ps.setString(1, reg);
            ps.setString(2, name);
            ps.setString(3, gender);
            ps.setDate(4, java.sql.Date.valueOf(dob));
            ps.setString(5, email);
            ps.setString(6, contact);
            ps.setString(7, address);
            ps.setString(8, password);
            ps.setString(9, photoPath);
            ps.setString(10, signPath);
            ps.setString(11, aadharPath);
            ps.setString(12, college);
            ps.setString(13, refCode);
            ps.setString(14, verified ? "YES" : "NO");

            ps.executeUpdate();

            // Insert login for student
            psUser.setString(1, reg);
            psUser.setString(2, password);
            psUser.executeUpdate();

            c.commit();

            JOptionPane.showMessageDialog(this,
                    "Registration Successful!\n" +
                    "Marksheet Verified: " + (verified ? "YES" : "NO") +
                    "\nReference Code: " + refCode);

            prev.setVisible(true);
            dispose();

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database Error: " + ex.getMessage());
        }
    }
}
