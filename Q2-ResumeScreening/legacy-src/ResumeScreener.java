// =====================================================================================
//  LEGACY CODE (BEFORE REFACTORING) - kept only for reference / smell documentation.
//  It is intentionally poor quality. It is NOT part of the Maven build.
// =====================================================================================
import java.io.*;
import java.util.*;

public class ResumeScreener {

    // public mutable state, no encapsulation
    public static ArrayList<String[]> candidates = new ArrayList<>(); // name,email,phone,file,exp,degree
    public static ArrayList<String> shortlisted = new ArrayList<>();
    public static ArrayList<String> rejected = new ArrayList<>();
    public static String log = "";

    // God method: reads file, parses, validates, scores, calls "AI", decides, logs
    public static void screen(String name, String email, String phone, String fileName, String jobSkills) {
        String[] c = new String[6];
        c[0] = name; c[1] = email; c[2] = phone; c[3] = fileName;

        String text = "";
        if (fileName.endsWith(".pdf") || fileName.endsWith(".docx") || fileName.endsWith(".txt")) {
            try {
                BufferedReader br = new BufferedReader(new FileReader(fileName));
                String line;
                while ((line = br.readLine()) != null) text = text + line + "\n";
            } catch (Exception e) {
                // ignore
            }
        }

        int score = 0;
        String[] lines = text.split("\n");
        String skills = "";
        int exp = 0;
        String degree = "";
        for (int i = 0; i < lines.length; i++) {
            if (lines[i].startsWith("Skills:")) skills = lines[i].substring(7);
            if (lines[i].startsWith("Experience:")) exp = Integer.parseInt(lines[i].substring(11).trim());
            if (lines[i].startsWith("Education:")) degree = lines[i].substring(10).trim();
        }
        c[4] = "" + exp; c[5] = degree;

        // duplicated scoring logic #1
        String[] js = jobSkills.split(",");
        for (int i = 0; i < js.length; i++) {
            if (skills.toLowerCase().contains(js[i].trim().toLowerCase())) {
                score = score + 10;
            }
        }
        if (exp > 5) score = score + 30;
        else if (exp > 2) score = score + 20;
        else if (exp > 0) score = score + 10;
        if (degree.equals("PhD")) score = score + 30;
        else if (degree.equals("MS")) score = score + 20;
        else if (degree.equals("BS")) score = score + 10;

        // tightly coupled AI engine
        AIEngine ai = new AIEngine();
        double aiScore = 0;
        try {
            aiScore = ai.evaluate(text);
        } catch (Exception e) {
            aiScore = 0; // swallow
        }
        score = score + (int) (aiScore * 20);

        if (score >= 60) {
            shortlisted.add(name);
            log = log + "Shortlisted " + name + " score " + score + "\n";
        } else {
            rejected.add(name);
            log = log + "Rejected " + name + " score " + score + "\n";
        }
        candidates.add(c);
    }

    // duplicated scoring logic #2 (copy-paste of the above with small differences)
    public static int rescore(String[] c, String text, String jobSkills) {
        int score = 0;
        String skills = "";
        for (String l : text.split("\n")) if (l.startsWith("Skills:")) skills = l.substring(7);
        String[] js = jobSkills.split(",");
        for (int i = 0; i < js.length; i++) {
            if (skills.toLowerCase().contains(js[i].trim().toLowerCase())) score = score + 10;
        }
        int exp = Integer.parseInt(c[4]);
        if (exp > 5) score = score + 30;
        else if (exp > 2) score = score + 20;
        else if (exp > 0) score = score + 10;
        if (c[5].equals("PhD")) score = score + 30;
        else if (c[5].equals("MS")) score = score + 20;
        else if (c[5].equals("BS")) score = score + 10;
        return score;
    }

    public static void main(String[] args) {
        screen("Ali", "ali@mail", "123", "ali.pdf", "java,sql,spring");
        screen("", null, "", "sara.exe", "java,sql,spring");   // crashes or silently passes
        System.out.println(log);
    }
}

class AIEngine {
    public double evaluate(String text) throws Exception {
        if (text.length() == 0) throw new Exception("empty");
        return Math.random();               // non-deterministic, untestable
    }
}
