package com.example.receiver;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

// Report 1 : 방송 수신자(Receiver)
public class MainActivity extends AppCompatActivity {
    public static final String FILE_DOWNLOADED = "com.example.homework.FILE_DOWNLOADED";
    static TextView textView;

    // 동적 Receiver : 최신 버전에서는 Activity 에서 직접 등록
    private final BroadcastReceiver dynamicReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            if (FILE_DOWNLOADED.equals(intent.getAction())) {
                String title = intent.getStringExtra("title");
                textView.setText(title);
            }
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        setTitle("Receiver(수신부)");
        textView = findViewById(R.id.textView);

        // 다른 앱(Sender)이 보낸 방송을 받아야 하므로 RECEIVER_EXPORTED
        IntentFilter filter = new IntentFilter(FILE_DOWNLOADED);
        ContextCompat.registerReceiver(this, dynamicReceiver, filter, ContextCompat.RECEIVER_EXPORTED);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        unregisterReceiver(dynamicReceiver);
        textView = null;
    }
}
