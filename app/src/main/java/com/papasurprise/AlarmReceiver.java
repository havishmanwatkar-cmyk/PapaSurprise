package com.papasurprise;

import android.app.*;
import android.content.*;
import android.net.Uri;
import android.os.Build;

public class AlarmReceiver extends BroadcastReceiver {

    private static final String CHANNEL = "classified_alerts";
    private static final String WEBSITE =
        "https://aapke-naam-papa-kr5ak5.v2.appdeploy.ai/";

    @Override
    public void onReceive(Context context, Intent intent) {

        NotificationManager manager =
            (NotificationManager) context.getSystemService(
                Context.NOTIFICATION_SERVICE);

        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel channel = new NotificationChannel(
                CHANNEL,
                "Classified Alerts",
                NotificationManager.IMPORTANCE_HIGH
            );
            manager.createNotificationChannel(channel);
        }

        Intent openWebsite = new Intent(
            Intent.ACTION_VIEW,
            Uri.parse(WEBSITE)
        );

        PendingIntent pending = PendingIntent.getActivity(
            context,
            200,
            openWebsite,
            PendingIntent.FLAG_UPDATE_CURRENT |
            PendingIntent.FLAG_IMMUTABLE
        );

        Notification.Builder builder;

        if (Build.VERSION.SDK_INT >= 26) {
            builder = new Notification.Builder(context, CHANNEL);
        } else {
            builder = new Notification.Builder(context);
        }

        Notification notification = builder
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("CLASSIFIED ALERT: SURESH")
            .setContentText("Your special birthday file is ready. Tap to reveal.")
            .setContentIntent(pending)
            .setAutoCancel(true)
            .build();

        manager.notify(1001, notification);
    }
}
