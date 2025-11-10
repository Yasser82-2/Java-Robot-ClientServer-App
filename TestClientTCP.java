import java.net.*;
import java.io.*;

public class TestClientTCP {
static int port = 9635;
public static void main(String[] args) {
Socket socket;
try {
InetAddress serveur = InetAddress.getByName(args[0]);
socket = new Socket(serveur, port);
//BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
//PrintStream out = new PrintStream(socket.getOutputStream());
//out.println("Message envoye par le Client au Serveur:"+args[1]);
//System.out.println(in.readLine());
File file = new File(args[1]);
FileInputStream flux = new FileInputStream(file);
OutputStream out = socket.getOutputStream();
byte[] buffer = new byte[1024];
int k;
while ((k = in.read(buffer)) != -1) {
    out.write(buffer, 0, k);
}
System.out.println("fichier envoyé");
out.close();
flux.close();
}
catch (Exception e) {
e.printStackTrace();}
}
}
