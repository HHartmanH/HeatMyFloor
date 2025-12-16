package Domaine;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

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
        Set<String> visites = new HashSet<>();
        Point courant = depart;

        boolean directionDroite = true;

        int width = salle.getWidth();
        int length = salle.getLength();

        while (true) {

            String cle = courant.getPositionX() + "," + courant.getPositionY();
            if (visites.contains(cle)) {
                break;
            }

            if (!salle.estPositionFilValide(courant.getPositionX(), courant.getPositionY())) {
                break;
            }

            chemin.add(courant);
            visites.add(cle);

            Point dessous = new Point(
                    courant.getPositionX(),
                    courant.getPositionY() + espacement
            );

            if (estDansPiece(dessous, width, length)
                    && salle.estPositionFilValide(dessous.getPositionX(), dessous.getPositionY())
                    && !visites.contains(dessous.getPositionX() + "," + dessous.getPositionY())) {

                courant = dessous;
                continue;
            }

            Point horizontal = directionDroite
                    ? new Point(courant.getPositionX() + espacement, courant.getPositionY())
                    : new Point(courant.getPositionX() - espacement, courant.getPositionY());

            if (estDansPiece(horizontal, width, length)
                    && salle.estPositionFilValide(horizontal.getPositionX(), horizontal.getPositionY())
                    && !visites.contains(horizontal.getPositionX() + "," + horizontal.getPositionY())) {

                courant = horizontal;
                continue;
            }

            directionDroite = !directionDroite;


            Point haut = new Point(
                    courant.getPositionX(),
                    courant.getPositionY() - espacement
            );

            if (estDansPiece(haut, width, length)
                    && salle.estPositionFilValide(haut.getPositionX(), haut.getPositionY())
                    && !visites.contains(haut.getPositionX() + "," + haut.getPositionY())) {

                courant = haut;
                continue;
            }

            break;
        }

        return chemin;
    }


    private static boolean estDansPiece(Point p, int width, int length) {
        return p.getPositionX() >= 0 && p.getPositionY() >= 0 &&
                p.getPositionX() <= width &&  p.getPositionY() <= length;
    }


}