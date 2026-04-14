package placementpack;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import java.awt.BorderLayout;
import java.sql.*;
public class PlacedStudentsViewer extends JFrame {
    public PlacedStudentsViewer(JFrame prev) {
        setUndecorated(true); setExtendedState(JFrame.MAXIMIZED_BOTH); setDefaultCloseOperation(EXIT_ON_CLOSE);
        JLabel bg = new JLabel(BackgroundHelper.loadBgFullScreen()); setContentPane(bg); bg.setLayout(new BorderLayout());

        String[] cols = {"Placed ID","RegNo","Name","Company","Position","Salary","Placed On"};
        DefaultTableModel model = new DefaultTableModel(cols,0);
   
        JTable table = new JTable(model);
        bg.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel bottom = new JPanel(); JButton back = new JButton("Back"); bottom.add(back); bg.add(bottom, BorderLayout.SOUTH);
        back.addActionListener(e -> { if(prev!=null) prev.setVisible(true); dispose(); });

        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT placed_id, regno, student_name, company_name, position, salary, placed_on FROM PlacedStudents ORDER BY placed_on DESC");
             ResultSet rs = ps.executeQuery()) {
            while(rs.next()) model.addRow(new Object[]{
            		rs.getInt("placed_id"), 
            		rs.getString("regno"), 
            		rs.getString("student_name"),
            		rs.getString("company_name"), 
            		rs.getString("position"), 
            		rs.getString("salary"),
            		rs.getDate("placed_on")}
            );
          
            if(model.getRowCount()==0) JOptionPane.showMessageDialog(this,"No placed students yet");
        } catch(SQLException ex){ ex.printStackTrace(); JOptionPane.showMessageDialog(this,"DB error: "+ex.getMessage()); }

        setVisible(true);
    }
}

