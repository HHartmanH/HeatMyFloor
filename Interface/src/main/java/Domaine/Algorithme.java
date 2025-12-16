package Domaine;

import java.util.ArrayList;
import java.util.List;

public final class Algorithme {

    private Algorithme() {}

    public enum Direction {
        HAUT(0, 1), BAS(0, -1), DROITE(1, 0), GAUCHE(-1, 0);

        final int dx, dy;
        Direction(int dx, int dy) { this.dx = dx; this.dy = dy; }
    }

    //Fonction effectuée avec l'aide de Gemini de Google
    public static List<Point> genererSerpentin(SalleDeBain salle, Point depart, int espacement, int longueurMaxPoints) {
        List<Point> chemin = new ArrayList<>();

        Point courant = new Point(depart.getPositionX(), depart.getPositionY());
        chemin.add(courant);

        if (longueurMaxPoints <= 0) return chemin;

        Direction dirScan = Direction.DROITE;
        Direction dirProgression = Direction.HAUT;

        int maxIter = salle.getWidth() * salle.getLength() * 2;
        int iteration = 0;

        while (iteration < maxIter && chemin.size() < longueurMaxPoints + 1) {
            iteration++;

            Point suivant = new Point(courant.getPositionX() + dirScan.dx,
                    courant.getPositionY() + dirScan.dy);

            if (salle.estPositionFilValide(suivant.getPositionX(), suivant.getPositionY())
                    && !contient(chemin, suivant)) {

                if (chemin.size() < longueurMaxPoints + 1) {
                    chemin.add(suivant);
                    courant = suivant;
                } else {
                    break;
                }
            } else {

                boolean virageReussi = false;

                List<Point> bufferVirage = new ArrayList<>();
                Point temp = courant;
                boolean viragePossible = true;

                for (int k = 0; k < espacement; k++) {
                    if (chemin.size() + bufferVirage.size() >= longueurMaxPoints + 1) {
                        viragePossible = false;
                        break;
                    }

                    Point p = new Point(temp.getPositionX() + dirProgression.dx,
                            temp.getPositionY() + dirProgression.dy);

                    if (!salle.estPositionFilValide(p.getPositionX(), p.getPositionY())
                            || contient(chemin, p)) {
                        viragePossible = false;
                        break;
                    }
                    bufferVirage.add(p);
                    temp = p;
                }

                if (viragePossible && !bufferVirage.isEmpty()) {
                    chemin.addAll(bufferVirage);
                    courant = temp;
                    virageReussi = true;
                    dirScan = (dirScan == Direction.DROITE) ? Direction.GAUCHE : Direction.DROITE;
                } else {
                    // ... (Logique de virage plus court - DOIT AUSSI INTÉGRER LA VÉRIFICATION DE LA LIMITE) ...
                    // Si un virage plus court réussit :
                    // ...
                    // virageReussi = true;
                    // ...
                }

                if (!virageReussi) {
                    // ... (Logique d'inversion de progression - DOIT AUSSI INTÉGRER LA VÉRIFICATION DE LA LIMITE) ...

                    // Si la tentative après inversion échoue :
                    // Vraiment bloqué, on arrête
                    if (!virageReussi) { // Vérifier si le virage inversé a réussi
                        break;
                    }
                }
            }
        }

        // S'assurer que le chemin n'a pas dépassé la longueur maximale
        while (chemin.size() > longueurMaxPoints + 1) {
            chemin.remove(chemin.size() - 1); // Retirer le dernier point si on a dépassé
        }


        return chemin;
    }

    private static boolean contient(List<Point> l, Point p) {
        for (Point pt : l) {
            if (pt.getPositionX() == p.getPositionX() && pt.getPositionY() == p.getPositionY())
                return true;
        }
        return false;
    }
}