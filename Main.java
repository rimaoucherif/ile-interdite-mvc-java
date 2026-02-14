import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        //creer l'ile et la vue
        Ile ile = new Ile(6, 6);
        VueIle vue = new VueIle(ile);

        //choix des role pour chaque joueur
        List<Role> rolesDisponibles = new ArrayList<>(Arrays.asList(Role.values()));
        Role role1 = choisirRole("Rima", rolesDisponibles);
        rolesDisponibles.remove(role1);
        Joueur joueur1 = new Joueur("Rima", 2, 3, role1);
        Role role2 = choisirRole("Malak", rolesDisponibles);
        rolesDisponibles.remove(role2);
        Joueur joueur2 = new Joueur("Malak", 4, 1, role2);

        //initialiser la liste des joueur
        List<Joueur> joueurs = new ArrayList<>();
        joueurs.add(joueur1);
        joueurs.add(joueur2);
        ile.ajouterJoueur(joueur1);
        ile.ajouterJoueur(joueur2);
        vue.setJoueurs(joueurs);

        //cration de la fenetre
        JFrame frame = new JFrame("L'Île Interdite");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new BorderLayout());

        Controleur controleur = new Controleur(ile, vue, frame);
        vue.setControleur(controleur);

        //panneau d infos et vue de l'ile
        frame.add(vue.getPanneauInfosJoueurs(), BorderLayout.EAST);
        frame.add(vue, BorderLayout.CENTER);

        //bouton fin de tour
        JButton finDeTourBtn = new JButton("Fin de tour");
        finDeTourBtn.addActionListener(e -> {
            Joueur actif = ile.getJoueurActif();
            int xAct = actif.getX(), yAct = actif.getY();

            double r = Math.random();
            if (r < 0.2) {
    
            } else if (r < 0.4) {
                ile.getGrille()[xAct][yAct].inonder();
            } else {
                actif.recevoirCleAleatoire();
            }

            ile.inonderTroisZones();
            vue.rafraichir();

            //verification de la raison de defaite
            String messageDefaite = ile.raisonDefaite();
            if (messageDefaite != null) {
                JOptionPane.showMessageDialog(frame, messageDefaite);
                System.exit(0);
            }

            miseAJourInfos(frame, vue);
            ile.joueurSuivant();
            vue.rafraichir();

            if (ile.partieGagnee()) {
                JOptionPane.showMessageDialog(frame,
                        "🎉 Victoire ! Tous les artefacts sont récupérés et vous êtes à l'héliport !");
                System.exit(0);
            }

            vue.requestFocusInWindow();
        });

        JPanel controlPanel = new JPanel();
        controlPanel.add(finDeTourBtn);
        frame.add(controlPanel, BorderLayout.SOUTH);

        //gere clavier
        vue.setFocusable(true);
        vue.requestFocusInWindow();
        vue.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                Joueur actif = ile.getJoueurActif();
                if (!actif.peutAgir()) return;
                int x = actif.getX(), y = actif.getY();
                boolean actionFaite = false;

                switch (e.getKeyCode()) {
                    case KeyEvent.VK_UP:
                        actionFaite = actif.deplacerVers(x - 1, y, ile);
                        break;
                    case KeyEvent.VK_DOWN:
                        actionFaite = actif.deplacerVers(x + 1, y, ile);
                        break;
                    case KeyEvent.VK_LEFT:
                        actionFaite = actif.deplacerVers(x, y - 1, ile);
                        break;
                    case KeyEvent.VK_RIGHT:
                        actionFaite = actif.deplacerVers(x, y + 1, ile);
                        break;
                    case KeyEvent.VK_SPACE:
                        actionFaite = actif.assecherZoneProche(ile);
                        break;
                    case KeyEvent.VK_R: {
                        Zone z = ile.getGrille()[x][y];
                        Zone.TypeZone t = z.getType();
                        int elem = -1;
                        switch (t) {
                            case ARTEFACT_AIR:
                                elem = 0;
                                break;
                            case ARTEFACT_EAU:
                                elem = 1;
                                break;
                            case ARTEFACT_TERRE:
                                elem = 2;
                                break;
                            case ARTEFACT_FEU:
                                elem = 3;
                                break;
                        }
                        if (elem != -1 && actif.getClef(elem) > 0 && !actif.aArtefact(elem)) {
                            actif.retirerCle(elem);
                            actif.ajouterArtefact(elem);
                            actif.consommerAction();
                            z.setType(Zone.TypeZone.NORMALE);
                            actionFaite = true;
                        }
                        break;
                    }
                }

                if (actionFaite) {
                    vue.rafraichir();
                    miseAJourInfos(frame, vue);
                }
            }
        });

        
        frame.setSize(800, 600);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
        vue.requestFocusInWindow();
        vue.rafraichir(); 

        Zone.testInondationZone();
        Zone.testAssechementZone();
        Joueur.testDeplacementJoueur();


    }

    private static Role choisirRole(String nom, List<Role> dispo) {
        return (Role) JOptionPane.showInputDialog(
                null, "Choisissez le rôle de " + nom + " :",
                "Sélection du rôle", JOptionPane.QUESTION_MESSAGE,
                null, dispo.toArray(new Role[0]), dispo.get(0)
        );
    }

    private static void miseAJourInfos(JFrame frame, VueIle vue) {
        BorderLayout layout = (BorderLayout) frame.getContentPane().getLayout();
        Component old = layout.getLayoutComponent(BorderLayout.EAST);
        if (old != null) frame.remove(old);
        frame.add(vue.getPanneauInfosJoueurs(), BorderLayout.EAST);
        frame.revalidate();
        frame.repaint();
    }
}
