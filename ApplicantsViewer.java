package placementpack;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class ApplicantsViewer extends JFrame {

    private final String repId;
    private final int jobId;
    private final JFrame prev;
    private JTable table;
    private DefaultTableModel model;

    public ApplicantsViewer(String repId, int jobId, JFrame prev) {
        this.repId = repId;
        this.jobId = jobId;
        this.prev = prev;

        setUndecorated(true);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JLabel bg = new JLabel(BackgroundHelper.loadBgFullScreen());
        setContentPane(bg);
        bg.setLayout(new BorderLayout());

        JPanel top = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        top.setOpaque(false);
        JButton back = new JButton("Back");
        top.add(back);
        bg.add(top, BorderLayout.NORTH);

        back.addActionListener(e -> { prev.setVisible(true); dispose(); });

        model = new DefaultTableModel(new String[]{
                "AppID", "RegNo", "Name", "Email", "CGPA", "Arrears", "Resume", "Status", "Action"
        }, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        table = new JTable(model);
        table.setRowHeight(28);
        bg.add(new JScrollPane(table), BorderLayout.CENTER);

        loadApplicants();

        table.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent e) {
                int row = table.rowAtPoint(e.getPoint());
                int col = table.columnAtPoint(e.getPoint());
                if (row < 0) return;

                if (col == 8) {
                    int appId = Integer.parseInt(model.getValueAt(row, 0).toString());
                    openRecruitPage(appId);
                }
            }
        });

        setVisible(true);
    }

    // ========================= LOAD APPLICANTS =========================

    private void loadApplicants() {
        model.setRowCount(0);

        String sql =
            "SELECT a.app_id, a.regno, " +
            "NVL(s.name,'-') AS name, " +
            "NVL(s.email,'-') AS email, " +
            "NVL(a.cgpa,0) AS cgpa, " +
            "NVL(a.arrears,0) AS arrears, " +
            "NVL(a.resume_path,'No file') AS resume, " +
            "NVL(a.status,'APPLIED') AS status " +
            "FROM Application a " +
            "LEFT JOIN Student s ON a.regno = s.regno " +
            "WHERE a.job_id = ? " +
            "ORDER BY a.app_id DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, jobId);
            ResultSet rs = ps.executeQuery();

            boolean found = false;

            while (rs.next()) {
                found = true;

                model.addRow(new Object[]{
                        rs.getInt("app_id"),
                        rs.getString("regno"),
                        rs.getString("name"),
                        rs.getString("email"),
                        rs.getDouble("cgpa"),
                        rs.getInt("arrears"),
                        rs.getString("resume"),
                        rs.getString("status"),
                        "Recruit"
                });
            }

            if (!found) {
                model.addRow(new Object[]{"-", "No applicants found", "-", "-", "-", "-", "-", "-", ""});
            }

            con.commit();

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Error loading applicants: " + ex.getMessage());
        }
    }

    // ========================= OPEN RECRUIT PAGE =========================

    private void openRecruitPage(int appId) {
        try {
            new RecruitStudent(repId, jobId, appId, this);
            setVisible(false);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Error opening recruit page: " + ex.getMessage());
        }
    }
}
