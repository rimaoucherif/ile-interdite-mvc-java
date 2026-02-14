import javax.swing.*;
import java.awt.event.*;
import java.awt.*;
import java.util.List;

public class Controleur {
    private final Ile ile;
    private final VueIle vue;
    private final JFrame frame; 
    private Joueur navigatorTarget = null;


    public Controleur(Ile ile, VueIle vue,JFrame frame) {
        this.ile = ile;
        this.vue = vue;
        this.frame = frame;
    }

    
    public JButton getBoutonFinDeTour() { //fin de tour bouton
        JButton bouton = new JButton("Fin de tour");
        bouton.addActionListener(e -> {
            ile.inonderTroisZones();
            vue.rafraichir(); //rafraichir chaque fois avec changes 
        });
        return bouton;
    }

   
    public void cellClicked(int i, int j) { //quelle action faire si une cellule est cliquee

        Joueur actif = ile.getJoueurActif();
        Role role = actif.getRole();
        boolean actionFaite = false;
    
        switch (role) {
            case PILOTE:
                actionFaite = actif.deplacerVers(i, j, ile);
                if (!actionFaite) {
                    JOptionPane.showMessageDialog(vue, "Pilote : vous ne pouvez pas vous déplacer sur cette case.");
                }
                break;
    
            case EXPLORATEUR:
            case PLONGEUR:
                actionFaite = actif.deplacerVers(i, j, ile);
                if (!actionFaite) {
                    JOptionPane.showMessageDialog(vue, role.name() + " : vous ne pouvez pas vous déplacer sur cette case.");
                }
                break;
    
            case INGENIEUR:
                Zone zIng = ile.getGrille()[i][j];
                if (zIng.getEtat() == EtatZone.INONDEE) {
                    actionFaite = actif.assecherZoneProche(ile);
                    if (!actionFaite) {
                        JOptionPane.showMessageDialog(vue, "Ingénieur : aucune zone à assécher autour.");
                    }
                }
                break;
    
            case NAVIGATEUR:
                if (navigatorTarget == null) {
                    for (Joueur autre : ile.getJoueurs()) {
                        if (autre != actif
                            && Math.abs(autre.getX() - actif.getX()) + Math.abs(autre.getY() - actif.getY()) == 1
                            && autre.getX() == i && autre.getY() == j) {
                            navigatorTarget = autre;
                            JOptionPane.showMessageDialog(vue,
                                "Navigateur : vous avez choisi " + autre.getNom()
                              + ". Maintenant, cliquez sur la case adjacente où le déplacer.");
                            break;
                        }
                    }
                } else {
                    boolean deplaceOK = actif.deplacerAutre(navigatorTarget, i, j, ile);
                    if (deplaceOK) {
                        actionFaite = true;
                        navigatorTarget = null;
                    } else {
                        JOptionPane.showMessageDialog(vue,
                            "Destination invalide : clic sur une case non adjacente ou submergée."
                          + "\nChoisissez à nouveau où déplacer " + navigatorTarget.getNom() + ".");
                    }
                }
                break;
    
            case MESSAGER:
                for (Joueur autre : ile.getJoueurs()) {
                    if (autre != actif && autre.getX() == i && autre.getY() == j) {
                        String[] types = {"Air", "Eau", "Terre", "Feu"};
                        int choixT = JOptionPane.showOptionDialog(
                            vue,
                            "Messager : choisissez la clé à donner à " + autre.getNom(),
                            "Donner une clé",
                            JOptionPane.DEFAULT_OPTION,
                            JOptionPane.QUESTION_MESSAGE,
                            null, types, types[0]
                        );
                        if (choixT >= 0) {
                            actionFaite = actif.donnerCle(autre, choixT);
                            if (!actionFaite) {
                                JOptionPane.showMessageDialog(vue,
                                    "Vous n’avez pas de clé de type " + types[choixT] + " !");
                            }
                        }
                        break;
                    }
                }
                break;
        }
    
        // Rafraichir no matter quelle role si une action est faite
        if (actionFaite) {
            vue.rafraichir();
            BorderLayout layout = (BorderLayout) frame.getContentPane().getLayout();
            Component old = layout.getLayoutComponent(BorderLayout.EAST);
            if (old != null) frame.remove(old);
            JPanel nouveau = vue.getPanneauInfosJoueurs();
            frame.add(nouveau, BorderLayout.EAST);
            frame.revalidate();
            frame.repaint();
        }
    }
}
    



