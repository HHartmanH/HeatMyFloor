package Memoire;

import Controleur.Controleur;
import java.io.File;

public final class AutoSauvegarde {

    private AutoSauvegarde() {}

    //Fonction aide chatgpt
    private static File dossierAutosauvegarde(){
        File dir = new File(System.getProperty("user.dir"));

        // Remonte jusqu’à trouver .git (racine du repo)
        File cur = dir;
        while (cur != null) {
            File git = new File(cur, ".git");
            if (git.exists() && git.isDirectory()) {
                File s = new File(cur, "AutoSavegarde");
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

    public static File fichierAutosauvegarde(){
        return new File(dossierAutosauvegarde(), "autosave.sdb");
    }

    public static boolean existe(){
        File fichier = fichierAutosauvegarde();
        return fichier.exists() && fichier.isFile();
    }

    public static boolean charger(Controleur controleur){
        try{
            File fichier = fichierAutosauvegarde();
            if(!fichier.exists()) return false;
            SauvegardeSalleDeBain.charger(fichier.getAbsolutePath(),controleur);
            return true;
        }catch(Exception e){
            return false;
        }
    }
    public static boolean sauvegarder(Controleur controleur){
        try{
            File fichier = fichierAutosauvegarde();
            SauvegardeSalleDeBain.enregistrer(fichier.getAbsolutePath(),controleur);
            return true;
        }catch(Exception e){
            return false;
        }
    }
}
