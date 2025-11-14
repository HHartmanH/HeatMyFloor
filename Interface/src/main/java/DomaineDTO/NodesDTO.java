package DomaineDTO;

import Domaine.Nodes;

import java.util.ArrayList;
import java.util.List;

public class NodesDTO
{
    public int x;
    public int y;
    public boolean zoneDisponible;
    public List<NodesDTO> voisin;
    public boolean occupe;

    public NodesDTO(Nodes n)
    {
        this.x = n.getX();
        this.y = n.getY();
        this.zoneDisponible = n.isZoneDisponible();
        voisin = new ArrayList<NodesDTO>();
        this.occupe = n.isOccupe();

    }

    public int getX(){return x;}
    public int getY(){return y;}
    public boolean isZoneDisponible(){return zoneDisponible;}
    public boolean isOccupe(){return occupe;}
    public void setOccupe(boolean espaceLibre) {
        this.occupe = espaceLibre;
    }
}
