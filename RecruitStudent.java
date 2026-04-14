package placementpack;
import placementpack.InterviewScheduler;
import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class RecruitStudent extends JFrame {

    private final String repId;
    private final int jobId;
    private final int appId;
    private final JFrame prev;

    JTextField tfDate, tfTime, tfLocation, tfLink;
    JComboBox<String> cbMode;
    JTextArea taNotes;

    public RecruitStudent(String repId, int jobId, int appId, JFrame prev) {
        this.repId = repId;
        this.jobId = jobId;
        this.appId = appId;
        this.prev = prev;

        setUndecorated(true);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JLabel bg = new JLabel(BackgroundHelper.loadBgFullScreen());
        setContentPane(bg);
        bg.setLayout(null);

        JLabel title = new JLabel("Interview Scheduling", SwingConstants.CENTER);
        title.setFont(new Font("Serif", Font.BOLD, 34));
        title.setForeground(Color.WHITE);
        title.setBounds(350, 20, 700, 50);
        bg.add(title);

        int x = 350, y = 120;

        bg.add(lbl("Interview Date (YYYY-MM-DD):", x, y));
        tfDate = box(x + 330, y); y += 60;
        bg.add(tfDate);
        bg.add(lbl("Interview Time (HH:MM):", x, y));
        tfTime = box(x + 330, y); y += 60;
        bg.add(tfTime);

        bg.add(lbl("Interview Location:", x, y));
        tfLocation = box(x + 330, y); y += 60;
        bg.add(tfLocation);

        bg.add(lbl("Mode:", x, y));
        cbMode = new JComboBox<>(new String[]{"Offline", "Online"});
        cbMode.setBounds(x + 330, y, 350, 40);
        cbMode.setFont(new Font("Arial", Font.PLAIN, 18));
        bg.add(cbMode);
        y += 60;

        bg.add(lbl("Meeting Link (If Online):", x, y));
        tfLink = box(x + 330, y); y += 60;
        bg.add(tfLink);

        bg.add(lbl("Additional Notes:", x, y));
        taNotes = new JTextArea();
        taNotes.setFont(new Font("Arial", Font.PLAIN, 18));
        JScrollPane sp = new JScrollPane(taNotes);
        sp.setBounds(x + 330, y, 350, 80);
        bg.add(sp);
        y += 100;

        JButton btnSave = new JButton("Confirm Schedule");
        btnSave.setBounds(x + 150, y, 240, 50);
        bg.add(btnSave);

        JButton btnCancel = new JButton("Cancel");
        btnCancel.setBounds(x - 160, y, 150, 50);
        bg.add(btnCancel);

        btnCancel.addActionListener(e -> {
            prev.setVisible(true);
            dispose();
        });

        btnSave.addActionListener(e -> saveInterview());

        setVisible(true);
    }

    private JLabel lbl(String s, int x, int y) {
        JLabel l = new JLabel(s);
        l.setFont(new Font("Serif", Font.BOLD, 20));
        l.setForeground(Color.WHITE);
        l.setBounds(x, y, 350, 40);
        return l;
    }

    private JTextField box(int x, int y) {
        JTextField t = new JTextField();
        t.setBounds(x, y, 350, 40);
        t.setFont(new Font("Arial", Font.PLAIN, 18));
        return t;
    }

    // =====================================================================
    // SAVE INTERVIEW
    // =====================================================================
    private void saveInterview() {

        try (Connection con = DBConnection.getConnection()) {

            String date = tfDate.getText().trim();
            String time = tfTime.getText().trim();
            String location = tfLocation.getText().trim();

            if (date.isEmpty() || time.isEmpty() || location.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Date, time, and location are required.");
                return;
            }

            String dateTime = date + " " + time + ":00";
            Timestamp ts;

            try {
                ts = Timestamp.valueOf(dateTime);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Invalid date/time format.");
                return;
            }

            // Get regno
            String regno = null;

            PreparedStatement p1 = con.prepareStatement(
                    "SELECT regno FROM Application WHERE app_id=?");
            p1.setInt(1, appId);

            ResultSet rs = p1.executeQuery();
            if (rs.next()) regno = rs.getString("regno");

            if (regno == null) {
                JOptionPane.showMessageDialog(this, "Invalid Application ID");
                return;
            }

            // UPDATE APPLICATION TABLE
            PreparedStatement p2 = con.prepareStatement(
                "UPDATE Application SET status='INTERVIEW SCHEDULED', interview_dt=?, interview_loc=? WHERE app_id=?");

            p2.setTimestamp(1, ts);
            p2.setString(2, location);
            p2.setInt(3, appId);
            p2.executeUpdate();

            con.commit();

            JOptionPane.showMessageDialog(this, "Interview successfully scheduled!");
            //InterviewScheduler.generateInterviewScheduleTXT(appId, regno, regno, regno, regno, ts, regno);

            prev.setVisible(true);
            dispose();

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            ex.printStackTrace();
        }
    }

	
}

