package DomaineDTO;
import java.util.Collections;
import java.util.List;

public final class MembraneDTO {
    public static final class Cell {
        private final int x,y;
        public Cell(int x,int y){ this.x=x; this.y=y; }
        public int getX(){ return x; }
        public int getY(){ return y; }
    }

    private final int originX, originY, memWidth, memLength;
    private final int spacing, offsetX, offsetY;
    private final int width, height;
    private final boolean[][] mask;
    private final List<Cell> cells;

    public MembraneDTO(int originX,int originY,int memWidth,int memLength,
                       int spacing,int offsetX,int offsetY,
                       int width,int height,
                       List<Cell> cells, boolean[][] mask){
        this.originX=originX; this.originY=originY;
        this.memWidth=memWidth; this.memLength=memLength;
        this.spacing=spacing; this.offsetX=offsetX; this.offsetY=offsetY;
        this.width=width; this.height=height;
        this.cells=Collections.unmodifiableList(cells);
        this.mask=mask;
    }


    public int getOriginX(){ return originX; }
    public int getOriginY(){ return originY; }
    public int getMemWidth(){ return memWidth; }
    public int getMemLength(){ return memLength; }
    public int getSpacing(){ return spacing; }
    public int getOffsetX(){ return offsetX; }
    public int getOffsetY(){ return offsetY; }
    public int getWidth(){ return width; }
    public int getHeight(){ return height; }
    public List<Cell> getCells(){ return cells; }
    public boolean[][] getMask(){ return mask; }
}
