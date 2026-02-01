import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.math.BigInteger;
import java.net.Socket;
import java.util.Scanner;

/**
 * A password manager client.
 * You will need to give it an interface with the options to send the server a password to store, to
 * get a stored password from the server, and to end the programs. You will also have to implement RSA
 * and use it correctly so that the server and any possible interceptor can never read the passwords.
 */
public class Client {

    /**
     * Send and receive a message in bytes to the specified host at the specified port.
     * 
     * @param host string stating the name or ip address of the server
     * @param port int stating the port number of the server
     * @param message byte array containing the message to send to the server
     * @return a byte array containing the message that is received back from the server
     */
    public static byte[] sendReceive(String hostname, int port, byte[] message) {
        try (
            Socket s = new Socket(hostname, port);
        ) {
            ObjectOutputStream out = new ObjectOutputStream(s.getOutputStream());
            out.writeObject(message);  // Send the message to the server
            out.flush();
            ObjectInputStream in = new ObjectInputStream(s.getInputStream());
            byte buffer[] = (byte[]) in.readObject(); // Receive a message from the server
            return buffer;
        } catch (Exception e) {
            // TODO: Add some better error handling
            e.printStackTrace();
        }
        return null;
    }


    public static void main(String[] args) {
        String hostname = "localhost";
        int port = 22500;
        boolean finished = false;

        Scanner terminalInput = new Scanner(System.in);
        System.out.println("Welcome to the SENG2250 password manager client, you have the following options:");
        String userInput = null; // initalize user input so we can use it out of scope
        while (finished == false) { // loops until input is end
            System.out.println("- store <website> <password>");
            System.out.println("- get <website>\n- end");
            System.out.print("> ");
            userInput = terminalInput.nextLine();
            String[] parsedInput = userInput.split(" "); // string processing
            String finalUserInputString = null;
            boolean valid = false;
            boolean shouldrun = true;
            if(parsedInput[0].toLowerCase().equals("end")){ // make sure EnD is same as end
                finished = true;
                finalUserInputString = "end";
                valid = true;
                System.out.println(new String(sendReceive(hostname, port, finalUserInputString.getBytes())));
            }
            else if(parsedInput[0].toLowerCase().equals("store")){
                String plainTextPassword = null;

                if(parsedInput.length > 3) { // if length bigger than three the password has spaces
                    StringBuilder plainTextPasswordBuilder = new StringBuilder(parsedInput[2]); // add all the next password words into one password
                    for (int i = 3; i < parsedInput.length; i++) { // start at 3 as first 2 are not password and 3 is already done above so start at word 4
                        plainTextPasswordBuilder.append(" " + parsedInput[i] + " "); // combine
                    }
                    plainTextPassword = plainTextPasswordBuilder.toString(); // use strings
                }
                else if(parsedInput.length == 2) { // error handling
                    System.out.println("You didnt include a password for yoour website");
                    valid = false;

                    shouldrun = false;
                }
                else{
                    plainTextPassword = parsedInput[2];
                }
                if(shouldrun == true){ // below is just using my RSA and calling to the server
                    BigInteger encryptedPassword = password.encryptPlaintext(plainTextPassword);
                    String encryptedPasswordString = encryptedPassword.toString();

                    StringBuilder finalUserInput = new StringBuilder(parsedInput[0]+" "+parsedInput[1].toLowerCase()+" "+encryptedPasswordString);
                    finalUserInputString = finalUserInput.toString();
                    valid = true;
                    System.out.println(new String(sendReceive(hostname, port, finalUserInputString.getBytes())));
                }
                else{
                    shouldrun = true;
                }


            }
            else if(parsedInput[0].toLowerCase().equals("get")){// the get functionaility
                if(parsedInput.length > 2) { // get only works if it has 2 paramters get then website name
                    System.out.println("Sorry that input is invalid, when using the get command only put get then the website you would like i.e.\n>get google.com");
                }
                else{ // dunno why i used a string builder here, i wrote this after doing the password bit so i guess i liked it
                    StringBuilder finalUserInput = new StringBuilder(parsedInput[0]+" "+parsedInput[1].toLowerCase());
                    finalUserInputString = finalUserInput.toString();

                }

                String checker = new String(sendReceive(hostname, port, finalUserInputString.getBytes()));
                if(checker.equals("No website with that name has a password saved")){ // more error handling
                    System.out.println("No website with that name has a password saved");
                    valid = true;
                }
                else{ // decrption calls
                    BigInteger encryptedPassword = new BigInteger(checker);
                    String returnedPassword = password.decryptPlaintext(encryptedPassword);
                    System.out.println(returnedPassword);
                    valid = true;
                }

            }

            if(valid == true){
                //System.out.println(finalUserInputString);
                //System.out.println(new String(sendReceive(hostname, port, finalUserInputString.getBytes())));
            }
            else{
                System.out.println("Sorry you have an invalid input, your command was not recognised.");
            }

        }


        // TODO: Add a user interface and correct cryptographic handling of passwords

        //System.out.println(
               // new String(sendReceive(hostname, port, userInput.getBytes()))
        //);
        //System.out.println(new String(sendReceive(hostname, port, "get example.com".getBytes())));
        //System.out.println(new String(sendReceive(hostname, port, userInput.getBytes())));

    }


}