/**
 * @file FenetreDepart.java
 * @brief Implante la classe FenetreDepart fournissant des fonctions utilitaires pour
 * construire les fenêtres de démarrage
 */

package gui;

import javax.swing.*;
import java.util.Objects;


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
            int[] dimLargeur = parseFeetInch(saisieLargeur);
            int[] dimLongueur = parseFeetInch(saisieLongueur);

            int largeurFeet = dimLargeur[0];
            int largeurInch = dimLargeur[1];
            int longueurFeet = dimLongueur[0];
            int longueurInch = dimLongueur[1];

            // x et y >= 0 sont déjà vérifiés dans parseFeetInch

            this.largeurPiece = largeurFeet * 12 + largeurInch;
            this.longueurPiece = longueurFeet * 12 + longueurInch;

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
    private int[] parseFeetInch(String input) {
        int feet = 0;
        int inch = 0;

        // Supprimer les espaces
        input = input.replaceAll("\\s+", "");

        // Cas : x'y"
        if (input.matches("\\d+'\\d+\"")) {
            String[] parts = input.split("'");
            feet = Integer.parseInt(parts[0]);
            inch = Integer.parseInt(parts[1].replace("\"", ""));
        }
        // Cas : x'
        else if (input.matches("\\d+'")) {
            feet = Integer.parseInt(input.replace("'", ""));
        }
        // Cas : y"
        else if (input.matches("\\d+\"")) {
            inch = Integer.parseInt(input.replace("\"", ""));
        }
        // Cas : nombre seul → pieds par défaut
        else if (input.matches("\\d+")) {
            feet = Integer.parseInt(input);
        } else {
            throw new IllegalArgumentException(
                    "Format invalide. Exemple : 10'5\" ou 10' ou 5\" ou 10"
            );
        }

        if (feet < 0 || inch < 0) {
            throw new IllegalArgumentException("Les valeurs doivent être positives.");
        }

        return new int[]{feet, inch};
    }
}
