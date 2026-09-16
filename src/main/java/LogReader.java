import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

public class LogReader {

    public LogReadResult read(String filePath) throws IOException {

        LogReadResult result = new LogReadResult();

        Parser parser = new Parser();

        BufferedReader reader = new BufferedReader(
                new FileReader(filePath));

        String line;
        int lineNumber = 1;

        while ((line = reader.readLine()) != null) {

            ParseResult parseResult = parser.parse(line, lineNumber);

            if (parseResult.isValid()) {

                result.addEntry(
                        parseResult.getEntry());

            } else {

                result.addMalformedLine(
                        parseResult.getMalformedLine());
            }

            lineNumber++;
        }

        reader.close();

        return result;
    }
}