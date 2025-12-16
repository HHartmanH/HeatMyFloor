package Memoire;

import Controleur.Controleur;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;

public final class Historique {

    private final Controleur controleur;
    private final Deque<CopieSalleDeBain> undo = new ArrayDeque<>();
    private final Deque<CopieSalleDeBain> redo = new ArrayDeque<>();

    private final int limite;

    public Historique(Controleur controleur, int limite) {
        this.controleur = controleur;
        this.limite = limite;
    }

    public void reset(){
        undo.clear();
        redo.clear();
        capturerEtat();
    }

    public void capturerEtat(){
        CopieSalleDeBain copie = SauvegardeSalleDeBain.creerCopie(controleur);
        if(copie == null) return;

        CopieSalleDeBain last = undo.peekLast();
        if(last != null && SauvegardeSalleDeBain.copieEquivalent(last,copie)){
            return;
        }

        undo.addLast(copie);

        if(limite >0){
            while(undo.size()>limite){
                undo.removeFirst();
            }
        }

        redo.clear();
    }

    public boolean canUndo(){
        return undo.size()>1;
    }

    public boolean canRedo(){
        return !redo.isEmpty();
    }

    public boolean undo(){
        if(undo.size()<=1) return false;

        CopieSalleDeBain courant = undo.removeLast();
        redo.addLast(courant);

        CopieSalleDeBain precedent = undo.peekLast();
        SauvegardeSalleDeBain.appliquerCopie(precedent, controleur);
        return true;
    }

    public boolean redo(){
        if(redo.isEmpty()) return false;

        CopieSalleDeBain suivant = redo.removeLast();
        undo.addLast(suivant);
        SauvegardeSalleDeBain.appliquerCopie(suivant, controleur);
        return true;
    }
}
