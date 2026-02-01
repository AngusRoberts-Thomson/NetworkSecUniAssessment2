import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.net.ServerSocket;
import java.util.HashMap;

/**
 * A password manager server.
 * You will need to give it the ability to correctly store passwords and to send them back to the
 * client when requested.
 */
public class Server {
    static HashMap<String, String> storage = new  HashMap<>();

    public static boolean handleMessage(Socket conn, byte[] data) {
        try (
            ObjectOutputStream out = new ObjectOutputStream(conn.getOutputStream());
        ) {
            HashMap<String, String> storage = new HashMap<String, String>();
            String message = new String(data);
            String[] parsedInput = message.split(" ");
            if (parsedInput[0].equals("end")) {
                out.writeObject("bye.".getBytes());
                return true;
            }
            else if(parsedInput[0].equals("get")){
                if(Passwords(parsedInput[1]) == null){
                    out.writeObject("No website with that name has a password saved".getBytes());
                }else{
                    out.writeObject(Passwords(parsedInput[1]).getBytes());
                }

            }
            else{
                //String[] parsedInput = message.split(" ");

                String command = parsedInput[0];
                String website = parsedInput[1];
                String encryptedPassword = null;
                if(parsedInput.length > 3){
                    StringBuilder plainTextPasswordBuilder = new StringBuilder(parsedInput[2]);
                    for(int i = 3; i < parsedInput.length; i++){
                        plainTextPasswordBuilder.append(" "+parsedInput[i]+" ");
                    }
                    encryptedPassword = plainTextPasswordBuilder.toString();
                }
                else{
                    encryptedPassword = parsedInput[2];
                }
                Passwords(website,encryptedPassword);
                out.writeObject("Password successfully stored.".getBytes());
            }


            // TODO: Add handling for the other messages (including handling the passwords correctly)
            System.out.println("Client -> Server: " + message);
            //out.writeObject(data);
            return false;
        } catch (Exception e) {
            // TODO: Add some better error handling
            e.printStackTrace();
        }
        return false;
    }

    public static void main(String[] args) {
        String hostname = "localhost";
        int port = 22500;  // Arbitrary non-privileged port
        boolean end = false;
        System.out.format("Listening for a client on port %d\n", port);

        try (
            ServerSocket serverSocket = new ServerSocket(port)
        ) {
            do {
                Socket socket = serverSocket.accept();
                System.out.format(
                    "Connected by %s:%d\n",
                    socket.getInetAddress().toString(),
                    socket.getPort()
                );
                ObjectInputStream in = new ObjectInputStream(socket.getInputStream());
                byte data[] = (byte[]) in.readObject();
                end = handleMessage(socket, data);
                in.close();
                socket.close();
            } while (!end);

        } catch (Exception e) {
            // TODO: Add some better error handling
            e.printStackTrace();
        }
    }


    // below are two overloaded functions that just use the hashmap called storage to get and store passwords

    public static void Passwords(String website, String password){
        storage.put(website,password);
    }

    public static String Passwords(String website){
        boolean found = false;

        for(String key : storage.keySet()){ // make sure the website exists
            if(key.equals(website)){
                found = true;
            }
        }

        if(found == false){
            return null;
        }
        return storage.get(website);
    }
}