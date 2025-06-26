package com.pingo.partner.notification;

import android.content.Context;
import android.content.SharedPreferences;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.util.Log;

import com.onesignal.OSMutableNotification;
import com.onesignal.OSNotification;
import com.onesignal.OSNotificationReceivedEvent;
import com.onesignal.OneSignal;
import com.pingo.partner.R;
import com.pingo.partner.helper.Constant;
import com.pingo.partner.helper.Session;

import org.json.JSONException;

public class NotificationServiceExtension implements
        OneSignal.OSRemoteNotificationReceivedHandler {

    @Override
    public void remoteNotificationReceived(Context context, OSNotificationReceivedEvent notificationReceivedEvent) {
        OneSignal.onesignalLog(OneSignal.LOG_LEVEL.VERBOSE, "OSRemoteNotificationReceivedHandler fired!" +
                " with OSNotificationReceived: " + notificationReceivedEvent.toString());

        Log.d("NotificationServiceExtensionData", notificationReceivedEvent.toString());

        SharedPreferences sharedPreferences = context.getSharedPreferences("Pingo_Partner", Context.MODE_PRIVATE);
        boolean isSoundEnabled = sharedPreferences.getBoolean(Session.NOTIFICATION_SOUND, true);

        if (isSoundEnabled){
            OSNotification notification = notificationReceivedEvent.getNotification();
            try {
                Log.d("NotificationServiceExtensionData", "isSilent: "+ String.valueOf(notification.getAdditionalData().getString("isSilent")));
                if (notification.getAdditionalData().getString("isSilent").equalsIgnoreCase("true")){
                    isSoundEnabled = false;
                }
            } catch (JSONException e) {
//                throw new RuntimeException(e);
            }
        }

        Log.d("NotificationServiceExtensionData", "NotificationSoundStatus: "+ String.valueOf(isSoundEnabled));

        AudioManager am = (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);

        OSMutableNotification mutableNotification = notificationReceivedEvent.getNotification().mutableCopy();

        // Check ringer mode
        if (am.getRingerMode() == AudioManager.RINGER_MODE_NORMAL) {
            MediaPlayer mediaPlayer = MediaPlayer.create(context, R.raw.alarm1);
            String type = notificationReceivedEvent.getNotification().getAdditionalData().optString("type");

            if ("chat".equalsIgnoreCase(type)) {
                mediaPlayer = MediaPlayer.create(context, R.raw.chat_sound);
                isSoundEnabled = true;
            }

            if (isSoundEnabled && mediaPlayer != null) {
                mediaPlayer.start();
                mediaPlayer.setOnCompletionListener(MediaPlayer::release);
            }
        }

        // Apply both sound disabling and color customization in one extender
        mutableNotification.setExtender(builder -> {
            builder.setSound(null); // Disable default sound
            builder.setColor(context.getResources().getColor(R.color.colorPrimary));
            return builder;
        });

        notificationReceivedEvent.complete(mutableNotification);
    }

}
