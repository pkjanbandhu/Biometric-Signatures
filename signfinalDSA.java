import java.io.*;
import java.security.*;
import java.math.BigInteger;
import java.io.BufferedReader;
import java.util.Random;
import java.util.Date;


public class signfinalDSA{

public static final int SIZE1 = 1024, SIZE2=160; 

public static BigInteger pow(int x, int n){
 
BigInteger result = BigInteger.valueOf(1);

for(int i=0;i<n;i++)
   result = result.multiply(BigInteger.valueOf(x));
   return result;
}

public static BigInteger digestToBigInteger(byte[] digest){ 

BigInteger bigInteger;

int[] positive = new int[digest.length];
 
for(int i=0; i<digest.length; i++){
  
  positive[i] =  digest[i];
  if(positive[i]<0)

  positive[i]=((positive[i])*(-1));
//  System.out.print(digest5[i] + " ");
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

//begin main program

public static void main(String[] args) throws IOException{

if(args.length != 1){

  System.out.println("Usage: java MessageDigestTest \"File Name\"");
  System.exit(0);
}

boolean bool, boolp;
BigInteger U, Wf, X, p, q, S;

int Z=0,C=0, N=2, n=6, b=63, L=1024;


do{
do{

S= new BigInteger(160,10,new Random()); 
//System.out.println("\n S :" + S);

//Create the message digest

MessageDigest msg1Digest=null;
MessageDigest msg2Digest = null;

try{

msg1Digest =  MessageDigest.getInstance("SHA1");
msg2Digest =  MessageDigest.getInstance("SHA1");

}
catch (NoSuchAlgorithmException e){
  System.err.println(e);
}

//Update the message digest and calculate the digest hash code 

byte[] md1 = S.toByteArray();

byte md2[]=new byte[md1.length];

for(int i=0; i<md1.length; i++){

md2[i]= md1[md1.length-1-i];
//System.out.print(md2[i] + " ");
 
}

msg1Digest.update(md2);

byte[] digest1=msg1Digest.digest();
  
BigInteger term=pow(2,160);

//System.out.println("\n term : " + term);

BigInteger md3= (S.add(BigInteger.valueOf(1))).mod(term);

//System.out.println("\n md3: " + md3);

byte[] md4 = md3.toByteArray();
byte md5[]=new byte[md4.length];
for(int i=0; i<md4.length; i++){
md5[i]= md4[md4.length-1-i];
 
}

//System.out.println("\n" + md5);

msg2Digest.update(md5);

byte[] digest2 = msg2Digest.digest();
int[] digest3 = new int[digest2.length];
 
for(int i=0; i<digest2.length; i++){
  digest3[i] = ((digest1[i]) ^ (digest2[i]));
  if(digest3[i]<0)
  digest3[i]=((digest3[i])*(-1));

//  System.out.print(digest3[i] + " ");
}

//System.out.print("\n" +"digest length" + digest1.length);

String[] u1 = new String[digest3.length];
String z = "0";

for(int i=0;i<digest3.length;i++){

u1[i] = Integer.toBinaryString(digest3[i]); 

do {

 u1[i]=z.concat(u1[i]);

}while(u1[i].length() < 8);  

}

for(int i=1; i<(u1.length); i++){

  u1[0] = u1[0].concat(u1[i]);

}

String U4 = u1[0];

//System.out.println("\n" +U4);

//Set 1st and last bit to 1

char setbit[] = U4.toCharArray();

setbit[0] = '1';

setbit[setbit.length-1]='1';
 
String U6 = String.copyValueOf(setbit);

//System.out.println("\n" +U6);
 
 U = new BigInteger(U6,2);

 bool = U.isProbablePrime(10);

}while(!bool);


q = U; 

System.out.println("\n q " +q + " " + q.bitLength());

do{

BigInteger VK[]=new BigInteger[n+1];
 
for(int k=0;k<n+1;k++){

 VK[k] = ((S.add(BigInteger.valueOf(N))).add(BigInteger.valueOf(k))).mod(pow(2,160));

}

MessageDigest[] Vdigest = new MessageDigest[n+1];

for(int k=0;k<n+1;k++){

Vdigest[k]=null;

try{

Vdigest[k] =  MessageDigest.getInstance("SHA1");

}catch (NoSuchAlgorithmException e){
  System.err.println(e);
}
}

byte md6[][]=new byte[n+1][];
byte md7[][]=new byte[n+1][];
byte Vf[][]=new byte[n+1][];

for(int j=0; j<n+1; j++){
 
md6[j]=VK[j].toByteArray();

md7[j]=new byte[md6[j].length];

for(int i=0; i<md6[j].length; i++){
  
 md7[j][i]= md6[j][md6[j].length-1-i];

}
//System.out.print(md7[j] + " ");

Vdigest[j].update(md7[j]);

 Vf[j] = Vdigest[j].digest();

 //System.out.println(Vf[j].length);

}

//========================================

BigInteger [] Vfinal = new BigInteger[n+1];

for(int j=0; j<n+1; j++){

 Vfinal[j] = digestToBigInteger(Vf[j]);
// System.out.println("\n" + Vfinal[j]);

}

BigInteger W = BigInteger.valueOf(0);

for(int i=0; i<n; i++){

  W = W.add(pow(2,160*i).multiply(Vfinal[i]));
}

 Wf= W.add(pow(2,160*n).multiply(Vfinal[n].mod(pow(2,b))));

 X = W.add(pow(2, (L-1)));
 
//check if x is L=1024 bit No. 

p = X.subtract((X.mod(q.multiply(BigInteger.valueOf(2)))).subtract(BigInteger.valueOf(1)));

boolp = p.isProbablePrime(10);

Z = Z+1;
N = N + n + 1;
C=C+1;

if (Z >= 4096)
Z = 0;


}while ((((pow(2, L-1).compareTo(p)) > 0) && (Z != 0)) || ((boolp == false) && (Z != 0)));

}while((((pow(2, L-1).compareTo(p)) > 0) && (Z != 0)) || ((boolp == false) && (Z == 0)));

System.out.println("W: "+ Wf + "X: " + X + "\n" + boolp);
System.out.println("\n S: "+S + "\n C: " + C + "\n N: " + N);

System.out.println("\n P : "+ p + "\n Q : " +q);
System.out.println("\n P Length : "+ p.bitLength() + "\n Q Length: " +q.bitLength() );

//========================================================

// The bit length of our large primes.
//public static final int SIZE1 = 160;

BigInteger g,h,k,x,y,hashOfmessage,r,s,w,u1,u2,v,t1,t2,t, sc1, sc2, cal, cal2;

MessageDigest msg3Digest = null;
MessageDigest msg4Digest = null;

System.out.println("Generating Digest for argv[0]");

try{

do{

  h = new BigInteger(1000, 10, new Random());
  System.out.println("\n h:" + h);
  g=h.modPow(((p.subtract(BigInteger.valueOf(1))).divide(q)), p);
  
System.out.println("\n g:" + g);
//System.out.println("Generating Digest for argv[0]");

}while((((p.subtract(BigInteger.valueOf(1))).compareTo(h)) <= (0)) || (g.compareTo(BigInteger.valueOf(1)) <= (0)));

//g=gh;
 
//Generating private key 

System.out.println("Generating Message Digest for " + args[0] + "....");
try{

 msg4Digest =  MessageDigest.getInstance("SHA1");

}catch (NoSuchAlgorithmException e){
  System.err.println(e);
}

 
//Update the message digest and calculate the digest hash code 
 
FileInputStream inStream2 = new FileInputStream("Data.txt");
while (inStream2.available() != 0)
msg4Digest.update((byte) inStream2.read());
inStream2.close();

byte[] digest4 = msg4Digest.digest();

//Generating private key
 
x = digestToBigInteger(digest4);

//System.out.println("\n x: " + x);

do{

   x = x.subtract(BigInteger.valueOf(1000));

 }while ((x.compareTo(q)) >= 0);

System.out.println("\n Iris digest in BigInteger X: " + x.toString());

y= g.modPow(x,p);

//Initiating Signing .....

System.out.println("\n Initiating Signing file " + args[0]);

do{
  k = new BigInteger(159, 10, new Random());
}while (q.compareTo(k) <= 0);

/*  Generating Message digest of message -----------------------------------------*/
 
try{

 msg3Digest =  MessageDigest.getInstance("SHA1");

}catch (NoSuchAlgorithmException e){
  System.err.println(e);
} 

//Update the message digest and calculate the digest hash code 


FileInputStream inStream = new FileInputStream(args[0]);
while (inStream.available() != 0)
msg3Digest.update((byte) inStream.read());
inStream.close();
System.out.println("Generating Message Digest for " + args[0] + "....");
byte[] digest = msg3Digest.digest();

 //System.out.println("\n" + digest.length);


hashOfmessage = digestToBigInteger(digest);

System.out.println("\n Message Digest of message file " + hashOfmessage.toString());

/*------------------------------------------------------------------------------------*/

r=(g.modPow(k,p)).mod(q);

sc1=k.modInverse(q);
sc2=(hashOfmessage.add(x.multiply(r))).mod(q);

s=(sc1.multiply(sc2)).mod(q);

//s= ((hashOfmessage.add(x.multiply(r))).divide(k)).mod(q);

System.out.println("\n signature r: " + r + " r.bitlength" + r.bitLength() + "\n s : " + s + " "+ s.bitLength() );
System.out.println("\n Q : " +q);
 
/*-----Verifying Message----------------------------------------------------------------*/
 
w = s.modInverse(q);

u1=(hashOfmessage.multiply(w)).mod(q);
u2=(r.multiply(w)).mod(q);

//System.out.println("\n" + w.bitLength() + "\n" +g.bitLength() + "\n" + u1.bitLength());

t1 = g.modPow(u1,p);
t2= y.modPow(u2,p);

t=(t1.multiply(t2)).mod(p);

v= t.mod(q);

cal = ((hashOfmessage.add(x.multiply(r))).multiply(w)).mod(q);

cal2 = (g.modPow(cal,p)).mod(q);

System.out.println("\n k : " +k+"\n cal:" + cal);

System.out.println("\n r : " +r+"\n cal2:" + cal2);

System.out.println("\n verification v: " + v+ "v.length " + v.bitLength());

if ((v.compareTo(r))== 0)

     System.out.println("\n Signature is verified " );
else 
     System.out.println("\n Signature is invalid" );

}catch (Exception z){
  System.err.println(z);
  }

 }
}