import java.io.*;
import java.security.*;
//import java.lang.Number; 
import java.math.BigInteger;
import java.io.BufferedReader;
import java.util.Random;
import java.util.Date;

public class RSAwithHMAC{

// The bit length of our large primes.
public static final int SIZE = 512;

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

//==========================Main Programme ===========================

public static void main(String[] args) throws IOException{

  if(args.length != 1){

  System.out.println("Usage: java MessageDigestTest \"File Name\"");
  System.exit(0);
}

BigInteger hmac[] = new BigInteger[6];
BigInteger K[] = new BigInteger[6];
String IrisTemplate;


FileWriter file1 = new FileWriter("RSAwithHMAC1.txt");

//Create the message digest

Date date1, date2, date3, date4;
date1=new Date();
System.out.println("\n Start time : " + date1.toString());
file1.write("\n Start Time: ");
file1.write(date1.toString());
System.out.println("\n time is : " + System.currentTimeMillis());
//file1.write((System.currentTimeMillis()).toString()); 

String md;

BigInteger p, q, N, P, e, ciphertext, d, plaintext, messageHash;

String input;

MessageDigest msgDigest = null;

try{

  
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
//=================================================================================    

for(int loop=0;loop<6;loop++){

MessageDigest msgDigestA = null;
MessageDigest msgDigest_hmac = null;

K[loop]= new BigInteger(504, new Random());

//System.out.println("\n 64 byte key:" + K[loop] + "for loop" + loop + "\n"); 

String ipad_string = Integer.toBinaryString(54); 
String opad_string = Integer.toBinaryString(92); 

String z = "0";
 
do {

  ipad_string=z.concat(ipad_string);

}while(ipad_string.length() < 8);  

do {

   opad_string=z.concat(opad_string);

}while(opad_string.length() < 8);  

String ipad_string_final = ipad_string;
String opad_string_final = opad_string;

for (int i=0; i<63; i++){

  ipad_string_final = ipad_string_final.concat(ipad_string);
  opad_string_final = opad_string_final.concat(opad_string);
} 

BigInteger ipad = new BigInteger(ipad_string_final,2);
BigInteger opad = new BigInteger(opad_string_final,2);

BigInteger Step2 = K[loop].xor(ipad);


 IrisTemplate = (new BufferedReader(
      new InputStreamReader(new FileInputStream("7000byte.txt")))).readLine(); 

//System.out.println("\n IrisTemplate: " + IrisTemplate);

//message = "Biometric Signature using RSA";

String Step3 = (Step2.toString()).concat(IrisTemplate);

FileWriter filez = new FileWriter("Step3.txt");

filez.write(Step3);

filez.close();

try{

   msgDigestA =  MessageDigest.getInstance("MD5");

}catch (NoSuchAlgorithmException ek){
   System.err.println(ek);
}

//Update the message digest and calculate the digest hash code 


FileInputStream inStream = new FileInputStream("Step3.txt");

while (inStream.available() != 0)
//System.out.println(inStream);

msgDigestA.update((byte) inStream.read());

inStream.close();

//System.out.println("\n Generating Message Digest for step 4 : Step3.txt");

byte[] digestA = msgDigestA.digest();

//=============== Step 5=========================

BigInteger Step5 = K[loop].xor(opad);
BigInteger Step4_hash =  digestToBigInteger(digestA);

String Step6= (Step5.toString()).concat(Step4_hash.toString());

FileWriter filexz = new FileWriter("Key_final.txt");

filexz.write(Step6);

filexz.close();

try{
  
 msgDigest_hmac =  MessageDigest.getInstance("SHA1");

}catch (NoSuchAlgorithmException ej){
   System.err.println(ej);
}

//Update the message digest and calculate the digest hash code 

FileInputStream inStream2 = new FileInputStream("Key_final.txt");
while (inStream2.available() != 0)

msgDigest_hmac.update((byte) inStream2.read());

inStream2.close();

//System.out.println("\n Generating Message Digest for step 7 : Key_final.txt");

byte[] digest_hmac = msgDigest_hmac.digest();

hmac[loop] = digestToBigInteger(digest_hmac);
System.out.println("\n " +  hmac[loop].bitLength());

}
//=========================end of loop================

String final_hmac = hmac[0].toString();

for (int i=1; i<6; i++){

 final_hmac = final_hmac.concat(hmac[i].toString());
}

System.out.println("\n Template File: 7000bytes.txt");

BigInteger final_hash = new BigInteger(final_hmac);

System.out.println("\n length of final_hmac : " + final_hash.bitLength());

System.out.println("\n final_hash: " + final_hash);

//==================================================================================

    d = final_hash;
   
    do{
        d=d.subtract(BigInteger.valueOf(1));
     }while ((d.compareTo(P) != -1)
          || (d.gcd(P).compareTo(BigInteger.valueOf(1)) != 0));


// Compute encryption exponent e, the inverse of d mod P

    e = d.modInverse(P);

   date2= new Date();
   System.out.println("\n keys generated at : " + date2.toString());
   file1.write("\nKeys Generated at : ");
   file1.write(date2.toString()); 
   System.out.println("\n time is : " + System.currentTimeMillis());
   
// Publish N, e and d

file1.write("\n Modulus N : ");
file1.write(N.toString());
file1.write("\n Euclid's quotient P = (p-1)(q-1) : ");
file1.write(P.toString());
file1.write("\n Public key : ");
file1.write(e.toString());
file1.write("\n Private key computed from  Iris Template: ");
file1.write(d.toString());

    System.out.println("\n N is " + N.toString());
    System.out.println("\n e is " + e.toString());
    System.out.println("\n d is " + d.toString());

  file1.write("\n Signing Message ...");
  msgDigest =  MessageDigest.getInstance("SHA1");

//Update the message digest and calculate the digest hash code 

  FileInputStream inStream3 = new FileInputStream(args[0]);
  while (inStream3.available() != 0)
  msgDigest.update((byte) inStream3.read());
  inStream3.close();
  System.out.println("Generating Message Digest for " + args[0] + "....");
  byte[] digest = msgDigest.digest();

  messageHash = digestToBigInteger(digest);

  System.out.println("\n Hash of message file "+ args[0]+ " is " + messageHash);

  file1.write("\n Message Hash : ");
  file1.write(messageHash.toString());

//Sign Message
// Get a message digest and encrypt using N and e.
       
    ciphertext = messageHash.modPow(d, N);

   date3= new Date();
   System.out.println("\n signed message at: " + date3.toString()); 
   file1.write("\nSigned Message at: ");
   file1.write(date3.toString()); 
   System.out.println("\n time is : " + System.currentTimeMillis());

    System.out.println("Signed Message :" + ciphertext.toString());
    file1.write("\n Signed Message ");
    file1.write(ciphertext.toString());


// Decrypt the message and verify signature


    file1.write("\n Initiating Verification..");

    plaintext = ciphertext.modPow(e, N);

    System.out.println("\n"+"Decoded :" + plaintext.toString()); 
    System.out.println("\n Hash of message file: " + messageHash);

     file1.write("\n Decrypted Signed message to get Hash function ");
     file1.write(plaintext.toString());
     file1.write("\n Message Hash : ");
     file1.write(messageHash.toString());
    
    if((plaintext.compareTo(messageHash)) == 0){

         System.out.println("\n Signature Verified");
         file1.write("\n Signature Verified "); 
        }
    else{ 
          System.out.println("\n Signature failed");
          file1.write("\n Signature Failed");
        }
   
   date4= new Date();
   System.out.println("\n End Time" + date4.toString());
   file1.write("\n End Time");
   System.out.println("\n time is : " + System.currentTimeMillis());
   file1.write(date4.toString());
   System.out.println("\n" + date4.toString());
// System.out.println("\n" + IrisTemplate);
file1.close();

}

catch (Exception z){
  System.err.println(z);
}
}

}