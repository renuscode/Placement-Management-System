package placementpack;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class PlacementOfficerDashboard extends JFrame {

    private final String officerId;

    public PlacementOfficerDashboard(String officerId) {

        this.officerId = officerId;

        setUndecorated(true);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JLabel bg = new JLabel(BackgroundHelper.loadBgFullScreen());
        setContentPane(bg);
        bg.setLayout(null);

        JLabel title = new JLabel("PLACEMENT OFFICER DASHBOARD", SwingConstants.CENTER);
        title.setBounds(300, 20, 800, 50);
        title.setFont(new Font("Serif", Font.BOLD, 32));
        title.setForeground(Color.WHITE);
        bg.add(title);

        JButton btnCompanies = new JButton("View Companies");
        JButton btnJobs = new JButton("View Jobs");
        JButton btnStudents = new JButton("View Students");
        JButton btnLogout = new JButton("Logout");

        btnCompanies.setBounds(50, 150, 260, 50);
        btnJobs.setBounds(50, 220, 260, 50);
        btnStudents.setBounds(50, 290, 260, 50);
        btnLogout.setBounds(50, 360, 260, 50);

        bg.add(btnCompanies);
        bg.add(btnJobs);
        bg.add(btnStudents);
        bg.add(btnLogout);

        btnCompanies.addActionListener(e -> openCompanies());
        btnJobs.addActionListener(e -> openJobs());
        btnStudents.addActionListener(e -> openStudents());

        btnLogout.addActionListener(e -> {
            new LoginMain().setVisible(true);
            dispose();
        });

        setVisible(true);
    }

    // =====================================================================
    // VIEW COMPANIES
    // =====================================================================

    private void openCompanies() {
        JFrame f = new JFrame("Company List");
        f.setSize(900, 600);
        f.setLocationRelativeTo(null);

        DefaultTableModel model = new DefaultTableModel();
        JTable table = new JTable(model);

        model.setColumnIdentifiers(new String[]{
                "Company ID", "Company Name", "Email", "Location"
        });

        loadCompanies(model);

        f.add(new JScrollPane(table));
     
        f.setVisible(true);
    }

    private void loadCompanies(DefaultTableModel model) {
        String sql = "SELECT company_id, company_name,  location,contact_email FROM company";

        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("company_id"),
                        rs.getString("company_name"),
                        rs.getString("location"),
                        rs.getString("contact_email")
                });
            }
    
            c.commit();
            setVisible(true);

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Error loading companies: " + ex.getMessage());
        }
    }

    // =====================================================================
    // VIEW JOBS
    // =====================================================================

    private void openJobs() {
        JFrame f = new JFrame("Job List");
        f.setSize(900, 600);
        f.setLocationRelativeTo(null);

        DefaultTableModel model = new DefaultTableModel();
        JTable table = new JTable(model);

        model.setColumnIdentifiers(new String[]{
                "Job ID", "Title", "Company", "Salary", "Location"
        });

        loadJobs(model);

        f.add(new JScrollPane(table));
        f.setVisible(true);
    }

    private void loadJobs(DefaultTableModel model) {

        String sql =
            "SELECT j.job_id, j.title, c.company_name, j.salary, j.location " +
            "FROM Job j JOIN Company c ON j.company_id = c.company_id";

        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("job_id"),
                        rs.getString("title"),
                        rs.getString("company_name"),
                        rs.getString("salary"),
                        rs.getString("location")
                });
            }

            c.commit();

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Error loading jobs: " + ex.getMessage());
        }
    }

    // =====================================================================
    // VIEW STUDENTS
    // =====================================================================

    private void openStudents() {

        JFrame f = new JFrame("Student List");
        f.setSize(900, 600);
        f.setLocationRelativeTo(null);

        DefaultTableModel model = new DefaultTableModel();
        JTable table = new JTable(model);

        model.setColumnIdentifiers(new String[]{
                "Reg No", "Name", "Email", "Phone", "College"
        });

        loadStudents(model);

        f.add(new JScrollPane(table));
        f.setVisible(true);
    }

    private void loadStudents(DefaultTableModel model) {

        String sql =
            "SELECT regno, name, email, contact, college_name FROM Student";

        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getString("regno"),
                        rs.getString("name"),
                        rs.getString("email"),
                        rs.getString("contact"),
                        rs.getString("college_name")
                });
            }

            c.commit();

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Error loading students: " + ex.getMessage());
        }
    }
}
