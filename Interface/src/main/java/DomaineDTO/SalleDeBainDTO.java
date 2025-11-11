package DomaineDTO;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class SalleDeBainDTO {

    public final FormeType typeForme;
    public final int width;
    public final int length;
    public final List<MeubleDTO> meubles;

    public SalleDeBainDTO(FormeType typeForme, int width, int length, List<MeubleDTO> meubles) {
        this.typeForme = typeForme;
        this.width = width;
        this.length = length;
        this.meubles = Collections.unmodifiableList(new ArrayList<>(meubles));
    }

    public FormeType getTypeForme() { return typeForme; }
    public int getWidth() { return width; }
    public int getLength() { return length; }
    public List<MeubleDTO> getMeubles() { return meubles; }


}
