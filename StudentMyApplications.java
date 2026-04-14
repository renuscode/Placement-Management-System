package placementpack;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class StudentMyApplications extends JFrame {

    private final String regno;
    private final JFrame prev;

    public StudentMyApplications(String regno, JFrame prev) {
        this.regno = regno;
        this.prev = prev;

        setUndecorated(true);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JLabel bg = new JLabel(BackgroundHelper.loadBgFullScreen());
        setContentPane(bg);
        bg.setLayout(new BorderLayout());

        DefaultTableModel model = new DefaultTableModel(
            new String[]{"AppID", "Job Title", "Company", "Status", "Applied On", "Interview"}, 0
        );

        JTable table = new JTable(model);
        table.setRowHeight(28);

        JPanel bottom = new JPanel();
        bottom.setOpaque(false);
        JButton back = new JButton("Back");
        bottom.add(back);

        back.addActionListener(e -> {
            prev.setVisible(true);
            dispose();
        });

        bg.add(new JScrollPane(table), BorderLayout.CENTER);
        bg.add(bottom, BorderLayout.SOUTH);

        loadApplications(model);

        setVisible(true);
    }

    private void loadApplications(DefaultTableModel model) {

        String sql =
            "SELECT a.app_id, j.title, c.company_name, a.status, a.applied_on, a.interview_dt " +
            "FROM Application a " +
            "JOIN Job j ON a.job_id = j.job_id " +
            "JOIN Company c ON j.company_id = c.company_id " +
            "WHERE a.regno = ? " +
            "ORDER BY a.applied_on DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, regno);

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("app_id"),
                    rs.getString("title"),
                    rs.getString("company_name"),
                    rs.getString("status"),
                    rs.getTimestamp("applied_on"),
                    rs.getTimestamp("interview_dt")
                });
            }

            con.commit();
        }
        catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error loading applications: " + ex.getMessage());
        }
    }
}

