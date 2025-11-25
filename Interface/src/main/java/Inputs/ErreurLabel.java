package Inputs;

import javax.swing.*;

public class ErreurLabel extends JLabel {

    /**
     * @brief Affiche le message d'erreur dans le LJLabel
     * @param erreur Le message à afficher
     */
    public void afficherErreur(String erreur) {
        this.setText(erreur);
    }

    /**
     * @brief Met le JLabel avec une string vide
     */
    public void clearErreur() {
        this.setText("");
    }
}
