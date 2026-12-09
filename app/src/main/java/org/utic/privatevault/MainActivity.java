package org.utic.privatevault;

import android.app.Activity;
import android.os.Bundle;
import android.os.CancellationSignal;
import android.content.Intent;
import android.provider.Settings;
import android.hardware.biometrics.BiometricManager;
import android.hardware.biometrics.BiometricPrompt;
import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;
import android.util.AtomicFile;
import android.util.Base64;
import android.view.WindowManager;
import android.widget.*;
import android.graphics.Color;
import org.json.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.security.spec.ECGenParameterSpec;
import java.util.Arrays;
import javax.crypto.*;
import javax.crypto.spec.GCMParameterSpec;

public class MainActivity extends Activity {
    private static final String AES = "utic-vault-aes-v1", EC = "utic-dis-ec-v1";
    private static final int IMPORT = 1, EXPORT = 2, SIGN_FILE = 3, MAX = 2_000_000;
    private AtomicFile vault;
    private TextView status, records;
    private Button sign;
    private byte[] opened, pendingExport;
    private CancellationSignal cancellation;
    private boolean busy;

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_SECURE, WindowManager.LayoutParams.FLAG_SECURE);
        vault = new AtomicFile(new File(getFilesDir(), "portfolio.enc"));
        ScrollView scroll = new ScrollView(this);
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        int pad = (int)(24 * getResources().getDisplayMetrics().density);
        layout.setPadding(pad,pad,pad,pad); layout.setBackgroundColor(Color.rgb(18,19,22));
        scroll.addView(layout); setContentView(scroll);
        TextView title = new TextView(this); title.setText("UTIC · PRIVATE VAULT"); title.setTextSize(25);
        title.setTextColor(0xffe1c17e); layout.addView(title);
        status = new TextView(this); status.setTextColor(Color.WHITE); status.setTextSize(16); layout.addView(status);
        add(layout,"Import private register (JSON)", () -> { if(busy)return; Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT); i.setType("*/*"); i.addCategory(Intent.CATEGORY_OPENABLE); startActivityForResult(i,IMPORT); });
        add(layout,"Unlock with Android biometrics",this::unlock);
        sign = add(layout,"DIS · Sign exact register and export proof",this::signRegister);
        add(layout,"DIS · Sign master portfolio file (no vault replacement)", () -> { if(busy)return; lock(); Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT); i.setType("application/json"); i.addCategory(Intent.CATEGORY_OPENABLE); startActivityForResult(i,SIGN_FILE); });
        add(layout,"UIRE · Creator livelihood and crypto evaluation", () -> { if(!busy){lock();startActivity(new Intent(this,UireActivity.class));} });
        add(layout,"Lock portfolio", () -> { if(!busy) lock(); });
        add(layout,"Android biometric settings", () -> { if(busy)return; try { Intent i=new Intent(Settings.ACTION_BIOMETRIC_ENROLL); i.putExtra(Settings.EXTRA_BIOMETRIC_AUTHENTICATORS_ALLOWED,BiometricManager.Authenticators.BIOMETRIC_STRONG); startActivity(i); } catch(Exception e){ startActivity(new Intent(Settings.ACTION_SECURITY_SETTINGS)); } });
        records = new TextView(this); records.setTextColor(0xffeeeeee); records.setTextSize(15); layout.addView(records);
        lock();
    }
    private Button add(LinearLayout l,String label,Runnable r){ Button b=new Button(this); b.setText(label); b.setAllCaps(false); b.setOnClickListener(v->r.run()); l.addView(b); return b; }
    private void lock(){ if(opened!=null) Arrays.fill(opened,(byte)0); opened=null; records.setText(""); sign.setEnabled(false); status.setText(vault.getBaseFile().exists()?"Locked · encrypted local register":"No register imported. Select your private UTIC JSON file."); }
    @Override protected void onStop(){ super.onStop(); if(cancellation!=null)cancellation.cancel(); lock(); }
    private void fail(Exception e){ busy=false; status.setText("Operation failed: "+e.getClass().getSimpleName()+". Keep your original register; no biometric bypass is enabled."); }
    private KeyStore ks() throws Exception { KeyStore k=KeyStore.getInstance("AndroidKeyStore"); k.load(null); return k; }
    private SecretKey aes(boolean create) throws Exception {
        KeyStore k=ks(); if(k.containsAlias(AES))return (SecretKey)k.getKey(AES,null);
        if(!create || vault.getBaseFile().exists())throw new KeyStoreException("Missing vault key");
        KeyGenerator g=KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES,"AndroidKeyStore");
        g.init(new KeyGenParameterSpec.Builder(AES,KeyProperties.PURPOSE_ENCRYPT|KeyProperties.PURPOSE_DECRYPT)
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM).setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE).setKeySize(256)
            .setUserAuthenticationRequired(true).setUserAuthenticationParameters(0,KeyProperties.AUTH_BIOMETRIC_STRONG).setInvalidatedByBiometricEnrollment(true).build());
        return g.generateKey();
    }
    private KeyStore signingKey() throws Exception {
        KeyStore k=ks(); if(!k.containsAlias(EC)){
            KeyPairGenerator g=KeyPairGenerator.getInstance(KeyProperties.KEY_ALGORITHM_EC,"AndroidKeyStore");
            g.initialize(new KeyGenParameterSpec.Builder(EC,KeyProperties.PURPOSE_SIGN|KeyProperties.PURPOSE_VERIFY)
                .setAlgorithmParameterSpec(new ECGenParameterSpec("secp256r1")).setDigests(KeyProperties.DIGEST_SHA256)
                .setUserAuthenticationRequired(true).setUserAuthenticationParameters(0,KeyProperties.AUTH_BIOMETRIC_STRONG).setInvalidatedByBiometricEnrollment(true).build()); g.generateKeyPair();
        } return ks();
    }
    interface Success { void run(BiometricPrompt.CryptoObject obj) throws Exception; }
    private void auth(String purpose,BiometricPrompt.CryptoObject crypto,Success success){
        if(busy)return;
        BiometricManager bm=getSystemService(BiometricManager.class);
        if(bm.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG)!=BiometricManager.BIOMETRIC_SUCCESS){ status.setText("Strong biometric authentication unavailable. Check Android biometric settings."); return; }
        busy=true; cancellation=new CancellationSignal();
        BiometricPrompt p=new BiometricPrompt.Builder(this).setTitle("UTIC · DIF").setSubtitle(purpose)
            .setAllowedAuthenticators(BiometricManager.Authenticators.BIOMETRIC_STRONG)
            .setNegativeButton("Cancel",getMainExecutor(),(d,w)->{busy=false; status.setText("Cancelled");}).build();
        try { p.authenticate(crypto,cancellation,getMainExecutor(),new BiometricPrompt.AuthenticationCallback(){
            @Override public void onAuthenticationError(int code,CharSequence msg){busy=false;cancellation=null;status.setText("Authentication ended: "+msg);}
            @Override public void onAuthenticationSucceeded(BiometricPrompt.AuthenticationResult r){busy=false;cancellation=null;try{if(r.getCryptoObject()==null)throw new SecurityException();success.run(r.getCryptoObject());}catch(Exception e){fail(e);}}
        }); }catch(Exception e){cancellation=null;fail(e);}
    }
    private static byte[] read(InputStream in) throws IOException { try(InputStream s=in;ByteArrayOutputStream out=new ByteArrayOutputStream()){ byte[] b=new byte[8192]; int n; while((n=s.read(b))!=-1){if(out.size()+n>MAX)throw new IOException("File too large");out.write(b,0,n);}return out.toByteArray();} }
    private JSONObject parse(byte[] data) throws JSONException {JSONObject j=new JSONObject(new String(data,StandardCharsets.UTF_8));JSONArray a=j.getJSONArray("records");if(a.length()==0)throw new JSONException("Empty register");for(int i=0;i<a.length();i++){a.getJSONObject(i).getString("project");a.getJSONObject(i).getString("id");}return j;}
    private void importFile(byte[] data) throws Exception {
        parse(data); lock(); Cipher c=Cipher.getInstance("AES/GCM/NoPadding");c.init(Cipher.ENCRYPT_MODE,aes(true));
        auth("Authorize encrypted import or replacement",new BiometricPrompt.CryptoObject(c),obj->{
            Cipher cc=obj.getCipher();byte[] encrypted=cc.doFinal(data), iv=cc.getIV(); FileOutputStream f=vault.startWrite();
            try{f.write(iv.length);f.write(iv);f.write(encrypted);vault.finishWrite(f);}catch(Exception e){vault.failWrite(f);throw e;} finally{Arrays.fill(data,(byte)0);} lock(); status.setText("Imported and encrypted. Unlock to review.");
        });
    }
    private void unlock(){if(busy)return;try{lock();byte[] stored=read(vault.openRead());int n=stored[0]&255;if(n!=12||stored.length<=n+16)throw new IOException("Invalid vault");
        Cipher c=Cipher.getInstance("AES/GCM/NoPadding");c.init(Cipher.DECRYPT_MODE,aes(false),new GCMParameterSpec(128,Arrays.copyOfRange(stored,1,1+n)));
        auth("Unlock private intellectual portfolio",new BiometricPrompt.CryptoObject(c),obj->{byte[] plain=obj.getCipher().doFinal(stored,1+n,stored.length-1-n);JSONObject j=parse(plain);opened=plain;JSONArray a=j.getJSONArray("records");StringBuilder text=new StringBuilder();for(int i=0;i<a.length();i++){JSONObject r=a.getJSONObject(i);text.append(r.optString("id")).append("\n").append(r.optString("project")).append("\n").append(r.optString("scope")).append("\nEvidence: ").append(r.optString("evidence")).append("\nClaim: ").append(r.optString("rights_claim")).append("\nStatus: ").append(r.optString("status")).append("\n\n");} records.setText(text);status.setText(a.length()+" draft records · unlocked for review");sign.setEnabled(true);});
    }catch(Exception e){fail(e);}}
    private void signRegister(){if(busy||opened==null)return;signBytes(opened.clone());}
    private void reviewSignFile(byte[] data) throws Exception {
        JSONObject j=parse(data);JSONArray a=j.getJSONArray("records");
        StringBuilder summary=new StringBuilder("Claimant as stated in file (not verified): "+j.optString("claimant","Not stated")+"\nRecords: "+a.length()+"\nSHA-256: "+hex(MessageDigest.getInstance("SHA-256").digest(data))+"\n\n");
        for(int i=0;i<a.length();i++){JSONObject item=a.getJSONObject(i);summary.append(item.getString("id")).append(" — ").append(item.getString("project")).append("\n");}
        summary.append("\nOnly approve if you have reviewed the exact source file and accept its declarations. Device authentication does not establish legal title or a specific biometric modality. This signs the file without replacing the vault.");
        new android.app.AlertDialog.Builder(this).setTitle("UTIC · Owner declaration review").setMessage(summary.toString())
            .setNegativeButton("Cancel",(d,w)->Arrays.fill(data,(byte)0))
            .setOnCancelListener(d->Arrays.fill(data,(byte)0))
            .setPositiveButton("Approve and authenticate",(d,w)->signBytes(data)).show();
    }
    private void signBytes(byte[] data){if(busy){Arrays.fill(data,(byte)0);return;}try{KeyStore k=signingKey();Signature s=Signature.getInstance("SHA256withECDSA");s.initSign((PrivateKey)k.getKey(EC,null));byte[] pub=k.getCertificate(EC).getPublicKey().getEncoded();
        auth("Approve signing this exact register",new BiometricPrompt.CryptoObject(s),obj->{try{Signature ss=obj.getSignature();ss.update(data);byte[] proof=ss.sign();JSONObject j=new JSONObject();j.put("format","UTIC-DIS-detached-v1");j.put("algorithm","SHA256withECDSA");j.put("register_sha256",hex(MessageDigest.getInstance("SHA-256").digest(data)));j.put("public_key_spki_base64",Base64.encodeToString(pub,Base64.NO_WRAP));j.put("signature_der_base64",Base64.encodeToString(proof,Base64.NO_WRAP));j.put("local_device_time_ms",System.currentTimeMillis());j.put("timestamp_target","Exact DER signature bytes");j.put("timestamp_request_der_base64",Base64.encodeToString(TimestampRequest.create(proof),Base64.NO_WRAP));j.put("timestamp_status","REQUEST_ONLY_NOT_CERTIFIED");j.put("identity_status","DEVICE_BIOMETRIC_AUTHORIZED_NOT_INDEPENDENTLY_ATTESTED");j.put("note","Self-held key; no independent identity or trusted timestamp attestation. Verify against exact original register bytes and a separately trusted public key.");pendingExport=j.toString(2).getBytes(StandardCharsets.UTF_8);Intent i=new Intent(Intent.ACTION_CREATE_DOCUMENT);i.setType("application/json");i.addCategory(Intent.CATEGORY_OPENABLE);i.putExtra(Intent.EXTRA_TITLE,"UTIC_DIS_proof.json");startActivityForResult(i,EXPORT);}finally{Arrays.fill(data,(byte)0);}});
    }catch(Exception e){Arrays.fill(data,(byte)0);fail(e);}}
    private static String hex(byte[] b){StringBuilder s=new StringBuilder();for(byte x:b)s.append(String.format(java.util.Locale.ROOT,"%02x",x&255));return s.toString();}
    @Override protected void onActivityResult(int request,int result,Intent intent){super.onActivityResult(request,result,intent);try{if(result!=RESULT_OK||intent==null||intent.getData()==null){if(request==EXPORT)pendingExport=null;return;}if(request==IMPORT){byte[] data=read(getContentResolver().openInputStream(intent.getData()));importFile(data);}else if(request==SIGN_FILE){reviewSignFile(read(getContentResolver().openInputStream(intent.getData())));}else if(request==EXPORT&&pendingExport!=null){try(OutputStream o=getContentResolver().openOutputStream(intent.getData(),"wt")){if(o==null)throw new IOException();o.write(pendingExport);}pendingExport=null;status.setText("Detached signature and timestamp request exported. Keep exact original register; trusted timestamp and identity attestation still pending.");}}catch(Exception e){fail(e);}}
}
