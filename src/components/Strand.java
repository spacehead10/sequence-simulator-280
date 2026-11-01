package components;

import components.nucleotide.Nucleotide;
import core.Media;
import org.newdawn.slick.Color;
import org.newdawn.slick.Graphics;

import java.util.Iterator;
import java.util.List;
import java.util.ArrayList;

public class Strand implements Iterable<Nucleotide> {
    private List<Nucleotide> nucleotides;
    private boolean forward;

    public Strand(boolean forward) {
        nucleotides = new ArrayList<>();
        this.forward = forward;
    }

    public Strand(String nucleotideString, boolean forward) {
        this(forward);
        try {
            for (int i = 0; i < nucleotideString.length(); i++) {
                nucleotides.add(new Nucleotide(nucleotideString.substring(i, i + 1)));
            }
        }
        catch (IllegalArgumentException iae) {
            System.err.println(nucleotideString + " is not a valid nucleotide string");
            iae.printStackTrace();
            nucleotides.clear();
        }
    }

    public void drawAsText(float x, float y, Graphics g) {
        g.setColor(Color.white);
        g.setFont(Media.fontMono32);
        if (forward) {
            g.drawString("5'", x, y);
        }
        else {
            g.drawString("3'", x, y);
        }
        x += Media.fontMono32.getWidth("n'"); // Font is monospaced so this is okay

        for (Nucleotide n : nucleotides) {
            n.drawAsText(x, y, g);
            x += Media.fontMono32.getWidth("n"); // Font is monospaced so this is okay
        }

        g.setColor(Color.white);
        if (forward) {
            g.drawString("3'", x, y);
        }
        else {
            g.drawString("5'", x, y);
        }
    }

    public void add(Nucleotide nucleotide) {
        if (forward) {
            nucleotides.add(nucleotide); // 3' end is at the tail of the list
        }
        else {
            nucleotides.addFirst(nucleotide); // 3' end is at the head of the list
        }
    }

    public Nucleotide get(int pos) {
        if (pos < 0 || pos >= nucleotides.size()) {
            throw new IndexOutOfBoundsException("Position " + pos + " is out of bounds for strand of length "
                    + nucleotides.size());
        }

        return nucleotides.get(pos);
    }

    public int length() {
        return nucleotides.size();
    }

    public Strand getComplement() {
        Strand complement = new Strand(!forward);
        for (Nucleotide n : nucleotides) {
            complement.nucleotides.add(n.getComplement());
        }
        return complement;
    }

    @Override
    public Iterator<Nucleotide> iterator() {
        return new StrandIterator();
    }

    private class StrandIterator implements Iterator<Nucleotide> {
        private int i;

        private StrandIterator() {
            i = 0;
        }

        @Override
        public Nucleotide next() {
            Nucleotide n = nucleotides.get(i);
            i++;
            return n;
        }

        @Override
        public boolean hasNext() {
            return i < nucleotides.size();
        }
    }
}
