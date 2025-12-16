package Memoire;

import java.io.Serial;
import  java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public final class CopieSalleDeBain implements Serializable{
    @Serial
    private static final long serialVersionUID = 1L;

    public int version = 1;
    public int width;
    public int lenght;

    public List<PointCopie> formeIrreguliere;
    public MembraneCopie membrane;
    public FilCopie fil;
    public List<MeubleCopie> meubles = new ArrayList<>();

    public static final class PointCopie implements Serializable{
        @Serial
        private static final long serialVersionUID = 1L;

        public int x;
        public int y;

        public PointCopie(int x, int y){this.x=x; this.y=y;}
    }

    public static final class MembraneCopie implements Serializable{
        @Serial
        private static final long serialVersionUID = 1L;

        public int originX, originY, memWidth, memLenght;
        public int spacing, offsetX, offsetY;
    }

    public static final class DrainCopie implements Serializable{
        @Serial
        private static final long serialVersionUID = 1L;

        public int x,y, diametre;
        public boolean inMur;
        public String directionDrainMur;
    }

    public static final class MeubleCopie implements Serializable{
        @Serial
        private static final long serialVersionUID = 1L;

        public String typeMeuble;
        public int x,y,w,l;
        public boolean drain;
        public DrainCopie drainCopie;
    }

    public static final class FilCopie implements Serializable{
        @Serial
        private static final long serialVersionUID = 1L;

        public int espacement =6;
        public List<PointCopie> chemin;
    }



}
