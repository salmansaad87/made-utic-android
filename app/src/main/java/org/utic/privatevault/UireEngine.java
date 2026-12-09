package org.utic.privatevault;

import java.math.BigInteger;
import java.util.Arrays;

public final class UireEngine {
    private UireEngine(){}
    // Largest remainder, stable tie-break by input order. All amounts are integer minor units.
    public static long[] allocate(long total,int[] weights){
        if(total<0||weights==null||weights.length==0||weights.length>360)throw new IllegalArgumentException("Invalid total or shares");
        int sum=0;
        for(int w:weights){if(w<0||w>360)throw new IllegalArgumentException("Invalid share");sum+=w;}
        if(sum!=360)throw new IllegalArgumentException("Shares must total 360");
        long[] out=new long[weights.length];
        int[] rem=new int[weights.length];
        long left=total;
        for(int i=0;i<weights.length;i++){
            BigInteger[] qr=BigInteger.valueOf(total).multiply(BigInteger.valueOf(weights[i])).divideAndRemainder(BigInteger.valueOf(360));
            out[i]=qr[0].longValueExact();rem[i]=qr[1].intValueExact();left-=out[i];
        }
        while(left>0){int best=0;for(int i=1;i<rem.length;i++)if(rem[i]>rem[best])best=i;
            out[best]++;rem[best]=-1;left--;
        }
        return out;
    }
    // 72 evidence-backed indicators, -1 = unknown. No total for incomplete reviews.
    public static Integer score(int[] indicators){
        if(indicators==null||indicators.length!=72)throw new IllegalArgumentException("72 indicators required");
        int total=0;boolean incomplete=false;
        for(int n:indicators){if(n < -1 || n>5)throw new IllegalArgumentException("Invalid score");if(n==-1)incomplete=true;else total+=n;}
        return incomplete?null:total;
    }
    public static boolean livePaymentsEnabled(){return false;}
    public static void main(String[] args){
        if(!Arrays.equals(allocate(360000,new int[]{180,108,72}),new long[]{180000,108000,72000}))throw new AssertionError("allocation");
        if(!Arrays.equals(allocate(2,new int[]{120,120,120}),new long[]{1,1,0}))throw new AssertionError("rounding");
        if(allocate(Long.MAX_VALUE,new int[]{360})[0]!=Long.MAX_VALUE)throw new AssertionError("large amount");
        try{allocate(5,new int[]{1,2});throw new AssertionError("invalid accepted");}catch(IllegalArgumentException expected){}
        int[] a=new int[72];Arrays.fill(a,5);if(score(a)!=360)throw new AssertionError("score");a[3]=-1;if(score(a)!=null)throw new AssertionError("unknown");
        if(livePaymentsEnabled())throw new AssertionError("payment gate");
        System.out.println("UIRE engine: all 7 offline assertions passed");
    }
}
