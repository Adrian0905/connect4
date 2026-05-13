package connect4.view;

import connect4.model.Player;

import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;

/**
 * Implements a single slot in the connect4 board. It can be empty (white) or
 * owned by the human player (red) or the machine player (yellow). If it is
 * part of a winning line, it is marked with a black circle.
 */
public class Slot extends JPanel {
    private Player owner;
    private boolean isWinningSlot;

    /**
     * Constructs a new Slot.
     */
    public Slot() {
        setOpaque(false);
    }

    /**
     * Sets the owner of this slot and whether it is part of a winning line.
     *
     * @param owner     the owner of the slot (human, machine or null)
     * @param highlight true if the slot is part of a winning line, false
     *                  otherwise
     */
    public void setOwner(Player owner, boolean highlight) {
        this.owner = owner;
        this.isWinningSlot = highlight;
        repaint();
    }

    /**
     * Paints the slot white if empty, red if owned by the human player,
     * yellow if owned by the machine player and with a black marker if it is
     * part of a winning line.
     *
     * @param g the <code>Graphics</code> object to protect
     */
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;

        int padding = 5;
        int diameter = Math.min(getWidth(), getHeight() - 2 * padding);
        int x = (getWidth() - diameter) / 2;
        int y = (getHeight() - diameter) / 2;

        g2d.setColor(Color.WHITE);
        g2d.fillOval(x, y, diameter, diameter);
        if (owner != null) {
            if (owner == Player.HUMAN) {
                g2d.setColor(Color.RED);
            } else {
                g2d.setColor(Color.YELLOW);
            }
            g2d.fillOval(x, y, diameter, diameter);
        }
        if (isWinningSlot) {
            int marker = diameter / 2;
            int mx = x + (diameter - marker) / 2;
            int my = y + (diameter - marker) / 2;
            g2d.setColor(Color.BLACK);
            g2d.fillOval(mx, my, marker, marker);
        }
    }
}