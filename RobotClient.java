import java.io.*;
import java.net.*;
import java.util.List;
import java.util.ArrayList;
import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.imageio.ImageIO;

public class RobotClient extends JFrame {
    private static final String SERVER_IP = "10.47.126.128";
    private static final int SERVER_PORT = 9632;

    private ClientPanel panel;
    private List<Point> path = new ArrayList<>(); //trajet à suivre
    private List<Point> trace = new ArrayList<>();  // déplacement robot
    private ObjectInputStream in;
    private ObjectOutputStream out;
    private Socket socket;

    public RobotClient() {
        try {
            // connexion au serveur
            socket = new Socket(SERVER_IP, SERVER_PORT);
            // flux de communication
            out = new ObjectOutputStream(socket.getOutputStream());
            in = new ObjectInputStream(socket.getInputStream());
            System.out.println("Connexion établie au serveur");
            new Thread(() -> EcoutePositionRobot()).start();  // écoute des positions
        } catch (IOException e) {
            e.printStackTrace();
        }

        //interface graphique
        setTitle("Client - Traçage du Robot");
        setSize(600, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        panel = new ClientPanel();
        add(panel, BorderLayout.CENTER);

        // écouteur de la souris pour ajouter des points au trajet
        panel.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                path.add(new Point(e.getX(), e.getY()));  // ajout point au trajet
                panel.setPath(path);
                panel.repaint();
            }
        });

        //bouton pour envoyer le trajet
        JButton sendButton = new JButton("Envoyer le trajet au serveur");
        sendButton.addActionListener(e -> EnvoiTrajet());
        add(sendButton, BorderLayout.SOUTH);

        setVisible(true);
    }

    // envoi du trajet au serveur
    private void EnvoiTrajet() {
        try {
            out.writeObject(panel.RecupTrajet());
            out.flush(); // envoi du trajet au serveur immédiatement
            System.out.println("Trajet envoyé au serveur.");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // écoute des positions et image du robot
    @SuppressWarnings("unchecked") // éviter avertissements
    private void EcoutePositionRobot() {
        try {
            while (true) {
                // position
                try {
                    trace = (List<Point>) in.readObject();
                    panel.setTrace(trace);
                    if (!trace.isEmpty()) {
                        Point lastPosition = trace.get(trace.size() - 1);
                        panel.setPositionDuRobot(lastPosition.x, lastPosition.y);
                    }
                } catch (ClassNotFoundException e) {
                    e.printStackTrace();
                }
                // image
                try{
                    Object objImage = in.readObject();
                    if (objImage instanceof ImageIcon) {
                        ImageIcon imageIcon = (ImageIcon) objImage;
                        panel.setRobotImage(imageIcon.getImage());
                    }
                } catch (ClassNotFoundException e) {
                    e.printStackTrace();
                }
                panel.repaint();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // panel pour afficher robot et trajet
    class ClientPanel extends JPanel { 
        private int robotX = 10, robotY = 10;
        private List<Point> path = new ArrayList<>();
        private List<Point> robotTrace = new ArrayList<>();
        private Image robotImage;
        // trace du robot
        public void setTrace(List<Point> trace) {
            this.robotTrace = trace; 
        }
        // image du robot
        public void setRobotImage(Image image) {
            this.robotImage = image;
        }
        // ajout d'un point au trajet
        public void setPath(List<Point> path) {
            this.path = path;
        }
        // récupération du trajet
        public List<Point> RecupTrajet() {
            return this.path;
        }
        // position du robot
        public void setPositionDuRobot(int x, int y) {
            this.robotX = x;
            this.robotY = y;
            robotTrace.add(new Point(x, y)); // ajoute la position à la trace
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) { // affichage graphique
            super.paintComponent(g);
            g.setColor(Color.WHITE);
            g.fillRect(0, 0, getWidth(), getHeight());

            // dessine les points du trajet 
            g.setColor(Color.BLUE);
            for (Point p : path) {
                g.fillOval(p.x -7, p.y -7, 30, 30); // même taille que le robot et décalage pour centrer
            }
            // dernier point en rouge (arrivée du robot)
            if (!path.isEmpty()) { 
                Point lastPoint = path.get(path.size() - 1);
                g.setColor(Color.RED);
                g.fillOval(lastPoint.x -7, lastPoint.y -7, 30, 30);
                g.drawString("Arrivée", lastPoint.x , lastPoint.y + 45);
            }

            // affichage le robot
            if (robotX >= 0 && robotY >= 0 && robotX < getWidth() && robotY < getHeight()) { // robot dans la fenêtre ?
                if (robotImage != null) {
                    g.drawImage(robotImage, robotX -15, robotY -15, 30, 30, this); // image du robot centré et même taille que serveur
                }
            }

            // trajet du robot
            if (trace != null && trace.size() > 1) {
                g.setColor(Color.BLACK);
                for (int i = 1; i < trace.size(); i++) {
                    Point p1 = trace.get(i - 1);
                    Point p2 = trace.get(i);
                    g.drawLine(p1.x, p1.y, p2.x, p2.y);
                }
            }
        }
    }

    // main de l'application
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new RobotClient());
    }
}
