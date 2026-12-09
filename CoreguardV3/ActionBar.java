import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;
import java.util.function.IntConsumer;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JPanel;

/** Bottom bar of the battle screen: the three abilities plus pause / next wave / end run. */
public class ActionBar extends JPanel {
    private final List<RoundButton> abilityButtons = new ArrayList<>();
    private final RoundButton pauseButton = new RoundButton("PAUSE", Theme.SURFACE2);

    public ActionBar(IntConsumer onAbility, Runnable onPause, Runnable onNext, Runnable onEnd) {
        setBackground(Theme.BG);
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(BorderFactory.createEmptyBorder(4, 14, 12, 14));
        setPreferredSize(new Dimension(480, 120));

        JPanel top = new JPanel(new GridLayout(1, 3, 8, 0));
        top.setOpaque(false);
        for (int i = 0; i < 3; i++) {
            final int index = i;
            RoundButton b = new RoundButton("-", Theme.SURFACE2);
            b.setFont(Theme.BOLD);
            b.addActionListener(e -> onAbility.accept(index));
            abilityButtons.add(b);
            top.add(b);
        }
        top.setPreferredSize(new Dimension(452, 58));
        top.setMaximumSize(new Dimension(Integer.MAX_VALUE, 58));
        add(top);
        add(Box.createVerticalStrut(8));

        JPanel bottom = new JPanel(new GridLayout(1, 3, 8, 0));
        bottom.setOpaque(false);
        pauseButton.addActionListener(e -> onPause.run());
        RoundButton next = new RoundButton("NEXT WAVE", Theme.SURFACE2);
        next.addActionListener(e -> onNext.run());
        RoundButton end = new RoundButton("END RUN", new Color(120, 38, 38));
        end.addActionListener(e -> onEnd.run());
        for (RoundButton b : new RoundButton[]{pauseButton, next, end}) {
            b.setFont(Theme.SMALL_BOLD);
            bottom.add(b);
        }
        bottom.setPreferredSize(new Dimension(452, 34));
        bottom.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        add(bottom);
    }

    /** Called every frame: shows cooldowns and the pause state. */
    public void refresh(GameEngine engine) {
        if (engine == null) return;
        List<Ability> abilities = engine.getAbilities();
        for (int i = 0; i < abilityButtons.size(); i++) {
            Ability a = abilities.get(i);
            RoundButton b = abilityButtons.get(i);
            String name = a.getName().toUpperCase();
            if (!name.equals(b.getText())) b.setText(name);
            b.setSubText(a.isReady() ? a.getKeyLabel() + "  -  READY" : a.getSecondsLeft() + "s");
            b.setBase(a.isReady() ? Theme.lerp(a.getColor(), Color.BLACK, 0.30) : Theme.SURFACE2);
        }
        String p = engine.isPaused() ? "RESUME" : "PAUSE";
        if (!p.equals(pauseButton.getText())) pauseButton.setText(p);
    }
}
