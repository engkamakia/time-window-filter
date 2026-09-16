import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

public class RulebookReader {

    public Rulebook read(String filePath) throws IOException {

        Rulebook rulebook = new Rulebook();

        BufferedReader reader = new BufferedReader(
                new FileReader(filePath));

        String header = reader.readLine();

        if (header == null) {
            reader.close();
            throw new IOException("Rulebook is empty");
        }

        if (!header.equals("level,severity_score")) {
            reader.close();
            throw new IOException("Invalid rulebook header");
        }

        String line;

        while ((line = reader.readLine()) != null) {

            if (line.trim().isEmpty()) {
                continue;
            }

            String[] fields = line.split(",");

            if (fields.length != 2) {
                reader.close();
                throw new IOException("Invalid rulebook row: " + line);
            }

            String level = fields[0].trim();

            int severityScore;

            try {
                severityScore = Integer.parseInt(fields[1].trim());
            } catch (NumberFormatException e) {
                reader.close();
                throw new IOException(
                        "Invalid severity score: " + line);
            }

            Rule rule = new Rule(level, severityScore);

            rulebook.addRule(rule);
        }

        reader.close();

        return rulebook;
    }
}