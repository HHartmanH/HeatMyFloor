/**
 * @file Controleur.java
 * @brief Classe contrôleur centrale gérant les interactions entre la vue (interface graphique)
 *        et le modèle (SalleDeBain, Meublier, ElementMobile).
 * Cette classe encapsule la logique principale de manipulation des meubles dans la salle de bain :
 * création de la pièce, ajout, suppression et déplacement des meubles.
 * Elle agit comme une couche d'abstraction entre la logique de la pièce et l'interface graphique.
 */
package Controleur;

import Domaine.*;
import DomaineDTO.*;

import java.util.ArrayList;
import java.util.List;

public class Controleur {

    private final List<Runnable> listeners = new ArrayList<>();
    /**
     * @brief Instance courante de la salle de bain contrôlée.
     */
    private SalleDeBain PieceCree;
    private  Meublier meublier;
    private ElementMobile element;
    private Drain drain;
    private Drain drainPlace;
    private boolean nonChauffant = true;
    private boolean sansDrain = true;
    private List<MeubleDTO> listeMeublesDTO;
    private List<DrainDTO> listeDrainDTO;


    /**
     * @brief Crée une nouvelle instance de salle de bain.
     * Cette méthode initialise une salle de bain avec une largeur et une longueur données,
     * et met à jour la référence interne du contrôleur.
     * @param width  Largeur de la salle de bain (en nombre de cases).
     * @param length Longueur de la salle de bain (en nombre de cases).
     * @return L'objet SalleDeBain nouvellement créé.
     */
    public void createSalleDeBain(int width, int length) {
        this.PieceCree = new SalleDeBain(width, length);
        notifier();
    }

    /** Convertiseurs d'objets du domaine en DTO de sortie*/
    private MeubleDTO toDTO(ElementMobile m) {
        return new MeubleDTO(m);
    }
    private DrainDTO toDTO(Drain d){
        return new DrainDTO(d);
    }
    private SalleDeBainDTO toDTO() {
        if (PieceCree == null) return null;
        listeMeublesDTO = PieceCree.getMeubles().stream().map(this::toDTO).toList();
        listeDrainDTO = PieceCree.getDrains().stream().map(this::toDTO).toList();
        return new SalleDeBainDTO(PieceCree.getWidth(), PieceCree.getLength());
    }


    /**
     * @brief Permet de récupérer l'objet SalleDeBain du DTO
     * @return L'objet SalleDeBain en DTO
     */
    public SalleDeBainDTO getSalleDeBain() {
        return toDTO();
    }

    /**
     * @brief Permet de récupérer la liste des meubles présents à partir du DTO
     * @return la liste des meubles présents sous forme de MeubleDTO
     */
    public List<MeubleDTO>  getListeMeubleDTO() {
         return (PieceCree == null)
                 ? List.of()
                 : PieceCree.getMeubles().stream().map(this::toDTO).toList();
    }

    /**
     * @brief Permet de récupérer la liste des drains présents à partir du DTO
     * @return la liste des drains présents sous forme de DrainDTO
     */
    public List<DrainDTO> getListeDrainDTO() {
        return (PieceCree == null)
                ? List.of()
                : PieceCree.getDrains().stream().map(this::toDTO).toList();
    }

    /**
     * @brief Ajoute un meuble dans la salle de bain.
     * Cette méthode instancie un nouvel objet @ref ElementMobile à la position spécifiée,
     * puis le place dans la salle via la méthode @ref SalleDeBain.placerMeuble().
     * @param positionX Coordonnée X du meuble (abscisse).
     * @param positionY Coordonnée Y du meuble (ordonnée).
     * @param  nom correspondant a Élément de l’énumération Meublier représentant le meuble à placer.
     * @param width correspondant a la largeur du meuble;
     * @param length correspondant a la longueur du meuble;
     */
    public boolean ajouterMeuble(String nom, int positionX, int positionY,int width, int length) {
        Point position = new Point(positionX, positionY);

        if (nom == null || nom.isBlank()) return false;
        Meublier meublier = null;

        for (Meublier m : Meublier.values()) {
            if (m.name().equalsIgnoreCase(nom)) {
                meublier = m;
                break;
            }
        }

        if (meublier == null) return false;

        ElementMobile meublePlace = new ElementMobile(position, meublier, width, length);
        Meublier nomMeublier = meublePlace.getMeublier();

        if (nomMeublier.equals(Meublier.SECHESERVIETTE) || nomMeublier.equals(Meublier.CONVECTEUR) ||
                nomMeublier.equals(Meublier.CALORIFÈRE) ){
            meublePlace.setIsChauffant(true);
            meublePlace.setPosition(0,positionY);
        }

        if (nomMeublier.equals(Meublier.THERMOSTAT)){
            meublePlace.setIsThermostat(true);
        }

        try {
            boolean ok = PieceCree.placerMeuble(meublePlace);
            if (ok) {
                recalculerCheminFil();
                notifier();
                return true;
            }
            else{
                return false;
            }
        } catch (IllegalArgumentException ex) {
            return false;
        }
    }

    /**
     * @brief Permet de rajouter des meubles avec drain dans la salle de baion
     * @param nom un String représentant le nom du meuble à ajouter
     * @param positionX Coordonnée X du meuble et du drain (abscisse).
     * @param positionY Coordonnée Y du meuble et du drain (ordonnée).
     * @param width un entier correspondant à la largeur du meuble
     * @param length un entier correspondant à la longeur du meuble
     * @param diametre un entier correspondant au diametre du drain
     * @return un booléen indiquant si le meuble ET le drain ont été ajoutés
     */
    public boolean ajouterMeubleDrain(String nom, int positionX, int positionY, int width, int length, int diametre){
        Meublier meublier = null;

        Point position = new Point(positionX, positionY);

        if (nom == null || nom.isBlank()) return false;
        for (Meublier m : Meublier.values()) {
            if (m.name().equalsIgnoreCase(nom)) {
                meublier = m;
                break;
            }
        }
        if (meublier == null) return false;

        ElementMobile meublePlace = new ElementMobile(position, meublier, width, length);
        meublePlace.setIsDrain(true);
         drainPlace = new Drain(position, diametre);
            meublePlace.setDrain(drainPlace);

        try{
            boolean meubleDrain = PieceCree.placerMeubleDrain(drainPlace, meublePlace);
            if (meubleDrain) {
                notifier();
                return true;
            }
            else{
                return false;
            }
        } catch (IllegalArgumentException ex) {
            return false;
        }

    }


    /**
     * @brief Permet de trouver un meuble dans la liste des meubles placés
     * @param id_meuble un String représentant l'identifiant unique possédé par le meuble recherché
     * @return un objet ElementMobile qui représente le meuble recherché
     */
    private ElementMobile findMeuble(String id_meuble) {

        for(ElementMobile e : PieceCree.getMeubles())
        {
            if (e.getId().equals(id_meuble)){
                element=e;
                break;
            }
            else{
                element = null;
            }
        }
        return element;
    }

    /**
     * @brief Permet de trouver un drain dans la liste des drain placés
     * @param id_drain un String représentant l'identifiant unique possédé par le meuble recherché
     * @return un objet Drain qui représente le drain recherché
     */
    private Drain findDrain(String id_drain) {

        if (id_drain == null) return null;

        for (Drain d : PieceCree.getDrains()) {
            if (d.getId().equals(id_drain)) {
                drain = d;
                return drain;
            }
        }
        return null;
    }

    /**
     * @brief Supprime un meuble ainsi que son drain de la salle de bain
     * @param id_meuble un String indiquant l'identifiant du meuble
     * @param id_drain  un String indiquant l'identifiant du drain à supprimer
     * @return Un boolean indiquant si la suppression a été effectuée avec succès ou non
     */
    public boolean supprimerMeubleDrain(String id_meuble, String id_drain) {
        element = findMeuble(id_meuble);
        drain = findDrain(id_drain);
        boolean ok = false;
        if (drain == null){
            ok = PieceCree.enleverMeuble(element);
        }
        else{
            ok = PieceCree.enleverMeubleDrain(element, drain);
        }
        if (ok) {
            recalculerCheminFil();
            notifier();
        }
        return ok;
    }


    /**
     * @brief Permet de déplacer un meuble déjà présent dans la pièce
     * @param idMeuble un string représentant l'identifiant du meuble
     * @param newX la nouvelle position X du meuble
     * @param newY la nouvelle position Y du meuble
     * @return un boolean indiquant si le meuble à bien été déplacé
     */
    public boolean deplacerMeuble(String idMeuble, int newX, int newY) {
        ElementMobile m = findMeuble(idMeuble);
        if (m == null) return false;

        boolean ok = PieceCree.modifierPositionMeuble(m, newX, newY);
        if (ok) {
            recalculerCheminFil();
            notifier();
        }
        return ok;
    }


    /**
     * @brief Permet de modifier les dimensions d'un meuble
     * @param id_meuble un string indiquant le nom du meuble
     * @param newWidth un entier indiquant la nouvelle largeur du meuble
     * @param newLength un entier indiquant la nouvelle longeur du meuble
     * @return Un booléen indiquant si le meuble a bine été redimensionné ou non
     */
    public boolean redimensionnerMeuble(String id_meuble, int newWidth, int newLength)
    {
        for(ElementMobile e : PieceCree.getMeubles())
        {
            if (e.getId().equals(id_meuble)) { element=e;}
        }
        boolean ok = PieceCree.modifierTailleMeuble(element, newWidth, newLength);
        if(ok) {
            recalculerCheminFil();
            notifier();
        }
        return ok;
    }

    /**
     * @brief Permet de modifier les dimensions de la salle de bain
     * @param newWidth un entier indiquant la nouvelle largeur de la salle de bain
     * @param newLength un entier indiquant la nouvelle longeur de la salle de bain
     * @return un booléen indiquant si la redimension s'est effectuée avec succès
     */
    public boolean redimensionnerSalleDeBain(int newWidth, int newLength) {
       boolean ok= PieceCree.redimensionnerSalle(newWidth, newLength);
       if(ok) {
           recalculerCheminFil();
           notifier();
       }
       return ok;
    }

    /**
     * @brief Permet de déplacer un drain qui se trouve déjà dans la salle de bain
     * @param idDrain un String qui représente l'identifiant du drain
     * @param newPositionX un entier représentant la coordonnée X du meuble (abscisse).
     * @param newPositionY un entier représentant la coordonnée Y du meuble (ordonnée).
     * @return un boolean indiquant si le drain a été déplacé avec succès ou non
     */
    public boolean deplacerDrain(String idDrain, int newPositionX, int newPositionY) {
        Drain drainDeplace = findDrain(idDrain);
        ElementMobile meuble = findMeuble(idDrain);

        if (!(newPositionX + meuble.getWidth() <  PieceCree.getWidth() &&  newPositionY + meuble.getLength() < PieceCree.getLength())){
            System.out.println("Erreur iciiiii");
            return false;
        }
        boolean ok = PieceCree.modifierPositionDrain(drainDeplace, newPositionX, newPositionY);
        if (ok) {
            recalculerCheminFil();
            notifier();
        }
        return ok;
    }

    /**
     * @brief Permet de déplacer un drain dans un mur
     * @param idDrain l'identifiant unique du drain à déplacer dans le mur
     * @return un boolean indiquant si le drain est bien déplacé dans le mur
     */
    public boolean drainMur(String idDrain, String direction) {

        Drain drain= findDrain(idDrain);
        ElementMobile meuble = findMeuble(idDrain);

        return PieceCree.drainMur(drain, meuble, direction);
    }

    /**
     * @brief Permet de modifier la taille d'un drain déjà placé
     * @param idDrain un String représentant l'identifiant unique du drain à modifier
     * @param newDiam un entier représentant le nouveau diamètre du drain
     * @return un boolean indiquant si le drain a bien été redimensionné
     */
    public boolean ModifierTailleDrain(String idDrain, int newDiam){

        Drain drainModif = findDrain(idDrain);

        boolean ok = PieceCree.ModifierTailleDrain(drainModif, newDiam);
        if (ok) {
            recalculerCheminFil();
            notifier();
        }
        return ok;
    }

    /** --------- Listeners vue --------- */
    public void onChange(Runnable listener) {
        listeners.add(listener);
    }

    private void notifier() {
        for (Runnable r : listeners) r.run();
    }

    public NodesDTO getNode(int x, int y)
    {
        return new NodesDTO(PieceCree.getNode(x, y));
    }

    public boolean redimensionnerDrain(String id_drain , int diametreDrain)
    {
        for(Drain d : PieceCree.getDrains())
        {
            if (d.getId().equals(id_drain)) { drainPlace=d;}
        }
        boolean ok = PieceCree.ModifierTailleDrain(drainPlace, diametreDrain);
        if(ok) {
            recalculerCheminFil();
            notifier();
        }
        return ok;
    }

    public boolean appliquerFormeIrreguliere(List <Domaine.Point> sommets){
        if (PieceCree == null) return false;

        boolean ok = PieceCree.appliquerFormeIrreguliere(sommets);
        if (ok) {
            recalculerCheminFil();
            notifier();
        }
        return ok;
    }

    public List<Domaine.Point> getFormeIrreguliere(){
        if (PieceCree == null) return null;
        return PieceCree.getFormeIrreguliere();
    }

// Sectionn aidee par ChatGPT pour le maintient des imntersection a une distance minimale de 3" des murs et de le membrane,
public boolean setMembrane(int spacing, int offX, int offY,
                           int originX, int originY, int memW, int memL) {
    final int RIM_IN_MEMBRANE = 3;   // bord interne de la membrane réservé au fil
    final int RIM_WALLS       = 3;   // distance mini aux murs pour les intersections

    int roomW = PieceCree.getWidth();
    int roomL = PieceCree.getLength();


    int sp = Math.max(1, spacing);
    if (memW < 2 * RIM_IN_MEMBRANE + 1 || memL < 2 * RIM_IN_MEMBRANE + 1) return false;
    if (originX < 0 || originY < 0) return false;

    //  intersections à l’intérieur de la membrane (après bord interne de 3")
    int rx0 = originX + RIM_IN_MEMBRANE;
    int ry0 = originY + RIM_IN_MEMBRANE;
    int rx1 = originX + memW - 1 - RIM_IN_MEMBRANE;
    int ry1 = originY + memL - 1 - RIM_IN_MEMBRANE;

    // congruence du maillage :
    //    les intersections vérifient (x - originX - offX) % spacing == 0  et idem pour y
    int baseX = originX + offX;
    int baseY = originY + offY;

    // helpers : plus petite/grande valeur dans [min..max] congrue à base (mod sp)
    java.util.function.IntBinaryOperator fm = Math::floorMod;

    // première intersection ≥ rx0 avec la bonne congruence
    int xFirst = rx0 + fm.applyAsInt(baseX - rx0, sp);
    // dernière intersection ≤ rx1 avec la bonne congruence
    int xLast  = rx1 - fm.applyAsInt(rx1 - baseX, sp);
    // idem pour Y
    int yFirst = ry0 + fm.applyAsInt(baseY - ry0, sp);
    int yLast  = ry1 - fm.applyAsInt(ry1 - baseY, sp);

    // si aucune intersection ne “tombe” dans la fenêtre, on peut
    //    accepter ou refuser.
    //    Mais on doit s’assurer que, s'il y aintersections, elles respectent 3" aux murs.
    boolean hasX = xFirst <= rx1 && xFirst >= rx0;
    boolean hasY = yFirst <= ry1 && yFirst >= ry0;
    boolean hasAny = hasX && hasY; // au moins un point (xFirst, yFirst) existe

    if (hasAny) {
        // contraintes murs : toute intersection doit rester à ≥ 3" des murs
        //    -> on valide le premier et le dernier dans chaque axe
        if (xFirst < RIM_WALLS || yFirst < RIM_WALLS) return false;
        if (xLast  > (roomW - 1 - RIM_WALLS) || yLast > (roomL - 1 - RIM_WALLS)) return false;
    }

    //  SI tout est good,appliquer
    var cfg = new Membrane.Config();
    cfg.espacement  = sp;
    cfg.decalageX   = offX;
    cfg.decalageY   = offY;
    cfg.originMemX  = originX;
    cfg.originMemY  = originY;
    cfg.memWidth    = memW;
    cfg.memLength   = memL;

    PieceCree.setMembraneConfig(cfg);
    PieceCree.regenMembraneSurface();
    notifier();
    return true;
}


    public void regenMembrane() {
        if (PieceCree.getMembrane().isDirty()) {
            PieceCree.regenMembraneSurface();
            notifier();
        }
    }

    public MembraneDTO getMembraneDTO() {
        var mem = PieceCree.getMembrane();
        var cfg = mem.config();
        int W = PieceCree.getWidth(), H = PieceCree.getLength();

        boolean[][] mask = mem.mask();
        java.util.List<MembraneDTO.Cell> cells = new java.util.ArrayList<>();
        for (int x=0; x<W; x++)
            for (int y=0; y<H; y++)
                if (mask[x][y]) cells.add(new MembraneDTO.Cell(x,y));

        return new MembraneDTO(
                cfg.originMemX, cfg.originMemY, cfg.memWidth, cfg.memLength,
                cfg.espacement, cfg.decalageX, cfg.decalageY,
                W, H,
                cells, mask
        );
    }
    public List<Point> getCheminFil() {
        if (PieceCree == null || PieceCree.getFil() == null) {
            return new ArrayList<>();
        }
        return PieceCree.getFil().getChemin();
    }

    public void genererFil(int espacement, int longeurFil) {
        if (PieceCree == null) return;

        Point thermostat = PieceCree.trouverThermostat();
        if (thermostat == null) return;

        Point departValide = null;
        boolean trouve = false;
        int rayonMax = 50;

        for (int r = 1; r <= rayonMax && !trouve; r++) {
            for (int dx = -r; dx <= r; dx++) {
                for (int dy = -r; dy <= r; dy++) {
                    if (Math.abs(dx) != r && Math.abs(dy) != r) continue;
                    int tx = thermostat.getPositionX() + dx;
                    int ty = thermostat.getPositionY() + dy;

                    if (PieceCree.estPositionFilValide(tx, ty)) {
                        departValide = new Point(tx, ty);
                        trouve = true;
                        break;
                    }
                }
                if (trouve) break;
            }
        }

        if (departValide == null) return;

        List<Point> chemin = Algorithme.genererSerpentin(PieceCree, departValide, espacement, longeurFil);

        connecterThermostat(chemin, thermostat, departValide);

        PieceCree.setCheminFil(chemin);
        notifier();
    }

    /**
     * Cette méthode FORCE le fil à sortir du mur perpendiculairement
     * avant de tenter de rejoindre le serpentin.
     */
    private void connecterThermostat(List<Point> chemin, Point thermostat, Point debutSerpentin) {
        List<Point> sortieMur = new ArrayList<>();
        sortieMur.add(thermostat);

        Point courant = new Point(thermostat.getPositionX(), thermostat.getPositionY());
        int width = PieceCree.getWidth();
        int length = PieceCree.getLength();

        if (courant.getPositionX() < 3) {
            while (courant.getPositionX() < 3) {
                courant = new Point(courant.getPositionX() + 1, courant.getPositionY());
                sortieMur.add(courant);
            }
        }
        else if (courant.getPositionX() >= width - 3) {
            while (courant.getPositionX() >= width - 3) {
                courant = new Point(courant.getPositionX() - 1, courant.getPositionY());
                sortieMur.add(courant);
            }
        }

        if (courant.getPositionY() < 3) {
            while (courant.getPositionY() < 3) {
                courant = new Point(courant.getPositionX(), courant.getPositionY() + 1);
                sortieMur.add(courant);
            }
        }
        else if (courant.getPositionY() >= length - 3) {
            while (courant.getPositionY() >= length - 3) {
                courant = new Point(courant.getPositionX(), courant.getPositionY() - 1);
                sortieMur.add(courant);
            }
        }

        int stepX = Integer.compare(debutSerpentin.getPositionX(), courant.getPositionX());
        if (stepX != 0) {
            for (int x = courant.getPositionX() + stepX; x != debutSerpentin.getPositionX() + stepX; x += stepX) {
                // Sécurité pour ne pas dépasser
                if (Math.abs(x - courant.getPositionX()) > Math.abs(debutSerpentin.getPositionX() - courant.getPositionX())) break;
                sortieMur.add(new Point(x, courant.getPositionY()));
            }
            courant = new Point(debutSerpentin.getPositionX(), courant.getPositionY());
        }

        int stepY = Integer.compare(debutSerpentin.getPositionY(), courant.getPositionY());
        if (stepY != 0) {
            for (int y = courant.getPositionY() + stepY; y != debutSerpentin.getPositionY() + stepY; y += stepY) {
                if (Math.abs(y - courant.getPositionY()) > Math.abs(debutSerpentin.getPositionY() - courant.getPositionY())) break;
                sortieMur.add(new Point(courant.getPositionX(), y));
            }
        }

        chemin.addAll(0, sortieMur);
    }

    public boolean scalePiece(double scaleX, double scaleY) {
        if (PieceCree == null) return false;
        boolean ok = PieceCree.scalePiece(scaleX, scaleY);
        if (ok) notifier();
        return ok;
    }


    public boolean verifierFilTraverseMeuble(int meubleX, int meubleY, int meubleWidth, int meubleLength) {
        Fil fil = PieceCree.getFil();
        if (fil == null || fil.getChemin().isEmpty()) return false;

        List<Point> chemin = fil.getChemin();

        for (Point p : chemin) {
            int px = p.getPositionX();
            int py = p.getPositionY();

            if (px >= meubleX && px < meubleX + meubleWidth &&
                    py >= meubleY && py < meubleY + meubleLength) {
                return true;
            }
        }
        return false;
    }

    public void recalculerCheminFil() {
        Fil fil = PieceCree.getFil();
        if (fil == null || fil.getChemin().isEmpty()) {
            System.out.println("DEBUG: Fil null ou vide");
            return;
        }

        Point thermostat = PieceCree.trouverThermostat();
        if (thermostat == null) return;

        int longueurActuelle = fil.getLongueur();
        int espacement = fil.getEspacement();


        //Aider de chat  gpt
        Point departValide = null;
        int rayonMax = 50;

        for (int r = 1; r <= rayonMax && departValide == null; r++) {
            for (int dx = -r; dx <= r; dx++) {
                for (int dy = -r; dy <= r; dy++) {
                    if (Math.abs(dx) != r && Math.abs(dy) != r) continue;

                    int x = thermostat.getPositionX() + dx;
                    int y = thermostat.getPositionY() + dy;

                    if (PieceCree.estPositionFilValide(x, y)) {
                        departValide = new Point(x, y);
                        break;
                    }
                }
            }
        }

        if (departValide == null) {
            System.out.println("ATTENTION: Aucun point de sortie valide autour du thermostat");
            return;
        }
        //fin chat gpt

        int longueurMax = PieceCree.getWidth() * PieceCree.getLength();
        int nombrePointMax = longueurMax / espacement;


        List<Point> nouveauChemin = Algorithme.genererSerpentin(
                PieceCree,
                departValide,
                espacement,
                nombrePointMax
        );


        if (nouveauChemin == null || nouveauChemin.size() < 2) {
            return;
        }

        connecterThermostat(nouveauChemin, thermostat, departValide);

        fil.setChemin(nouveauChemin);
        notifier();
    }

    public SalleDeBain getSalleDeBainDomaine() {
        return PieceCree;
    }

    public Fil getFil() {
        return (PieceCree == null) ? null : PieceCree.getFil();
    }

    public int getEspacementFil() {
        return (PieceCree == null) ? 6 : PieceCree.getEspacementFil();
    }

    public void setCheminFil(List<Point> chemin) {
        if (PieceCree != null) PieceCree.setCheminFil(chemin);
    }

    public void setEspacementFil(int espacement) {
        if (PieceCree != null) PieceCree.setEspacementFil(espacement);
    }


}
