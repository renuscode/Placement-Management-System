package placementpack;
import javax.swing.*;
import java.awt.*;
import java.net.URL;

public class CompanyCardPanel extends JPanel {
    private int companyId;
    private String companyName;
    private String logoPath; // classpath path like "/company_logos/tcs.jpg"

    public interface CardListener {
        void onViewDetails(int companyId);
    }

    public CompanyCardPanel(int companyId, String companyName, String logoPath, CardListener listener) {
        this.companyId = companyId;
        this.companyName = companyName;
        this.logoPath = logoPath;

        setPreferredSize(new Dimension(300, 220));
        setLayout(new BorderLayout());
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createLineBorder(Color.DARK_GRAY));

        // logo area
        JLabel logoLabel = new JLabel();
        logoLabel.setHorizontalAlignment(JLabel.CENTER);
        logoLabel.setPreferredSize(new Dimension(300, 120));
        ImageIcon icon = loadLogo(logoPath, 140, 100);
        logoLabel.setIcon(icon);
        add(logoLabel, BorderLayout.NORTH);

        // center name
        JLabel nameLabel = new JLabel("<html><b>" + escape(companyName) + "</b></html>", SwingConstants.CENTER);
        nameLabel.setFont(new Font("SansSerif", Font.PLAIN, 16));
        add(nameLabel, BorderLayout.CENTER);

        // bottom button
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.CENTER));
        bottom.setOpaque(false);
        JButton details = new JButton("View Details");
        bottom.add(details);
        add(bottom, BorderLayout.SOUTH);

        details.addActionListener(e -> {
            if (listener != null) listener.onViewDetails(companyId);
        });
        
        
    }

    private String escape(String s) {
        return s == null ? "" : s;
    }

    private ImageIcon loadLogo(String path, int w, int h) {
        try {
            if (path == null) return new ImageIcon();
            URL url = CompanyCardPanel.class.getResource(path.startsWith("/") ? path : ("/" + path));
            Image img = null;
            if (url != null) {
                img = new ImageIcon(url).getImage();
            } else {
                // try as file path
                img = new ImageIcon(path).getImage();
            }
            if (img == null) return new ImageIcon();
            Image scaled = img.getScaledInstance(w, h, Image.SCALE_SMOOTH);
            return new ImageIcon(scaled);
        } catch (Exception ex) {
            ex.printStackTrace();
            return new ImageIcon();
        }
    }
}


