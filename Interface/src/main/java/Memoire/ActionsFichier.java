package Memoire;

import Controleur.Controleur;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.io.File;

public class ActionsFichier {

    private ActionsFichier() {}

    private static File dossierParDefaut = trouverDossierSauvegardes();

    //fonction aide chat gpt
    private static File trouverDossierSauvegardes() {
        File dir = new File(System.getProperty("user.dir"));

        // Remonte jusqu’à trouver .git (racine du repo)
        File cur = dir;
        while (cur != null) {
            File git = new File(cur, ".git");
            if (git.exists() && git.isDirectory()) {
                File s = new File(cur, "Sauvegardes");
                if (!s.exists()) s.mkdirs();
                return s;
            }
            cur = cur.getParentFile();
        }

        // Fallback : user.dir / Sauvegardes
        File fallback = new File(dir, "Sauvegardes");
        if (!fallback.exists()) fallback.mkdirs();
        return fallback;
    }

    private static void ensureDirExists(File dir) {
        if (dir != null && !dir.exists()) {
            dir.mkdirs();
        }
    }

    public static boolean actionSauvegarder(Component parent, Controleur controleur, Runnable refreshUI) {
        ensureDirExists(dossierParDefaut);
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Sauvegarder la salle de bain");
        chooser.setFileFilter(new FileNameExtensionFilter("Salle de bain (*.sdb)", "sdb"));
        chooser.setCurrentDirectory(dossierParDefaut);

        int res = chooser.showSaveDialog(parent);
        if(res != JFileChooser.APPROVE_OPTION) return false;

        File file = chooser.getSelectedFile();
        if(file == null) return false;
        if(!file.getName().toLowerCase().endsWith(".sdb")){
            file = new File(file.getParentFile(),file.getName()+".sdb");
        }

        dossierParDefaut = file.getParentFile();
        ensureDirExists(dossierParDefaut);

        try{
            SauvegardeSalleDeBain.enregistrer(file.getAbsolutePath(),controleur);
            if(refreshUI != null) refreshUI.run();
            JOptionPane.showMessageDialog(parent, "Sauvegarde réussie:\n"+file.getAbsolutePath(),"Sauvegarde",JOptionPane.INFORMATION_MESSAGE);
        return true;
        }catch (Exception e){
            JOptionPane.showMessageDialog(parent,"Échec sauvegarde:\n"+e.getMessage(),"Erreur",JOptionPane.ERROR_MESSAGE);
        return false;
        }
    }

    public static boolean actionCharger(Component parent, Controleur controleur, Runnable refreshUI) {
        ensureDirExists(dossierParDefaut);
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Charger la salle de bain");
        chooser.setFileFilter(new FileNameExtensionFilter("Salle de bain (*.sdb)", "sdb"));
        chooser.setCurrentDirectory(dossierParDefaut);

        int res = chooser.showSaveDialog(parent);
        if(res != JFileChooser.APPROVE_OPTION) return false;

        File file = chooser.getSelectedFile();
        if(file == null) return false;

        dossierParDefaut = file.getParentFile();
        ensureDirExists(dossierParDefaut);

        try{
            SauvegardeSalleDeBain.charger(file.getAbsolutePath(),controleur);
            if(refreshUI != null) refreshUI.run();
            JOptionPane.showMessageDialog(parent, "Chargement réussi:\n" + file.getAbsolutePath(),
                    "Chargement", JOptionPane.INFORMATION_MESSAGE);
        return true;
        } catch (Exception e) {
            JOptionPane.showMessageDialog(parent, "Échec chargement:\n" + e.getMessage(),
                    "Erreur", JOptionPane.ERROR_MESSAGE);
        return false;
        }
    }
}
