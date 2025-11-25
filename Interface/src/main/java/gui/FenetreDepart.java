package gui;

import javax.swing.*;
import Controleur.Controleur;


public class FenetreDepart extends JFrame {


    public FenetreDepart() {

    }

    /**
     * @brief Permet de construire la fenêtre de départ initiale (Charger ou nouvelle)
     * @return un entier qui représente l'option choisie par l'utilisateur
     */
    public int optionsPieceFenetre(){

        String[] optionsDepart = {"Chargé une pièce existante", "Nouvelle pièce"};

        int panneau = JOptionPane.showOptionDialog(
                this,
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
     * @brief Permet de créer la fenêtre de départ si on choisi de créer une nouvelle pièce
     * @return Une liste contenant les dimensions entrées
     */
    public int[] nouvellePieceFenetre(){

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

        if (confirmation == JOptionPane.OK_OPTION) {
            try {
                int largeur = Integer.parseInt(newLargeur.getText());
                int longeur = Integer.parseInt(newLongeur.getText());

                int[] valeurs  = new int[] {largeur, longeur};
                return valeurs;

            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(
                        this,
                        "Veuillez entrer des valeurs valides",
                        "Erreur",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        }

        return null;
    }
}
