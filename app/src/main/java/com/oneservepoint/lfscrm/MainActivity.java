package com.oneservepoint.lfscrm;

import androidx.webkit.WebViewCompat;
import androidx.webkit.WebViewFeature;
import org.json.JSONObject;
import android.hardware.biometrics.BiometricPrompt;
import android.security.keystore.*;
import java.security.KeyStore;
import javax.crypto.*;
import android.util.Base64;
import android.app.*;
import android.content.*;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.*;
import android.provider.MediaStore;
import android.webkit.*;
import android.widget.*;
import androidx.core.content.FileProvider;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.ViewCompat;
import java.io.*;
import java.util.*;
import static android.Manifest.permission.*;

public final class MainActivity extends Activity {
    private static final String HOME = "https://oneservepoint.com/";
    private static final int MEDIA=11, GEO=12, CAMERA_FILE=13, PICK=14, PHOTO=15;
    private WebView web;
    private PermissionRequest media;
    private GeolocationPermissions.Callback geo;
    private String geoOrigin;
    private ValueCallback<Uri[]> files;
    private File photo;
    private Uri output;
    private int pending;
    private boolean waiting;

    private boolean trusted(Uri u) {
        return u!=null && "https".equalsIgnoreCase(u.getScheme())
            && ("oneservepoint.com".equalsIgnoreCase(u.getEncodedAuthority())
            || "oneservepoint.com:443".equalsIgnoreCase(u.getEncodedAuthority()));
    }
    private boolean local() {
        return web!=null && web.getUrl()!=null && trusted(Uri.parse(web.getUrl()));
    }
    private void message(String s){ Toast.makeText(this,s,Toast.LENGTH_LONG).show(); }

    @Override public void onCreate(Bundle state){
        super.onCreate(state);
        FrameLayout frame=new FrameLayout(this);
        web=new WebView(this);
        frame.addView(web);
        setContentView(frame);
        ViewCompat.setOnApplyWindowInsetsListener(frame,(v,i)->{
            androidx.core.graphics.Insets p=i.getInsets(WindowInsetsCompat.Type.systemBars()
                |WindowInsetsCompat.Type.displayCutout()|WindowInsetsCompat.Type.ime());
            v.setPadding(p.left,p.top,p.right,p.bottom);
            return WindowInsetsCompat.CONSUMED;
        });
        WebSettings s=web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setGeolocationEnabled(true);
        s.setAllowFileAccess(false);
        s.setAllowContentAccess(false);
        s.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
        web.setWebViewClient(new WebViewClient(){
            @Override public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest r){
                Uri u=r.getUrl();
                if(trusted(u)) return false;
                if(!r.isForMainFrame()) return !"https".equals(u.getScheme());
                external(u);
                return true;
            }
            @Override public void onPageStarted(WebView v,String url,android.graphics.Bitmap icon){
                cancelPending();
                if(!trusted(Uri.parse(url))) v.stopLoading();
            }
            @Override public void onReceivedError(WebView v,WebResourceRequest r,WebResourceError e){
                if(r.isForMainFrame()&&!isFinishing()) new AlertDialog.Builder(MainActivity.this)
                    .setTitle("LFS CRM").setMessage("Cannot load CRM. Check your connection.")
                    .setPositiveButton("Retry",(d,w)->v.loadUrl(HOME))
                    .setNegativeButton("Close",(d,w)->finish()).show();
            }
        });
        web.setWebChromeClient(new WebChromeClient(){
            @Override public void onPermissionRequest(PermissionRequest p){
                if(!local()||!trusted(p.getOrigin())||pending!=0){p.deny();return;}
                List<String> needed=new ArrayList<>();
                for(String r:p.getResources()){
                    if(PermissionRequest.RESOURCE_VIDEO_CAPTURE.equals(r)) needed.add(CAMERA);
                    else if(PermissionRequest.RESOURCE_AUDIO_CAPTURE.equals(r)) needed.add(RECORD_AUDIO);
                    else {p.deny();return;}
                }
                if(needed.isEmpty()){p.deny();return;}
                media=p;
                ask(MEDIA,needed.toArray(new String[0]));
            }
            @Override public void onPermissionRequestCanceled(PermissionRequest p){
                if(p==media) media=null;
            }
            @Override public void onGeolocationPermissionsShowPrompt(String origin,GeolocationPermissions.Callback cb){
                if(!local()||!trusted(Uri.parse(origin))||pending!=0){cb.invoke(origin,false,false);return;}
                geo=cb;
                geoOrigin=origin;
                if(has(ACCESS_COARSE_LOCATION)) resolve(GEO);
                else ask(GEO,ACCESS_COARSE_LOCATION,ACCESS_FINE_LOCATION);
            }
            @Override public void onGeolocationPermissionsHidePrompt(){geo=null;}
            @Override public boolean onShowFileChooser(WebView v,ValueCallback<Uri[]> cb,FileChooserParams params){
                if(!local()||files!=null||waiting||pending!=0){cb.onReceiveValue(null);return true;}
                files=cb;
                String types=String.join(",",params.getAcceptTypes()).toLowerCase(Locale.ROOT);
                if(params.isCaptureEnabled() && (types.isEmpty()||types.contains("image")||types.contains(".jpg"))){
                    ask(CAMERA_FILE,CAMERA);
                } else {
                    Intent pick=new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE);
                    pick.setType("*/*");
                    Set<String> filters=new LinkedHashSet<>();
                    for(String raw:types.split(",")){
                        String t=raw.trim();
                        if(t.startsWith(".")) t=MimeTypeMap.getSingleton().getMimeTypeFromExtension(t.substring(1));
                        if(t==null||!t.contains("/")||t.equals("*/*")){filters.clear();break;}
                        filters.add(t);
                    }
                    if(!filters.isEmpty()) pick.putExtra(Intent.EXTRA_MIME_TYPES,filters.toArray(new String[0]));
                    pick.putExtra(Intent.EXTRA_ALLOW_MULTIPLE,params.getMode()==FileChooserParams.MODE_OPEN_MULTIPLE);
                    launch(pick,PICK);
                }
                return true;
            }
        });
        web.setDownloadListener((url,agent,disposition,type,size)->{
            if(url.startsWith("https://")) external(Uri.parse(url));
        });
        installPhone();
        web.loadUrl(HOME);
    }

    private void external(Uri u){
        String scheme=u.getScheme();
        if("intent".equals(scheme)&&"send".equals(u.getHost()))
            u=Uri.parse("whatsapp://send?"+u.getEncodedQuery());
        if(!Arrays.asList("https","tel","mailto","whatsapp","sms").contains(u.getScheme())) return;
        try{
            startActivity(new Intent("tel".equals(u.getScheme())?Intent.ACTION_DIAL:Intent.ACTION_VIEW,u));
        }catch(ActivityNotFoundException | SecurityException e){message("No compatible app installed.");}
    }
    private boolean has(String permission){return checkSelfPermission(permission)==PackageManager.PERMISSION_GRANTED;}
    private void ask(int id,String... permissions){
        for(String p:permissions) if(!has(p)){
            pending=id;
            requestPermissions(permissions,id);
            return;
        }
        resolve(id);
    }
    @Override public void onRequestPermissionsResult(int id,String[] p,int[] results){
        super.onRequestPermissionsResult(id,p,results);
        if(id==88&&pushReply!=null){ Runnable callback=pushReply; pushReply=null;callback.run();return;}
        if(id==pending){pending=0;resolve(id);}
    }
    private void resolve(int id){
        boolean ok=local();
        if(id==MEDIA && media!=null){
            PermissionRequest p=media;media=null;
            for(String r:p.getResources())
                ok &= has(PermissionRequest.RESOURCE_VIDEO_CAPTURE.equals(r)?CAMERA:RECORD_AUDIO);
            if(ok) p.grant(p.getResources()); else p.deny();
        }else if(id==GEO && geo!=null){
            GeolocationPermissions.Callback cb=geo;geo=null;
            ok &= has(ACCESS_COARSE_LOCATION)||has(ACCESS_FINE_LOCATION);
            cb.invoke(geoOrigin,ok,false);
        }else if(id==CAMERA_FILE && files!=null){
            ok &= has(CAMERA);
            if(ok) capture(); else deliver(null);
        }else return;
        if(!ok) message("Permission denied. Check Settings → Apps → LFS CRM → Permissions.");
    }
    private void capture(){
        try{
            File dir=new File(getCacheDir(),"captures");
            dir.mkdirs();
            File[] old=dir.listFiles();
            if(old!=null) for(File f:old) if(f.lastModified()<System.currentTimeMillis()-86400000L) f.delete();
            photo=File.createTempFile("photo_",".jpg",dir);
            output=FileProvider.getUriForFile(this,getPackageName()+".photos",photo);
            Intent camera=new Intent(MediaStore.ACTION_IMAGE_CAPTURE).putExtra(MediaStore.EXTRA_OUTPUT,output);
            camera.setClipData(ClipData.newRawUri("Photo",output));
            camera.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION|Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
            launch(camera,PHOTO);
        }catch(IOException|IllegalArgumentException e){clearPhoto(false);deliver(null);message("Cannot prepare photo.");}
    }
    private void launch(Intent intent,int id){
        try{waiting=true;startActivityForResult(intent,id);}
        catch(ActivityNotFoundException|SecurityException e){
            waiting=false;clearPhoto(false);deliver(null);message("Camera or file picker unavailable.");
        }
    }
    private void clearPhoto(boolean keep){
        if(output!=null) revokeUriPermission(output,Intent.FLAG_GRANT_READ_URI_PERMISSION|Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
        if(!keep && photo!=null) photo.delete();
        output=null;photo=null;
    }
    private void add(Set<Uri> selected,Uri u){
        if(u!=null && "content".equals(u.getScheme()) && !(getPackageName()+".photos").equals(u.getAuthority()))
            selected.add(u);
    }
    @Override protected void onActivityResult(int id,int result,Intent data){
        super.onActivityResult(id,result,data);
        if(id!=PICK && id!=PHOTO) return;
        waiting=false;
        Set<Uri> selected=new LinkedHashSet<>();
        if(result==RESULT_OK && files!=null && local()){
            if(id==PHOTO && photo!=null && photo.length()>0) selected.add(output);
            if(id==PICK && data!=null){
                add(selected,data.getData());
                ClipData clip=data.getClipData();
                if(clip!=null) for(int i=0;i<clip.getItemCount();i++) add(selected,clip.getItemAt(i).getUri());
            }
        }
        clearPhoto(!selected.isEmpty());
        deliver(selected.isEmpty()?null:selected.toArray(new Uri[0]));
    }
    private void deliver(Uri[] result){
        ValueCallback<Uri[]> cb=files;files=null;
        if(cb!=null) cb.onReceiveValue(result);
    }
    private void cancelPending(){
        if(media!=null){PermissionRequest p=media;media=null;p.deny();}
        if(geo!=null){GeolocationPermissions.Callback c=geo;geo=null;c.invoke(geoOrigin,false,false);}
        deliver(null);
    }
    @Override public void onBackPressed(){if(web.canGoBack()) web.goBack();else finish();}
    @Override protected void onPause(){web.onPause();super.onPause();}
    @Override protected void onResume(){super.onResume();web.onResume();}
    @Override protected void onDestroy(){cancelPending();web.destroy();super.onDestroy();}
    private Runnable pushReply;
    interface Answer {void send(String value,String error);}
    private void installPhone(){
        Alerts.channel(this);
        if(!WebViewFeature.isFeatureSupported(WebViewFeature.WEB_MESSAGE_LISTENER))return;
        WebViewCompat.addWebMessageListener(web,"LfsPhone",Collections.singleton("https://oneservepoint.com"),(v,msg,origin,main,reply)->{
            if(!main||!trusted(origin)||!local())return;
            try{
                JSONObject data=new JSONObject(msg.getData());
                String id=data.getString("id"),op=data.getString("op");
                Answer answer=(value,error)->{
                    if(local()&&!isDestroyed())reply.postMessage("{\"id\":"+JSONObject.quote(id)+",\"value\":"+JSONObject.quote(value)+",\"error\":"+JSONObject.quote(error)+"}");
                };
                if(op.equals("push")){
                    Runnable get=()->{
                        if(Build.VERSION.SDK_INT>=33&&checkSelfPermission(POST_NOTIFICATIONS)!=0){
                            answer.send("","Allow alerts in Android settings");return;
                        }
                        com.google.firebase.messaging.FirebaseMessaging.getInstance().getToken()
                            .addOnSuccessListener(t->answer.send(t,""))
                            .addOnFailureListener(ex->answer.send("","Firebase unavailable"));
                    };
                    if(Build.VERSION.SDK_INT>=33&&checkSelfPermission(POST_NOTIFICATIONS)!=0){
                        pushReply=get;requestPermissions(new String[]{POST_NOTIFICATIONS},88);
                    }else get.run();
                }else if(op.equals("seal")||op.equals("open")){
                    if(Build.VERSION.SDK_INT>=28)bio(op.equals("seal"),data.getString("value"),answer);
                    else answer.send("","Use PIN on this Android version");
                }
            }catch(Exception ex){message("Phone service unavailable");}
        });
    }
    @android.annotation.TargetApi(28)
    private void bio(boolean seal,String text,Answer reply){
        try{
            String alias="lfs-quick";
            KeyStore store=KeyStore.getInstance("AndroidKeyStore");store.load(null);
            Cipher cipher=Cipher.getInstance("AES/GCM/NoPadding");
            if(seal){
                KeyGenerator gen=KeyGenerator.getInstance("AES","AndroidKeyStore");
                gen.init(new KeyGenParameterSpec.Builder(alias,KeyProperties.PURPOSE_ENCRYPT|KeyProperties.PURPOSE_DECRYPT)
                    .setBlockModes("GCM").setEncryptionPaddings("NoPadding").setUserAuthenticationRequired(true)
                    .setInvalidatedByBiometricEnrollment(true).build());
                cipher.init(Cipher.ENCRYPT_MODE,gen.generateKey());
            }else{
                cipher.init(Cipher.DECRYPT_MODE,store.getKey(alias,null),
                    new javax.crypto.spec.GCMParameterSpec(128,Base64.decode(text.split(":")[0],Base64.NO_WRAP)));
            }
            new BiometricPrompt.Builder(this).setTitle("Unlock LFS CRM")
                .setNegativeButton("Use PIN",getMainExecutor(),(dialog,which)->reply.send("","Use PIN"))
                .build().authenticate(new BiometricPrompt.CryptoObject(cipher),new CancellationSignal(),getMainExecutor(),
                new BiometricPrompt.AuthenticationCallback(){
                    @Override public void onAuthenticationError(int code,CharSequence msg){reply.send("",msg.toString());}
                    @Override public void onAuthenticationSucceeded(BiometricPrompt.AuthenticationResult result){
                        try{
                            Cipher c=result.getCryptoObject().getCipher();
                            if(seal)reply.send(Base64.encodeToString(c.getIV(),2)+":"+Base64.encodeToString(c.doFinal(text.getBytes("UTF-8")),2),"");
                            else reply.send(new String(c.doFinal(Base64.decode(text.split(":")[1],2)),"UTF-8"),"");
                        }catch(Exception ex){reply.send("","Use PIN and re-enable fingerprint");}
                    }
                });
        }catch(Exception ex){reply.send("","Fingerprint unavailable. Use PIN.");}
    }
}
