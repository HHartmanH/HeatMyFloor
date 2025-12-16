package Domaine;

import Controleur.Controleur;
import DomaineDTO.MeubleDTO;
import DomaineDTO.NodesDTO;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class Fil {
    private List<Point> chemin = new ArrayList<>();
    private int longeur;
    private int espacement = 6;

    public void setChemin (List<Point> chemin){
        this.chemin = chemin;
        this.longeur = getLongueur();
    }
    public List<Point> getChemin(){
        return chemin;
    }

    public int getEspacement(){
        return espacement;
    }

    public void setEspacement(int espacement){
        this.espacement = espacement;
    }

    public int getLongueur(){
        if (chemin.size() < 2) return 0;
        int length = 0;
        for (int i = 0; i < chemin.size()- 1; i++) {
            length += chemin.get(i).distance(chemin.get(i+1));
        }
        return length;
    }


    /*
    à supprimer car ca marchait pas pour la ligne noir (contour)
    private SalleDeBain salle;

    public Fil(SalleDeBain salle, Set<Nodes> nodesOccupees) {
        this.salle = salle;
    }

    public boolean estOccupees(Nodes node){
        return salle.nodesOccupees().contains(node);
    }

    public boolean estDisponibles(Nodes node){
        return salle.nodesDisponibles().contains(node);
    }
*/
}
