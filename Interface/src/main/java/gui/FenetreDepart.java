/**
 * @file FenetreDepart.java
 * @brief Implante la classe FenetreDepart fournissant des fonctions utilitaires pour
 * construire les fenêtres de démarrage
 */

package gui;

import javax.swing.*;
import java.util.Objects;
import Controleur.Controleur;
import Memoire.ActionsFichier;


public class FenetreDepart extends JFrame {

    private int longueurPiece;
    private int largeurPiece;

    /**
     * @brief Constructeur de la classe FenetreDepart
     */
    public FenetreDepart() {
    }

    /**
     * @return un entier qui représente l'option choisie par l'utilisateur
     * @brief Permet de construire la fenêtre de départ initiale (Charger ou nouvelle)
     */
    public static int optionsPieceFenetre() {

        String[] optionsDepart = {"Charger une pièce existante", "Nouvelle pièce"};

        JFrame frame = new JFrame();

        int panneau = JOptionPane.showOptionDialog(
                frame,
                "Choisir un moyen d'initialiser la pièce",
                "HeatMyFloor - Démarrage",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.QUESTION_MESSAGE,
                null,
                optionsDepart,
                null
        );

        return panneau;
    }


    /**
     * @brief Permet de créer la fenêtre de départ si on choisi de créer une nouvelle pièce.
     * Change également les valeurs de longeur et largeur de la pièce à créer
     */
    public void nouvellePieceFenetre() {


        JTextField newLargeur = new JTextField();
        JTextField newLongueur = new JTextField();

        Object[] inputDimension = {
                "Veuillez entrer les dimensions de la pièce",
                "Largeur :", newLargeur,
                "Longeur :", newLongueur,
        };

        int confirmation = JOptionPane.showOptionDialog(
                this,
                inputDimension,
                "Création d'une nouvelle pièce",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.INFORMATION_MESSAGE,
                null,
                null,
                null
        );

        if (confirmation != JOptionPane.OK_OPTION) {
            nouvellePieceFenetre();
            return;
        }

        String saisieLargeur = newLargeur.getText().trim();
        String saisieLongueur = newLongueur.getText().trim();

        if (saisieLargeur.isEmpty() || saisieLongueur.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Veuillez entrer des valeurs valides",
                    "Erreur",
                    JOptionPane.ERROR_MESSAGE
            );
            nouvellePieceFenetre();
            return;
        }
        try {
            int largeurCases = imperial(saisieLargeur);
            int longueurCases = imperial(saisieLongueur);

            this.largeurPiece = largeurCases;
            this.longueurPiece = longueurCases;


        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(
                    this,
                    e.getMessage(),
                    "Erreur de format",
                    JOptionPane.ERROR_MESSAGE
            );
            nouvellePieceFenetre();
        }
    }

    public static boolean chargerPieceExistante(Controleur controleur) {
        JFrame parent = new JFrame();
        parent.setAlwaysOnTop(true);

        boolean ok = ActionsFichier.actionCharger(parent, controleur, null);

        parent.dispose();
        return ok;
    }

    /**
     * @return La longeur de la pièce à initialiser
     * @brief Permet d'accéder à la longeur de la pièce initialisée
     */
    public int getLongueurPiece() {
        return longueurPiece;
    }

    /**
     * @return La largeur de la pièce à initialiser
     * @brief Permet d'accéder à la largeur de la pièce initialisée
     */
    public int getLargeurPiece() {
        return largeurPiece;
    }

    /**@brief fais avec l'aide de chat GPT et de forum*/
    /**@brief fais avec l'aide de chat GPT et de forum*/
    private int imperial(String input) {
        int feet = 0;
        int demiPouces = 0; // 1" = 2, 1/2" = 1

        // Supprimer tous les espaces
        input = input.replaceAll("\\s+", "");

        // Cas : x'y"1/2
        if (input.matches("\\d+'\\d+\"1/2")) {
            String[] parts = input.split("'");
            feet = Integer.parseInt(parts[0]);

            String reste = parts[1]; // ex: 5"1/2
            String[] sub = reste.split("\"");

            int poucesEntiers = Integer.parseInt(sub[0]);
            demiPouces = poucesEntiers * 2 + 1; // + 1 pour le 1/2
        }
        // Cas : x'1/2
        else if (input.matches("\\d+'1/2")) {
            feet = Integer.parseInt(input.replace("'1/2", ""));
            demiPouces = 1;
        }
        // Cas : x'y"
        else if (input.matches("\\d+'\\d+\"")) {
            String[] parts = input.split("'");
            feet = Integer.parseInt(parts[0]);
            int poucesEntiers = Integer.parseInt(parts[1].replace("\"", ""));
            demiPouces = poucesEntiers * 2;
        }
        // Cas : y"1/2
        else if (input.matches("\\d+\"1/2")) {
            int poucesEntiers = Integer.parseInt(input.replace("\"1/2", ""));
            demiPouces = poucesEntiers * 2 + 1;
        }
        // Cas : y"
        else if (input.matches("\\d+\"")) {
            int poucesEntiers = Integer.parseInt(input.replace("\"", ""));
            demiPouces = poucesEntiers * 2;
        }
        // Cas : 1/2
        else if (input.equals("1/2")) {
            demiPouces = 1;
        }
        // Cas : nombre seul → pieds par défaut (pour la pièce)
        else if (input.matches("\\d+")) {
            feet = Integer.parseInt(input);
        }
        else {
            throw new IllegalArgumentException(
                    "Format invalide. Ex: 2'5\"1/2 , 2'1/2 , 5\"1/2 , 5\" , 1/2 , 10"
            );
        }

        if (feet < 0 || demiPouces < 0) {
            throw new IllegalArgumentException("Les valeurs doivent être positives.");
        }

        // Conversion en cases :
        // 1 pied = 24 cases
        // 1 pouce = 2 cases => 1 demi-pouce = 1 case
        return feet * 24 + demiPouces;
    }


}
