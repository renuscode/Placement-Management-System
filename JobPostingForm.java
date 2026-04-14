package placementpack;
import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class JobPostingForm extends JFrame {
    public static void postJobForRep(String repId) {
        JTextField title = new JTextField(), loc=new JTextField(), salary=new JTextField(), elig=new JTextField();
        JTextArea desc = new JTextArea(8,40);
        JScrollPane pane= new JScrollPane();
        JPanel panel = new JPanel(new GridLayout(3,2));
        panel.add(new JLabel("Title:")); panel.add(title);
        panel.add(new JLabel("Location:")); panel.add(loc);
        panel.add(new JLabel("Salary:")); panel.add(salary);
        panel.add(new JLabel("Eligibility:")); panel.add(pane.add(elig));
        panel.add(new JLabel("Description:")); panel.add(pane.add(desc));
        panel.setVisible(true);
        int r = JOptionPane.showConfirmDialog(null,panel,"Post Job",JOptionPane.OK_CANCEL_OPTION);
        if(r!=JOptionPane.OK_OPTION) return;

        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement("SELECT company_id FROM CompanyRepresentative WHERE rep_id=?")) {
            ps.setString(1,repId); try (ResultSet rs = ps.executeQuery()) {
                if(rs.next()) {
                    int cid = rs.getInt(1);
                    try (PreparedStatement ins = c.prepareStatement("INSERT INTO Job(company_id,title,description,eligibility,location,salary) VALUES(?,?,?,?,?,?)")) {
                        ins.setInt(1,cid); ins.setString(2,title.getText()); ins.setString(3,desc.getText()); ins.setString(4,elig.getText()); ins.setString(5,loc.getText()); ins.setString(6,salary.getText());
                        ins.executeUpdate(); c.commit(); JOptionPane.showMessageDialog(null,"Job posted");
                    }
                } else JOptionPane.showMessageDialog(null,"Representative not found");
            }
        } catch (SQLException ex) { ex.printStackTrace(); JOptionPane.showMessageDialog(null,"DB error: "+ex.getMessage()); }
    }
}
