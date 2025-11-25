package Inputs;

import javax.swing.*;

public class ErreurLabel extends JLabel {

    public void afficherErreur(String erreur) {
        this.setText(erreur);
    }

    public void clearErreur() {
        this.setText("");
    }
}
