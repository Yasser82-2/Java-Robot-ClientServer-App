import java.net.*;
import java.io.*;
public class ClientCommun{
    static int port = 9632; // port de communication
    public static void main(String[] args) {
        
        Socket socket; // création du socket client

        try{
            InetAddress serveur = InetAddress.getByName(args[0]); // récupération de l'adresse IP du serveur en argument
            socket = new Socket(serveur, port);
            File file = new File(args[1]); // récupération du nom du fichier à envoyer en argument
            FileInputStream fileIn = new FileInputStream(file); // création du flux d'entrée pour le fichier
            OutputStream out = socket.getOutputStream(); // création du flux de sortie pour le socket
            DataOutputStream dataOut = new DataOutputStream(out); // création du flux de données pour le socket

            // envoi du nom eyt de la taille du fichier
            dataOut.writeUTF(file.getName());
            dataOut.writeLong(file.length());

            // envoi du contenu du fichier
            byte[] buffer = new byte[4096]; // taille du buffer
            int bytesRead;
            while ((bytesRead = fileIn.read(buffer)) != -1) { // lecture du fichier jusqu'à la fin (-1)
                out.write(buffer, 0, bytesRead); // écriture dans le socket 
            }

            System.out.println("Fichier envoyé : " + file.getName());
            fileIn.close(); // fermeture du flux d'entrée
            socket.close(); // fermeture du socket
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

