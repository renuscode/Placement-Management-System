package placementpack;


import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;


 public class RepresentativeJobViewer extends JFrame {

    private final String repId;
    private final JFrame prev;
    private DefaultTableModel model;
    private JTable table;

    public RepresentativeJobViewer(String repId, JFrame prev) {
        this.repId = repId;
        this.prev = prev;

        setUndecorated(true);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JLabel bg = new JLabel(BackgroundHelper.loadBgFullScreen());
        setContentPane(bg);
        bg.setLayout(new BorderLayout());

        // Top bar with Back
        JPanel top = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        top.setOpaque(false);
        JButton back = new JButton("Back");
        top.add(back);
        bg.add(top, BorderLayout.NORTH);
        back.addActionListener(e -> {
            if (prev != null) prev.setVisible(true);
            dispose();
        });

        // Center area - table
        JPanel center = new JPanel(new BorderLayout());
        center.setOpaque(false);
        center.setBorder(new EmptyBorder(16, 16, 16, 16));
        bg.add(center, BorderLayout.CENTER);

        model = new DefaultTableModel(new String[]{
                "JobID", "Title", "Location", "Salary", "Skills", "Posted On", "Actions"
        }, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        table = new JTable(model);
        table.setRowHeight(28);
        JScrollPane scroll = new JScrollPane(table);
        center.add(scroll, BorderLayout.CENTER);

        // Load jobs for this rep's company
        loadJobsForRep();

        // Click handler for "Actions" column - view applicants
        table.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent e) {
                int row = table.rowAtPoint(e.getPoint());
                int col = table.columnAtPoint(e.getPoint());
                if (row < 0) return;
                // If actions column clicked
                if (col == 6) {
                    Object idObj = model.getValueAt(row, 0);
                    if (idObj == null) return;
                    int jobId;
                    try {
                        jobId = Integer.parseInt(idObj.toString());
                    } catch (Exception ex) {
                        JOptionPane.showMessageDialog(RepresentativeJobViewer.this,
                                "Invalid job id: " + idObj, "Error", JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                    // Open ApplicantsViewer (keeps this window hidden)
                    try {
                        new ApplicantsViewer(repId, jobId, RepresentativeJobViewer.this);
                        setVisible(false);
                    } catch (Exception ex) {
                        // If ApplicantsViewer not available or throws, show error
                        ex.printStackTrace();
                        JOptionPane.showMessageDialog(RepresentativeJobViewer.this,
                                "Unable to open applicants view: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                    }
                } else if (e.getClickCount() == 2) {
                    // Double-click row -> show job details
                    Object idObj = model.getValueAt(row, 0);
                    if (idObj == null) return;
                    int jobId;
                    try {
                        jobId = Integer.parseInt(idObj.toString());
                    } catch (Exception ex) {
                        return;
                    }
                    showJobDetails(jobId);
                }
            }
        });

        setVisible(true);
    }

    private void loadJobsForRep() {
        model.setRowCount(0);

        // SQL: find company_id for this representative, then list jobs for that company.
        final String sql =
            "SELECT j.job_id, NVL(j.title,'-') AS title, NVL(j.location,'-') AS location, " +
            "NVL(j.salary,'-') AS salary, NVL(j.skills,'') AS skills, j.posted_on " +
            "FROM Job j " +
            "JOIN Company c ON j.company_id = c.company_id " +
            "JOIN CompanyRepresentative r ON c.company_id = r.company_id " +
            "WHERE r.rep_id = ? " +
            "ORDER BY j.posted_on DESC NULLS LAST";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, repId);

            try (ResultSet rs = ps.executeQuery()) {
                boolean any = false;
                while (rs.next()) {
                    any = true;
                    int jobId = rs.getInt("job_id");
                    String title = rs.getString("title");
                    String loc = rs.getString("location");
                    String salary = rs.getString("salary");
                    String skills = rs.getString("skills");
                    Timestamp posted = rs.getTimestamp("posted_on");
                    String postedStr = posted == null ? "" : posted.toString();

                    model.addRow(new Object[]{jobId, title, loc, salary, skills, postedStr, "View Applicants"});
                }
                if (!any) {
                    model.addRow(new Object[]{"-", "No jobs posted for your company", "", "", "", "", ""});
                }
            }

            // commit read (DBConnection likely uses autoCommit=false)
            conn.commit();

        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this,
                    "Database error while loading jobs: " + ex.getMessage(),
                    "DB Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showJobDetails(int jobId) {
        final String sql = "SELECT j.job_id, j.title, j.description, j.eligibility, j.salary, j.location, j.skills " +
                           "FROM Job j WHERE j.job_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, jobId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    StringBuilder sb = new StringBuilder();
                    sb.append("Title: ").append(rs.getString("title")).append("\n\n");
                    sb.append("Description:\n").append(rs.getString("description")).append("\n\n");
                    sb.append("Eligibility: ").append(rs.getString("eligibility")).append("\n");
                    sb.append("Salary: ").append(rs.getString("salary")).append("\n");
                    sb.append("Location: ").append(rs.getString("location")).append("\n");
                    sb.append("Skills: ").append(rs.getString("skills")).append("\n");

                    JTextArea ta = new JTextArea(sb.toString());
                    ta.setEditable(false);
                    ta.setLineWrap(true);
                    ta.setWrapStyleWord(true);
                    ta.setCaretPosition(0);
                    JOptionPane.showMessageDialog(this, new JScrollPane(ta), "Job Details", JOptionPane.INFORMATION_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(this, "Job not found.", "Not Found", JOptionPane.WARNING_MESSAGE);
                }
            }
            conn.commit();
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "DB error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}

