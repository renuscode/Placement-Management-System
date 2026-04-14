package placementpack;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.sql.*;
import java.awt.*;
public class CompanyViewer extends JFrame {
    public CompanyViewer(JFrame prev) {
        setUndecorated(true); setExtendedState(JFrame.MAXIMIZED_BOTH); setDefaultCloseOperation(EXIT_ON_CLOSE);
        JLabel bg = new JLabel(BackgroundHelper.loadBgFullScreen()); setContentPane(bg); bg.setLayout(new BorderLayout());
        String[] cols = {"ID","Name","Sector","Location","Contact","Email"};
        DefaultTableModel model = new DefaultTableModel(cols,0);
        JTable table = new JTable(model); add(new JScrollPane(table));
        JPanel bottom = new JPanel(); JButton back = new JButton("Back"); bottom.add(back); bg.add(bottom, BorderLayout.SOUTH);
        back.addActionListener(e -> { if(prev!=null) prev.setVisible(true); dispose(); });

        try(Connection c = DBConnection.getConnection();
            PreparedStatement ps = c.prepareStatement("SELECT company_id, company_name, sector, location, contact_person, contact_email FROM Company ORDER BY company_id");
            ResultSet rs = ps.executeQuery()) {
            while(rs.next()) model.addRow(new Object[]{rs.getInt(1), rs.getString(2), rs.getString(3), rs.getString(4), rs.getString(5), rs.getString(6)});
        } catch(SQLException ex){ ex.printStackTrace(); JOptionPane.showMessageDialog(this,"DB error: "+ex.getMessage()); }
        setVisible(true);
    }
}
