/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Drawing;
import Controleur.SalleDeBainControleur;
import DomaineDTO.MeubleDTO;
import DomaineDTO.SalleDeBainDTO;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;


/**
 *
 * @author danga
 */
public class DrawingPanel extends JPanel
{
    private final SalleDeBainControleur controleur;
    private String selectedId = null;

    public DrawingPanel(SalleDeBainControleur controleur) {
        this.controleur = controleur;
        setBackground(Color.ORANGE);

        addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                SalleDeBainDTO sdb = controleur.getSalle();
                if (sdb == null) return;

                selectedId = null;
                for (MeubleDTO m : sdb.meubles) {
                    if (e.getX() >= m.x && e.getX() <= m.x + m.largeur &&
                            e.getY() >= m.y && e.getY() <= m.y + m.longueur) {
                        selectedId = m.id;
                        break;
                    }
                }
                repaint();
            }
        });

        controleur.onChange(() -> repaint());
    }

    public String getSelectedId() { return selectedId; }
    public void clearSelection() { selectedId = null; repaint(); }

    @Override protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        SalleDeBainDTO sdb = controleur.getSalle();
        if (sdb == null) return;

        // Dessin de la salle de bain
        g.setColor(Color.BLACK);
        g.drawRect(0, 0, sdb.width, sdb.length);

        // Dessin des meubles
        for (MeubleDTO m : sdb.meubles) {
            if (m.id.equals(selectedId)) {
                g.setColor(new Color(0,0,0,60));
                g.fillRect(m.x, m.y, m.largeur, m.longueur);
                g.setColor(Color.BLACK);
                g.drawRect(m.x, m.y, m.largeur, m.longueur);
            } else {
                g.setColor(new Color(80,140,230,160));
                g.fillRect(m.x, m.y, m.largeur, m.longueur);
                g.setColor(Color.DARK_GRAY);
                g.drawRect(m.x, m.y, m.largeur, m.longueur);
            }
        }
    }

    @Override public Dimension getPreferredSize() {
        return new Dimension(600, 450);
    }


}
