package photoadventure;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.List;

import javax.swing.AbstractButton;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

/** Czysty interfejs - cala tresc pochodzi z Drools'a. */
public class PhotoFrame extends JFrame {

    private final DroolsEngine engine = new DroolsEngine();
    private final GuiBridge bridge = engine.getBridge();

    private final JLabel questionLabel = new JLabel();
    private final JPanel optionsPanel = new JPanel();
    private final JTextArea resultArea = new JTextArea();
    private final JPanel center = new JPanel(new CardLayout());
    private final JButton nextButton = new JButton("Dalej");
    private final JButton restartButton = new JButton("Zacznij od nowa");
    private final List<AbstractButton> choices = new ArrayList<>();

    public PhotoFrame() {
        super("Embark on Your Own Photography Adventure");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(620, 460);
        setLocationRelativeTo(null);

        questionLabel.setBorder(BorderFactory.createEmptyBorder(15, 15, 10, 15));
        optionsPanel.setLayout(new BoxLayout(optionsPanel, BoxLayout.Y_AXIS));
        optionsPanel.setBorder(BorderFactory.createEmptyBorder(5, 25, 5, 15));
        resultArea.setEditable(false);
        resultArea.setLineWrap(true);
        resultArea.setWrapStyleWord(true);
        resultArea.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        center.add(new JScrollPane(optionsPanel), "question");
        center.add(new JScrollPane(resultArea), "result");

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.add(restartButton);
        buttons.add(nextButton);

        add(questionLabel, BorderLayout.NORTH);
        add(center, BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);

        nextButton.addActionListener(e -> onNext());
        restartButton.addActionListener(e -> {
            engine.start();
            refresh();
        });

        engine.start();
        refresh();
    }

    private void onNext() {
        List<String> selected = new ArrayList<>();
        for (AbstractButton b : choices) {
            if (b.isSelected()) {
                selected.add(b.getText());
            }
        }
        if (selected.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Zaznacz co najmniej jedna opcje.");
            return;
        }
        engine.answer(selected);
        refresh();
    }

    private void refresh() {
        CardLayout cards = (CardLayout) center.getLayout();
        if (bridge.hasQuestion()) {
            showQuestion();
            cards.show(center, "question");
        } else {
            showResult();
            cards.show(center, "result");
        }
        revalidate();
        repaint();
    }

    private void showQuestion() {
        questionLabel.setText("<html><body style='width:500px'>" + bridge.getText() + "</body></html>");
        optionsPanel.removeAll();
        choices.clear();
        boolean multi = "CheckBox".equals(bridge.getChoiceType());
        ButtonGroup group = new ButtonGroup();
        for (String option : bridge.getOptions()) {
            AbstractButton b = multi ? new JCheckBox(option) : new JRadioButton(option);
            if (!multi) {
                group.add(b);
            }
            b.setSelected(option.equals(bridge.getDefaultOption()));
            choices.add(b);
            optionsPanel.add(b);
        }
        nextButton.setVisible(true);
        restartButton.setVisible(false);
    }

    private void showResult() {
        questionLabel.setText("Twoje zadania fotograficzne:");
        StringBuilder sb = new StringBuilder();
        for (String r : bridge.getRecommendations()) {
            sb.append("- ").append(r).append("\n\n");
        }
        resultArea.setText(sb.toString());
        resultArea.setCaretPosition(0);
        nextButton.setVisible(false);
        restartButton.setVisible(true);
    }
}
