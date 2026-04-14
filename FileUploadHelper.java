package placementpack;
import javax.swing.*;
import java.io.File;
import java.io.IOException;
import java.nio.file.*;
import java.util.List;
import java.util.regex.Pattern;

public class FileUploadHelper {

    // Upload only JPG/JPEG and return final saved path
    public static String uploadSingleImage(JFrame parent) {
        JFileChooser fc = new JFileChooser();
        int result = fc.showOpenDialog(parent);
        if (result != JFileChooser.APPROVE_OPTION) return null;

        File selected = fc.getSelectedFile();
        String name = selected.getName().toLowerCase();

        if (!(name.endsWith(".jpg") || name.endsWith(".jpeg"))) {
            JOptionPane.showMessageDialog(parent, "Only JPG or JPEG files allowed.");
            return null;
        }

        try {
            Path uploadDir = Paths.get("uploads");
            if (!Files.exists(uploadDir)) Files.createDirectories(uploadDir);

            String cleanName = sanitize(selected.getName());
            String destName = System.currentTimeMillis() + "_" + cleanName;

            Path dest = uploadDir.resolve(destName);
            Files.copy(selected.toPath(), dest, StandardCopyOption.REPLACE_EXISTING);

            JOptionPane.showMessageDialog(parent, "Image uploaded successfully!");
            return dest.toAbsolutePath().toString();

        } catch (IOException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(parent, "Upload failed: " + e.getMessage());
            return null;
        }
    }

    private static String sanitize(String fileName) {
        return fileName.replaceAll("[^a-zA-Z0-9._-]", "_");
    }
}
