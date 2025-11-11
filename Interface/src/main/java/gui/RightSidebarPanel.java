package gui;

import Controleur.SalleDeBainControleur;
import Drawing.DrawingPanel;

import javax.swing.*;
import java.awt.*;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class RightSidebarPanel extends JPanel {

    private final SalleDeBainControleur controleur;
    //    private final DrawingPanel drawing;
    private final JLayeredPane layeredPane;
    private final GridPanel grid;

    // champs communs “Opérations sur la sélection”
    private final JTextField tfMoveX = new JTextField("100", 4);
    private final JTextField tfMoveY = new JTextField("100", 4);
    private final JTextField tfResizeW = new JTextField("80", 4);
    private final JTextField tfResizeL = new JTextField("60", 4);

    public RightSidebarPanel(SalleDeBainControleur controleur,
                             GridPanel grid,
                             JLayeredPane layeredPane) {
        super(new BorderLayout());
        this.controleur = controleur;
        this.grid = grid;
        this.layeredPane = layeredPane;

        setPreferredSize(new Dimension(320, 0));

        JTabbedPane tabs = new JTabbedPane();

        // --- Onglet 1 : Éléments (avec sous-onglets) ---
        JPanel elementsRoot = new JPanel(new BorderLayout(0, 8));
        JTabbedPane sub = new JTabbedPane();

        // Map des tailles par défaut: {nom -> [w,l]}
        Map<String,int[]> SANS_DRAIN = new LinkedHashMap<>();
        SANS_DRAIN.put("Comptoir",       new int[]{3,3});
        SANS_DRAIN.put("Armoire",        new int[]{3,3});
        SANS_DRAIN.put("Sèche-serviette",new int[]{3,1});
        SANS_DRAIN.put("Plinthe",        new int[]{4,1});
        SANS_DRAIN.put("Convecteur",     new int[]{3,1});
        SANS_DRAIN.put("Calorifère",     new int[]{3,1});

        Map<String,int[]> AVEC_DRAIN = new LinkedHashMap<>();
        AVEC_DRAIN.put("Douche",  new int[]{3,3});
        AVEC_DRAIN.put("Bain",    new int[]{3,3});
        AVEC_DRAIN.put("Lavabo",  new int[]{2,2});
        AVEC_DRAIN.put("Toilette",new int[]{2,3});
        AVEC_DRAIN.put("Vanié",   new int[]{3,2}); // ajuste si besoin

        sub.addTab("Meubles sans drain",
                makeElementsSubTab("Sans drain", SANS_DRAIN));
        sub.addTab("Meubles avec drain",
                makeElementsSubTab("Avec drain", AVEC_DRAIN));

        elementsRoot.add(sub, BorderLayout.CENTER);
        elementsRoot.add(buildSelectionOpsPanel(), BorderLayout.SOUTH);

        // --- Onglet 2 : Fil (placer / modifier) ---
        JPanel filRoot = new JPanel(new BorderLayout(0,8));
        JTabbedPane filTabs = new JTabbedPane();
        filTabs.addTab("Placer", placeholder("À venir"));
        filTabs.addTab("Modifier", placeholder("À venir"));
        filRoot.add(filTabs, BorderLayout.CENTER);

        // --- Onglet 3 : Pièce (auto / personnalisée) ---
        JPanel pieceRoot = new JPanel(new BorderLayout(0,8));
        JTabbedPane pieceTabs = new JTabbedPane();
        pieceTabs.addTab("Automatique", buildPieceAutoPanel());
        pieceTabs.addTab("Personnalisée", placeholder(
                "À venir : dessin de pièce irrégulière\n" +
                        "(polygone, clics, validation, etc.)"));
        pieceRoot.add(pieceTabs, BorderLayout.CENTER);

        tabs.addTab("Éléments", elementsRoot);
        tabs.addTab("Fil", filRoot);
        tabs.addTab("Pièce", pieceRoot);

        add(tabs, BorderLayout.CENTER);
    }

    // -------- sous-vues --------

    /** Sous-onglet Éléments : palette + formulaire d’ajout (même contrôleur que le formulaire d’origine). */
    private JComponent makeElementsSubTab(String title, Map<String,int[]> defaults) {
        JPanel root = new JPanel();
        root.setLayout(new BoxLayout(root, BoxLayout.Y_AXIS));

        // Palette drag & drop
        PalettePanel palette = new PalettePanel();
        add(palette, BorderLayout.NORTH);

        grid.setTransferHandler(new DragController(controleur, grid));


        root.add(Box.createVerticalStrut(8));
        root.add(separator("Choisissez un meuble dans la liste ci-dessous"));

        // Formulaire simple avec JComboBox (nom pré-rempli)
        JPanel form = new JPanel(new GridLayout(0,2,6,6));
        form.setAlignmentX(LEFT_ALIGNMENT);

        JComboBox<String> cbNom = new JComboBox<>(defaults.keySet().toArray(String[]::new));
        JTextField tfX = new JTextField("2", 4);
        JTextField tfY = new JTextField("2", 4);
        JTextField tfW = new JTextField("3", 4);
        JTextField tfL = new JTextField("3", 4);

        form.add(new JLabel("Nom :"));     form.add(cbNom);
        form.add(new JLabel("x :"));       form.add(tfX);
        form.add(new JLabel("y :"));       form.add(tfY);
        form.add(new JLabel("Largeur :")); form.add(tfW);
        form.add(new JLabel("Longueur :"));form.add(tfL);

        JButton bAdd = new JButton("Ajouter");
        bAdd.addActionListener(e -> {
            String nom = String.valueOf(cbNom.getSelectedItem());
            try {
                int x = parse(tfX), y = parse(tfY), w = parse(tfW), l = parse(tfL);
                if (!controleur.ajouterMeuble(nom, x, y, w, l)) {
                    JOptionPane.showMessageDialog(this,
                            "Placement impossible (hors salle ou zone tampon).");
                } else {
                    grid.repaint();
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Entrées non valides.");
            }
        });

        JPanel formWrap = new JPanel();
        formWrap.setLayout(new BoxLayout(formWrap, BoxLayout.Y_AXIS));
        formWrap.add(form);
        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnRow.add(bAdd);
        formWrap.add(btnRow);

        root.add(formWrap);
        root.add(Box.createVerticalGlue());
        return root;
    }

    /** Panneau “Opérations sur la sélection” (déplacer/supprimer/redimensionner). */
    private JComponent buildSelectionOpsPanel() {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.add(separator("Opérations sur la sélection"));

        JPanel move = new JPanel(new GridLayout(0,2,6,6));
        move.add(new JLabel("new x :")); move.add(tfMoveX);
        move.add(new JLabel("new y :")); move.add(tfMoveY);
        JButton bMove = new JButton("Déplacer");
        bMove.addActionListener(e -> {
            String id = grid.getSelectedId();
            if (id == null) { msg("Clique d'abord un meuble."); return; }
            try {
                boolean ok = controleur.deplacerMeuble(id, parse(tfMoveX), parse(tfMoveY));
                if (!ok) msg("Déplacement impossible (hors salle ou zone tampon).");
            } catch (NumberFormatException ex) { msg("Entrées non valides."); }
        });

        JButton bDel = new JButton("Supprimer");
        bDel.addActionListener(e -> {
            String id = grid.getSelectedId();
            if (id == null) { msg("Clique d'abord un meuble."); return; }
            if (controleur.supprimerMeuble(id)) grid.clearSelection();
        });

        JPanel resize = new JPanel(new GridLayout(0,2,6,6));
        resize.add(new JLabel("new largeur :"));  resize.add(tfResizeW);
        resize.add(new JLabel("new longueur :")); resize.add(tfResizeL);
        JButton bResize = new JButton("Redimensionner");
        bResize.addActionListener(e -> {
            String id = grid.getSelectedId();
            if (id == null) { msg("Clique d'abord un meuble."); return; }
            try {
                boolean ok = controleur.redimensionnerMeuble(id, parse(tfResizeW), parse(tfResizeL));
                if (!ok) msg("Taille impossible (hors salle ou zone tampon).");
            } catch (NumberFormatException ex) { msg("Entrées non valides."); }
        });

        JPanel row1 = new JPanel(new FlowLayout(FlowLayout.LEFT)); row1.add(move);   row1.add(bMove);
        JPanel row2 = new JPanel(new FlowLayout(FlowLayout.LEFT)); row2.add(resize); row2.add(bResize);
        JPanel row3 = new JPanel(new FlowLayout(FlowLayout.RIGHT)); row3.add(bDel);

        p.add(row1); p.add(row2); p.add(row3);
        return p;
    }

    /** “Pièce / Automatique” – création rectangulaire simple. */
    private JComponent buildPieceAutoPanel() {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));

        JPanel form = new JPanel(new GridLayout(0,2,6,6));
        JTextField tfW = new JTextField("50", 4);
        JTextField tfL = new JTextField("50", 4);
        form.add(new JLabel("Largeur :"));  form.add(tfW);
        form.add(new JLabel("Longueur :")); form.add(tfL);

        JButton bCreate = new JButton("Créer la salle (rect)");
        bCreate.addActionListener(e -> {
            try {
                controleur.creerSalleRect(parse(tfW), parse(tfL));
                grid.repaint();
            } catch (NumberFormatException ex) {
                msg("Entrées non valides.");
            }
        });

        p.add(form);
        JPanel row = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        row.add(bCreate);
        p.add(row);
        p.add(placeholder("Redimension ultérieur via clic droit sur la salle (menu)."));
        return p;
    }

    // ---------- utilitaires UI ----------
    private static JPanel placeholder(String text) {
        JPanel p = new JPanel(new BorderLayout());
        JTextArea ta = new JTextArea(text);
        ta.setEditable(false);
        ta.setOpaque(false);
        p.add(ta, BorderLayout.CENTER);
        return p;
    }
    private static JComponent separator(String title) {
        JPanel wrap = new JPanel(new BorderLayout());
        JLabel l = new JLabel(title);
        l.setFont(l.getFont().deriveFont(Font.BOLD, 13f));
        wrap.add(l, BorderLayout.NORTH);
        wrap.add(new JSeparator(), BorderLayout.SOUTH);
        return wrap;
    }
    private static int parse(JTextField tf) { return Integer.parseInt(tf.getText().trim()); }
    private void msg(String s) { JOptionPane.showMessageDialog(this, s); }
}
