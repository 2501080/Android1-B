package com.example.report3;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Bundle;
import android.util.Log;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.appbar.MaterialToolbar;

// Report 3 : 전원 연결/끊어짐 + Headset 연결/분리 감지
public class MainActivity extends AppCompatActivity {
    private TextView textView;

    private final BroadcastReceiver receiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            String action = intent.getAction();
            if (action == null) return;
            Log.d("Report3", "수신 : " + action + " " + intent.getExtras());

            String message = null;
            switch (action) {
                case Intent.ACTION_POWER_CONNECTED:
                    message = "전원 연결됨";
                    textView.setText(message);
                    break;
                case Intent.ACTION_POWER_DISCONNECTED:
                    message = "전원 분리됨";
                    textView.setText(message);
                    break;
                case Intent.ACTION_HEADSET_PLUG:
                    int state = intent.getIntExtra("state", -1);       // 0 : 뽑음, 1 : 연결
                    // 등록 직후 현재 상태(sticky)로 한 번 오는 방송은 Toast 없이 화면에만 표시
                    if (isInitialStickyBroadcast()) {
                        textView.setText(state == 1 ? "Headset 연결 상태" : "Hello World!");
                        return;
                    }
                    int mic = intent.getIntExtra("microphone", 0);     // 1 : 마이크 있음
                    String name = intent.getStringExtra("name");       // 헤드셋 종류
                    if (state == 1) {
                        message = "Headset 연결 되었습니다.";
                        textView.setText("Headset 연결\n종류 : " + name
                                + "\n마이크 : " + (mic == 1 ? "있음" : "없음"));
                    } else if (state == 0) {
                        message = "Headset 분리 되었습니다.";
                        textView.setText("Headset 분리");
                    }
                    break;
            }

            if (message != null) {
                Toast.makeText(context, message, Toast.LENGTH_SHORT).show();
            }
        }
    };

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
    }

    // Manifest 에서는 Headset 이벤트를 감지하지 못하므로 Activity 에서 직접 등록
    @Override
    protected void onStart() {
        super.onStart();
        IntentFilter filter = new IntentFilter();
        filter.addAction(Intent.ACTION_POWER_CONNECTED);
        filter.addAction(Intent.ACTION_POWER_DISCONNECTED);
        filter.addAction(Intent.ACTION_HEADSET_PLUG);
        ContextCompat.registerReceiver(this, receiver, filter, ContextCompat.RECEIVER_EXPORTED);
    }

    @Override
    protected void onStop() {
        super.onStop();
        unregisterReceiver(receiver);
    }
}
