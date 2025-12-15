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


    public void regenSurface(java.util.List<ElementMobile> meubles,
                             java.util.List<Drain> drains, Nodes [][] grid) {
        Arrays.stream(mask).forEach(col -> java.util.Arrays.fill(col, false));

        int ox=cfg.originMemX, oy=cfg.originMemY, mw=cfg.memWidth, ml=cfg.memLength;
        int rx0=ox, ry0=oy, rx1=ox+mw-1, ry1=oy+ml-1;

        final int BUFFER_MUR = 3;

        int margin = 3;
        for (int x=rx0; x<=rx1; x++) {
            for (int y=ry0; y<=ry1; y++) {
                if (x<0||y<0||x>=width||y>=height) continue;

                if (grid != null && !grid[x][y].isZoneDisponible()) continue;

                boolean procheDuBord = false;
                for (int dx = -BUFFER_MUR; dx <= BUFFER_MUR && !procheDuBord; dx++) {
                    for (int dy = -BUFFER_MUR; dy <= BUFFER_MUR && !procheDuBord; dy++) {
                        int nx = x + dx;
                        int ny = y + dy;
                        if (nx < 0 || ny < 0 || nx >= width || ny >= height) {
                            procheDuBord = true;
                        } else if (grid != null && !grid[nx][ny].isZoneDisponible()) {
                            procheDuBord = true;
                        }
                    }
                }
                if (procheDuBord) continue;

                boolean ok = true;
                // marge meubles / chauffants
                for (var m : meubles) {
                    int mx=m.getPosition().getPositionX();
                    int my=m.getPosition().getPositionY();
                    int mwid=m.getWidth(), mlen=m.getLength();
                    if (m.isChauffant()){
                        margin = 8;
                    }
                    else if(m.isThermostat()){
                        margin = 0;
                    }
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
