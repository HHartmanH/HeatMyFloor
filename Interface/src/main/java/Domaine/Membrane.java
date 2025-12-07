package Domaine;

import java.util.Arrays;

public class Membrane
{
    public static final class Config {
        public int originMemX =0, originMemY =0;   // origine de la membrane (cases)
        public int memWidth=0, memLength=0;// taille de la membrane (cases)
        public int espacement =4; // espace entre deux intersections du maillage de la membrane
        public int decalageX=0, decalageY =0;   // pour la translation du maillage

        public Config copy()

        {
            Config c = new Config();
            c.originMemX = originMemX; c.originMemY = originMemY;
            c.memWidth=memWidth; c.memLength=memLength;
            c.espacement = espacement; c.decalageX=decalageX; c.decalageY = decalageY;
            return c;
        }
    }

    private final int width;
    private final int height;
    private final boolean[][] mask; // true = cellule utilisable
    private Config cfg = new Config();
    private boolean dirty = true;

    public Membrane(int roomW, int roomH) {
        this.width = roomW;
        this.height = roomH;
        this.mask = new boolean[roomW][roomH];
        // par défaut : la membrane couvre toute la pièce
        cfg.memWidth = roomW; cfg.memLength = roomH;
    }

    public Config config() { return cfg; }
    public void setConfig(Config c) { this.cfg = c.copy(); markDirty(); }

    public boolean[][] mask() { return mask; }
    public int width()  { return width; }
    public int height() { return height; }

    public void markDirty() { dirty = true; }
    public boolean isDirty(){ return dirty; }

    /** Recalcule la surface autorisée (orange). */
//    public void regenSurface(java.util.List<ElementMobile> meubles,
//                             java.util.List<Drain> drains) {
//        Arrays.stream(mask).forEach(col -> java.util.Arrays.fill(col, false));
//
//        int ox=cfg.originMemX, oy=cfg.originMemY, mw=cfg.memWidth, ml=cfg.memLength;
//        int rx0=ox, ry0=oy, rx1=ox+mw-1, ry1=oy+ml-1;
//        int rim = 3;
//
//        for (int x=rx0; x<=rx1; x++) {
//            for (int y=ry0; y<=ry1; y++) {
//                // bord intérieur de 3"
//                if (x-rx0<rim || y-ry0<rim || rx1-x<rim || ry1-y<rim) continue;
//                if (x<0||y<0||x>=width||y>=height) continue;
//
//                // marge meubles / chauffants
//                boolean ok = true;
//                for (var m : meubles) {
//                    int mx=m.getPosition().getPositionX();
//                    int my=m.getPosition().getPositionY();
//                    int mwid=m.getWidth(), mlen=m.getLength();
//                    int margin = m.isChauffant()?8:3;
//                    if (tooCloseToRect(x,y,mx,my,mwid,mlen,margin)) { ok=false; break; }
//                }
//                if (!ok) continue;
//
//                // marge drains
//                for (var d : drains) {
//                    int dx=d.getPositionX(), dy=d.getPositionY(), dd=d.getDiametre();
//                    if (tooCloseToRect(x,y,dx,dy,dd,dd,d.getBuffer())) { ok=false; break; }
//                }
//                if (!ok) continue;
//
//                mask[x][y] = true;
//            }
//        }
//        dirty = false;
//    }
    public void regenSurface(java.util.List<ElementMobile> meubles,
                             java.util.List<Drain> drains) {
        Arrays.stream(mask).forEach(col -> java.util.Arrays.fill(col, false));

        int ox=cfg.originMemX, oy=cfg.originMemY, mw=cfg.memWidth, ml=cfg.memLength;
        int rx0=ox, ry0=oy, rx1=ox+mw-1, ry1=oy+ml-1;

        for (int x=rx0; x<=rx1; x++) {
            for (int y=ry0; y<=ry1; y++) {
                if (x<0||y<0||x>=width||y>=height) continue;

                boolean ok = true;
                // marge meubles / chauffants
                for (var m : meubles) {
                    int mx=m.getPosition().getPositionX();
                    int my=m.getPosition().getPositionY();
                    int mwid=m.getWidth(), mlen=m.getLength();
                    int margin = m.isChauffant()?8:3;
                    if (tooCloseToRect(x,y,mx,my,mwid,mlen,margin)) { ok=false; break; }
                }
                if (!ok) continue;

                // marge drains
                for (var d : drains) {
                    int dx=d.getPositionX(), dy=d.getPositionY(), dd=d.getDiametre();
                    if (tooCloseToRect(x,y,dx,dy,dd,dd,d.getBuffer())) { ok=false; break; }
                }
                if (!ok) continue;

                mask[x][y] = true;
            }
        }
        dirty = false;
    }

    private static boolean tooCloseToRect(int x,int y,int rx,int ry,int rw,int rl,int margin){
        int xmin=rx-margin, xmax=rx+rw-1+margin;
        int ymin=ry-margin, ymax=ry+rl-1+margin;
        return (x>=xmin && x<=xmax && y>=ymin && y<=ymax);
    }
}
