package Memoire;

import Controleur.Controleur;
import Domaine.Point;
import Domaine.SalleDeBain;
import DomaineDTO.DrainDTO;
import DomaineDTO.MeubleDTO;
import DomaineDTO.MembraneDTO;
import java.io.*;
import java.util.ArrayList;
import java.util.List;


public final class SauvegardeSalleDeBain {

    private SauvegardeSalleDeBain(){}

    public static void enregistrer(String cheminFichier, Controleur controleur) throws IOException{
        var sdbDTO = controleur.getSalleDeBain();
        if(sdbDTO == null)throw new IllegalStateException("Aucune salle de bain à sauvegarder");

        CopieSalleDeBain copie = new CopieSalleDeBain();
        copie.width = sdbDTO.getWitdh();
        copie.lenght = sdbDTO.getLength();

        List<Point> forme = controleur.getFormeIrreguliere();
        if(forme != null && !forme.isEmpty()){
            copie.formeIrreguliere = new ArrayList<>();
            for(Point p : forme){
                copie.formeIrreguliere.add(new CopieSalleDeBain.PointCopie(p.getPositionX(),p.getPositionY()));
            }
        }

        MembraneDTO membrane = controleur.getMembraneDTO();
        if(membrane != null){
            CopieSalleDeBain.MembraneCopie membraneCopie = new CopieSalleDeBain.MembraneCopie();

            membraneCopie.originX = membrane.getOriginX();
            membraneCopie.originY = membrane.getOriginY();
            membraneCopie.memLenght = membrane.getMemLength();
            membraneCopie.memWidth = membrane.getMemWidth();
            membraneCopie.spacing = membrane.getSpacing();
            membraneCopie.offsetX = membrane.getOffsetX();
            membraneCopie.offsetY = membrane.getOffsetY();
            copie.membrane =  membraneCopie;
        }

        SalleDeBain salle = controleur.getSalleDeBainDomaine();
        if (salle != null) {
            List<Point> chemin = salle.getCheminFil();
            int espacement = salle.getEspacementFil();

            if (chemin != null && !chemin.isEmpty()) {
                CopieSalleDeBain.FilCopie filCopie = new CopieSalleDeBain.FilCopie();
                filCopie.espacement = espacement;
                filCopie.chemin = new ArrayList<>();

                for (Point p : chemin) {
                    filCopie.chemin.add(new CopieSalleDeBain.PointCopie(p.getPositionX(), p.getPositionY()));
                }

                copie.fil = filCopie;
            }
        }


        List<MeubleDTO> meubles = controleur.getListeMeubleDTO();
        List<DrainDTO> drains = controleur.getListeDrainDTO();

        for(MeubleDTO m : meubles){
            CopieSalleDeBain.MeubleCopie meubleCopie = new CopieSalleDeBain.MeubleCopie();

            meubleCopie.typeMeuble = m.getNomMeuble();
            meubleCopie.x = m.getPositionMeubleDTO_X();
            meubleCopie.y = m.getPositionMeubleDTO_Y();
            meubleCopie.w = m.getWidthDTO();
            meubleCopie.l = m.getLengthDTO();
            meubleCopie.drain= m.isDrain();

            if(meubleCopie.drain){
                DrainDTO drain = null;

                for(DrainDTO d : drains){
                    if(d.getIdDTO().equals(m.getIdDTO())){
                        drain = d;
                        break;
                    }
                }
                if(drain != null){
                    CopieSalleDeBain.DrainCopie drainCopie = new CopieSalleDeBain.DrainCopie();
                    drainCopie.x = drain.getPositionDrainDTOX();
                    drainCopie.y = drain.getPositionDrainDTOY();
                    drainCopie.diametre = drain.getDiametreDTO();
                    drainCopie.inMur = drain.isInMur();
                    meubleCopie.drainCopie = drainCopie;
                }
            }

            copie.meubles.add(meubleCopie);
        }

        try(ObjectOutputStream oos = new ObjectOutputStream(new BufferedOutputStream(new FileOutputStream(cheminFichier)))) {
            oos.writeObject(copie);
        }
    }

    public static void charger(String cheminFichier, Controleur controleur) throws IOException, ClassNotFoundException {
        CopieSalleDeBain copie;
        try(ObjectInputStream ois = new ObjectInputStream(new BufferedInputStream(new FileInputStream(cheminFichier)))) {
            copie = (CopieSalleDeBain) ois.readObject();
        }

        controleur.createSalleDeBain(copie.width, copie.lenght);

        if(copie.formeIrreguliere != null && copie.formeIrreguliere.size() >= 3){
            List<Point> sommets = new ArrayList<>();
            for (CopieSalleDeBain.PointCopie p : copie.formeIrreguliere){
                sommets.add(new Point(p.x,p.y));
            }
            controleur.appliquerFormeIrreguliere(sommets);
        }

        if(copie.membrane != null){
            controleur.setMembrane(
                    copie.membrane.spacing,
                    copie.membrane.offsetX,
                    copie.membrane.offsetY,
                    copie.membrane.originX,
                    copie.membrane.originY,
                    copie.membrane.memWidth,
                    copie.membrane.memLenght
            );
        }
        if(copie.meubles != null){
            for(CopieSalleDeBain.MeubleCopie m : copie.meubles){
                if(m.drain && m.drainCopie != null){
                    boolean ok = controleur.ajouterMeubleDrain(
                            m.typeMeuble,
                            m.x,
                            m.y,
                            m.w,
                            m.l,
                            m.drainCopie.diametre);
                    if(!ok) continue;

                    String idGenere = trouverIdMeubleCree(
                            controleur,
                            m.typeMeuble,
                            m.x,
                            m.y,
                            m.w,
                            m.l,
                            true);
                    if(idGenere == null) continue;

                    controleur.deplacerDrain(idGenere,m.drainCopie.x,m.drainCopie.y);

                    if(m.drainCopie.inMur){
                        controleur.drainMur(idGenere, m.drainCopie.directionDrainMur);
                    }

                    controleur.ModifierTailleDrain(idGenere, m.drainCopie.diametre);
                }
                else{
                    controleur.ajouterMeuble(m.typeMeuble,m.x,m.y,m.w,m.l);
                }
            }
        }

        controleur.regenMembrane();

        if (copie.fil != null && copie.fil.chemin != null && !copie.fil.chemin.isEmpty()) {
            List<Point> chemin = new ArrayList<>();
            for (CopieSalleDeBain.PointCopie p : copie.fil.chemin) {
                chemin.add(new Point(p.x, p.y));
            }

            controleur.setEspacementFil(copie.fil.espacement);
            controleur.setCheminFil(chemin);
        }

    }

    private static String trouverIdMeubleCree(Controleur controleur, String typeMeuble, int x, int y, int w, int l, boolean drain){

        for( var dto : controleur.getListeMeubleDTO()){
            if(dto.isDrain() == drain
                    && safeEq(dto.getNomMeuble(), typeMeuble)
                    && dto.getPositionMeubleDTO_X() == x
                    && dto.getPositionMeubleDTO_Y() == y
                    && dto.getWidthDTO() == w
                    && dto.getLengthDTO() == l){
                return dto.getIdDTO();
            }
        }
        return null;
    }


    private static boolean safeEq(String s1, String s2){
        if(s1 == null && s2 == null) return true;
        if(s1 == null || s2 == null) return false;
        return s1.equalsIgnoreCase(s2);
    }

    public static CopieSalleDeBain creerCopie(Controleur controleur){
        var sdb = controleur.getSalleDeBain();
        if(sdb == null) return null;

        CopieSalleDeBain copieSalleDeBain = new CopieSalleDeBain();
        copieSalleDeBain.width = sdb.getWitdh();
        copieSalleDeBain.lenght = sdb.getLength();

        var forme = controleur.getFormeIrreguliere();
        if(forme != null && !forme.isEmpty()){
            copieSalleDeBain.formeIrreguliere= new java.util.ArrayList<>();
            for(var p :  forme){
                copieSalleDeBain.formeIrreguliere.add(new CopieSalleDeBain.PointCopie(p.getPositionX(), p.getPositionY()));
            }
        }

        var membrane = controleur.getMembraneDTO();
        if(membrane != null){
            CopieSalleDeBain.MembraneCopie membraneCopie= new CopieSalleDeBain.MembraneCopie();
            membraneCopie.originX = membrane.getOriginX();
            membraneCopie.originY = membrane.getOriginY();
            membraneCopie.memWidth = membrane.getMemWidth();
            membraneCopie.memLenght = membrane.getMemLength();
            membraneCopie.spacing = membrane.getSpacing();
            membraneCopie.offsetX = membrane.getOffsetX();
            membraneCopie.offsetY = membrane.getOffsetY();
            copieSalleDeBain.membrane = membraneCopie;
        }

        List<MeubleDTO> meubles = controleur.getListeMeubleDTO();
        List<DrainDTO> drains = controleur.getListeDrainDTO();

        for(var m : meubles){
            CopieSalleDeBain.MeubleCopie meubleCopie= new CopieSalleDeBain.MeubleCopie();
            meubleCopie.typeMeuble = m.getNomMeuble();
            meubleCopie.x = m.getPositionMeubleDTO_X();
            meubleCopie.y = m.getPositionMeubleDTO_Y();
            meubleCopie.w = m.getWidthDTO();
            meubleCopie.l = m.getLengthDTO();
            meubleCopie.drain = m.isDrain();

            if(meubleCopie.drain){
                DrainDTO drain = null;

                for(DrainDTO d : drains){
                    if(d.getIdDTO().equals(m.getIdDTO())){
                        drain = d;
                        break;
                    }
                }

                if(drain != null){
                    CopieSalleDeBain.DrainCopie drainCopie = new CopieSalleDeBain.DrainCopie();
                    drainCopie.x = drain.getPositionDrainDTOX();
                    drainCopie.y = drain.getPositionDrainDTOY();
                    drainCopie.diametre = drain.getDiametreDTO();
                    drainCopie.inMur = drain.isInMur();
                    meubleCopie.drainCopie = drainCopie;
                }
            }
            copieSalleDeBain.meubles.add(meubleCopie);

        }

        List<Point> chemin = controleur.getCheminFil();
        int espacement = controleur.getEspacementFil();

        if (chemin != null && !chemin.isEmpty()) {
            CopieSalleDeBain.FilCopie filCopie = new CopieSalleDeBain.FilCopie();
            filCopie.espacement = espacement;
            filCopie.chemin = new ArrayList<>();

            for (Point p : chemin) {
                filCopie.chemin.add(
                        new CopieSalleDeBain.PointCopie(p.getPositionX(), p.getPositionY())
                );
            }

            copieSalleDeBain.fil = filCopie;
        }

        return copieSalleDeBain;
    }

    public static void appliquerCopie(CopieSalleDeBain copie,Controleur controleur){
        if(copie == null) return;

        controleur.createSalleDeBain(copie.width, copie.lenght);

        if(copie.formeIrreguliere != null && copie.formeIrreguliere.size() >=3){
            java.util.List<Domaine.Point> pts = new java.util.ArrayList<>();
            for(var p : copie.formeIrreguliere){
                pts.add(new Domaine.Point(p.x,p.y));
            }
            controleur.appliquerFormeIrreguliere(pts);
        }

        if(copie.membrane != null){
            controleur.setMembrane(
                    copie.membrane.spacing,
                    copie.membrane.offsetX,
                    copie.membrane.offsetY,
                    copie.membrane.originX,
                    copie.membrane.originY,
                    copie.membrane.memWidth,
                    copie.membrane.memLenght
            );
        }

        if(copie.meubles != null){
            for(CopieSalleDeBain.MeubleCopie m : copie.meubles){

                if(m.drain && m.drainCopie != null){
                    boolean ok = controleur.ajouterMeubleDrain(
                            m.typeMeuble,
                            m.x,
                            m.y,
                            m.w,
                            m.l,
                            m.drainCopie.diametre
                    );
                    if(!ok) continue;

                    String idGenere = trouverIdMeubleCree(
                            controleur,
                            m.typeMeuble,
                            m.x,
                            m.y,
                            m.w,
                            m.l,
                            true
                    );
                    if(idGenere == null) continue;

                    controleur.deplacerDrain(idGenere, m.drainCopie.x, m.drainCopie.y);

                    if(m.drainCopie.inMur){
                        controleur.drainMur(idGenere, m.drainCopie.directionDrainMur);
                    }

                    controleur.ModifierTailleDrain(idGenere, m.drainCopie.diametre);
                }
                else{
                    controleur.ajouterMeuble(m.typeMeuble, m.x, m.y, m.w, m.l);
                }
            }
        }

        if (copie.fil != null && copie.fil.chemin != null && !copie.fil.chemin.isEmpty()) {
            List<Point> chemin = new ArrayList<>();
            for (CopieSalleDeBain.PointCopie p : copie.fil.chemin) {
                chemin.add(new Point(p.x, p.y));
            }
            controleur.setEspacementFil(copie.fil.espacement);
            controleur.setCheminFil(chemin);
        }

        controleur.regenMembrane();
    }

    public static boolean copieEquivalent(CopieSalleDeBain csdb1, CopieSalleDeBain csdb2){
        if(csdb1 == null || csdb2 == null ) return false;
        if(csdb1.width != csdb2.width || csdb1.lenght != csdb2.lenght) return false;

        if ((csdb1.fil == null) != (csdb2.fil == null)) return false;
        if (csdb1.fil != null) {
            if (csdb1.fil.espacement != csdb2.fil.espacement) return false;

            List<CopieSalleDeBain.PointCopie> c1 = csdb1.fil.chemin;
            List<CopieSalleDeBain.PointCopie> c2 = csdb2.fil.chemin;

            if ((c1 == null) != (c2 == null)) return false;
            if (c1 != null) {
                if (c1.size() != c2.size()) return false;
                for (int i = 0; i < c1.size(); i++) {
                    CopieSalleDeBain.PointCopie p1 = c1.get(i);
                    CopieSalleDeBain.PointCopie p2 = c2.get(i);
                    if (p1.x != p2.x || p1.y != p2.y) return false;
                }
            }
        }

        if((csdb1.meubles == null) != (csdb2.meubles == null)) return false;
        if(csdb1.meubles == null) return true;

        if(csdb1.meubles.size() != csdb2.meubles.size()) return false;

        for(int i=0;i<csdb1.meubles.size();i++){
            var m1 = csdb1.meubles.get(i);
            var m2 = csdb2.meubles.get(i);

            if(!safeEq(m1.typeMeuble, m2.typeMeuble)) return false;
            if(m1.x != m2.x || m1.y != m2.y || m1.w != m2.w || m1.l != m2.l) return false;
            if(m1.drain != m2.drain) return false;

            if(m1.drain){
                if((m1.drainCopie == null) != (m2.drainCopie == null)) return false;
                if(m1.drainCopie != null){
                    if(m1.drainCopie.x != m2.drainCopie.x) return false;
                    if(m1.drainCopie.y != m2.drainCopie.y) return false;
                    if(m1.drainCopie.diametre != m2.drainCopie.diametre) return false;
                    if(m1.drainCopie.inMur != m2.drainCopie.inMur) return false;
                }
            }
        }

        return true;
    }
}
