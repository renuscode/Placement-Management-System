package placementpack;
import java.awt.*;
import javax.swing.*;
import java.io.FileWriter;
import java.io.IOException;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;

public class InterviewScheduler extends JFrame {

    public static String generateInterviewScheduleTXT(
            int appId,
            String regno,
            String studentName,
            String companyName,
            String jobTitle,
            Timestamp interviewDateTime,
            String location
    ) {

        try {
            String folder = "uploads/interviews/";
            java.io.File f = new java.io.File(folder);
            if (!f.exists()) f.mkdirs();

            String filePath = folder + "Interview_" + appId + ".txt";

            FileWriter fw = new FileWriter(filePath);

            fw.write("***********************************************\n");
            fw.write("                 INTERVIEW SCHEDULE\n");
            fw.write("***********************************************\n\n");

            fw.write("Application ID  : " + appId + "\n");
            fw.write("Student Name    : " + studentName + "\n");
            fw.write("Register Number : " + regno + "\n");
            fw.write("Company         : " + companyName + "\n");
            fw.write("Job Title       : " + jobTitle + "\n\n");

            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");

            fw.write("Interview Date  : " + sdf.format(interviewDateTime) + "\n");
            fw.write("Location        : " + location + "\n\n");

            fw.write("Instructions:\n");
            fw.write("- Bring all original documents.\n");
            fw.write("- Report 15 minutes early.\n");
            fw.write("- Maintain dress code.\n");
            fw.write("- Bring your resume.\n\n");

            fw.write("***********************************************\n");
            fw.write("         Please keep this for reference\n");
            fw.write("***********************************************\n");

            fw.close();

            return filePath;

        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }
}
