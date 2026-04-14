package placementpack;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

/**
 * ApplicationViewer - shows all applications (for placement officer).
 * Reworked to avoid SQL / NPE issues and to be Oracle-friendly.
 */
public class ApplicationViewer extends JFrame {

    private final JFrame prev;
    private final DefaultTableModel model;
    private final JTable table;

    public ApplicationViewer(JFrame prev) {
        this.prev = prev;

        setUndecorated(true);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JLabel bg = new JLabel(BackgroundHelper.loadBgFullScreen());
        setContentPane(bg);
        bg.setLayout(new BorderLayout());

        model = new DefaultTableModel(
            new String[]{"AppID", "RegNo", "JobID", "JobTitle", "Company", "Status", "Applied On", "Interview"}, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        table = new JTable(model);
        table.setRowHeight(28);

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.setOpaque(false);
        JButton back = new JButton("Back");
        JButton refresh = new JButton("Refresh");
        JButton details = new JButton("View Details");
        top.add(back); top.add(refresh); top.add(details);

        bg.add(top, BorderLayout.NORTH);
        bg.add(new JScrollPane(table), BorderLayout.CENTER);

        back.addActionListener(e -> { if (prev != null) prev.setVisible(true); dispose(); });
        refresh.addActionListener(e -> loadApplications());
        details.addActionListener(e -> viewSelectedApplicationDetails());

        // initial load
        loadApplications();

        setVisible(true);
    }

    private void loadApplications() {
        model.setRowCount(0);

        final String sql =
            "SELECT a.app_id, a.regno, a.job_id, NVL(j.title,'-') AS job_title, NVL(c.company_name,'-') AS company_name, " +
            "NVL(a.status,'APPLIED') AS status, a.applied_on, a.interview_dt " +
            "FROM Application a " +
            "LEFT JOIN Job j ON a.job_id = j.job_id " +
            "LEFT JOIN Company c ON j.company_id = c.company_id " +
            "ORDER BY a.applied_on DESC NULLS LAST";

        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Object appliedOn = rs.getTimestamp("applied_on");
                Object interview = rs.getTimestamp("interview_dt");
                model.addRow(new Object[]{
                        rs.getInt("app_id"),
                        rs.getString("regno"),
                        rs.getInt("job_id"),
                        rs.getString("job_title"),
                        rs.getString("company_name"),
                        rs.getString("status"),
                        appliedOn,
                        interview
                });
            }

            // commit read (your DBConnection uses autoCommit=false)
            c.commit();

        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "DB error loading applications: " + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private int getSelectedAppId() {
        int r = table.getSelectedRow();
        if (r < 0) {
            JOptionPane.showMessageDialog(this, "Select an application first.");
            return -1;
        }
        Object o = model.getValueAt(r, 0);
        if (o instanceof Number) return ((Number)o).intValue();
        try { return Integer.parseInt(o.toString()); } catch (Exception e) { return -1; }
    }

    private void viewSelectedApplicationDetails() {
        int appId = getSelectedAppId();
        if (appId < 0) return;

        final String sql =
            "SELECT a.app_id, a.regno, a.tenth_marks, a.twelfth_marks, a.cgpa, a.arrears, a.skills, " +
            "a.resume_path, a.marksheet_path, NVL(a.status,'APPLIED') AS status, a.interview_dt, a.interview_loc, " +
            "j.job_id, NVL(j.title,'-') AS job_title, NVL(c.company_name,'-') AS company_name, " +
            "NVL(s.name,'-') AS student_name, NVL(s.email,'-') AS student_email " +
            "FROM Application a " +
            "LEFT JOIN Job j ON a.job_id = j.job_id " +
            "LEFT JOIN Company c ON j.company_id = c.company_id " +
            "LEFT JOIN Student s ON a.regno = s.regno " +
            "WHERE a.app_id = ?";

        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, appId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    StringBuilder sb = new StringBuilder();
                    sb.append("Application ID: ").append(rs.getInt("app_id")).append("\n");
                    sb.append("Student: ").append(rs.getString("student_name")).append(" (").append(rs.getString("regno")).append(")\n");
                    sb.append("Email: ").append(rs.getString("student_email")).append("\n\n");
                    sb.append("Job: ").append(rs.getString("job_title")).append(" (").append(rs.getObject("job_id")).append(")\n");
                    sb.append("Company: ").append(rs.getString("company_name")).append("\n\n");
                    sb.append("10th Marks: ").append(rs.getObject("tenth_marks")).append("\n");
                    sb.append("12th Marks: ").append(rs.getObject("twelfth_marks")).append("\n");
                    sb.append("CGPA: ").append(rs.getObject("cgpa")).append("\n");
                    sb.append("Arrears: ").append(rs.getObject("arrears")).append("\n");
                    sb.append("Skills: ").append(rs.getString("skills")).append("\n\n");
                    sb.append("Status: ").append(rs.getString("status")).append("\n");
                    Timestamp it = rs.getTimestamp("interview_dt");
                    if (it != null) {
                        sb.append("Interview: ").append(it.toString()).append("\n");
                        sb.append("Location: ").append(rs.getString("interview_loc")).append("\n");
                    }
                    sb.append("\nResume: ").append(rs.getString("resume_path")).append("\n");
                    sb.append("Marksheet: ").append(rs.getString("marksheet_path")).append("\n");

                    JTextArea ta = new JTextArea(sb.toString());
                    ta.setEditable(false);
                    ta.setFont(new Font("Monospaced", Font.PLAIN, 12));
                    JOptionPane.showMessageDialog(this, new JScrollPane(ta), "Application Details", JOptionPane.INFORMATION_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(this, "Application record not found.", "Not Found", JOptionPane.WARNING_MESSAGE);
                }
            }

            c.commit();

        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "DB error: " + ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}

