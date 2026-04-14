package placementpack;
import javax.swing.*;
import java.awt.*;

public class CompanyRepresentativeDashboard extends JFrame {
    private final String repId;
    private final JFrame prev;

    public CompanyRepresentativeDashboard(String repId, JFrame prev) {
        this.repId = repId;
        this.prev = prev;
        setUndecorated(true);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JLabel bg = new JLabel(BackgroundHelper.loadBgFullScreen()); setContentPane(bg); bg.setLayout(null);
        JLabel title = new JLabel("Company Rep: " + repId, SwingConstants.CENTER);
        title.setFont(new Font("Serif", Font.BOLD, 32));
        title.setForeground(Color.BLACK);
        title.setBounds(200, 40, 800, 40);
        bg.add(title);

        int x = 80, y = 150, w = 300, h = 60, g = 90;
        JButton viewJobs = new JButton("View Jobs Applicants"); viewJobs.setBounds(x, y, w, h); bg.add(viewJobs); y += g;
        JButton postJob = new JButton("Post New Job"); postJob.setBounds(x, y, w, h); bg.add(postJob); y += g;
        JButton viewPlaced = new JButton("View Placed Students"); viewPlaced.setBounds(x, y, w, h); bg.add(viewPlaced); y += g;
        JButton logout = new JButton("Logout"); logout.setBounds(x, y, w, h); bg.add(logout);

        viewJobs.addActionListener(e -> {
            new RepresentativeJobViewer(repId, this);
            setVisible(false);
        });

        postJob.addActionListener(e -> JobPostingForm.postJobForRep(repId));

        viewPlaced.addActionListener(e -> { new PlacedStudentsViewer(this); setVisible((false)); });
        logout.addActionListener(e -> { if (prev != null) prev.setVisible(true); dispose(); });

        setVisible(true);
    }
}
