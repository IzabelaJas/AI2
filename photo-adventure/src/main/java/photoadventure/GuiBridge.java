package photoadventure;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

/**
 * Most miedzy Drools'em a GUI (globalna zmienna "gui" w pliku DRL).
 * Nie zawiera zadnej tresci pytan ani odpowiedzi - wszystko dostaje z DRL.
 * Klasy Question/Topic/ChoiceType sa zadeklarowane w DRL, wiec czytamy je refleksja.
 */
public class GuiBridge {

    private Object topic;
    private String text;
    private List<String> options;
    private String defaultOption;
    private String choiceType;
    private final List<String> recommendations = new ArrayList<>();

    // wywolywane z regul DRL
    @SuppressWarnings("unchecked")
    public void ask(Object question) {
        topic = read(question, "getTopic");
        text = (String) read(topic, "getFullName");
        options = (List<String>) read(question, "getOptions");
        defaultOption = (String) read(question, "getDefaultOption");
        choiceType = (String) read(read(question, "getChoiceType"), "getFullName");
    }

    // wywolywane z regul DRL
    public void recommend(String assignment) {
        recommendations.add(assignment);
    }

    public boolean hasQuestion() {
        return topic != null;
    }

    public void clearQuestion() {
        topic = null;
    }

    public void reset() {
        topic = null;
        recommendations.clear();
    }

    private static Object read(Object o, String getter) {
        try {
            Method m = o.getClass().getMethod(getter);
            m.setAccessible(true);
            return m.invoke(o);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public Object getTopic() { return topic; }
    public String getText() { return text; }
    public List<String> getOptions() { return options; }
    public String getDefaultOption() { return defaultOption; }
    public String getChoiceType() { return choiceType; }
    public List<String> getRecommendations() { return recommendations; }
}
