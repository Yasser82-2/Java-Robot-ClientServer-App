import java.io.*;
import java.net.*;

public class ServeurMessage {
    static int port = 9632; //port de communication

    public static void main(String[] args) {
        try {
            // création du serveur et attente de connexion
            ServerSocket serverSocket = new ServerSocket(port);
            System.out.println("Serveur en attente de connexion...");

            // acceptation de la connexion du client
            Socket clientSocket = serverSocket.accept();
            System.out.println("Client connecté: " + clientSocket.getInetAddress());

            // initialisation des flux de communication
            BufferedReader in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
            PrintWriter out = new PrintWriter(clientSocket.getOutputStream(), true);
            BufferedReader clavier = new BufferedReader(new InputStreamReader(System.in));

            Thread reception = new Thread(() -> { //thread pour écouter les messages du client
                try {
                    String message;
                    while ((message = in.readLine()) != null) { // lire les messages du client
                        System.out.println("Client: " + message); // afficher le message
                    }
                } catch (IOException e) {
                    System.out.println("Connexion fermée."); // erreur de connexion
                }
            });
            reception.start(); //démarrage du thread de réception

            // envoi des messages au client
            String message;
            while ((message = clavier.readLine()) != null) {
                out.println(message); //affichage du message dans le terminal
            }

            clientSocket.close(); // fermeture de la connexion
            serverSocket.close(); // fermeture du serveur
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}