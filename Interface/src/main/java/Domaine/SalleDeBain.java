package Domaine;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;


public class SalleDeBain {
    private Forme forme;
    private final List<MeublesSansDrain> meubles;

    /** marge de sécurité (en cellules) autour des meubles */
    private static final int BUFFER = 1;
    /** grille d’occupation des cellules */
    private OccupancyGrid grid;

    public SalleDeBain(Forme forme) {
        if (forme == null) throw new IllegalArgumentException("Forme obligatoire");
        this.forme = forme;
        this.meubles = new ArrayList<>();
        this.grid = new OccupancyGrid(forme.getWidth(), forme.getLength());
    }

    public int getWidth()  { return forme.getWidth(); }
    public int getLength() { return forme.getLength(); }

    public OccupancyGrid getGrid() {
        return grid; }

    private void rebuildGrid() {
        this.grid = new OccupancyGrid(forme.getWidth(), forme.getLength());
        for (MeublesSansDrain m : meubles) {
            grid.markRect(m.getX(), m.getY(), m.getLargeur(), m.getLongueur(), true, BUFFER);
        }
    }
    /** ---------- CRUD meubles ---------- */

    public void ajouterMeuble(String nom, int positionX, int positionY, int largeur, int longueur) {
        // l’intérieur de la pièce
        if (!forme.rectInside(positionX, positionY, largeur, longueur)) {
            throw new IllegalArgumentException("Le meuble dépasse la pièce");
        }
        // zone libre (meubles + tampon)
        if (!grid.isFreeRect(positionX, positionY, largeur, longueur, BUFFER)) {
            throw new IllegalArgumentException("Zone occupée ou trop proche d’un autre meuble");
        }
        // ajout + marquage
        MeublesSansDrain m = new MeublesSansDrain(nom, positionX, positionY, largeur, longueur);
        meubles.add(m);
        grid.markRect(positionX, positionY, largeur, longueur, true, BUFFER);
    }

    public boolean deplacerMeuble(String id, int newX, int newY) {
        Optional<MeublesSansDrain> opt = trouver(id);
        if (opt.isEmpty()) return false;

        MeublesSansDrain m = opt.get();
        int w = m.getLargeur(), l = m.getLongueur();

        // hors salle ?
        if (!forme.rectInside(newX, newY, w, l)) return false;

        // libérer l’ancienne zone, tester la nouvelle, sinon restaurer
        grid.markRect(m.getX(), m.getY(), w, l, false, BUFFER);
        boolean libre = grid.isFreeRect(newX, newY, w, l, BUFFER);
        if (!libre) {
            grid.markRect(m.getX(), m.getY(), w, l, true, BUFFER);
            return false;
        }
        m.setPosition(newX, newY);
        grid.markRect(newX, newY, w, l, true, BUFFER);
        return true;
    }

    public boolean redimensionnerMeuble(String id, int newLongueur, int newLargeur) {
        Optional<MeublesSansDrain> opt = trouver(id);
        if (opt.isEmpty()) return false;
        MeublesSansDrain m = opt.get();

        int x = m.getX(), y = m.getY();

        // vérifier que la nouvelle taille reste dans la salle
        if (!forme.rectInside(x, y, newLargeur, newLongueur)) return false;

        // libérer l’ancienne, tester la nouvelle, sinon restaurer
        grid.markRect(x, y, m.getLargeur(), m.getLongueur(), false, BUFFER);
        boolean libre = grid.isFreeRect(x, y, newLargeur, newLongueur, BUFFER);
        if (!libre) {
            grid.markRect(x, y, m.getLargeur(), m.getLongueur(), true, BUFFER);
            return false;
        }


        m.setDimensions(newLargeur, newLongueur);
        grid.markRect(x, y, newLargeur, newLongueur, true, BUFFER);
        return true;
    }

    public boolean supprimerMeuble(String id) {
        Optional<MeublesSansDrain> opt = trouver(id);
        if (opt.isEmpty()) return false;
        MeublesSansDrain m = opt.get();
        grid.markRect(m.getX(), m.getY(), m.getLargeur(), m.getLongueur(), false, BUFFER);
        return meubles.remove(m);
    }

    /** ---------- Redimension de la pièce ---------- */

    public boolean redimensionnerSalleDeBain(int newWidth, int newLength) {
        if (newWidth <= 0 || newLength <= 0) return false;

        //  simuler la nouvelle forme
        Forme simulation = new Rectangulaire(newWidth, newLength);

        //  s’assurer que tous les meubles restent à l’intérieur
        for (MeublesSansDrain m : meubles) {
            if (!simulation.rectInside(m.getX(), m.getY(), m.getLargeur(), m.getLongueur())) {
                return false;
            }
        }

        //  appliquer la nouvelle forme
        boolean ok = forme.redimensionner(newWidth, newLength);
        if (!ok) return false;

        //  reconstruire la grille et remapper les rectangles (corps + tampon)
        this.grid = new OccupancyGrid(getWidth(), getLength());
        for (MeublesSansDrain m : meubles) {
            grid.markRect(m.getX(), m.getY(), m.getLargeur(), m.getLongueur(), true, BUFFER);
        }
        return true;
    }

    // Dans domain.SalleDeBain


/** Largeur/longueur existent déjà, tu les gardes. */


    /** ---------- Utilitaires ---------- */

    public List<MeublesSansDrain> getMeubles() {
        return Collections.unmodifiableList(meubles);
    }

    private Optional<MeublesSansDrain> trouver(String id) {
        return meubles.stream().filter(m -> m.getId().equals(id)).findFirst();
    }

    // Dans class SalleDeBain (package domain)
    public boolean isCoreCell(int x, int y) {
        return grid != null && grid.isCoreCell(x, y);
    }

    public boolean isBufferCell(int x, int y) {
        return grid != null && grid.isBufferCell(x, y);
    }

}
