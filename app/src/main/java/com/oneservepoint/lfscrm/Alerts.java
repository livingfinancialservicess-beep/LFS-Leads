package com.oneservepoint.lfscrm;
import android.app.*;
import android.content.*;
import com.google.firebase.messaging.*;
public class Alerts extends FirebaseMessagingService {
    static void channel(Context ctx){
        if(android.os.Build.VERSION.SDK_INT>=26)
            ctx.getSystemService(NotificationManager.class).createNotificationChannel(
                new NotificationChannel("crm","CRM alerts",NotificationManager.IMPORTANCE_HIGH));
    }
    @Override public void onMessageReceived(RemoteMessage msg){
        if(msg.getNotification()==null)return;
        channel(this);
        PendingIntent tap=PendingIntent.getActivity(this,0,new Intent(this,MainActivity.class)
            .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP|Intent.FLAG_ACTIVITY_SINGLE_TOP),PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT);
        Notification n=new androidx.core.app.NotificationCompat.Builder(this,"crm")
            .setSmallIcon(android.R.drawable.ic_dialog_info).setContentTitle("LFS CRM")
            .setContentText(msg.getNotification().getBody()).setContentIntent(tap).setAutoCancel(true).build();
        if(android.os.Build.VERSION.SDK_INT<33||checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)==0)
            getSystemService(NotificationManager.class).notify((int)System.currentTimeMillis(),n);
    }
}
