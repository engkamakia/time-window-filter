import java.util.HashMap;

public class Analyzer {

    public AnalysisResult analyze(
            LogReadResult logResult,
            Rulebook rulebook) {

        AnalysisResult result = new AnalysisResult();

        HashMap<String, Integer> activitySummary =
                result.getActivitySummary();

        for (LogEntry entry : logResult.getEntries()) {

            String level = entry.getLevel();

            Rule rule = rulebook.findRule(level);

            if (rule != null) {

                int currentCount =
                        activitySummary.getOrDefault(level, 0);

                activitySummary.put(
                        level,
                        currentCount + 1
                );

                if (rule.getSeverityScore() >= 3) {

                    result.getFlaggedEntries().add(entry);

                    String ip = entry.getSourceIp();

                    result.getSuspiciousIps().put(
                            ip,
                            0
                    );
                }

            } else {

                result.getUnknownPatterns().add(entry);
            }
        }

        for (LogEntry entry : logResult.getEntries()) {

            String ip = entry.getSourceIp();

            if (result.getSuspiciousIps().containsKey(ip)) {

                int currentCount =
                        result.getSuspiciousIps().get(ip);

                result.getSuspiciousIps().put(
                        ip,
                        currentCount + 1
                );
            }
        }

        result.getMalformedLines().addAll(
                logResult.getMalformedLines()
        );

        return result;
    }
}