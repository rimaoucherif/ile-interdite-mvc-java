public class Joueur { //represente un joueur du jeu
    private int x, y; //coordo du joueur
    private int actionsRestantes;
    private final String nom;
    private final int[] clefs = new int[4]; //nb de cle qu'il possede pour chaque element
    private final boolean[] artefacts = new boolean[4]; //artefacte recup
    private final Role role;

    public Joueur(String nom, int x, int y, Role role) {
        this.nom = nom;
        this.x = x;
        this.y = y;
        this.role = role;
        this.actionsRestantes = 3;
    }

    public int getX() { return x; }
    public int getY() { return y; }
    public String getNom() { return nom; }
    public Role getRole() { return role; }
    public int getActionsRestantes() { return actionsRestantes; }

    //reinitialise les actions a 3 pour un nouveau tour
    public void resetActions() {
        actionsRestantes = 3;
    }

     // Verifie si le joueur peut encore effectuer une action
    public boolean peutAgir() {
        return actionsRestantes > 0;
    }

    //consomme une action
    public void consommerAction() {
        if (actionsRestantes > 0) actionsRestantes--;
    }

//gere les deplacement du joueur selon les regles de son role
public boolean deplacerVers(int newX, int newY, Ile ile) {
    Zone dest = ile.getGrille()[newX][newY];

    //si le joueur est un pilote il peut aller sur n'importe quelle case non submerger
    if (role == Role.PILOTE) {
        if (!dest.estSubmergee() && peutAgir()) {
            x = newX;
            y = newY;
            consommerAction();
            return true;
        }
        return false;
    }

    
    int dx = Math.abs(newX - x), dy = Math.abs(newY - y);
    boolean autorise = false;

    // Autorisations spécifiques selon le rôle
    switch (role) {
        case EXPLORATEUR:
         //peut se déplacer aussi en diagonale
            if ((dx <= 1 && dy <= 1) && (dx + dy > 0) && !dest.estSubmergee()) {
                autorise = true;
            }
            break;

        case PLONGEUR: //put traverser une zone submerger
            if (dx + dy == 1) {
                autorise = true;
            }
            break;

        default:   //les autres peuvent se deplacer sur une case a coter non submerger
            if ((dx + dy == 1) && !dest.estSubmergee()) {
                autorise = true;
            }
    }

    //si autoriser et encore des actions alors deplacement
    if (autorise && peutAgir()) {
        x = newX;
        y = newY;
        consommerAction();
        return true;
    }
    return false;
}

// test deplacement joueuer
public static void testDeplacementJoueur() {
    Ile ile = new Ile(5, 5);
    Joueur joueur = new Joueur("Test", 2, 2, Role.PLONGEUR);
    ile.ajouterJoueur(joueur);
    boolean ok = joueur.deplacerVers(2, 3, ile);
    assert ok : "Déplacement vers droite autorisé";
    assert joueur.getX() == 2 && joueur.getY() == 3 : "Coordonnées incorrectes";
}


    
    //permet d’assecher les zone autour du joueur
    public boolean assecherZoneProche(Ile ile) {
        if (!peutAgir()) return false;
        int max = (role == Role.INGENIEUR) ? 2 : 1; //ingenieur peut assecher 2 cases

        int count = 0;
    
        //assechement de la zone actuelle
        Zone current = ile.getGrille()[x][y];
        if (current.getEtat() == EtatZone.INONDEE) {
            current.assecher();
            count++;
        }
    
        //assechement des zones autour
        int[][] dirs = (role == Role.EXPLORATEUR)
            ? new int[][] {{-1,-1},{-1,0},{-1,1},{0,-1},{0,1},{1,-1},{1,0},{1,1}}
            : new int[][] {{-1,0},{1,0},{0,-1},{0,1}}; //diagonal uniquement pour explorateur
        for (int[] d : dirs) {
            if (count >= max) break;
            int nx = x + d[0], ny = y + d[1];
            if (nx < 0 || ny < 0 || nx >= ile.getGrille().length || ny >= ile.getGrille()[0].length)
                continue;
            Zone z = ile.getGrille()[nx][ny];
            if (z.getEtat() == EtatZone.INONDEE) {
                z.assecher();
                count++;
            }
        }
    
        //si au moin une case asséchée alors consommer une action
        if (count > 0) {
            consommerAction();
            return true;
        }
        return false;
    }
    
     //capaciter du navigateur cad deplacer un autre joueur
    public boolean deplacerAutre(Joueur autre, int newX, int newY, Ile ile) {
        
        if (role != Role.NAVIGATEUR || !peutAgir()) return false;
    
        
        Zone dest = ile.getGrille()[newX][newY];
        if (dest.estSubmergee()) return false;
    
        
        autre.x = newX;
        autre.y = newY;
    
        
        consommerAction();
        return true;
    }

    
     //permet au messager de donner une cle a un aute joueur 
    public boolean donnerCle(Joueur dest, int type) {
        if (role != Role.MESSAGER || !peutAgir()) return false;
        if (clefs[type] > 0) {
            clefs[type]--;
            dest.clefs[type]++;
            consommerAction();
            return true;
        }
        return false;
    }

    //ajoute une cle aléatoire au joueur
    public void recevoirCleAleatoire() {
        double r = Math.random();
        int idx = (int) (r * 4);
        clefs[idx]++;
    }


    // Retire une cle quand je recup un artefact 
    public void retirerCle(int t) {
        if (clefs[t] > 0) {
            clefs[t]--;
        }
    }

    //donne combien de cle d'un type le joueur possede
    public int getClef(int t) { return clefs[t]; }

    public boolean aArtefact(int t) { return artefacts[t]; }

    //met l'artefact comme obtenu
    public void ajouterArtefact(int t) { artefacts[t] = true; }
}