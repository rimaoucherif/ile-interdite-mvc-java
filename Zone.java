//represente une case du plateau
public class Zone {
    private EtatZone etat;
    private TypeZone type = TypeZone.NORMALE; //type de la zone
    private boolean artefactRecu = false;

    public Zone() {
        this.etat = EtatZone.NORMALE;
    }

    public EtatZone getEtat() {
        return etat;
    }

    //passe la zone a l’etat suivant cad normal a inonnder et inonder a submerger 
    public void inonder() {
        if (etat == EtatZone.NORMALE) {
            etat = EtatZone.INONDEE;
        } else if (etat == EtatZone.INONDEE) {
            etat = EtatZone.SUBMERGEE;
        }
    }

    public void assecher() { //permet d’assecher une zone inonder pour la repasser en normale
        if (etat == EtatZone.INONDEE) {
            etat = EtatZone.NORMALE;
        }
    }

    public boolean estSubmergee() {
        return etat == EtatZone.SUBMERGEE;
    }

    public TypeZone getType() { //renvoie le type actuel de la zone
        return type;
    }

    public void setType(TypeZone type) {
        this.type = type;
    }

    //verifie si la zone contient un artefact
    public boolean estArtefact() { 
        return type == TypeZone.ARTEFACT_AIR || type == TypeZone.ARTEFACT_EAU ||
               type == TypeZone.ARTEFACT_TERRE || type == TypeZone.ARTEFACT_FEU;
    }

    //verifie si un artefact est encore disponible sur cette zone cad pas recup
    public boolean estDisponible() {
        return estArtefact() && !artefactRecu;
    }

    //marque l’artefact de cette zone comme recuperer
    public void marquerCommePris() {
        artefactRecu = true;
    }

    //enumere les types possible de zone
    public enum TypeZone {
        NORMALE, ARTEFACT_AIR, ARTEFACT_EAU, ARTEFACT_TERRE, ARTEFACT_FEU, HELIPORT
    }

    //test qui verifie que inonder() fonctionne correctement
    public static void testInondationZone() {
        Zone z = new Zone();
        z.inonder();
        assert z.getEtat() == EtatZone.INONDEE : "Zone doit devenir inondée";
        z.inonder();
        assert z.getEtat() == EtatZone.SUBMERGEE : "Zone doit devenir submergée";
    }


    //test qui verifie que assecher() fonctionne correctement
    public static void testAssechementZone() {
        Zone z = new Zone();
        z.inonder();
        z.assecher();
        assert z.getEtat() == EtatZone.NORMALE : "Zone doit redevenir normale";
    }
    
}
