package Domaine;

import Controleur.Controleur;
import DomaineDTO.MeubleDTO;
import DomaineDTO.NodesDTO;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class Fil {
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

}
