package Domaine;

import Controleur.Controleur;
import DomaineDTO.MeubleDTO;
import DomaineDTO.NodesDTO;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class Fil {
    private List<Point> chemin = new ArrayList<>();

    public void setChemin (List<Point> chemin){
        this.chemin = chemin;
    }
    public List<Point> getChemin(){
        return chemin;
    }
    public double getLongueur(){
        if (chemin.size() < 2) return 0;
        double length = 0;
        for (int i = 0; i < chemin.size()- 1; i++) {
            length += chemin.get(i).distance(chemin.get(i+1));
        }
        return length;
    }

    /*

    a supprimer car ca marchait pas pour la ligne noir (contour)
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
