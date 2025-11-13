package DomaineDTO;

import Domaine.ElementMobile;
import Domaine.Meublier;
import Domaine.Point;

import java.util.UUID;

public class MeubleDTO {
    public int positionX;
    public int positionY;
    public int width;
    public int length;
    public String id;
    public MeubleDTO(ElementMobile meuble) {
        this.id = meuble.getId();
        this.width= meuble.getWidth();
        this.length = meuble.getLength();
        this.positionX=meuble.getPosition().getPositionX();
        this.positionY=meuble.getPosition().getPositionY();

    }

    public String getIdDTO() { return id; }
    public int getPositionMeubleDTO_X() { return positionX; }
    public int getPositionMeubleDTO_Y() { return positionY; }
    public int getWidthDTO() { return width; }
    public int getLengthDTO() { return length; }
}
