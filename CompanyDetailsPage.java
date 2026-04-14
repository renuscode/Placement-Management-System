package placementpack;
import javax.swing.*;
import java.awt.*;
import java.net.URL;
import java.sql.*;
import javax.swing.border.EmptyBorder;

/**
 * Full screen page showing company full info + jobs for that company.
 * Constructor: CompanyDetailsPage(int companyId, JFrame prev)
 */
public class CompanyDetailsPage extends JFrame {
    private final int companyId;
    private final JFrame prev;

    public CompanyDetailsPage(int companyId, JFrame prev) {
        this.companyId = companyId;
        this.prev = prev;

        setUndecorated(true);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JLabel bg = new JLabel(BackgroundHelper.loadBgFullScreen());
        setContentPane(bg);
        bg.setLayout(new BorderLayout());

        // top bar with back
        JPanel top = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        top.setOpaque(false);
        JButton back = new JButton("Back");
        top.add(back);
        bg.add(top, BorderLayout.NORTH);

        back.addActionListener(e -> {
            if (prev != null) prev.setVisible(true);
            dispose();
        });

        JPanel center = new JPanel(new BorderLayout());
        center.setOpaque(false);
        center.setBorder(new EmptyBorder(20, 20, 20, 20));
        bg.add(center, BorderLayout.CENTER);

        // Load company info from DB
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT company_name, location, website, description, logo FROM Company WHERE company_id = ?")) {
            ps.setInt(1, companyId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String cname = rs.getString("company_name");
                    String location = rs.getString("location");
                    String website = rs.getString("website");
                    String desc = rs.getString("description");
                    String logo = rs.getString("logo");

                    JPanel header = new JPanel(new BorderLayout());
                    header.setOpaque(false);

                    // Logo
                    JLabel logoLbl = new JLabel();
                    logoLbl.setHorizontalAlignment(JLabel.CENTER);
                    logoLbl.setPreferredSize(new Dimension(300, 180));
                    logoLbl.setIcon(loadLogoIcon(logo, 250, 150));
                    header.add(logoLbl, BorderLayout.WEST);

                    // Info
                    JPanel info = new JPanel(new GridLayout(0,1));
                    info.setOpaque(false);
                    JLabel nameL = new JLabel("<html><h2>" + cname + "</h2></html>");
                    JLabel locL = new JLabel("Location: " + (location == null ? "" : location));
                    JLabel webL = new JLabel("<html>Website: <a href='" + website + "'>" + website + "</a></html>");
                    JTextArea descArea = new JTextArea(desc == null ? "" : desc);
                    descArea.setLineWrap(true); descArea.setWrapStyleWord(true); descArea.setEditable(false);
                    descArea.setOpaque(false);

                    info.add(nameL); info.add(locL); info.add(webL);

                    header.add(info, BorderLayout.CENTER);
                    center.add(header, BorderLayout.NORTH);

                    // Description area (below)
                    JPanel descPanel = new JPanel(new BorderLayout());
                    descPanel.setOpaque(false);
                    descPanel.add(new JScrollPane(descArea), BorderLayout.CENTER);
                    center.add(descPanel, BorderLayout.CENTER);

                    // Jobs list for company (cards)
                    JPanel jobsPanel = new JPanel(new GridLayout(0,1,10,10));
                    jobsPanel.setOpaque(false);
                    JScrollPane jobsScroll = new JScrollPane(jobsPanel);
                    jobsScroll.setOpaque(false);
                    jobsScroll.getViewport().setOpaque(false);
                    jobsScroll.setPreferredSize(new Dimension(800, 300));

                    center.add(jobsScroll, BorderLayout.SOUTH);

                    // Load jobs
                    try (PreparedStatement psj = c.prepareStatement("SELECT job_id, title, description, salary, location, skills FROM Job WHERE company_id = ? ORDER BY posted_on DESC")) {
                        psj.setInt(1, companyId);
                        try (ResultSet rsj = psj.executeQuery()) {
                            boolean any = false;
                            while (rsj.next()) {
                                any = true;
                                int jobId = rsj.getInt("job_id");
                                String title = rsj.getString("title");
                                String jdesc = rsj.getString("description");
                                String salary = rsj.getString("salary");
                                String jloc = rsj.getString("location");
                                String skills = rsj.getString("skills");

                                JPanel card = buildJobCard(jobId, title, salary, jloc, skills);
                                jobsPanel.add(card);
                            }
                            if (!any) {
                                jobsPanel.add(new JLabel("No jobs posted by this company yet."));
                            }
                        }
                    }
                } else {
                    center.add(new JLabel("Company not found"));
                }
            }
            c.commit();
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "DB error: " + ex.getMessage());
        }

        setVisible(true);
    }

    private JPanel buildJobCard(int jobId, String title, String salary, String location, String skills) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        p.setBackground(Color.WHITE);

        JLabel titleL = new JLabel("<html><b>" + title + "</b></html>");
        JTextArea info = new JTextArea("Salary: " + salary + "\nLocation: " + location + "\nSkills: " + skills);
        info.setEditable(false);
        info.setOpaque(false);

        JButton apply = new JButton("Apply");
        apply.addActionListener(e -> {
            // open job application form for current student (we need student regno)
            String regno = askForRegNo();
            if (regno == null || regno.trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please login as student to apply (or provide RegNo).");
                return;
            }
            new JobApplicationForm(regno, jobId, this);
            setVisible(false);
        });

        p.add(titleL, BorderLayout.NORTH);
        p.add(info, BorderLayout.CENTER);
        JPanel b = new JPanel(); b.setOpaque(false); b.add(apply);
        p.add(b, BorderLayout.SOUTH);

        return p;
    }

    private String askForRegNo() {
        return JOptionPane.showInputDialog(this, "Enter your RegNo (or login first):");
    }

    private ImageIcon loadLogoIcon(String logoPath, int w, int h) {
        try {
            if (logoPath == null) return new ImageIcon();
            URL url = CompanyDetailsPage.class.getResource(logoPath.startsWith("/") ? logoPath : ("/" + logoPath));
            Image img = null;
            if (url != null) img = new ImageIcon(url).getImage();
            else img = new ImageIcon(logoPath).getImage();
            if (img == null) return new ImageIcon();
            Image scaled = img.getScaledInstance(w, h, Image.SCALE_SMOOTH);
            return new ImageIcon(scaled);
        } catch (Exception ex) {
            ex.printStackTrace();
            return new ImageIcon();
        }
    }
}