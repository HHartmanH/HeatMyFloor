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

    public static List<Point> genererSerpentin(SalleDeBain salle, Point depart, int espacement) {
        List<Point> chemin = new ArrayList<>();

        if (depart == null || !salle.estPositionFilValide(depart.getPositionX(), depart.getPositionY())) {
            return chemin;
        }

        // Trouver les limites de la zone valide
        int minX = Integer.MAX_VALUE, maxX = Integer.MIN_VALUE;
        int minY = Integer.MAX_VALUE, maxY = Integer.MIN_VALUE;

        for (int x = 0; x < salle.getWidth(); x++) {
            for (int y = 0; y < salle.getLength(); y++) {
                if (salle.estPositionFilValide(x, y)) {
                    if (x < minX) minX = x;
                    if (x > maxX) maxX = x;
                    if (y < minY) minY = y;
                    if (y > maxY) maxY = y;
                }
            }
        }

        if (minX == Integer.MAX_VALUE) return chemin; // Aucune zone valide

        // Commencer du point de départ
        Point courant = new Point(depart.getPositionX(), depart.getPositionY());
        chemin.add(courant);

        Direction dirScan = Direction.DROITE;
        Direction dirProgression = Direction.HAUT;

        // Si on est dans la moitié supérieure, on descend
        if (depart.getPositionY() > (minY + maxY) / 2) {
            dirProgression = Direction.BAS;
        }

        int maxIter = salle.getWidth() * salle.getLength() * 2;
        int iteration = 0;

        while (iteration < maxIter) {
            iteration++;

            // 1. Avancer dans la direction de scan tant que possible
            Point suivant = new Point(courant.getPositionX() + dirScan.dx,
                    courant.getPositionY() + dirScan.dy);

            if (salle.estPositionFilValide(suivant.getPositionX(), suivant.getPositionY())
                    && !contient(chemin, suivant)) {
                chemin.add(suivant);
                courant = suivant;
            } else {
                // 2. On ne peut plus avancer horizontalement, tenter de monter/descendre
                boolean virageReussi = false;

                // Essayer de faire un virage de 'espacement' cellules
                List<Point> bufferVirage = new ArrayList<>();
                Point temp = courant;
                boolean viragePossible = true;

                for (int k = 0; k < espacement; k++) {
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
                    // Inverser la direction de scan
                    dirScan = (dirScan == Direction.DROITE) ? Direction.GAUCHE : Direction.DROITE;
                } else {
                    // Essayer un virage plus court (même 1 cellule)
                    for (int tryEsp = espacement - 1; tryEsp >= 1; tryEsp--) {
                        bufferVirage.clear();
                        temp = courant;
                        viragePossible = true;

                        for (int k = 0; k < tryEsp; k++) {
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
                            break;
                        }
                    }
                }

                if (!virageReussi) {
                    // Essayer d'inverser la direction de progression
                    dirProgression = (dirProgression == Direction.HAUT) ? Direction.BAS : Direction.HAUT;

                    // Réessayer le virage avec la nouvelle direction
                    bufferVirage.clear();
                    temp = courant;
                    viragePossible = true;

                    for (int k = 0; k < espacement; k++) {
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
                        dirScan = (dirScan == Direction.DROITE) ? Direction.GAUCHE : Direction.DROITE;
                    } else {
                        // Vraiment bloqué, on arrête
                        break;
                    }
                }
            }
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