package com.carvoice.wake;

import android.app.Activity;
import android.content.ComponentName;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.media.AudioDeviceInfo;
import android.media.AudioManager;
import android.media.AudioRecordingConfiguration;
import android.media.MediaRecorder;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.provider.Settings;
import android.util.Log;
import android.view.View;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 隐形中转：接收系统 VOICE_COMMAND，不显示任何界面。
 * 投屏中 + 耳机在线 + 空闲 -> 抢蓝牙 SCO -> 启动 CarWith 内置小爱；
 * 其它情况 -> 回退到手机小爱。
 */
public class WakeActivity extends Activity {
    private static final String TAG = "CarVoiceWake";
    private static final String CAR_PKG = "com.miui.carlink";
    private static final String CAR_SERVICE = "com.xiaomi.voiceassistant.VoiceService";
    private static final String CAR_ACTION = "com.miui.carlink.ACTION_DOCKER_VOICE_ICON_START_VOICE_ASSIST";
    private static final String MI_PKG = "com.miui.voiceassist";

    private final Handler handler = new Handler(Looper.getMainLooper());
    private AudioManager am;
    private AudioDeviceInfo target;
    private AudioManager.OnCommunicationDeviceChangedListener commListener;
    private final Set<Integer> sessionsBefore = new HashSet<Integer>();

    private boolean done;
    private boolean submitted;
    private boolean seenRecording;
    private long flowStart;
    private long routeReadyAt;
    private long submittedAt;
    private long lastRecordingAt;

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        makeInvisible();
        String action = getIntent() == null ? null : getIntent().getAction();
        if (!"android.intent.action.VOICE_COMMAND".equals(action)
                && !"android.intent.action.VOICE_ASSIST".equals(action)
                && !"android.intent.action.ASSIST".equals(action)) {
            Log.w(TAG, "ignore unexpected action=" + action);
            finish();
            return;
        }
        am = getSystemService(AudioManager.class);
        Log.i(TAG, "wake action=" + action);
        begin();
    }

    private void makeInvisible() {
        try { setShowWhenLocked(true); } catch (Throwable ignored) { }
        try {
            getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            getWindow().clearFlags(android.view.WindowManager.LayoutParams.FLAG_DIM_BEHIND);
            getWindow().getDecorView().setVisibility(View.GONE);
        } catch (Throwable ignored) { }
    }

    private int castState() {
        try { return Settings.Global.getInt(getContentResolver(), "ucar_casting_state", -1); } catch (Exception e) { return -1; }
    }

    private AudioDeviceInfo findHeadset() {
        try {
            if (checkSelfPermission("android.permission.BLUETOOTH_CONNECT") != PackageManager.PERMISSION_GRANTED) return null;
            List<AudioDeviceInfo> list = am.getAvailableCommunicationDevices();
            // Prefer classic SCO; then BLE headset.
            for (AudioDeviceInfo d : list) if (d.getType() == AudioDeviceInfo.TYPE_BLUETOOTH_SCO) return d;
            for (AudioDeviceInfo d : list) if (d.getType() == AudioDeviceInfo.TYPE_BLE_HEADSET) return d;
        } catch (Throwable t) { Log.w(TAG, "findHeadset " + t); }
        return null;
    }

    private void begin() {
        target = findHeadset();
        int cast = castState();
        int mode = am == null ? -1 : am.getMode();
        Log.i(TAG, "state cast=" + cast + " mode=" + mode + " headset=" + (target == null ? "none" : (target.getProductName() + "/type" + target.getType() + "/id" + target.getId())));
        if (am == null || cast <= 0 || mode != AudioManager.MODE_NORMAL || target == null) {
            fallbackToPhone(getIntent() == null ? null : getIntent().getAction());
            finish();
            return;
        }
        snapshotSessions();
        flowStart = SystemClock.elapsedRealtime();
        commListener = new AudioManager.OnCommunicationDeviceChangedListener() {
            @Override public void onCommunicationDeviceChanged(AudioDeviceInfo device) {
                Log.i(TAG, "comm changed -> " + (device == null ? "null" : device.getType() + "/" + device.getId()));
            }
        };
        try { am.addOnCommunicationDeviceChangedListener(getMainExecutor(), commListener); } catch (Throwable t) { commListener = null; }
        boolean accepted;
        try { accepted = am.setCommunicationDevice(target); } catch (Throwable t) { accepted = false; }
        Log.i(TAG, "setCommunicationDevice accepted=" + accepted);
        if (!accepted) {
            release("rejected");
            return;
        }
        handler.post(poll);
    }

    private void snapshotSessions() {
        sessionsBefore.clear();
        try {
            for (AudioRecordingConfiguration c : am.getActiveRecordingConfigurations()) {
                sessionsBefore.add(c.getClientAudioSessionId());
            }
        } catch (Throwable t) { Log.w(TAG, "snapshot " + t); }
        Log.i(TAG, "sessions before=" + sessionsBefore);
    }

    private boolean routeIsSco() {
        try {
            AudioDeviceInfo cur = am.getCommunicationDevice();
            return cur != null && cur.getType() == target.getType()
                    && (cur.getId() == target.getId() || sameBluetooth(cur, target));
        } catch (Throwable t) { return false; }
    }

    private static boolean sameBluetooth(AudioDeviceInfo a, AudioDeviceInfo b) {
        String aa = a.getAddress();
        String ba = b.getAddress();
        return aa != null && ba != null && !aa.isEmpty() && aa.equalsIgnoreCase(ba)
                && !aa.equals("00:00:00:00:00:00") && !aa.equals("02:00:00:00:00:00");
    }

    /** New MIC recording that appeared after we started the car service, routed to BT SCO/BLE. */
    private boolean hasNewScoRecording() {
        try {
            for (AudioRecordingConfiguration c : am.getActiveRecordingConfigurations()) {
                if (c.getClientAudioSource() != MediaRecorder.AudioSource.MIC) continue;
                AudioDeviceInfo d = c.getAudioDevice();
                if (d == null) continue;
                int t = d.getType();
                if (t != AudioDeviceInfo.TYPE_BLUETOOTH_SCO && t != AudioDeviceInfo.TYPE_BLE_HEADSET) continue;
                if (!sessionsBefore.contains(c.getClientAudioSessionId())) return true;
            }
        } catch (Throwable t) { Log.w(TAG, "recordings " + t); }
        return false;
    }

    private void submit() {
        Intent i = new Intent(CAR_ACTION).setClassName(CAR_PKG, CAR_SERVICE);
        i.putExtra("fromTV", false);
        i.putExtra("isCloseMic", false);
        i.putExtra("queryOrigin", "VoiceButtonAtDocker");
        i.putExtra("disableVad", false);
        i.putExtra("need_tts", true);
        try {
            ComponentName cn = startService(i);
            submitted = true;
            submittedAt = SystemClock.elapsedRealtime();
            Log.i(TAG, "submitted car voice service=" + cn);
        } catch (Throwable t) {
            Log.e(TAG, "startService failed", t);
            release("start-failed");
        }
    }

    private final Runnable poll = new Runnable() {
        @Override public void run() {
            if (done) return;
            long now = SystemClock.elapsedRealtime();
            try {
                if (am.getMode() != AudioManager.MODE_NORMAL) {
                    Log.i(TAG, "mode busy -> release");
                    release("mode-busy");
                    return;
                }
                if (!submitted) {
                    if (routeIsSco()) {
                        if (routeReadyAt == 0) routeReadyAt = now;
                        if (now - routeReadyAt >= 300) submit();
                    } else {
                        routeReadyAt = 0;
                    }
                    if (!done && now - flowStart > 9000) release("sco-timeout");
                    if (!done) handler.postDelayed(this, 80);
                    return;
                }
                boolean rec = hasNewScoRecording();
                if (rec) { seenRecording = true; lastRecordingAt = now; }
                long since = now - submittedAt;
                if (seenRecording && !rec && now - lastRecordingAt > 420) {
                    Log.i(TAG, "car recording ended -> release");
                    release("done");
                    return;
                }
                if (!seenRecording && since > 8000) {
                    Log.i(TAG, "no car recording seen -> release");
                    release("no-recording");
                    return;
                }
                if (since > 25000) {
                    Log.i(TAG, "max session -> release");
                    release("max");
                    return;
                }
                handler.postDelayed(this, 90);
            } catch (Throwable t) {
                Log.w(TAG, "poll error " + t);
                release("error");
            }
        }
    };

    private void release(String reason) {
        if (done) return;
        done = true;
        handler.removeCallbacksAndMessages(null);
        try {
            if (am != null && commListener != null) am.removeOnCommunicationDeviceChangedListener(commListener);
        } catch (Throwable ignored) { }
        try { if (am != null) am.clearCommunicationDevice(); } catch (Throwable ignored) { }
        Log.i(TAG, "release reason=" + reason);
        finish();
    }

    private void fallbackToPhone(String action) {
        String[] actions = new String[]{
                action != null ? action : "android.intent.action.VOICE_COMMAND",
                "android.intent.action.VOICE_COMMAND",
                "android.intent.action.ASSIST"
        };
        for (String a : actions) {
            try {
                Intent i = new Intent(a).setPackage(MI_PKG).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(i);
                Log.i(TAG, "fallback phone assistant action=" + a);
                return;
            } catch (Throwable ignored) { }
        }
        Log.w(TAG, "phone assistant fallback unavailable");
    }

    @Override protected void onDestroy() {
        if (!done) {
            done = true;
            handler.removeCallbacksAndMessages(null);
            try { if (am != null && commListener != null) am.removeOnCommunicationDeviceChangedListener(commListener); } catch (Throwable ignored) { }
            try { if (am != null && submitted) am.clearCommunicationDevice(); } catch (Throwable ignored) { }
        }
        super.onDestroy();
    }
}
