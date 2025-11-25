/**
 * @file FenetreDepart.java
 * @brief Implante la classe FenetreDepart fournissant des fonctions utilitaires pour
 * construire les fenêtres de démarrage
 */

package gui;

import javax.swing.*;
import java.util.Objects;


public class FenetreDepart extends JFrame {

    private int longeurPiece;
    private int largeurPiece;

    /**
     * @brief Constructeur de la classe FenetreDepart
     */
    public FenetreDepart() {
    }

    /**
     * @brief Permet de construire la fenêtre de départ initiale (Charger ou nouvelle)
     * @return un entier qui représente l'option choisie par l'utilisateur
     */
    public static int optionsPieceFenetre(){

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
    public void nouvellePieceFenetre(){

        JTextField newLargeur = new JTextField();
        JTextField newLongeur = new JTextField();

        Object[] inputDimension = {
                "Veuillez entrer les dimensions de la pièce",
                "Largeur :", newLargeur,
                "Longeur :", newLongeur,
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

        int largeur = 0;
        int longeur = 0;

        if (confirmation == JOptionPane.OK_OPTION && !newLargeur.getText().trim().isEmpty() && !newLongeur.getText().trim().isEmpty()) {
            try {
                largeur = Integer.parseInt(newLargeur.getText());
                longeur = Integer.parseInt(newLongeur.getText());
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(
                        this,
                        "Veuillez entrer des valeurs valides",
                        "Erreur",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        }
        else{
            nouvellePieceFenetre();
        }

        if (largeur != 0 && longeur != 0) {
            this.longeurPiece = longeur;
            this.largeurPiece = largeur;
        }
    }

    /**
     * @brief Permet d'accéder à la longeur de la pièce initialisée
     * @return La longeur de la pièce à initialiser
     */
    public int getLongeurPiece(){
        return longeurPiece;
    }

    /**
     * @brief Permet d'accéder à la largeur de la pièce initialisée
     * @return La largeur de la pièce à initialiser
     */
    public int getLargeurPiece(){
        return largeurPiece;
    }
}
