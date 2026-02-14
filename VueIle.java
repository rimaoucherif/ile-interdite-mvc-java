import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.Box;

import java.awt.GridLayout;
import java.awt.Color;
import java.awt.Image;
import java.awt.Graphics2D;
import java.awt.Toolkit;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.awt.image.FilteredImageSource;
import java.awt.image.ImageFilter;
import java.awt.image.ImageProducer;
import java.awt.image.RGBImageFilter;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;

import java.util.List;
import java.util.ArrayList;

public class VueIle extends JPanel {
    private final Ile ile;
    private final JLabel[][] labels;
    private List<Joueur> joueurs;
    private Controleur controleur;

    
    private ImageIcon tileNormale;
    private ImageIcon tileInondee;
    private ImageIcon tileSubmergee;
    private ImageIcon spriteRima;
    private ImageIcon spriteMalak;
    private ImageIcon artifactAir;
    private ImageIcon artifactEau;
    private ImageIcon artifactTerre;
    private ImageIcon artifactFeu;
    private ImageIcon heliport;
    
    
    private final int PLAYER_SIZE = 64;
    private final int ARTIFACT_SIZE = 48;

    public VueIle(Ile ile) { //classe responsable de l'affichage graphique du jeu cad la grille
        this.ile = ile;
        
        
        loadImages();

        
        int rows = ile.getGrille().length;
        int cols = ile.getGrille()[0].length;
        setLayout(new GridLayout(rows, cols));
        labels = new JLabel[rows][cols];

        
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                JLabel lbl = new JLabel("", SwingConstants.CENTER);
                lbl.setVerticalTextPosition(SwingConstants.BOTTOM);
                lbl.setHorizontalTextPosition(SwingConstants.CENTER);
                lbl.setBorder(BorderFactory.createLineBorder(Color.BLACK));
                lbl.setOpaque(true);
                
                
                final int x = i, y = j;
                lbl.addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseClicked(MouseEvent e) {
                        if (controleur != null) {
                            controleur.cellClicked(x, y);
                        }
                    }
                    
                    @Override
                    public void mouseEntered(MouseEvent e) {
                        lbl.setBorder(BorderFactory.createLineBorder(Color.YELLOW, 2));
                    }
                    
                    @Override
                    public void mouseExited(MouseEvent e) {
                        lbl.setBorder(BorderFactory.createLineBorder(Color.BLACK, 1));
                    }
                });
                
                labels[i][j] = lbl;
                add(lbl);
            }
        }

        
        rafraichir();
    }

    
    private BufferedImage makeTransparent(BufferedImage img, Color colorToRemove) {
        int width = img.getWidth();
        int height = img.getHeight();
        BufferedImage transparentImg = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
    
        int targetRGB = colorToRemove.getRGB() & 0x00FFFFFF; // enlever alpha
    
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int pixel = img.getRGB(x, y) & 0x00FFFFFF;
                if (pixel == targetRGB) {
                    // couleur cible : rendre totalement transparent
                    transparentImg.setRGB(x, y, 0x00000000);
                } else {
                    // sinon, recopier pixel avec opacité 100%
                    transparentImg.setRGB(x, y, img.getRGB(x, y));
                }
            }
        }
        return transparentImg;
    }

    //chargement des images necessaire
    private void loadImages() {
        try {
            
            tileNormale = new ImageIcon(ImageIO.read(new File("ground.jpg")));
            tileInondee = new ImageIcon(ImageIO.read(new File("water.jpg")));
            tileSubmergee = new ImageIcon(ImageIO.read(new File("submergee.jpg")));
            
            
            spriteRima = new ImageIcon(ImageIO.read(new File("rima.jpg")));
            spriteMalak = new ImageIcon(ImageIO.read(new File("malak.png")));
            
            
            BufferedImage airImg = ImageIO.read(new File("air.jpg"));
            artifactAir = new ImageIcon(makeTransparent(airImg, new Color(255, 255, 255)));
            
            BufferedImage eauImg = ImageIO.read(new File("eau.jpg"));
            artifactEau = new ImageIcon(makeTransparent(eauImg, new Color(255, 255, 255)));
            
            BufferedImage terreImg = ImageIO.read(new File("earth.jpg"));
            artifactTerre = new ImageIcon(makeTransparent(terreImg, new Color(255, 255, 255)));
            
            BufferedImage feuImg = ImageIO.read(new File("fire2.png"));
            artifactFeu = new ImageIcon(makeTransparent(feuImg, new Color(255, 255, 255)));
            
            BufferedImage heliImg = ImageIO.read(new File("helicopter.jpg"));
            heliport = new ImageIcon(makeTransparent(heliImg, new Color(76, 153, 0)));
             
            
        } catch (IOException e) {
            try {
                
                tileNormale = new ImageIcon(ImageIO.read(new File("src/ProjetPOGL/ground.jpg")));
                tileInondee = new ImageIcon(ImageIO.read(new File("src/ProjetPOGL/water.jpg")));
                tileSubmergee = new ImageIcon(ImageIO.read(new File("src/ProjetPOGL/submergee.jpg")));
                
                spriteRima = new ImageIcon(ImageIO.read(new File("src/ProjetPOGL/rima.jpg")));
                spriteMalak = new ImageIcon(ImageIO.read(new File("src/ProjetPOGL/malak.png")));
                
               
                BufferedImage airImg = ImageIO.read(new File("src/ProjetPOGL/air.jpg"));
                artifactAir = new ImageIcon(makeTransparent(airImg, new Color(255, 255, 255)));
                
                BufferedImage eauImg = ImageIO.read(new File("src/ProjetPOGL/eau.jpg"));
                artifactEau = new ImageIcon(makeTransparent(eauImg, new Color(255, 255, 255)));
                
                BufferedImage terreImg = ImageIO.read(new File("src/ProjetPOGL/earth.jpg"));
                artifactTerre = new ImageIcon(makeTransparent(terreImg, new Color(255, 255, 255)));
                
                BufferedImage feuImg = ImageIO.read(new File("src/ProjetPOGL/fire2.png"));
                artifactFeu = new ImageIcon(makeTransparent(feuImg, new Color(255, 255, 255)));
                
                BufferedImage heliImg = ImageIO.read(new File("src/ProjetPOGL/helicopter.png"));
                heliport = new ImageIcon(makeTransparent(heliImg, new Color(76, 153, 0)));
                
            } catch (IOException e2) {
                System.out.println("Error loading images: " + e2.getMessage());
                useColoredLabelsInstead();
            }
        }
            
        
        
        scaleImages();
    }
    
   
    private void useColoredLabelsInstead() {
        
        tileNormale = null;
        tileInondee = null;
        tileSubmergee = null;
        spriteRima = null;
        spriteMalak = null;
        artifactAir = null;
        artifactEau = null;
        artifactTerre = null;
        artifactFeu = null;
        heliport = null;
    }
    
    //redimensionner les image pour les adapter a l'affichage
    private void scaleImages() {
        if (spriteRima != null) {
            spriteRima = new ImageIcon(spriteRima.getImage().getScaledInstance(
                PLAYER_SIZE, PLAYER_SIZE, Image.SCALE_SMOOTH));
        }
        
        if (spriteMalak != null) {
            spriteMalak = new ImageIcon(spriteMalak.getImage().getScaledInstance(
                PLAYER_SIZE, PLAYER_SIZE, Image.SCALE_SMOOTH));
        }
        
        if (artifactAir != null) {
            artifactAir = new ImageIcon(artifactAir.getImage().getScaledInstance(
                ARTIFACT_SIZE, ARTIFACT_SIZE, Image.SCALE_SMOOTH));
        }
        
        if (artifactEau != null) {
            artifactEau = new ImageIcon(artifactEau.getImage().getScaledInstance(
                ARTIFACT_SIZE, ARTIFACT_SIZE, Image.SCALE_SMOOTH));
        }
        
        if (artifactTerre != null) {
            artifactTerre = new ImageIcon(artifactTerre.getImage().getScaledInstance(
                ARTIFACT_SIZE, ARTIFACT_SIZE, Image.SCALE_SMOOTH));
        }
        
        if (artifactFeu != null) {
            artifactFeu = new ImageIcon(artifactFeu.getImage().getScaledInstance(
                ARTIFACT_SIZE, ARTIFACT_SIZE, Image.SCALE_SMOOTH));
        }
        
        if (heliport != null) {
            heliport = new ImageIcon(heliport.getImage().getScaledInstance(
                ARTIFACT_SIZE, ARTIFACT_SIZE, Image.SCALE_SMOOTH));
        }
    }

    public void setControleur(Controleur c) {
        this.controleur = c;
    }

    public void setJoueurs(List<Joueur> joueurs) {
        this.joueurs = joueurs;
    }

    //maj l'affichage du plateau selon l'etat des case et de la position des joueur
    public void rafraichir() {
        Zone[][] grid = ile.getGrille();
        for (int i = 0; i < grid.length; i++) {
            for (int j = 0; j < grid[0].length; j++) {
                Zone z = grid[i][j];
                JLabel lbl = labels[i][j]; //recupere le label graphique correspondant
    
                 //si aucune image n'est charger pour les cases
                if (tileNormale == null) {
                    switch (z.getEtat()) {
                        //change juste la couleur de fond selon l'etat
                        case NORMALE:    lbl.setBackground(new Color(152, 251, 152)); break; 
                        case INONDEE:    lbl.setBackground(new Color(135, 206, 250)); break; 
                        case SUBMERGEE:  lbl.setBackground(new Color(25, 25, 112));   break; 
                        default:         lbl.setBackground(new Color(152, 251, 152)); break;
                    }
                    lbl.setIcon(null);
                } else {
                    
                    switch (z.getEtat()) {
                         //sinon utilise les image correspondantes à l'etat
                        case NORMALE:    lbl.setIcon(tileNormale);   break;
                        case INONDEE:    lbl.setIcon(tileInondee);   break;
                        case SUBMERGEE:  lbl.setIcon(tileSubmergee); break;
                        default:         lbl.setIcon(tileNormale);   break;
                    }
                }
                
                
                lbl.setText(""); //reinitialise le texte afficher dans la case
                
                 //si un artefact est disponible sur la zone
                if (z.estDisponible() && tileNormale == null) {
                    switch (z.getType()) {
                        case ARTEFACT_AIR:   lbl.setText("Air");   break;
                        case ARTEFACT_EAU:   lbl.setText("Eau");   break;
                        case ARTEFACT_TERRE: lbl.setText("Terre"); break;
                        case ARTEFACT_FEU:   lbl.setText("Feu");   break;
                        default: break;
                    }
                } else if (z.getType() == Zone.TypeZone.HELIPORT && tileNormale == null) {
                    lbl.setText("Heli");
                }
                
               //liste de joueurs presents sur la case
                List<Joueur> playersOnTile = new ArrayList<>();
                if (joueurs != null) {
                    for (Joueur pj : joueurs) {
                        if (pj.getX() == i && pj.getY() == j) {
                            playersOnTile.add(pj);
                        }
                    }
                }
                
                
                if (tileNormale != null && z.estDisponible()) {
                    ImageIcon artifactImg = null;
                    switch (z.getType()) {
                        case ARTEFACT_AIR:   artifactImg = artifactAir;   break;
                        case ARTEFACT_EAU:   artifactImg = artifactEau;   break;
                        case ARTEFACT_TERRE: artifactImg = artifactTerre; break;
                        case ARTEFACT_FEU:   artifactImg = artifactFeu;   break;
                        default: break;
                    }
                    
                    //superpose l'image de l'artefact a la case
                    if (artifactImg != null) {
                        lbl.setIcon(createLayeredIcon(lbl.getIcon(), artifactImg));
                    }

                } else if (tileNormale != null && z.getType() == Zone.TypeZone.HELIPORT) {
                    lbl.setIcon(createLayeredIcon(lbl.getIcon(), heliport));
                }
                
               
                if (!playersOnTile.isEmpty()) {
                    if (tileNormale != null) {
                        
                        //si on a des image alors superposer aussi les sprite(image) des joueur
                        ImageIcon currentIcon = (ImageIcon) lbl.getIcon();
                        
                        
                        if (playersOnTile.size() == 1) {
                            Joueur player = playersOnTile.get(0);
                            ImageIcon playerIcon = player.getNom().equalsIgnoreCase("Rima") 
                                               ? spriteRima : spriteMalak;
                            lbl.setIcon(createLayeredIcon(currentIcon, playerIcon));
                        } 
                        
                        else if (playersOnTile.size() >= 2) {
                            lbl.setIcon(createTwoPlayerIcon(currentIcon, 
                                                           playersOnTile.get(0).getNom().equalsIgnoreCase("Rima") ? spriteRima : spriteMalak,
                                                           playersOnTile.get(1).getNom().equalsIgnoreCase("Rima") ? spriteRima : spriteMalak));
                        }
                    }
                    
                    // en mode texte on afficher les noms des joueur
                    if (playersOnTile.size() == 1) {
                        lbl.setText("<html><center><b>" + playersOnTile.get(0).getNom() + "</b></center></html>");
                    } else if (playersOnTile.size() >= 2) {
                        lbl.setText("<html><center><b>" + playersOnTile.get(0).getNom() + "<br>" + 
                                   playersOnTile.get(1).getNom() + "</b></center></html>"); //quand y a 2 joueur sur la meme case on fait un retour a la ligne
                    }
                }
            }
        }
    }
    
    //superpose 2 joueur sur la meme case
    private ImageIcon createTwoPlayerIcon(ImageIcon baseIcon, ImageIcon player1Icon, ImageIcon player2Icon) {
        if (baseIcon == null) {
            
            BufferedImage blank = new BufferedImage(128, 128, BufferedImage.TYPE_INT_ARGB);
            baseIcon = new ImageIcon(blank);
        }
        
        // recuperer la taille de l'icone de base
        int width = baseIcon.getIconWidth();
        int height = baseIcon.getIconHeight();
        
        //cree une nouvelle image vide pour combiner tout
        BufferedImage combined = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = combined.createGraphics();
        
        
        baseIcon.paintIcon(null, g, 0, 0);
        
        
        // Dessine le premier joueur a gauche
        int playerWidth = player1Icon.getIconWidth();
        int playerHeight = player1Icon.getIconHeight();
        int x1 = width/4 - playerWidth/4;
        int y1 = (height - playerHeight)/2;
        player1Icon.paintIcon(null, g, x1, y1);
        
        
        // Dessine le deuxieme joueur a droite
        int x2 = width*3/4 - playerWidth*3/4;
        int y2 = (height - playerHeight)/2;
        player2Icon.paintIcon(null, g, x2, y2);
        
        g.dispose();
        
        return new ImageIcon(combined);
    }
    
    //superpose une image sur une autre
    private ImageIcon createLayeredIcon(javax.swing.Icon baseIcon, ImageIcon overlayIcon) {
        if (baseIcon == null) return overlayIcon; //si pas d'image de base afficher seulement superposition
        
        //determine la taille de l'icone finale
        int width = Math.max(baseIcon.getIconWidth(), overlayIcon.getIconWidth());
        int height = Math.max(baseIcon.getIconHeight(), overlayIcon.getIconHeight());
        
        BufferedImage combined = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = combined.createGraphics();
        
        
        baseIcon.paintIcon(null, g, 0, 0);
        
       //mettre la superpostion au centre
        int x = (width - overlayIcon.getIconWidth()) / 2;
        int y = (height - overlayIcon.getIconHeight()) / 2;
        overlayIcon.paintIcon(null, g, x, y);
        
        g.dispose(); //termine le dessin 
         
        return new ImageIcon(combined); //retourne l'image superposer
    }

    //cree le panneau a droite contenant les info des joueur
    public JPanel getPanneauInfosJoueurs() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createTitledBorder("Infos Joueurs"));
    
        String[] elements = {"Air", "Eau", "Terre", "Feu"};
        String[] emojis = {"🌀", "💧", "🌍", "🔥"};
    
        for (Joueur j : joueurs) { //pour chaque joueur creer un label d'infos
            boolean isActive = j == ile.getJoueurActif();
            StringBuilder sb = new StringBuilder();
            sb.append("<html>");

            //si joueur actif alors surlignage special
            if (isActive) {
                sb.append("<span style='font-size:14pt; color:#FF69B4;'>➤ "); 
            } else {
                sb.append("<span style='font-size:12pt;'>");
            }
            sb.append("<b>").append(j.getNom()).append("</b></span>");
            sb.append("<br>Rôle: <b>").append(j.getRole().name()).append("</b><br>");
            sb.append("Actions: ");
            for (int a = 0; a < j.getActionsRestantes(); a++) sb.append("⚡");
            for (int a = j.getActionsRestantes(); a < 3; a++) sb.append("○");
            sb.append("<br><i>").append(j.getRole().getUtility()).append("</i><br>");
            sb.append("Clés: ");
            for (int i = 0; i < 4; i++) if (j.getClef(i)>0) sb.append(emojis[i]).append("×").append(j.getClef(i)).append(" ");
            sb.append("<br>Artefacts: ");
            for (int i = 0; i < 4; i++) sb.append(emojis[i]).append(j.aArtefact(i)?" ✅ ":" ❌ ");
            sb.append("</html>");
    
            JLabel label = new JLabel(sb.toString());
            if (isActive) {
                label.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(255, 105, 180), 2), 
                    BorderFactory.createEmptyBorder(8,8,8,8)
                ));
            } else {
                label.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));
            }
            panel.add(label);
            panel.add(Box.createVerticalStrut(5)); //petit espace entre deux joueur
        }
        return panel;
    }
}