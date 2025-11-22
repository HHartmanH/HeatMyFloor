package gui;

import Controleur.Controleur;
import Domaine.ElementMobile;
import Domaine.Meublier;
import DomaineDTO.DrainDTO;
import DomaineDTO.MeubleDTO;

import javax.swing.*;
import java.awt.*;
import java.util.LinkedHashMap;
import java.util.Map;

import static java.util.logging.Level.parse;

public class gui_panneauEdition extends JPanel
{
    private final Controleur controleur;
    //    private final DrawingPanel drawing;
    private final JLayeredPane layeredPane;
    private final GridPanel gridPanel;


    // champs communs “Opérations sur la sélection” (pour drains et meubles)
    private final JTextField tfMoveX = new JTextField("9", 4);
    private final JTextField tfMoveY = new JTextField("5", 4);
    private final JTextField tfResizeW = new JTextField("80", 4);
    private final JTextField tfResizeL = new JTextField("60", 4);
    private final JTextField tfResizeDiam = new JTextField("", 4);

    public gui_panneauEdition(Controleur controleur,
                             GridPanel grid,
                             JLayeredPane layeredPane)
    {
        super(new BorderLayout());
        this.controleur = controleur;
        this.gridPanel = grid;
        this.layeredPane = layeredPane;

        setPreferredSize(new Dimension(320, 0));

        JTabbedPane tabs = new JTabbedPane();

        // --- Onglet 1 : Panneau d`édition  ---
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
        AVEC_DRAIN.put("Vanité",   new int[]{3,2});

        sub.addTab("Meubles sans drain",
                makeElementsSubTab("Sans drain", SANS_DRAIN));
        sub.addTab("Meubles avec drain",
                makeElementsSubTab("Avec drain", AVEC_DRAIN));

        elementsRoot.add(sub, BorderLayout.CENTER);
        elementsRoot.add(buildSelectionOpsPanelMeuble(), BorderLayout.SOUTH);

        tabs.addTab("Éléments", elementsRoot);
        add(tabs, BorderLayout.CENTER);
    }

    /** Sous-onglet Éléments : palette + formulaire d’ajout (même contrôleur que le formulaire d’origine). */
    private JComponent makeElementsSubTab(String title, Map<String,int[]> defaults)
    {
        JPanel root = new JPanel();
        root.setLayout(new BoxLayout(root, BoxLayout.Y_AXIS));
        root.add(Box.createVerticalStrut(8));

        // Formulaire simple avec JComboBox (nom pré-rempli)
        JPanel form = new JPanel(new GridLayout(0,2,6,6));
        form.setAlignmentX(LEFT_ALIGNMENT);

        JComboBox<String> cbNom = new JComboBox<>(defaults.keySet().toArray(String[]::new));
        JTextField tfX = new JTextField("5", 4);
        JTextField tfY = new JTextField("2", 4);
        JTextField tfW = new JTextField("3", 4);
        JTextField tfL = new JTextField("3", 4);

        form.add(new JLabel("Nom :"));     form.add(cbNom);
        form.add(new JLabel("x :"));       form.add(tfX);
        form.add(new JLabel("y :"));       form.add(tfY);
        form.add(new JLabel("Largeur :")); form.add(tfW);
        form.add(new JLabel("Longueur :"));form.add(tfL);

        JTextField inputDiametre = null;

        if ("Avec drain".equals(title)){
            inputDiametre = new JTextField("2", 4);

            form.add(new JLabel("Diamètre drain : "));
            form.add(inputDiametre);
        }

        JTextField inputDiamFinal = inputDiametre;

        JButton bAdd = new JButton("Ajouter");
        bAdd.addActionListener(e -> {
            String nom = String.valueOf(cbNom.getSelectedItem());
            try {
                int x = parse(tfX), y = parse(tfY), w = parse(tfW), l = parse(tfL);

                if ("Avec drain".equals(title)) {

                    int diam = parse(inputDiamFinal);
                    if (!controleur.ajouterMeubleDrain(nom, x, y, w, l, diam)) {
                        JOptionPane.showMessageDialog(this,
                                "Placement impossible avec drain (hors salle ou zone tampon)");
                    } else {
                        gridPanel.repaint();
                    }
                } else {

                    if (!controleur.ajouterMeuble(nom, x, y, w, l)) {
                        JOptionPane.showMessageDialog(this,
                                "Placement impossible (hors salle ou zone tampon).");
                    } else {
                        gridPanel.repaint();
                    }
                }
            }catch (NumberFormatException ex) {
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

    /*
    //Panneau "Opérations sur la sélection" pour les drains(redimensionner)
    private JComponent buildSelectionOpsPanelDrain(){
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.add(separator("Opération sur la sélection (Drains)"));

        JPanel ModDiam = new JPanel(new GridLayout(0,2,6,6));
        JButton bDiam = new JButton("Modifier");
        ModDiam.add(new JLabel("new x :")); ModDiam.add(tfResizeDiam);

        bDiam.addActionListener(e -> {
           DrainDTO drain = gridPanel.getDrainCourant();
           try{
               boolean ok = controleur.ModifierTailleDrain(drain.getIdDTO(), parse(tfResizeDiam));
               if (!ok){
                   msg("Erreur lors du changement du diamètre");
               }
               else{
                   gridPanel.repaint();
               }
           } catch (NumberFormatException ex) {
               msg("Entrées  non valides.");
           }
        });

        JPanel row1 = new JPanel(new FlowLayout(FlowLayout.LEFT)); row1.add(ModDiam);   row1.add(bDiam);

        p.add(row1);
        return p;
    }
    */


    //Panneau “Opérations sur la sélection” (déplacer/supprimer/redimensionner)
    private JComponent buildSelectionOpsPanelMeuble()
    {
        JPanel p = new JPanel();
//        MeubleDTO meuble = gridPanel.getMeubleCourant();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.add(separator("Opérations sur la sélection (Meubles)"));

        JPanel move = new JPanel(new GridLayout(0,2,6,6));
        move.add(new JLabel("new x :")); move.add(tfMoveX);
        move.add(new JLabel("new y :")); move.add(tfMoveY);

        JButton bMove = new JButton("Déplacer");
        bMove.addActionListener(e -> {
            MeubleDTO meuble = gridPanel.getMeubleCourant();

            if (meuble == null) { msg("Cliquez d'abord un meuble."); return; }
            try {
                    boolean ok = controleur.deplacerMeuble(meuble.getIdDTO(), parse(tfMoveX), parse(tfMoveY));

                    if (!ok) {msg("Déplacement impossible (hors salle ou zone tampon).");
                    } else {
                        gridPanel.repaint();
                    }
            } catch (NumberFormatException ex) { msg("Entrées non valides."); }
        });

        JButton bDel = new JButton("Supprimer");
        bDel.addActionListener(e -> {
            MeubleDTO meuble = gridPanel.getMeubleCourant();
            if (meuble == null) { msg("Clique d'abord un meuble."); return;}
            if (controleur.supprimerMeubleDrain(meuble.getIdDTO(), meuble.getIdDTO())) gridPanel.clearSelection();
        });

        JPanel resize = new JPanel(new GridLayout(0,2,6,6));
        resize.add(new JLabel("new largeur :"));  resize.add(tfResizeW);
        resize.add(new JLabel("new longueur :")); resize.add(tfResizeL);
        JButton bResize = new JButton("Redimensionner");
        bResize.addActionListener(e -> {
            MeubleDTO meuble = gridPanel.getMeubleCourant();

            if (meuble== null) { msg("Clique d'abord un meuble."); return; }
            try {
                boolean ok = controleur.redimensionnerMeuble(meuble.getIdDTO(), parse(tfResizeW), parse(tfResizeL));
                if (!ok)
                { msg("Taille impossible (hors salle ou zone tampon).");
                }
                else{gridPanel.repaint();}
            } catch (NumberFormatException ex) { msg("Entrées non valides."); }
        });

        JPanel row1 = new JPanel(new FlowLayout(FlowLayout.LEFT)); row1.add(move);   row1.add(bMove);
        JPanel row2 = new JPanel(new FlowLayout(FlowLayout.LEFT)); row2.add(resize); row2.add(bResize);
        JPanel row3 = new JPanel(new FlowLayout(FlowLayout.RIGHT)); row3.add(bDel);

        p.add(row1); p.add(row2); p.add(row3);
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


