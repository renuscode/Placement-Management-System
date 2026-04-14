package placementpack;
import javax.swing.*;
import java.awt.*;
import java.sql.*;
import java.util.ArrayList;

public class ChangeRepresentativeForm extends JFrame {
    private final JFrame prev;

    public ChangeRepresentativeForm(JFrame prev) {
        this.prev = prev;
        setUndecorated(true); setExtendedState(JFrame.MAXIMIZED_BOTH); setDefaultCloseOperation(EXIT_ON_CLOSE);

        JLabel bg = new JLabel(BackgroundHelper.loadBgFullScreen()); setContentPane(bg); bg.setLayout(new BorderLayout());
        JPanel center = new JPanel(new BorderLayout()); bg.add(center, BorderLayout.CENTER);

        DefaultListModel<String> model = new DefaultListModel<>();
        java.util.List<Integer> ids = new ArrayList<>();
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT company_id, company_name FROM Company ORDER BY company_id");
             ResultSet rs = ps.executeQuery()) {
            while(rs.next()){ ids.add(rs.getInt(1)); model.addElement(rs.getInt(1)+": "+rs.getString(2)); }
        } catch(Exception ex){ ex.printStackTrace(); JOptionPane.showMessageDialog(this,"DB error: "+ex.getMessage()); return; }

        JList<String> list = new JList<>(model);
        center.add(new JScrollPane(list), BorderLayout.CENTER);

        JPanel bottom = new JPanel(new GridLayout(0,1));
        JTextField newRepId = new JTextField(); JTextField newName = new JTextField(); JTextField newEmail = new JTextField(); JTextField newPhone = new JTextField();
        bottom.add(new JLabel("New Rep ID:")); bottom.add(newRepId);
        bottom.add(new JLabel("Name:")); bottom.add(newName);
        bottom.add(new JLabel("Email:")); bottom.add(newEmail);
        bottom.add(new JLabel("Phone:")); bottom.add(newPhone);
        JButton apply = new JButton("Apply"); bottom.add(apply);
        bg.add(bottom, BorderLayout.SOUTH);

        apply.addActionListener(e -> {
            int idx = list.getSelectedIndex(); if(idx<0){ JOptionPane.showMessageDialog(this,"Select company"); return; }
            int cid = ids.get(idx);
            String repid = newRepId.getText().trim(), nm = newName.getText().trim(), em = newEmail.getText().trim(), ph = newPhone.getText().trim();
            if(repid.isEmpty()||nm.isEmpty()){ JOptionPane.showMessageDialog(this,"Rep id and name required"); return; }
            try (Connection c = DBConnection.getConnection()) {
                try (PreparedStatement del = c.prepareStatement("DELETE FROM CompanyRepresentative WHERE company_id=?")){ del.setInt(1,cid); del.executeUpdate(); }
                try (PreparedStatement ins = c.prepareStatement("INSERT INTO CompanyRepresentative(rep_id,name,company_id,email,phone,password) VALUES(?,?,?,?,?,?)")) {
                    ins.setString(1, repid); ins.setString(2, nm); ins.setInt(3, cid); ins.setString(4, em); ins.setString(5, ph); ins.setString(6, repid); ins.executeUpdate();
                }
                try (PreparedStatement del2 = c.prepareStatement("DELETE FROM UserLogin WHERE username IN (SELECT rep_id FROM CompanyRepresentative WHERE company_id=?)")) { del2.setInt(1,cid); del2.executeUpdate(); } catch(Exception ignore){}
                try (PreparedStatement up = c.prepareStatement("MERGE INTO UserLogin u USING (SELECT ? username FROM dual) src ON (u.username = src.username) WHEN NOT MATCHED THEN INSERT (username,password,role) VALUES (?,?,'Company Representative')")) {
                    up.setString(1,repid); up.setString(2,repid); up.setString(3,repid); up.executeUpdate();
                }
                c.commit();
                JOptionPane.showMessageDialog(this,"Representative updated for company id "+cid);
            } catch(Exception ex){ ex.printStackTrace(); JOptionPane.showMessageDialog(this,"DB error: "+ex.getMessage()); }
        });

        // Back button in top-right
        JButton back = new JButton("Back");
        JPanel top = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        top.add(back);
        bg.add(top, BorderLayout.NORTH);
        back.addActionListener(e -> { if(prev!=null) prev.setVisible(true); dispose(); });

        setVisible(true);
        
        
    }
}


