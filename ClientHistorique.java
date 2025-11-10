import java.awt.*;
import java.io.*;
import java.net.*;
import javax.swing.*;

public class ClientHistorique extends JFrame {
    private JTextArea textArea;
    private JTextField inputField;
    private JButton sendButton;
    private PrintWriter out;
    private BufferedReader in;

    public ClientHistorique(String serverAddress) {
        // interface graphique
        setTitle("Client Chat");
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

        //écouteurs d'événements pour le bouton et le champ de texte
        sendButton.addActionListener(e -> envoyerMessage()); 
        inputField.addActionListener(e -> envoyerMessage());

        setVisible(true);

        seConnecterAuServeur(serverAddress); // connexion au serveur
    }

    private void seConnecterAuServeur(String serverAddress) {
        try {
            //création du socket et connexion au serveur
            Socket socket = new Socket(serverAddress, 9632);
            textArea.append("Connecté au serveur.\n");

            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            out = new PrintWriter(socket.getOutputStream(), true);

            Thread reception = new Thread(() -> { // écoute des messages du serveur
                // réception des messages
                try {
                    String message;
                    while ((message = in.readLine()) != null) { 
                        textArea.append("Serveur : " + message + "\n"); // affichage du message si réception
                    }
                } catch (IOException e) {
                    textArea.append("Connexion fermée.\n");
                }
            });
            reception.start();
        } catch (IOException e) {
            textArea.append("Erreur de connexion au serveur.\n");
            e.printStackTrace();
        }
    }

    // envoi du message au serveur
    private void envoyerMessage() {
        String message = inputField.getText().trim();
        if (!message.isEmpty() && out != null) {
            textArea.append("Client : " + message + "\n"); // affichage du message envoyé
            out.println(message);
            inputField.setText(""); // réinitialisation du champ de texte
        }
    }

    // lancement du client
    public static void main(String[] args) {
        if (args.length < 1) {
            System.out.println("Utilisation : java ClientHistorique <adresse_serveur>"); //adrese IP du serveur nécessaire
            return;
        }
        new ClientHistorique(args[0]);
    }
}