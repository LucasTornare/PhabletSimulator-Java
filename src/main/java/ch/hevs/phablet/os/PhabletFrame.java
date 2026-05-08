package ch.hevs.phablet.os;

import javax.swing.*;


public class PhabletFrame extends JFrame
{
    public PhabletFrame() {
        super("PhabletOS");
        setSize(540,960);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        JPanel PhabletOSBase = new PhabletOSBase();
        this.add(PhabletOSBase);
    }

}
