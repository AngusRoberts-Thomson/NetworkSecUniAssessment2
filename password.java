import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.math.BigInteger;
import java.util.Scanner;

public class password {

    public static BigInteger encryptPlaintext(String plaintext){
        return RSA(plaintext, true);
    }
    public static String decryptPlaintext(BigInteger encryptedText){
        String password = RSA(encryptedText, false);
        return password;
    }


    public static BigInteger RSA(String plaintext, boolean encrypt){
        File primesFile = new File("primes.txt");

        BigInteger p = null; // first prime given in .txt
        BigInteger q = null; // second prime gicen  in .txt
        BigInteger n = null; // p*q

        try(Scanner fileReader = new Scanner(primesFile)){
            String data1 = fileReader.nextLine(); // p
            String data2 = fileReader.nextLine(); //q

            // parse info
            String[] data1Split = data1.split("=");
            String[] data2Split = data2.split("=");

            // 0 will be p or q
            p = new BigInteger(data1Split[1]);
            q = new BigInteger(data2Split[1]);

        } catch (FileNotFoundException e) {
            System.out.println("File not found");
            e.printStackTrace();
        }

        n = q.multiply(p);// n p*q


        BigInteger number1 = new BigInteger("1"); // used for p-1 q-1

        BigInteger p1 = p.subtract(number1);
        BigInteger q1 = q.subtract(number1);

        BigInteger phiN =  p1.multiply(q1); // = p-1 * q-1


        BigInteger e = new  BigInteger("65537"); // most commonly used e, found in lecture notes week 2 slide 44
        BigInteger d = e.modInverse(phiN);

        /*
        --------------------------------------------------------------------
        |Encryption                                                        |
        |C = M ^ e mod n, where M is our plaintext and C is our ciphertext |
        |-------------------------------------------------------------------
        |Decryption                                                        |
        |M = C^d mod n, where M is our plaintext and C is our ciphertext   |
        --------------------------------------------------------------------
        */

        if(encrypt == true){ // means we encrypt
            BigInteger plaintextBigInteger = new BigInteger(plaintext.getBytes());
            BigInteger cipherText = fastModAlg(plaintextBigInteger,e,n);



            BigInteger decrpytedCipherText = fastModAlg(cipherText,d, n);
            String decryptedFinalText = new String(decrpytedCipherText.toByteArray());


            return cipherText;
        }


        return BigInteger.ZERO;

    }

    public static String RSA(BigInteger encryptedText, boolean encrypt){
        File primesFile = new File("primes.txt");

        BigInteger p = null; // first prime given in .txt
        BigInteger q = null; // second prime gicen  in .txt
        BigInteger n = null; // p*q

        try(Scanner fileReader = new Scanner(primesFile)){
            String data1 = fileReader.nextLine(); // p
            String data2 = fileReader.nextLine(); //q

            // parse info
            String[] data1Split = data1.split("=");
            String[] data2Split = data2.split("=");

            // 0 will be p or q
            p = new BigInteger(data1Split[1]);
            q = new BigInteger(data2Split[1]);

        } catch (FileNotFoundException e) {
            System.out.println("File not found");
            e.printStackTrace();
        }

        n = q.multiply(p);// n p*q

        BigInteger number1 = new BigInteger("1"); // used for p-1 q-1

        BigInteger p1 = p.subtract(number1);
        BigInteger q1 = q.subtract(number1);

        BigInteger phiN =  p1.multiply(q1); // = p-1 * q-1
        BigInteger e = new  BigInteger("65537"); // most commonly used e, found in lecture notes week 2 slide 44

        BigInteger d = e.modInverse(phiN);


        /*
        --------------------------------------------------------------------
        |Encryption                                                        |
        |C = M ^ e mod n, where M is our plaintext and C is our ciphertext |
        |-------------------------------------------------------------------
        |Decryption                                                        |
        |M = C^d mod n, where M is our plaintext and C is our ciphertext   |
        --------------------------------------------------------------------
         */

        if(encrypt == false){ // means we decrypt


            BigInteger decryptedCipherText = fastModAlg(encryptedText, d, n);
            String decryptedFinalText = new String(decryptedCipherText.toByteArray());

            return decryptedFinalText;

        }

        return "Failed";

    }

    public static BigInteger fastModAlg(BigInteger base, BigInteger exponent, BigInteger mod){ // returns the equal mod of given base to power with mod given
        BigInteger result = new BigInteger("1");
        BigInteger zero = new BigInteger("0");

        while(exponent.compareTo(new BigInteger("0")) > 0){ // same as e => 1, so while e > 0
            if(exponent.testBit(0) == true){ //testBit(0) returns true if odd false if even


                result = result.multiply(base); //times result by the value of the base
                result = result.remainder(mod); //  take the remainder of it when divided by mod
            }

            //sqaure base for next iteration, represents then next power of 2 in the algorithm
            base = base.multiply(base);
            base = base.remainder(mod);

            //divide exponsent by 2 to simulate shifting exponents
            exponent = exponent.divide(new BigInteger("2"));
        }

        return result;
    }



}
