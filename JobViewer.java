package placementpack;
import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class JobViewer extends JFrame {

    private final JFrame prev;
    private final String loggedUser;
    private final String loggedRole;

    public JobViewer(JFrame prev, String username, String role) {
        this.prev = prev;
        this.loggedUser = username;
        this.loggedRole = role;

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
        back.addActionListener(e -> { if(prev!=null) prev.setVisible(true); dispose(); });

        JPanel listPanel = new JPanel();
        listPanel.setOpaque(false);
        listPanel.setLayout(new BoxLayout(listPanel, BoxLayout.Y_AXIS));
        JScrollPane scroll = new JScrollPane(listPanel);
        bg.add(scroll, BorderLayout.CENTER);

        loadJobs(listPanel);

        setVisible(true);
    }

    /**
     * Load Jobs from DB
     */
    private void loadJobs(JPanel listPanel) {

        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "SELECT job_id, title, salary, location, eligibility, company_id FROM Job ORDER BY job_id DESC");
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                int jobId = rs.getInt("job_id");
                String title = rs.getString("title");
                String salary = rs.getString("salary");
                String location = rs.getString("location");
                String elig = rs.getString("eligibility");
                int cid = rs.getInt("company_id");

                JPanel card = buildJobCard(jobId, title, salary, location, elig, cid);
                listPanel.add(card);
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "DB Error: " + ex.getMessage());
        }
    }

    /**
     * Build job card
     */
    private JPanel buildJobCard(int jobId, String title, String salary, String location,
                                String eligibility, int companyId) {

        JPanel p = new JPanel(new BorderLayout());
        p.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        p.setBackground(Color.WHITE);

        // Title
        JLabel titleL = new JLabel("<html><b>" + title + "</b></html>");
        p.add(titleL, BorderLayout.NORTH);

        // Info
        JTextArea info = new JTextArea(
                "Salary: " + salary +
                "\nLocation: " + location +
                "\nEligibility: " + eligibility +
                "\nCompany ID: " + companyId
        );
        info.setEditable(false);
        info.setOpaque(false);
        p.add(info, BorderLayout.CENTER);

        // RIGHT SIDE BUTTONS
        JPanel right = new JPanel(new GridLayout(2,1,5,5));
        right.setOpaque(false);

        JButton viewBtn = new JButton("View Company");
        right.add(viewBtn);

        // ❌ APPLY BUTTON REMOVED FOR PLACEMENT OFFICER & COMPANY REP
        if (loggedRole.equalsIgnoreCase("Student")) {

            JButton applyBtn = new JButton("Apply");
            right.add(applyBtn);

            applyBtn.addActionListener(e -> {

                new JobApplicationForm(loggedUser, jobId, this);
                setVisible(false);
            });

        } else {
            // keep spacing clean
            right.add(new JLabel(""));
        }

        // view company details
        viewBtn.addActionListener(e -> {
            new CompanyDetailsPage(companyId, this);
            setVisible(false);
        });

        p.add(right, BorderLayout.EAST);

        return p;
    }
}
