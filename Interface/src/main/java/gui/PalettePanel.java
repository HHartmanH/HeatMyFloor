

package gui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.util.LinkedHashMap;
import java.util.Map;

/** Palette simple de boutons pour “meubles sans drain”. */
public class PalettePanel extends JPanel {

    // Clé = nom du meuble, Valeur = JButton correspondant
    private final Map<String, JButton> buttons = new LinkedHashMap<>();

    public PalettePanel() {
        setLayout(new GridLayout(0, 1, 6, 6));
        setBorder(BorderFactory.createTitledBorder("Palette (Drag & Drop)"));

        addButton("Armoire");
        addButton("Comptoir");
        addButton("Vanité");
        addButton("Convecteur");
        addButton("Plinthe");
        addButton("Sèche-serviette");
    }

    /** Crée un bouton, lui attache l’export DnD (texte) et l’ajoute à la palette. */
    private void addButton(String name) {
        JButton b = new JButton(name);
        b.setFocusPainted(false);


        b.setTransferHandler(new TransferHandler("text"));


        b.addMouseMotionListener(new MouseMotionAdapter() {
            @Override public void mouseDragged(MouseEvent e) {
                JComponent c = (JComponent) e.getSource();
                TransferHandler th = c.getTransferHandler();

                th.exportAsDrag(c, e, TransferHandler.COPY);
            }
        });

        buttons.put(name, b);
        add(b);
    }

    /** Expose la map des boutons (nom → bouton) si besoin (optionnel). */
    public Map<String, JButton> getButtons() {
        return buttons;
    }
}
