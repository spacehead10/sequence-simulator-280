package core.state;

import components.Strand;
import components.nucleotide.Nucleotide;
import core.Main;
import core.Media;
import org.newdawn.slick.*;
import org.newdawn.slick.state.BasicGameState;
import org.newdawn.slick.state.StateBasedGame;

import java.util.NoSuchElementException;

import static core.Main.getScreenWidth;
import static core.Main.getScreenHeight;

public class BasicSynthesisState extends BasicGameState {
    private int id;

    public BasicSynthesisState(int id) {
        this.id = id;
    }

    public int getID() {
        return id;
    }

    private StateBasedGame sbg;

    private Strand sense;
    private Strand antisense;
    private Strand primer;
    private Strand newStrand;
    private DemoStage stage;
    private int animTimer;

    public void init(GameContainer gc, StateBasedGame sbg) throws SlickException {
        this.sbg = sbg;
        sense = new Strand("ACGTGGGAGTACAAAAGCGCCTTTTCAAGCTCAGGAAGATGTTAGCTTACGTCTGAAGACAACT", true);
        antisense = sense.getComplement();
        primer = new Strand("", true);
        newStrand = new Strand("", true);
        for (int i = 0; i < 3; i++) {
            Nucleotide n = antisense.get(i).getComplement();
            primer.add(n);
            newStrand.add(n);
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
            case SEPARATION -> renderSeparation(g);
            case PRIMER_BINDING -> renderPrimerBinding(g);
            case POLYMERASE_BINDING -> renderPolymeraseBinding(g);
            case SYNTHESIS -> renderSynthesis(g);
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
        // draw sense strand
        g.setColor(Color.white);
        g.setFont(Media.font32);
        g.drawString("Sense strand: ", 50, 50);
        // use "Antisense strand: " width so that the strands are x-aligned
        sense.drawAsText(50 + Media.font32.getWidth("Antisense strand: "), 50, g);

        // draw antisense strand
        g.setColor(Color.white);
        g.setFont(Media.font32);
        g.drawString("Antisense strand: ", 50, 50 + Media.fontMono32.getHeight());
        antisense.drawAsText(50 + Media.font32.getWidth("Antisense strand: "), 50 + Media.fontMono32.getHeight(), g);
    }

    private void renderSeparation(Graphics g) {
        // draw sense strand, which stays in place
        g.setColor(Color.white);
        g.setFont(Media.font32);
        g.drawString("Sense strand: ", 50, 50);
        // use "Antisense strand: " width so that the strands are x-aligned
        sense.drawAsText(50 + Media.font32.getWidth("Antisense strand: "), 50, g);

        // draw antisense strand moving away from the sense strand
        g.setColor(Color.white);
        g.setFont(Media.font32);
        float x = 50 + Media.font32.getWidth("Antisense strand: ");
        float y = 50 + Media.fontMono32.getHeight() + 2 * (DemoStage.SEPARATION.timer - animTimer);
        g.drawString("Antisense strand: ", 50, y);
        antisense.drawAsText(x, y, g);
    }

    private void renderPrimerBinding(Graphics g) {
        // we don't care about the sense strand anymore

        // draw antisense strand
        g.setColor(Color.white);
        g.setFont(Media.font32);
        float x = 50 + Media.font32.getWidth("Antisense strand: ");
        float y = 50 + Media.fontMono32.getHeight() + 2 * DemoStage.SEPARATION.timer;
        g.drawString("Antisense strand: ", 50, y);
        antisense.drawAsText(x, y, g);

        // draw primer bound to the start of the antisense strand
        primer.drawAsText(x, y - Media.fontMono32.getHeight(), g);
    }

    private void renderPolymeraseBinding(Graphics g) {
        // draw antisense strand
        g.setColor(Color.white);
        g.setFont(Media.font32);
        float x = 50 + Media.font32.getWidth("Antisense strand: ");
        float y = 50 + Media.fontMono32.getHeight() + 2 * DemoStage.SEPARATION.timer;
        g.drawString("Antisense strand: ", 50, y);
        antisense.drawAsText(x, y, g);

        // draw primer
        primer.drawAsText(x, y - Media.fontMono32.getHeight(), g);

        // draw DNA polymerase, represented as white rounded rectangles for now
        g.setColor(Color.white);
        float w = Media.fontMono32.getWidth(" ") * 4;
        float h = 30;
        // 10 pixel upward correction because there's a weird gap when using arg y: y + Media.fontMono32.getHeight()
        g.fillRoundRect(x + Media.fontMono32.getWidth("3'"), y + Media.fontMono32.getHeight() - 10, w, h, 10);
        g.fillRoundRect(x + Media.fontMono32.getWidth("3'"), y - Media.fontMono32.getHeight() - h, w, h, 10);
    }

    private void renderSynthesis(Graphics g) {
        // draw antisense strand
        g.setColor(Color.white);
        g.setFont(Media.font32);
        float x = 50 + Media.font32.getWidth("Antisense strand: ");
        float y = 50 + Media.fontMono32.getHeight() + 2 * DemoStage.SEPARATION.timer;
        g.drawString("Antisense strand: ", 50, y);
        antisense.drawAsText(x, y, g);

        // add nucleotides to the 3' end of the new strand every 10 frames
        int addInterval = 10;
        // using ==9 instead of ==0 to (a) start immediately and (b) avoid infinite repetition when timer stops at 0
        if (animTimer % addInterval == 9) {
            newStrand.add(antisense.get(newStrand.length()).getComplement());
        }

        // draw new strand
        newStrand.drawAsText(x, y - Media.fontMono32.getHeight(), g);

        // draw DNA polymerase sliding along the strand
        g.setColor(Color.white);
        float w = Media.fontMono32.getWidth(" ") * 4;
        float h = 30;
        float polymeraseX =
                x + Media.fontMono32.getWidth("3'")
                        + (1 - (float) animTimer / DemoStage.SYNTHESIS.timer) * (61 * Media.fontMono32.getWidth("N"));
        g.fillRoundRect(polymeraseX, y + Media.fontMono32.getHeight() - 10, w, h, 10);
        g.fillRoundRect(polymeraseX, y - Media.fontMono32.getHeight() - h, w, h, 10);
    }

    private void drawInstructions(Graphics g) {
        if (animTimer == 0) {
            g.setColor(Color.white);
            String text;
            if (!stage.hasNext()) {
                text = "End of basic synthesis demo. Press [Enter] to go to Sanger sequencing demo.";
            }
            else {
                text = "Press [Enter] to continue.";
            }
            Media.drawAlignedString(text, getScreenWidth() / 2f, getScreenHeight() * 0.9f,
                    Media.CENTER, Media.TOP, Media.font32, g);
        }
    }

    private void nextStage() {
        if (animTimer == 0) {
            if (stage.hasNext()) {
                stage = stage.next();
                animTimer = stage.timer;
            }
            else {
                sbg.enterState(Main.SANGER_ID);
            }
        }
    }

    private enum DemoStage {
        STARTING(0),
        SEPARATION(60),
        PRIMER_BINDING(0),
        POLYMERASE_BINDING(0),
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
