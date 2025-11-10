import java.awt.*;
import java.io.*;
import java.net.*;
import javax.swing.*;

public class ServeurHistorique extends JFrame {
    private JTextArea textArea;
    private JTextField inputField;
    private JButton sendButton;
    private PrintWriter out;
    private BufferedReader in;

    public ServeurHistorique() {
        // interface graphique
        setTitle("Serveur Chat");
        setSize(400, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // espace pour afficher les messages
        textArea = new JTextArea();
        textArea.setEditable(false);
        add(new JScrollPane(textArea), BorderLayout.CENTER);

        // champ de texte et bouton pour envoyer des messages
        JPanel panel = new JPanel(new BorderLayout());
        inputField = new JTextField();
        sendButton = new JButton("Envoyer");
        panel.add(inputField, BorderLayout.CENTER); // ajout au panel du champ de texte
        panel.add(sendButton, BorderLayout.EAST); // ajout au panel du bouton
        add(panel, BorderLayout.SOUTH);

        // écouteurs d'événements pour le bouton et le champ de texte
        sendButton.addActionListener(e -> envoyerMessage());
        inputField.addActionListener(e -> envoyerMessage());

        setVisible(true);

        lancerServeur(); 
    }

    private void lancerServeur() {
        try {
            // création du serveur et attente du client
            ServerSocket serverSocket = new ServerSocket(9632);
            textArea.append("Serveur en attente de connexion...\n");

            // acceptation de la connexion
            Socket clientSocket = serverSocket.accept(); // 
            textArea.append("Client connecté : " + clientSocket.getInetAddress() + "\n");

            in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
            out = new PrintWriter(clientSocket.getOutputStream(), true);

            Thread reception = new Thread(() -> { // écoute des messages du client
                // réception des messages
                try {
                    String message;
                    while ((message = in.readLine()) != null) {
                        textArea.append("Client : " + message + "\n"); // affichage du message si réception
                    }
                } catch (IOException e) {
                    textArea.append("Connexion fermée.\n");
                }
            });
            reception.start();
        } catch (IOException e) {
            textArea.append("Erreur du serveur.\n");
            e.printStackTrace();
        }
    }

    // envoi du message au client
    private void envoyerMessage() {
        String message = inputField.getText().trim();
        if (!message.isEmpty() && out != null) {
            textArea.append("Serveur : " + message + "\n"); // affichage du message envoyé
            out.println(message);
            inputField.setText(""); // réinitialisation du champ de texte
        }
    }

    // lancement du serveur
    public static void main(String[] args) {
        new ServeurHistorique();
    }
}