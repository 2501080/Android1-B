package com.example.report2;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.BatteryManager;
import android.os.Bundle;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.appbar.MaterialToolbar;

// Report 2 : Battery 상태 감시
public class MainActivity extends AppCompatActivity {
    private TextView textView, percentText;
    private ProgressBar progressBar;
    private int count = 0;

    private final BroadcastReceiver batteryReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            String action = intent.getAction();
            if (action == null) return;

            switch (action) {
                case Intent.ACTION_BATTERY_CHANGED:
                    showBattery(intent);
                    break;
                case Intent.ACTION_BATTERY_LOW:
                    Toast.makeText(context, "배터리가 위험 수준으로 낮아졌습니다", Toast.LENGTH_SHORT).show();
                    break;
                case Intent.ACTION_BATTERY_OKAY:
                    Toast.makeText(context, "배터리가 양호한 상태가 되었습니다", Toast.LENGTH_SHORT).show();
                    break;
            }
        }
    };

    private void showBattery(Intent intent) {
        count++;

        // 연결 상태 (EXTRA_PLUGGED)
        int plugged = intent.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0);
        String plug;
        switch (plugged) {
            case 0:
                plug = "Battery";
                break;
            case BatteryManager.BATTERY_PLUGGED_AC:
                plug = "AC 어댑터";
                break;
            case BatteryManager.BATTERY_PLUGGED_USB:
                plug = "USB";
                break;
            case BatteryManager.BATTERY_PLUGGED_WIRELESS:
                plug = "무선 충전";
                break;
            default:
                plug = "기타 전원";
                break;
        }

        // 배터리 상태 (EXTRA_STATUS)
        int status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, BatteryManager.BATTERY_STATUS_UNKNOWN);
        String state;
        switch (status) {
            case BatteryManager.BATTERY_STATUS_CHARGING:
                state = "충전 중";
                break;
            case BatteryManager.BATTERY_STATUS_DISCHARGING:
                state = "방전 중";
                break;
            case BatteryManager.BATTERY_STATUS_FULL:
                state = "가득 충전";
                break;
            case BatteryManager.BATTERY_STATUS_NOT_CHARGING:
                state = "충전 중 아님";
                break;
            default:
                state = "알 수 없음";
                break;
        }

        // 충전 비율 (EXTRA_LEVEL / EXTRA_SCALE)
        int level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, 0);
        int scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, 100);
        int percent = (scale > 0) ? level * 100 / scale : 0;

        textView.setText(String.format("수신 회수 : %d\n연결 : %s\n상태 : %s", count, plug, state));
        progressBar.setProgress(percent);
        percentText.setText(String.format("%d %%", percent));
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, 0, systemBars.right, systemBars.bottom);
            toolbar.setPadding(0, systemBars.top, 0, 0);
            return insets;
        });

        textView = findViewById(R.id.textView);
        percentText = findViewById(R.id.percentText);
        progressBar = findViewById(R.id.progressBar);
    }

    // ACTION_BATTERY_CHANGED 는 Manifest 로 등록할 수 없으므로 registerReceiver 로 등록
    @Override
    protected void onStart() {
        super.onStart();
        IntentFilter filter = new IntentFilter(Intent.ACTION_BATTERY_CHANGED);
        filter.addAction(Intent.ACTION_BATTERY_LOW);
        filter.addAction(Intent.ACTION_BATTERY_OKAY);
        ContextCompat.registerReceiver(this, batteryReceiver, filter, ContextCompat.RECEIVER_NOT_EXPORTED);
    }

    @Override
    protected void onStop() {
        super.onStop();
        unregisterReceiver(batteryReceiver);
    }
}
