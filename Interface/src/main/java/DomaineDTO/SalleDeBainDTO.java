package DomaineDTO;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class SalleDeBainDTO {

    public int witdh;
    public int length;
   // public final List<MeubleDTO> meublesDTO;

    public SalleDeBainDTO(int width, int length)
    {
        this.length = length;
        this.witdh = width;
       // this.meublesDTO = Collections.unmodifiableList(new ArrayList<>(meublesDTO));
    }

    public int getWitdh() {return this.witdh;}
    public int getLength() {return this.length;}
  //  public List<MeubleDTO> getMeublesDTO() { return meublesDTO; }

}
