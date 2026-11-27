import java.io.*;
import java.security.*;
//import java.lang.Number; 
import java.math.BigInteger;
import java.io.BufferedReader;
import java.util.Random;
import java.util.Date;

public class signRSA{

// The bit length of our large primes.
public static final int SIZE = 2048;

public static BigInteger digestToBigInteger(byte[] digest){ 

BigInteger bigInteger;

int[] positive = new int[digest.length];
 
for(int i=0; i<digest.length; i++){
  positive[i] =  digest[i];
  if(positive[i]<0)
  positive[i]=((positive[i])*(-1));
}

String[] u4 = new String[digest.length];
 
for(int i=0;i<digest.length;i++)

u4[i] = Integer.toBinaryString(positive[i]); 

String z = "0";

for (int i=0;i<digest.length;i++){
do {

 u4[i]=z.concat(u4[i]);

}while(u4[i].length() < 8);  

}

for(int i=1; i<(u4.length); i++){
  u4[0] = u4[0].concat(u4[i]);
}

String result = u4[0];
bigInteger = new BigInteger(result,2);
return bigInteger;

}


public static void main(String[] args) throws IOException{

  if(args.length != 1){

  System.out.println("Usage: java MessageDigestTest \"File Name\"");
  System.exit(0);
}

//Create the message digest

Date date, newdate;
date=new Date();

System.out.println("\n" + date.toString());

String md;

BigInteger p, q, N, P, e, ciphertext, d, plaintext, messageHash;
//BigInteger =BigInteger.valueOf(0), messagec;

String input, IrisTemplate;


MessageDigest msgDigest = null;
try{
  msgDigest =  MessageDigest.getInstance("MD5");

//Update the message digest and calculate the digest hash code 

  FileInputStream inStream = new FileInputStream(args[0]);
  while (inStream.available() != 0)
  msgDigest.update((byte) inStream.read());
  inStream.close();
  System.out.println("Generating Message Digest for " + args[0] + "....");
  byte[] digest = msgDigest.digest();

//  for (int i=0; i< digest.length; i++)
     messageHash = digestToBigInteger(digest);

  System.out.println("\n Hash of message file "+ args[0]+ " is " + messageHash);

// Generate two distinct large prime numbers p, q
 
  p = new BigInteger(SIZE, 10, new Random());
    do
    {
      q = new BigInteger(SIZE, 10, new Random());
    }
    while (q.compareTo(p) == 0);

System.out.println("\n p: " + p);

// Calculate their product
    N = p.multiply(q);

    // And calculate P = (p-1)(q-1)
    P = p.subtract(BigInteger.valueOf(1));

    P = P.multiply(q.subtract(BigInteger.valueOf(1)));

//Calculate private key by choosing d, coprime to and less than P
    
      IrisTemplate = (new BufferedReader(
      new InputStreamReader(new FileInputStream("Data.txt")))).readLine(); 


   d = new BigInteger(IrisTemplate);     
 
   do{
        d=d.subtract(BigInteger.valueOf(1));
     }while ((d.compareTo(P) != -1)
          || (d.gcd(P).compareTo(BigInteger.valueOf(1)) != 0));


// Compute encryption exponent e, the inverse of d mod P

    e = d.modInverse(P);
   
// Publish N, e and d

    System.out.println("\n N is " + N.toString());
    System.out.println("\n e is " + e.toString());
    System.out.println("\n d is " + d.toString());
  
//Sign Message
// Get a message digest and encrypt using N and e.
       
    ciphertext = messageHash.modPow(d, N);

    System.out.println("Signed Message :" + ciphertext.toString());

// Decrypt the message and verify signature

    plaintext = ciphertext.modPow(e, N);

    System.out.println("\n"+"Decoded :" + plaintext.toString()); 
    
    System.out.println("\n Hash of message file: " + messageHash);

    if((plaintext.compareTo(messageHash)) == 0)
         System.out.println("\n Signature Verified");
    else 
        System.out.println("\n Signature failed");
    
    newdate= new Date();

System.out.println("\n" + newdate.toString());

}

catch (Exception z){
  System.err.println(z);
}
}

}