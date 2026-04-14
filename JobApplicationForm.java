package placementpack;
import javax.swing.*;
import java.awt.*;
import java.nio.file.Files;
import java.io.File;
import java.sql.*;
import java.util.List;

/**
 * Full-screen form where student provides academic details and uploads documents for a selected job.
 * Constructor: JobApplicationForm(String regno, int jobId, JFrame prev)
 */
public class JobApplicationForm extends JFrame {
    private final String regno;
    private final int jobId;
    private final JFrame prev;

    // fields
    private JTextField tfName, tfEmail, tf10, tf12, tfcgpa, tfArrears, tfSkills;
    private String resumePath = null;
    private String marksheetPath = null;

    public JobApplicationForm(String regno, int jobId, JFrame prev) {
        this.regno = regno;
        this.jobId = jobId;
        this.prev = prev;

        setUndecorated(true);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JLabel bg = new JLabel(BackgroundHelper.loadBgFullScreen());
        setContentPane(bg);
        bg.setLayout(new BorderLayout());

        // top nav
        JPanel top = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        top.setOpaque(false);
        JButton back = new JButton("Back");
        top.add(back);
        bg.add(top, BorderLayout.NORTH);
        back.addActionListener(e -> { if (prev != null) prev.setVisible(true); dispose(); });

        // main form
        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        JScrollPane scroll = new JScrollPane(form);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        bg.add(scroll, BorderLayout.CENTER);

        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(8,8,8,8);
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.gridx = 0; gc.gridy = 0;

        // fetch student name/email
        String sname = "", semail = "";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT name,email FROM Student WHERE regno = ?")) {
            ps.setString(1, regno);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    sname = rs.getString(1);
                    semail = rs.getString(2);
                }
            }
            c.commit();
        } catch (SQLException ex) {
            ex.printStackTrace();
        }

        tfName = new JTextField(sname); tfEmail = new JTextField(semail);
        tf10 = new JTextField(); tf12 = new JTextField(); tfcgpa = new JTextField(); tfArrears = new JTextField(); tfSkills = new JTextField();

        addRow(form, gc, "Name:", tfName);
        addRow(form, gc, "Reg No:", new JLabel(regno));
        addRow(form, gc, "Email:", tfEmail);
        addRow(form, gc, "10th Marks (%):", tf10);
        addRow(form, gc, "12th Marks (%):", tf12);
        addRow(form, gc, "UG CGPA:", tfcgpa);
        addRow(form, gc, "Arrears (number):", tfArrears);
        addRow(form, gc, "Skills (comma separated):", tfSkills);

        // upload buttons
        JButton btnResume = new JButton("Upload Resume (PDF/JPG)");
        JButton btnMarksheet = new JButton("Upload Marksheet (JPG)");

        btnResume.addActionListener(e -> {
            String p = FileUploadHelper.uploadSingleImage(this);
            if (p != null) {
                resumePath = p;
                JOptionPane.showMessageDialog(this, "Resume uploaded successfully!");
            }
        });

        btnMarksheet.addActionListener(e -> {
            String p = FileUploadHelper.uploadSingleImage(this);
            if (p != null) marksheetPath = p;
        });

        gc.gridx = 0; gc.gridy++;
        form.add(new JLabel("Resume:"), gc);
        gc.gridx = 1; form.add(btnResume, gc);

        gc.gridx = 0; gc.gridy++;
        form.add(new JLabel("Marksheet (JPG):"), gc);
        gc.gridx = 1; form.add(btnMarksheet, gc);

        // submit buttons
        JPanel bottom = new JPanel();
        bottom.setOpaque(false);
        JButton submit = new JButton("Submit Application");
        JButton cancel = new JButton("Cancel");
        bottom.add(submit); bottom.add(cancel);
        bg.add(bottom, BorderLayout.SOUTH);

        cancel.addActionListener(e -> { if (prev != null) prev.setVisible(true); dispose(); });

        submit.addActionListener(e -> submitApplication());

        setVisible(true);
    }

    private void addRow(JPanel p, GridBagConstraints gc, String label, Component comp) {
        gc.gridy++;
        gc.gridx = 0;
        JLabel l = new JLabel(label);
        l.setForeground(Color.WHITE);
        p.add(l, gc);
        gc.gridx = 1;
        if (comp instanceof JComponent) p.add((JComponent) comp, gc);
        else p.add(new JLabel(comp.toString()), gc);
    }

    private void submitApplication() {
        try (Connection c = DBConnection.getConnection()) {
            PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO Application(regno, job_id, tenth_marks, twelfth_marks, cgpa, arrears, skills, resume_path, marksheet_path) " +
                            "VALUES(?,?,?,?,?,?,?,?,?)"
            );

            ps.setString(1, regno);
            ps.setInt(2, jobId);
            ps.setObject(3, parseDoubleOrNull(tf10.getText().trim()));
            ps.setObject(4, parseDoubleOrNull(tf12.getText().trim()));
            ps.setObject(5, parseDoubleOrNull(tfcgpa.getText().trim()));
            ps.setObject(6, parseIntOrNull(tfArrears.getText().trim()));
            ps.setString(7, tfSkills.getText().trim());
            ps.setString(8, resumePath);
            ps.setString(9, marksheetPath);

            ps.executeUpdate();
            c.commit();

            JOptionPane.showMessageDialog(this, "Application submitted successfully.");
            if (prev != null) prev.setVisible(true);
            dispose();
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "DB error: " + ex.getMessage());
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    private Integer parseIntOrNull(String s) {
        if (s == null || s.isEmpty()) return null;
        try { return Integer.parseInt(s); } catch (NumberFormatException ignored) { return null; }
    }

    private Double parseDoubleOrNull(String s) {
        if (s == null || s.isEmpty()) return null;
        try { return Double.parseDouble(s); } catch (NumberFormatException ignored) { return null; }
    }
}

