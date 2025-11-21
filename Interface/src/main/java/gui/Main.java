package gui;

import javax.swing.*;
import java.awt.*;

import Controleur.SalleDeBainControleur;
import Domaine.Forme;
import Domaine.Rectangulaire;
import Domaine.SalleDeBain;
import Inputs.Zoom;
import gui.gui_HeatMyFloor;

public class Main extends JFrame {

    private final SalleDeBainControleur controleur = new SalleDeBainControleur();
   // private final dragController dController = new dragController();
    private final GridPanel grid = new GridPanel(controleur);
    private  RightSidebarPanel sidebar = new RightSidebarPanel(
            controleur,
            grid,
            getLayeredPane() );

    // grid.setTransferHandler(new DragController(controleur, gridPanel));

    // Champs pièce
    private final JTextField tfL  = new JTextField("12", 4);  // largeur (cases)
    private final JTextField tfLo = new JTextField("8",  4);  // longueur (cases)

    // Champs ajout meuble
//    private final JTextField tfNom = new JTextField("Meuble", 6);
    private final javax.swing.JComboBox<String> cbType = new javax.swing.JComboBox<>();
    private final java.util.Map<String, int[]> DEFAULT_SIZES = new java.util.LinkedHashMap<>()
    {
        {
        put("Armoire",        new int[]{3, 3});
        put("Comptoir",       new int[]{3, 3});
        put("Sèche-serviette",new int[]{3, 1});
        put("Plinthe",        new int[]{4, 1});
        put("Convecteur",     new int[]{3, 1});
        put("Calorifère",     new int[]{3, 1});
        }
    };

    private final JTextField tfX   = new JTextField("1", 4);
    private final JTextField tfY   = new JTextField("1", 4);
    private final JTextField tfW   = new JTextField("2", 4);
    private final JTextField tfD   = new JTextField("2", 4);

    // Déplacement
    private final JTextField tfNX = new JTextField("3", 4);
    private final JTextField tfNY = new JTextField("3", 4);

    // Redimension meuble sélectionné
    private final JTextField tfRL = new JTextField("2", 4);
    private final JTextField tfRP = new JTextField("2", 4);

    public Main ()
    {

            super ("HeatMyFloor");
            setDefaultCloseOperation(EXIT_ON_CLOSE);
            setLayout(new BorderLayout());

            // Pièce visible au démarrage
            controleur.creerSalleRect(parse(tfL), parse(tfLo));

            // UI
            add(new JScrollPane(grid), BorderLayout.CENTER);

            // Activer drag & drop depuis la palette
            add(sidebar, BorderLayout.EAST);


            // grid.setTransferHandler(new dragController(palette, controleur.getSalle(),grid, getLayeredPane()));


            // add(buildControls(), BorderLayout.EAST);



            // Remplir la combo avec l’ordre du map:
            for (String type : DEFAULT_SIZES.keySet()) cbType.addItem(type);

    // Quand on change de type, pré-remplir Largeur/Longueur:
            cbType.addActionListener(e -> {
                String t = (String) cbType.getSelectedItem();
                if (t != null) {
                    int[] sz = DEFAULT_SIZES.get(t);
                    if (sz != null) {
                        tfW.setText(String.valueOf(sz[0])); // Largeur
                        tfD.setText(String.valueOf(sz[1])); // Longueur
                    }
                }
            });
    // Déclenche une première fois pour initialiser les champs:
            if (cbType.getItemCount() > 0) cbType.setSelectedIndex(0);


            pack();
            setLocationRelativeTo(null);
            setVisible(true);
    }


    private JPanel row(String label, JComponent field) {
        JPanel r = new JPanel(new FlowLayout(FlowLayout.LEFT));
        r.add(new JLabel(label));
        r.add(field);
        return r;
    }

    private JComponent section(String text) {
        JLabel l = new JLabel(text);
        l.setFont(l.getFont().deriveFont(Font.BOLD, 13f));
        return l;
    }

    private int parse(JTextField tf) {
        return Integer.parseInt(tf.getText().trim());
    }
    private int safeParse(JTextField tf) {
        try { return parse(tf); } catch (Exception e) { return -1; }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(Main::new);
    }
}
