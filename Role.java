public enum Role {
    //description des roles a l'affichage
    PILOTE("Peut, pour 1 action, se rendre sur n’importe quelle tuile non submergée de l’île."),
    INGENIEUR("Consomme 1 action pour assécher deux tuiles adjacentes en cardinal."),
    EXPLORATEUR("peut se déplacer et assécher diagonalement."),
    NAVIGATEUR("Peut, pour 1 action, déplacer un autre joueur adjacent vers une autre case."),
    PLONGEUR("peut traverser une zone submergée."),
    MESSAGER("Peut, pour 1 action, transmettre une clé à un autre joueur n’importe où sur l’île.");

    private final String utility;
    
    Role(String utility) {
        this.utility = utility;
    }

    //retourne la description du role
    public String getUtility() {
        return utility;
    }

    
    @Override
    public String toString() {
        return name() + " – " + utility;
    }
}