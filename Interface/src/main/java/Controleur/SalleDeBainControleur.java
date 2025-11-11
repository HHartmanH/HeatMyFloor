package Controleur;

import Domaine.MeublesSansDrain;
import Domaine.Rectangulaire;
import Domaine.SalleDeBain;
import DomaineDTO.FormeType;
import DomaineDTO.MeubleDTO;
import DomaineDTO.SalleDeBainDTO;

import java.util.ArrayList;
import java.util.List;

public class SalleDeBainControleur {
    private SalleDeBain salle;
    private final List<Runnable> listeners = new ArrayList<>();

    /** --------- Création --------- */

    public void creerSalleRect(int width, int length) {
        this.salle = new SalleDeBain(new Rectangulaire(width, length));
        notifier();
    }

    /** --------- DTO mapping --------- */

    private MeubleDTO toDTO(MeublesSansDrain m) {
        return new MeubleDTO(
                m.getId(),
                m.getNom(),
                m.getX(),
                m.getY(),
                m.getLargeur(),
                m.getLongueur()
        );
    }

    private SalleDeBainDTO toDTO() {
        if (salle == null) return null;
        List<MeubleDTO> meubles = salle.getMeubles().stream().map(this::toDTO).toList();
        return new SalleDeBainDTO(FormeType.RECT, salle.getWidth(), salle.getLength(), meubles);
    }

    /** DTO de sortie pour la vue */
    public SalleDeBainDTO getSalle() {
        return toDTO();
    }



    public List<MeubleDTO> getMeubles() {
        return (salle == null)
                ? List.of()
                : salle.getMeubles().stream().map(this::toDTO).toList();
    }

    /** --------- Opérations meubles --------- */

    public boolean ajouterMeuble(String nom, int positionX, int positionY, int largeur, int longueur) {
        if (!checkSalle()) return false;
        try {
            salle.ajouterMeuble(nom, positionX, positionY, largeur, longueur);
            notifier();
            return true;
        } catch (IllegalArgumentException ex) {
            return false;
        }
    }

    public boolean deplacerMeuble(String id, int positionX, int positionY) {
        if (!checkSalle()) return false;
        boolean ok = salle.deplacerMeuble(id, positionX, positionY);
        if (ok) notifier();
        return ok;
    }

    public boolean supprimerMeuble(String id) {
        if (!checkSalle()) return false;
        boolean ok = salle.supprimerMeuble(id);
        if (ok) notifier();
        return ok;
    }


    public boolean redimensionnerMeuble(String id, int largeur, int longueur) {
        if (!checkSalle()) return false;
        boolean ok = salle.redimensionnerMeuble(id, longueur, largeur); // inversion volontaire
        if (ok) notifier();
        return ok;
    }


    // Occupation : délègue à SalleDeBain
    public boolean isCoreCell(int x, int y) {
        return (salle != null) && salle.isCoreCell(x, y);
    }
    public boolean isBufferCell(int x, int y) {
        return (salle != null) && salle.isBufferCell(x, y);
    }
    /** --------- Opérations salle --------- */

    public boolean redimensionnerSalleDeBain(int width, int length) {
        if (!checkSalle()) return false;
        boolean ok = salle.redimensionnerSalleDeBain(width, length);
        if (ok) notifier();
        return ok;
    }

    /** --------- Listeners vue --------- */

    public void onChange(Runnable listener) {
        listeners.add(listener);
    }

    private void notifier() {
        for (Runnable r : listeners) r.run();
    }

    private boolean checkSalle() {
        return salle != null;
    }
}
