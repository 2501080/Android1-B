package com.example.receiver;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.widget.Toast;

// Report 1 : BroadcastReceiver 를 상속받은 정적 Receiver (Manifest 에 등록)
public class StaticReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        String fileName = intent.getStringExtra("fileName");
        String title = intent.getStringExtra("title");

        Toast.makeText(context, "정적 Receiver : FILE_DOWNLOADED\n" + fileName,
                Toast.LENGTH_SHORT).show();

        // 수신부 화면이 떠 있으면 화면에도 표시
        if (MainActivity.textView != null) {
            MainActivity.textView.setText(title + " (정적)");
        }
    }
}
