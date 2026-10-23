package components.nucleotide;

import core.Media;
import org.newdawn.slick.Color;
import org.newdawn.slick.Graphics;

public class Nucleotide {
    private final Base base;

    public Nucleotide(String baseLetter) throws IllegalArgumentException {
        baseLetter = baseLetter.toUpperCase();
        base = Base.valueOf(baseLetter);
    }

    public void drawAsText(float x, float y, Graphics g) {
        Color color = switch (base) {
            case A -> Color.green;
            case T -> Color.red;
            case G -> Color.yellow;
            case C -> Color.cyan;
        };
        g.setColor(color);
        g.drawString(base.name(), x, y);
    }

    public String getBase() {
        return base.name();
    }

    public Nucleotide getComplement() {
        return switch (base) {
            case A -> new Nucleotide("T");
            case T -> new Nucleotide("A");
            case G -> new Nucleotide("C");
            case C -> new Nucleotide("G");
        };
    }

    public enum Base {
        A, T, G, C
    }
}
