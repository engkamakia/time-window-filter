import java.util.ArrayList;

public class Rulebook {

    private ArrayList<Rule> rules;

    public Rulebook() {
        rules = new ArrayList<>();
    }

    public void addRule(Rule rule) {
        rules.add(rule);
    }

    public Rule findRule(String level) {

        for (Rule rule : rules) {

            if (rule.getLevel().equals(level)) {
                return rule;
            }
        }

        return null;
    }

    public ArrayList<Rule> getRules() {
        return rules;
    }
}