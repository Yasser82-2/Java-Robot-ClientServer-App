import java.io.*;
import java.net.*;
import java.util.List;
import java.util.ArrayList;
import javax.swing.*;
import java.awt.*;
import javax.imageio.ImageIO;

public class NewServeurRobot extends JFrame {
    private static final int PORT = 9632;
    private RobotPanel panel;
    private Point robotPosition = new Point(50, 50); // départ du robot
    private ObjectOutputStream out;
    private Socket clientSocket;
    private List<Point> trace = new ArrayList<>();  // déplacement du robot
    private ImageIcon imgHaut, imgBas, imgGauche, imgDroite, imgRobot;
    private JButton fhaut, fbas, fgauche, fdroite;

    public NewServeurRobot() {
        setTitle("Serveur - Contrôle du Robot");
        setSize(600, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // panel pour afficher le robot
        panel = new RobotPanel();
        add(panel, BorderLayout.CENTER);

        // boutons de contrôle
        JPanel buttonPanel = new JPanel(new BorderLayout());

        try {
            // boutons de commande et robot
            imgHaut = new ImageIcon("c:/Users/elise/Documents/documents/Cours/cours_ESE/4A/JAVA/TP1/haut.png"); // récupérer l'image
            fhaut = new JButton(imgHaut); //créer le bouton
            fhaut.addActionListener(e -> DeplacementRobot(0, -15)); // déplacer le robot

            imgBas = new ImageIcon("c:/Users/elise/Documents/documents/Cours/cours_ESE/4A/JAVA/TP1/bas.png");
            fbas = new JButton(imgBas);
            fbas.addActionListener(e -> DeplacementRobot(0, 15));

            imgGauche = new ImageIcon("c:/Users/elise/Documents/documents/Cours/cours_ESE/4A/JAVA/TP1/gauche.png");
            fgauche = new JButton(imgGauche);
            fgauche.addActionListener(e -> DeplacementRobot(-15, 0));

            imgDroite = new ImageIcon("c:/Users/elise/Documents/documents/Cours/cours_ESE/4A/JAVA/TP1/droite.png");
            fdroite = new JButton(imgDroite);
            fdroite.addActionListener(e -> DeplacementRobot(15, 0));

            imgRobot = new ImageIcon(ImageIO.read(new File("c:/Users/elise/Documents/documents/Cours/cours_ESE/4A/JAVA/TP1/robot.png")).getScaledInstance(30, 30, Image.SCALE_SMOOTH));

            //changement des tailles des boutons
            fhaut.setPreferredSize(new Dimension(50, 50));
            fbas.setPreferredSize(new Dimension(50, 50));
            fgauche.setPreferredSize(new Dimension(50, 50));
            fdroite.setPreferredSize(new Dimension(50, 50));

            // ajout des boutons au panel
            buttonPanel.add(fhaut, BorderLayout.NORTH);
            buttonPanel.add(fbas, BorderLayout.SOUTH);
            buttonPanel.add(fgauche, BorderLayout.WEST);
            buttonPanel.add(fdroite, BorderLayout.EAST);

            // ajout du panel de boutons en bas
            add(buttonPanel, BorderLayout.SOUTH);

        } catch (IOException e) {
            e.printStackTrace();
        }

        setVisible(true);
    }

    // envoi image et trajet au client
    private void EnvoiPositionImageClient() {
        try {
            if (out != null) {
                // trajet du robot
                out.writeObject(new ArrayList<>(trace));
                out.flush();
    
                // image du robot
                out.writeObject(new ImageIcon(imgRobot.getImage()));
                out.flush();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // déplacement du robot
    private void DeplacementRobot(int dx, int dy) {
        if (clientSocket != null && !clientSocket.isClosed()) {
            robotPosition.x += dx;
            robotPosition.y += dy;
            trace.add(new Point(robotPosition));  // ajout de la position à la trace
            panel.repaint();
            EnvoiPositionImageClient(); 
        }
    }

    public void startServer() {
        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            System.out.println("Serveur démarré sur le port " + PORT);
            clientSocket = serverSocket.accept();
            System.out.println("Client connecté.");
            
            // flux de communication
            ObjectInputStream in = new ObjectInputStream(clientSocket.getInputStream());
            out = new ObjectOutputStream(clientSocket.getOutputStream());
            EnvoiPositionImageClient();

            // lire les points envoyés par le client
            try {
                @SuppressWarnings("unchecked") // évite les avertissements
                List<Point> path = (List<Point>) in.readObject();
                System.out.println("Trajet reçu. Nombre de points : " + path.size()); // vérification du nombre de points
                // affichage du trajet
                for (Point p : path) {
                    panel.addPoint(p);
                }
            } catch (ClassNotFoundException e) {
                e.printStackTrace();
            }

            // boucle principale
            while (true) {
                try {
                    Thread.sleep(100); // 100ms de pause
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }

                EnvoiPositionImageClient(); // envoi de l'image et du trajet au client
            }
            
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    class RobotPanel extends JPanel {
        private List<Point> path = new ArrayList<>(); // points du client
        
        // ajout d'un point 
        public void addPoint(Point point) { 
            path.add(point);
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) { // affichage graphique
            super.paintComponent(g);
            g.setColor(Color.WHITE);
            g.fillRect(0, 0, getWidth(), getHeight());

            // dessine les points tracés par le client
            g.setColor(Color.BLUE);
            for (Point p : path) {
                g.fillOval(p.x - 7, p.y - 7, 30, 30); // Affichage des points
            }

            // dernier point du client en rouge (arrivée du robot)
            if (!path.isEmpty()) {
                Point lastPoint = path.get(path.size() - 1);
                g.setColor(Color.RED);
                g.fillOval(lastPoint.x - 7, lastPoint.y - 7, 30, 30);
                g.drawString("Arrivée", lastPoint.x, lastPoint.y + 45);  // Affichage du texte "Arrivée"
            }

            // trajet du robot
            g.setColor(Color.BLACK);
            for (int i = 1; i < trace.size(); i++) {
                Point p1 = trace.get(i - 1);
                Point p2 = trace.get(i);
                g.drawLine(p1.x, p1.y, p2.x, p2.y);  // Tracer une ligne entre les points successifs
            }

            // affichage du robot
            if (robotPosition != null) {
                g.drawImage(imgRobot.getImage(), robotPosition.x - imgRobot.getIconWidth() / 2, robotPosition.y - imgRobot.getIconHeight() / 2, this);            
            }
        }
    }

    // main de l'application
    public static void main(String[] args) {
        NewServeurRobot server = new NewServeurRobot();
        server.startServer();
    }
}