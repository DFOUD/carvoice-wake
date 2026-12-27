package com.carvoice.wake;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.media.AudioDeviceInfo;
import android.media.AudioManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.List;

/**
 * 车机小爱唤醒 v1.0
 * 一个开关，一次授权，之后对头盔说“小爱同学”即可。
 */
public class MainActivity extends Activity {
    private static final int REQ_PERMS = 7;
    private static final String VOICE_COMMAND = "android.intent.action.VOICE_COMMAND";
    private static final String CARWITH = "com.miui.carlink";

    private final Handler handler = new Handler(Looper.getMainLooper());
    private TextView tvCast, tvHeadset, tvEntry, tvNotice;
    private Button btn;

    private final Runnable refresh = new Runnable() {
        @Override public void run() {
            updateStatus();
            handler.postDelayed(this, 1000);
        }
    };

    private int dp(int v) { return Math.round(v * getResources().getDisplayMetrics().density); }

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setStatusBarColor(Color.parseColor("#0B1220"));
        getWindow().setNavigationBarColor(Color.parseColor("#0B1220"));

        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(Color.parseColor("#0B1220"));
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(24), dp(40), dp(24), dp(32));
        scroll.addView(root, new ScrollView.LayoutParams(ScrollView.LayoutParams.MATCH_PARENT, ScrollView.LayoutParams.WRAP_CONTENT));

        TextView title = new TextView(this);
        title.setText("车机小爱唤醒");
        title.setTextColor(Color.WHITE);
        title.setTextSize(30);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        root.addView(title);

        TextView sub = new TextView(this);
        sub.setText("RESO 7V 对头盔说「小爱同学」\n→ 唤醒车机 CarWith 上的小爱");
        sub.setTextColor(Color.parseColor("#8FA6C4"));
        sub.setTextSize(15);
        sub.setLineSpacing(dp(3), 1f);
        LinearLayout.LayoutParams subLp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        subLp.topMargin = dp(8);
        root.addView(sub, subLp);

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(18), dp(16), dp(18), dp(16));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.parseColor("#141E30"));
        bg.setCornerRadius(dp(14));
        card.setBackground(bg);
        LinearLayout.LayoutParams cardLp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        cardLp.topMargin = dp(24);
        root.addView(card, cardLp);

        tvCast = statusLine(card);
        tvHeadset = statusLine(card);
        tvEntry = statusLine(card);

        btn = new Button(this);
        btn.setText("一键启用");
        btn.setTextSize(20);
        btn.setAllCaps(false);
        btn.setTextColor(Color.parseColor("#062218"));
        btn.setTypeface(Typeface.DEFAULT_BOLD);
        GradientDrawable bb = new GradientDrawable();
        bb.setColor(Color.parseColor("#2BD6B5"));
        bb.setCornerRadius(dp(16));
        btn.setBackground(bb);
        LinearLayout.LayoutParams btnLp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(62));
        btnLp.topMargin = dp(24);
        root.addView(btn, btnLp);
        btn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { onEnableClicked(); }
        });

        tvNotice = new TextView(this);
        tvNotice.setTextColor(Color.parseColor("#9FB2C8"));
        tvNotice.setTextSize(13);
        tvNotice.setLineSpacing(dp(4), 1f);
        LinearLayout.LayoutParams nLp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        nLp.topMargin = dp(22);
        root.addView(tvNotice, nLp);

        TextView footer = new TextView(this);
        footer.setText("v1.0  ·  无广告  ·  不录音  ·  不采集任何数据");
        footer.setTextColor(Color.parseColor("#5E7896"));
        footer.setTextSize(12);
        footer.setGravity(Gravity.CENTER_HORIZONTAL);
        LinearLayout.LayoutParams fLp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        fLp.topMargin = dp(26);
        root.addView(footer, fLp);

        setContentView(scroll);
    }

    private TextView statusLine(LinearLayout parent) {
        TextView tv = new TextView(this);
        tv.setTextColor(Color.parseColor("#EAF2FF"));
        tv.setTextSize(16);
        tv.setPadding(0, dp(6), 0, dp(6));
        parent.addView(tv);
        return tv;
    }

    @Override protected void onResume() {
        super.onResume();
        handler.removeCallbacks(refresh);
        handler.post(refresh);
    }

    @Override protected void onPause() {
        super.onPause();
        handler.removeCallbacks(refresh);
    }

    private boolean granted(String perm) {
        return checkSelfPermission(perm) == PackageManager.PERMISSION_GRANTED;
    }

    private boolean hasPerms() {
        return granted("android.permission.BLUETOOTH_CONNECT") && granted("android.permission.RECORD_AUDIO");
    }

    private int castState() {
        try { return Settings.Global.getInt(getContentResolver(), "ucar_casting_state", -1); } catch (Exception e) { return -1; }
    }

    private String headsetName() {
        if (!granted("android.permission.BLUETOOTH_CONNECT")) return null;
        try {
            AudioManager am = getSystemService(AudioManager.class);
            if (am == null) return null;
            List<AudioDeviceInfo> list = am.getAvailableCommunicationDevices();
            for (AudioDeviceInfo d : list) {
                int t = d.getType();
                if (t == AudioDeviceInfo.TYPE_BLUETOOTH_SCO || t == AudioDeviceInfo.TYPE_BLE_HEADSET) {
                    CharSequence n = d.getProductName();
                    return n == null ? "蓝牙耳机" : n.toString();
                }
            }
        } catch (Exception e) { /* ignore */ }
        return null;
    }

    private boolean isEntryReady() {
        try {
            Intent i = new Intent(VOICE_COMMAND).addCategory(Intent.CATEGORY_DEFAULT);
            ResolveInfo ri = getPackageManager().resolveActivity(i, PackageManager.MATCH_DEFAULT_ONLY);
            return ri != null && ri.activityInfo != null && getPackageName().equals(ri.activityInfo.packageName);
        } catch (Exception e) { return false; }
    }

    private boolean carWithInstalled() {
        try { getPackageManager().getPackageInfo(CARWITH, 0); return true; } catch (Exception e) { return false; }
    }

    private void updateStatus() {
        int cast = castState();
        if (!carWithInstalled()) {
            tvCast.setText("CarWith 投屏：未安装 CarWith");
        } else if (cast > 0) {
            tvCast.setText("CarWith 投屏：● 已连接");
        } else if (cast == 0) {
            tvCast.setText("CarWith 投屏：○ 未连接");
        } else {
            tvCast.setText("CarWith 投屏：○ 未检测到");
        }
        if (!granted("android.permission.BLUETOOTH_CONNECT")) {
            tvHeadset.setText("头盔耳机：○ 等待授权");
        } else {
            String n = headsetName();
            tvHeadset.setText(n == null ? "头盔耳机：○ 未连接" : "头盔耳机：● " + n);
        }
        boolean ready = isEntryReady();
        tvEntry.setText(ready ? "语音入口：● 已就绪" : "语音入口：○ 未设置");
        btn.setText(ready ? "已就绪 · 点此测试" : "一键启用");
        if (!hasPerms()) {
            tvNotice.setText("点「一键启用」会申请蓝牙与「检测录音状态」权限（仅用于判断车机小爱是否开始拾音，本应用从不录音、不上传）。\n\n首次还需要在系统弹窗里选「车机小爱唤醒」→「始终」。\n\n车机上：CarWith → 设置 → 音频设置 → 麦克风 → 选「手机」。");
        } else {
            tvNotice.setText("用法：\n① 车机连着 CarWith 无线投屏，头盔耳机已连手机；\n② 这台手机点「一键启用」→ 系统弹窗里选「车机小爱唤醒」→「始终」；\n③ 车机 CarWith 设置 → 音频设置 → 麦克风 → 选「手机」。\n\n之后对头盔说「小爱同学」，车机屏上的小爱就会弹出来用头盔麦收音。\n未投屏 / 没连耳机时自动走手机小爱。");
        }
    }

    private void onEnableClicked() {
        if (!hasPerms()) {
            requestPermissions(new String[]{
                    "android.permission.BLUETOOTH_CONNECT",
                    "android.permission.RECORD_AUDIO"
            }, REQ_PERMS);
            return;
        }
        go();
    }

    private void go() {
        if (isEntryReady()) {
            if (castState() <= 0) {
                Toast.makeText(this, "先连好 CarWith 投屏再测试", Toast.LENGTH_SHORT).show();
                return;
            }
            if (headsetName() == null) {
                Toast.makeText(this, "先连好头盔蓝牙耳机再测试", Toast.LENGTH_SHORT).show();
                return;
            }
        }
        try {
            Intent i = new Intent(VOICE_COMMAND).addCategory(Intent.CATEGORY_DEFAULT).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(i);
        } catch (Exception e) {
            Toast.makeText(this, "系统没有响应语音命令入口", Toast.LENGTH_SHORT).show();
        }
    }

    @Override public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQ_PERMS) {
            if (hasPerms()) {
                go();
            } else {
                Toast.makeText(this, "蓝牙与录音状态权限都给一下，才能一键启用", Toast.LENGTH_LONG).show();
            }
            updateStatus();
        }
    }
}
