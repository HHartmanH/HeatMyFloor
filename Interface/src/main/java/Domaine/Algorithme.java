package Domaine;


import org.w3c.dom.Node;

import java.util.*;

public final class Algorithme {


    private Algorithme(){}

    public  static List<Nodes> A_star(SalleDeBain salle, Nodes debut, Nodes fin){
        if (debut == fin) {
            throw new IllegalArgumentException("Les noeud de départ et de fin sont null");
        };

        PriorityQueue<Nodes> pq = new PriorityQueue<>(Comparator.comparingInt(Nodes::getFCost));
        Set<Nodes> vue = new HashSet<>();


        debut.gCost = 0;
        debut.hCost = Heuristic(debut, fin);
        debut.parent = null;
        pq.add(debut);

        while  (!pq.isEmpty()){
            Nodes nodeActuelle = pq.poll();
            vue.add(nodeActuelle);

            if (nodeActuelle == fin){
                return reconstruireChemin(fin);
            }

            List<Nodes> voisins = salle.voisin(nodeActuelle);

            for (Nodes voisin : voisins){
                if (vue.contains(voisin)){
                    continue;
                }

                int meilleurCout = nodeActuelle.gCost + 1;
                if (!pq.contains(voisin) || meilleurCout < voisin.gCost){
                    voisin.gCost = meilleurCout;
                    voisin.hCost = Heuristic(voisin, fin);
                    voisin.parent = nodeActuelle;

                    if (!pq.contains(voisin)){
                        pq.add(voisin);
                    }
                }
            }

        }
        return new ArrayList<>();

    }

    private static List<Nodes> reconstruireChemin(Nodes fin){
        List<Nodes> chemin = new ArrayList<>();
        Nodes nodeActuelle = fin;

        while (nodeActuelle != null ){
            chemin.add(nodeActuelle);
            nodeActuelle = nodeActuelle.parent;
        }

        Collections.reverse(chemin);
        return chemin;
    }

    private static int Heuristic(Nodes node1, Nodes node2){
        return Math.abs(node1.getX() - node2.getX()) + Math.abs(node1.getY() - node2.getY());
    }


}
