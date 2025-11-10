import java.io.*;
import java.net.*;
public class ClientMessage {
    static int port = 9632; //port de communication

    public static void main(String[] args) { 
        if (args.length < 1) {
            System.out.println("Utilisation : java ClientMessage <adresse_serveur>"); // IP du serveur nécessaire
            return;
        }

        try {
            // connexion au serveur
            Socket socket = new Socket(args[0], port);
            System.out.println("Connecté au serveur.");

            // initialisation des flux de communication
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
            BufferedReader clavier = new BufferedReader(new InputStreamReader(System.in));

            Thread reception = new Thread(() -> { // thread pour écouter les messages du serveur
                try {
                    String message;
                    while ((message = in.readLine()) != null) { // lire les messages du serveur
                        System.out.println("Serveur: " + message); // afficher le message
                    }
                } catch (Exception e) { 
                    System.out.println("Connexion fermée."); // erreur de connexion
                }
            });
            reception.start(); //démarrage du thread de réception

            // envoi des messages au serveur
            String message;
            while ((message = clavier.readLine()) != null) { 
                out.println(message); // affichage du message dans le terminal
            }

            socket.close(); // fermeture de la connexion
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}