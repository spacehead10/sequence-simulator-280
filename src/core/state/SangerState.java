package core.state;

import components.Strand;
import core.Media;
import org.newdawn.slick.*;
import org.newdawn.slick.state.BasicGameState;
import org.newdawn.slick.state.StateBasedGame;

import java.util.NoSuchElementException;

import static core.Main.getScreenHeight;
import static core.Main.getScreenWidth;

public class SangerState extends BasicGameState {
    private int id;

    public SangerState(int id) {
        this.id = id;
    }

    public int getID() {
        return id;
    }

    private StateBasedGame sbg;

    private Strand[] sample;
    private Strand[] newStrands;
    private DemoStage stage;
    private int animTimer;

    public void init(GameContainer gc, StateBasedGame sbg) throws SlickException {
        this.sbg = sbg;
        sample = new Strand[8];
        for (int i = 0; i < sample.length; i++) {
            sample[i] = new Strand("TCAAGCTCATG", false);
        }
        newStrands = new Strand[8];
        for (int i = 0; i < newStrands.length; i++) {
            newStrands[i] = new Strand("AGT", true);
        }
        stage = DemoStage.STARTING;
        animTimer = stage.timer;
    }

    public void update(GameContainer gc, StateBasedGame sbg, int delta) throws SlickException {
        if (animTimer > 0) {
            animTimer--;
        }
    }

    public void render(GameContainer gc, StateBasedGame sbg, Graphics g) throws SlickException {
        switch (stage) {
            case STARTING -> renderStarting(g);
//            case SETUP -> renderSetup(g);
//            case SYNTHESIS -> renderSynthesis(g);
        }
        drawInstructions(g);
    }

    public void enter(GameContainer gc, StateBasedGame sbg) throws SlickException {
    }

    public void leave(GameContainer gc, StateBasedGame sbg) {
    }

    public void keyPressed(int key, char c) {
        switch (key) {
            case Input.KEY_ESCAPE -> System.exit(0);
            case Input.KEY_ENTER -> nextStage();
        }
    }

    public void mousePressed(int button, int x, int y) {
    }

    private void renderStarting(Graphics g) {
        // draw sample strands, except we only know a small portion of the sequence (which the primer binds to)
        g.setColor(Color.white);
        g.setFont(Media.font32);
        String unknown = "";
        for (int i = 3; i < sample[0].length(); i++) {
            unknown += "?";
        }
        for (int i = 0; i < sample.length; i++) {
            g.drawString(sample[i].toString().substring(0, 5) + unknown, 50, 50 + 3 * i * Media.font32.getHeight());
        }
    }

    private void drawInstructions(Graphics g) {
        if (animTimer == 0) {
            g.setColor(Color.white);
            String text;
            if (!stage.hasNext()) {
                text = "End of Sanger sequencing demo.";
            }
            else {
                text = "Press [Enter] to continue.";
            }
            Media.drawAlignedString(text, getScreenWidth() / 2f, getScreenHeight() * 0.9f,
                    Media.CENTER, Media.TOP, Media.font32, g);
        }
    }

    private void nextStage() {
        if (animTimer == 0 && stage.hasNext()) {
            stage = stage.next();
            animTimer = stage.timer;
        }
    }

    private enum DemoStage {
        STARTING(0),
        SETUP(0),
        SYNTHESIS(10 * 61);

        private static final DemoStage[] values = values();
        private final int timer;

        DemoStage(int timer) {
            this.timer = timer;
        }

        private DemoStage next() {
            try {
                return values[ordinal() + 1];
            }
            catch (ArrayIndexOutOfBoundsException e) {
                throw new NoSuchElementException();
            }
        }

        private boolean hasNext() {
            return ordinal() < values.length - 1;
        }
    }
}
