package photoadventure;

import java.util.List;

import org.kie.api.KieBase;
import org.kie.api.KieServices;
import org.kie.api.builder.KieBuilder;
import org.kie.api.builder.KieFileSystem;
import org.kie.api.builder.Message;
import org.kie.api.definition.type.FactType;
import org.kie.api.runtime.KieContainer;
import org.kie.api.runtime.KieSession;

public class DroolsEngine {

    private final KieBase kbase;
    private final FactType answerType;
    private final GuiBridge bridge = new GuiBridge();
    private KieSession session;

    public DroolsEngine() {
        KieServices ks = KieServices.Factory.get();
        KieFileSystem kfs = ks.newKieFileSystem();
        // DRL czytamy jawnie jako UTF-8 (polskie znaki)
        kfs.write("src/main/resources/photo.drl",
                ks.getResources().newClassPathResource("photo.drl", "UTF-8"));
        KieBuilder builder = ks.newKieBuilder(kfs).buildAll();
        if (builder.getResults().hasMessages(Message.Level.ERROR)) {
            throw new IllegalStateException(builder.getResults().toString());
        }
        KieContainer container = ks.newKieContainer(ks.getRepository().getDefaultReleaseId());
        kbase = container.getKieBase();
        answerType = kbase.getFactType("photo", "Answer");
    }

    public void start() {
        if (session != null) {
            session.dispose();
        }
        bridge.reset();
        session = kbase.newKieSession();
        session.setGlobal("gui", bridge);
        session.fireAllRules();
    }

    /** Wstawia odpowiedz(i) uzytkownika jako fakty Answer (po jednym na kazda zaznaczona wartosc). */
    public void answer(List<String> values) {
        try {
            Object topic = bridge.getTopic();
            bridge.clearQuestion();
            for (String value : values) {
                Object answer = answerType.newInstance();
                answerType.set(answer, "topic", topic);
                answerType.set(answer, "value", value);
                session.insert(answer);
            }
            session.fireAllRules();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public GuiBridge getBridge() {
        return bridge;
    }
}
