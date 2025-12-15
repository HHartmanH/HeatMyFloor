package Memoire;

import Controleur.Controleur;
import java.io.File;

public final class AutoSauvegarde {

    private AutoSauvegarde() {}

    private static File dossierApp(){
        File dir = new File(System.getProperty("user.home"),".heatmyfloor");
        if (!dir.exists()) dir.mkdir();
        return dir;
    }

    public static File fichierAutosauvegarde(){
        return new File(dossierApp(), "autosave.sdb");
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
