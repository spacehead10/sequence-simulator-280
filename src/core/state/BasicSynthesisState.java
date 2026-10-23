package core.state;

import components.Strand;
import components.nucleotide.Nucleotide;
import core.Media;
import org.newdawn.slick.*;
import org.newdawn.slick.state.BasicGameState;
import org.newdawn.slick.state.StateBasedGame;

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

    public void init(GameContainer gc, StateBasedGame sbg) throws SlickException {
        this.sbg = sbg;
        sense = new Strand("ACGTGGGAGTACAAAAGCGCCTTTTCAAGCTCAGGAAGATGTTAGCTTACGTCTGAAGACAACT", true);
        antisense = sense.getComplement();
    }

    public void update(GameContainer gc, StateBasedGame sbg, int delta) throws SlickException {
    }

    public void render(GameContainer gc, StateBasedGame sbg, Graphics g) throws SlickException {
        g.setColor(Color.white);
        g.setFont(Media.font32);
        g.drawString("Sense strand: ", 50, 50);
        // Use "Antisense strand: " width so that the strands are x-aligned
        sense.drawAsText(50 + Media.font32.getWidth("Antisense strand: "), 50, g);

        g.setColor(Color.white);
        g.setFont(Media.font32);
        g.drawString("Antisense strand: ", 50, 50 + Media.fontMono32.getHeight());
        antisense.drawAsText(50 + Media.font32.getWidth("Antisense strand: "), 50 + Media.fontMono32.getHeight(), g);
    }

    public void enter(GameContainer gc, StateBasedGame sbg) throws SlickException {
    }

    public void leave(GameContainer gc, StateBasedGame sbg) {
    }

    public void keyPressed(int key, char c) {
        switch (key) {
            case Input.KEY_ESCAPE:
                System.exit(0);
            default:
        }
    }

    public void mousePressed(int button, int x, int y) {
    }
}
