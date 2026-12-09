package org.utic.privatevault;

import java.io.ByteArrayOutputStream;
import java.math.BigInteger;
import java.security.MessageDigest;
import java.security.SecureRandom;

// RFC 3161 TimeStampReq over detached DER signature; no identity or register content sent.
public final class TimestampRequest {
    private TimestampRequest(){}
    private static byte[] concat(byte[]... parts) {
        ByteArrayOutputStream out=new ByteArrayOutputStream();
        for(byte[] p:parts) out.write(p,0,p.length);
        return out.toByteArray();
    }
    private static byte[] der(int tag,byte[] value){
        if(value.length>=128)throw new IllegalArgumentException("Short DER length exceeded");
        return concat(new byte[]{(byte)tag,(byte)value.length},value);
    }
    public static byte[] create(byte[] signature) throws Exception {
        if(signature==null||signature.length==0)throw new IllegalArgumentException("Missing signature");
        byte[] oid={0x06,0x09,0x60,(byte)0x86,0x48,0x01,0x65,0x03,0x04,0x02,0x01};
        byte[] alg=der(0x30,concat(oid,new byte[]{0x05,0x00}));
        byte[] imprint=der(0x30,concat(alg,der(0x04,MessageDigest.getInstance("SHA-256").digest(signature))));
        byte[] nonce=new byte[16];new SecureRandom().nextBytes(nonce);
        byte[] positive=new BigInteger(1,nonce).toByteArray();
        return der(0x30,concat(new byte[]{0x02,0x01,0x01},imprint,der(0x02,positive),new byte[]{0x01,0x01,(byte)0xff}));
    }
    public static void main(String[] args)throws Exception{
        java.nio.file.Files.write(java.nio.file.Paths.get(args[0]),create(new byte[]{1,2,3}));
    }
}
