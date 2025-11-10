import java.net.*;
import java.io.*;
public class ServeurCommun {
    static int port = 9632; // port de communication

    public static void main(String[] args) {
        try {
            // création du socket serveur et attente de connexion du client
            java.net.ServerSocket socketServeur = new java.net.ServerSocket(port);
            System.out.println("Lancement du serveur");

            while (true) {
                // acceptation de la connexion du client
                Socket socketClient = socketServeur.accept();
                String message;
                System.out.println("Connexion avec le Client: " + socketClient.getInetAddress());

                // création des flux d'entrée et de sortie pour le socket
                BufferedReader in = new BufferedReader(new InputStreamReader(socketClient.getInputStream()));
                PrintStream out = new PrintStream(socketClient.getOutputStream()); 


                System.out.println("Message reçu du Client: ");
                message = in.readLine(); // lecture du message envoyé
                while (message != null){ 
                    System.out.println(message); // affichage du message
                    message = in.readLine(); // lire la ligne suivante
                }

                out.println("Message envoyé par le Serveur au Client: bien reçu");
                socketClient.close(); // fermeture du socket client
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}