import java.util.*;

//représentant l'ile cad toute la grille du jeu
public class Ile {
    private final Zone[][] grille; // Grille dee l'ile qui est u tableau 2D de zones
    private final int lignes;
    private final int colonnes;

    public Ile(int lignes, int colonnes) {
        this.lignes = lignes;
        this.colonnes = colonnes;
        grille = new Zone[lignes][colonnes];  //initialisation de la grille de zone

       
        //rempli la grille avec des grille normale
        for (int i = 0; i < lignes; i++) {
            for (int j = 0; j < colonnes; j++) {
                grille[i][j] = new Zone();
            }
        }

        // Liste des artefact a placer dans la grille 
        List<Zone.TypeZone> artefacts = new ArrayList<>(Arrays.asList(
            Zone.TypeZone.ARTEFACT_AIR,
            Zone.TypeZone.ARTEFACT_EAU,
            Zone.TypeZone.ARTEFACT_TERRE,
            Zone.TypeZone.ARTEFACT_FEU
        ));
        Collections.shuffle(artefacts); //melange aleatoire des artefact
        
        
        //definit les coin de la grille
        int[][] coins = {
            {0, 0},
            {0, colonnes - 1},
            {lignes - 1, 0},
            {lignes - 1, colonnes - 1}
        };
        //placer un artefact dans chaque coin de lagrille
        for (int k = 0; k < artefacts.size(); k++) {
            int i = coins[k][0], j = coins[k][1];
            grille[i][j].setType(artefacts.get(k));
        }

        //position de l’heliport au centre de la grille
        int centerX = lignes / 2;
        int centerY = colonnes / 2;
        grille[centerX][centerY].setType(Zone.TypeZone.HELIPORT);
    }

    private List<Joueur> joueurs = new ArrayList<>(); //liste des joueur
    private int joueurActifIndex = 0; //index du qui joue actuelement

     //zjoute un joueur a la liste
    public void ajouterJoueur(Joueur joueur) {
        joueurs.add(joueur);
    }

    public Joueur getJoueurActif() {   // renvoie le joueur dont c'est le tour
        return joueurs.get(joueurActifIndex);
    }

    //passer au joueur suivant 
    public void joueurSuivant() {
        joueurActifIndex = (joueurActifIndex + 1) % joueurs.size();
        getJoueurActif().resetActions();
    }

    //renvoi tout les joueur
    public List<Joueur> getJoueurs() {
        return joueurs;
    }

    //inonde 3 zone aleatoire non submerger
    public void inonderTroisZones() {
        Random rand = new Random();
        List<Zone> candidates = new ArrayList<>();

        //cherche les zone non submergées et pas l'heliport
        for (int i = 0; i < lignes; i++) {
            for (int j = 0; j < colonnes; j++) {
                Zone z = grille[i][j];
                if (!z.estSubmergee() && z.getType() != Zone.TypeZone.HELIPORT) {
                    candidates.add(z);
                }
            }
        }

        Collections.shuffle(candidates); //melanger les zones
        for (int i = 0; i < Math.min(3, candidates.size()); i++) {
            candidates.get(i).inonder(); //inonder 3 zone max
        }
    }

    public Zone[][] getGrille() { //renvoi la grille pour l'affichage du jeu 
        return grille;
    }

     //verifie les condition de victoire cad tous les artefact recuperer et les joueur sur l’helipor
    public boolean partieGagnee() {
        for (int i = 0; i < 4; i++) {
            boolean artefactTrouve = false;
            for (Joueur j : joueurs) {
                if (j.aArtefact(i)) {
                    artefactTrouve = true;
                    break;
                }
            }
            if (!artefactTrouve) return false;
        }
       
        for (Joueur j : joueurs) {
            Zone z = grille[j.getX()][j.getY()];
            if (z.getType() != Zone.TypeZone.HELIPORT) return false;
        }
        return true;
    }

     //verifie les condition de défaite
    public boolean partiePerdue() {
        for (int i = 0; i < lignes; i++) {  //un artefact est perdu car la zone est submerger
            for (int j = 0; j < colonnes; j++) {
                Zone z = grille[i][j];
                if (z.estArtefact() && z.getEtat() == EtatZone.SUBMERGEE) {
                    return true;
                }
            }
        }
    
        for (int i = 0; i < lignes; i++) { // L’heliport est submerger
            for (int j = 0; j < colonnes; j++) {
                Zone z = grille[i][j];
                if (z.getType() == Zone.TypeZone.HELIPORT && z.getEtat() == EtatZone.SUBMERGEE) {
                    return true;
                }
            }
        }

        for (Joueur joueur : joueurs) { //check if joueuer sur zone submergee
            Zone current = grille[joueur.getX()][joueur.getY()];
            if (current.getEtat() == EtatZone.SUBMERGEE) {
                return true; // also partie immediatement perdue
            }
        }
    
        return false;
    }

    //explique pourquoi la partie est perdue dans l'affichage
    public String raisonDefaite() {
        //verifie artefact submerger
        for (int i = 0; i < lignes; i++) {
            for (int j = 0; j < colonnes; j++) {
                Zone z = grille[i][j];
                if (z.estArtefact() && z.getEtat() == EtatZone.SUBMERGEE) {
                    return "💀 Partie perdue : un artefact a été submergé !";
                }
            }
        }
    
        //verifie heliport submerge
        for (int i = 0; i < lignes; i++) {
            for (int j = 0; j < colonnes; j++) {
                Zone z = grille[i][j];
                if (z.getType() == Zone.TypeZone.HELIPORT && z.getEtat() == EtatZone.SUBMERGEE) {
                    return "💀 Partie perdue : l'héliport a été submergé !";
                }
            }
        }
    
        //veifie joueur submerge
        for (Joueur joueur : joueurs) {
            Zone current = grille[joueur.getX()][joueur.getY()];
            if (current.getEtat() == EtatZone.SUBMERGEE) {
                return "💀 Partie perdue : " + joueur.getNom() + " a été submergé(e) !";
            }
        }
    
        return null; //aucune eéfaite détectée
    }
    
    
}

