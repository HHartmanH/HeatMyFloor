package DomaineDTO;

import Domaine.ElementMobile;

public class MeubleDTO {
    public int positionX;
    public int positionY;
    public int width;
    public int length;
    public String id;
    private boolean selectionne;
    private String nomMeuble;
    public boolean drain;
    private DrainDTO drainDTO;
    private boolean isChauffant;
    private boolean isThermostat;

    public MeubleDTO(ElementMobile meuble) {
        this.id = meuble.getId();
        this.width= meuble.getWidth();
        this.length = meuble.getLength();
        this.positionX=meuble.getPosition().getPositionX();
        this.positionY=meuble.getPosition().getPositionY();
        this.selectionne = meuble.getSelectionne();
        this.drain = meuble.isDrain();
        this.isChauffant = meuble.isChauffant();
        this.isThermostat = meuble.isThermostat();
/*        this.nomMeuble=meuble.toString();
        this.isDrain=meuble.isDrain();
        this.drainDTO = new DrainDTO(meuble.getDrain());*/
    }

    public String getIdDTO() { return id; }
    public int getPositionMeubleDTO_X() { return positionX; }
    public int getPositionMeubleDTO_Y() { return positionY; }
    public int getWidthDTO() { return width; }
    public int getLengthDTO() { return length; }
    public void setSelectionne(boolean selectionne) { this.selectionne = selectionne; }
    public boolean getSelectionne() { return selectionne; }
    public String getNomMeuble(){return nomMeuble;}
    public boolean isDrain(){return drain;}
    public DrainDTO getDrainDTO(){return drainDTO;}
    public boolean isChauffant(){return isChauffant;}
    public boolean isThermostat(){return isThermostat;}
}
