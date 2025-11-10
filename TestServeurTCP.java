import java.net.*;
import java.io.*;
public class TestServeurTCP {
    static int port = 9635;
    public static void main(String[] args) {
        try {
            ServerSocket socketServeur = new ServerSocket(port);
            System.out.println("Lancement du serveur sur le port " + port);
            while (true) {
                Socket socketClient = socketServeur.accept();
                System.out.println("Connexion avec le client: " + socketClient.getInetAddress());
                //BufferedReader in = new BufferedReader(new InputStreamReader(socketClient.getInputStream()));
                //PrintStream out = new PrintStream(socketClient.getOutputStream());
                //String message = in.readLine();
                InputStream in = spcketClient.getInputStream();
                FileOutputStream out = new FileOutputStream(args[0]);
                byte[] buffer = new byte[1024];
                int k;
                while ((k = in.read(buffer)) != -1) {
                    out.write(buffer, 0, k);
                }
                System.out.println("fichier reçu");
                out.close();
                socketClient.close();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
