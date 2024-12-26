package com.pingo.partner.notification;

import android.content.Context;
import android.content.SharedPreferences;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.util.Log;

import com.onesignal.OSMutableNotification;
import com.onesignal.OSNotificationReceivedEvent;
import com.onesignal.OneSignal;
import com.pingo.partner.R;
import com.pingo.partner.helper.Constant;
import com.pingo.partner.helper.Session;

public class NotificationServiceExtension implements
        OneSignal.OSRemoteNotificationReceivedHandler {


    @Override
    public void remoteNotificationReceived(Context context, OSNotificationReceivedEvent notificationReceivedEvent) {
        OneSignal.onesignalLog(OneSignal.LOG_LEVEL.VERBOSE, "OSRemoteNotificationReceivedHandler fired!" +
                " with OSNotificationReceived: " + notificationReceivedEvent.toString());


        // Retrieve the SharedPreferences value for sound control (set by your switch)
        SharedPreferences sharedPreferences = context.getSharedPreferences("Pingo_Partner", Context.MODE_PRIVATE);
        boolean isSoundEnabled = sharedPreferences.getBoolean(Session.NOTIFICATION_SOUND, true); // Default is true (sound on)
        sharedPreferences.getString(Session.NOTIFICATION_TYPE, "");// Default is true (sound on)

        Log.d("NotificationSoundStatus",String.valueOf(isSoundEnabled));

        /*// Test with sound disabled
        isSoundEnabled = true; // Explicitly setting this for testing sound disabled*/

        // Get the AudioManager to check the ringer mode
        AudioManager am = (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);

        // Create a mutable copy of the notification to modify it
        OSMutableNotification mutableNotification = notificationReceivedEvent.getNotification().mutableCopy();

        if (isSoundEnabled && !notificationReceivedEvent.getNotification().getAdditionalData().optString("type").equalsIgnoreCase("chat") && am.getRingerMode() == AudioManager.RINGER_MODE_NORMAL) {
            // Play the custom sound if sound is enabled
            final MediaPlayer mediaPlayer = MediaPlayer.create(context, R.raw.alarm1);
            mediaPlayer.start();
            mediaPlayer.setOnCompletionListener(mp -> mediaPlayer.release()); // Release MediaPlayer when done
        } else {
            // Disable sound by explicitly setting sound to null
            mutableNotification.setExtender(builder -> builder.setSound(null));
        }

        // Customize the notification further (for example, changing its color)
        mutableNotification.setExtender(builder ->
                builder.setColor(context.getResources().getColor(R.color.colorPrimary))
        );

        // Complete the notification processing
        notificationReceivedEvent.complete(mutableNotification);
    }

    /*@Override
    public void remoteNotificationReceived(Context context, OSNotificationReceivedEvent notificationReceivedEvent) {
        OneSignal.onesignalLog(OneSignal.LOG_LEVEL.VERBOSE, "OSRemoteNotificationReceivedHandler fired!" +
                " with OSNotificationReceived: " + notificationReceivedEvent.toString());
        AudioManager am = (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);
        switch (am.getRingerMode()) {
            case AudioManager.RINGER_MODE_SILENT:
            case AudioManager.RINGER_MODE_VIBRATE:
                break;
            case AudioManager.RINGER_MODE_NORMAL:
                final MediaPlayer mediaPlayer = MediaPlayer.create(context, R.raw.alarm);
                mediaPlayer.start();
                mediaPlayer.setOnCompletionListener(mp -> mediaPlayer.stop());
                break;
        }
        OSNotification notification = notificationReceivedEvent.getNotification();

        if (notification.getActionButtons() != null) {
            for (OSNotification.ActionButton button : notification.getActionButtons()) {
                OneSignal.onesignalLog(OneSignal.LOG_LEVEL.VERBOSE, "ActionButton: " + button.toString());
            }
        }

        OSMutableNotification mutableNotification = notification.mutableCopy();
        mutableNotification.setExtender(builder -> builder.setColor(context.getResources().getColor(R.color.colorPrimarylight)));
        // If complete isn't call within a time period of 25 seconds, OneSignal internal logic will show the original notification
        notificationReceivedEvent.complete(mutableNotification);
    }*/

}
