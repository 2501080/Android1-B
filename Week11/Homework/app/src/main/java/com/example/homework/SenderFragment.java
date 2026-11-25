package com.example.homework;

import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

// Report 1 : 방송 송신자(Sender)
public class SenderFragment extends Fragment implements View.OnClickListener {

    // 송신부 자신도 동적 Receiver 를 등록하여 방송이 나간 것을 확인
    private final BroadcastReceiver receiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            String fileName = intent.getStringExtra("fileName");
            Toast.makeText(context, "동적 Receiver : FILE_DOWNLOADED\n" + fileName,
                    Toast.LENGTH_SHORT).show();
        }
    };

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.sender_fragment, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        Button button1 = view.findViewById(R.id.button1);
        button1.setOnClickListener(this);
        Button button2 = view.findViewById(R.id.button2);
        button2.setOnClickListener(this);
    }

    @Override
    public void onClick(View v) {
        if (v.getId() == R.id.button1)
            sendDynamic();
        else
            sendStatic();
    }

    // 동적 Broadcasting : Activity 에서 registerReceiver 로 등록한 Receiver 들이 수신
    private void sendDynamic() {
        Intent intent = new Intent(CustomConst.FILE_DOWNLOADED);
        intent.putExtra("fileName", "Kyungbok.png");
        intent.putExtra("title", "경복대학교.png");
        requireContext().sendBroadcast(intent);
    }

    // 정적 Broadcasting : Receiver 앱의 Manifest 에 등록된 Receiver 가 수신
    // (Android 8.0 이상은 암시적 방송이 Manifest Receiver 로 가지 않으므로 컴포넌트를 직접 지정)
    private void sendStatic() {
        Intent intent = new Intent(CustomConst.FILE_DOWNLOADED_STATIC);
        intent.setComponent(new ComponentName(CustomConst.RECEIVER_PACKAGE, CustomConst.RECEIVER_CLASS));
        intent.putExtra("fileName", "Kyungbok.png");
        intent.putExtra("title", "경복대학교.png");
        requireContext().sendBroadcast(intent);
        Toast.makeText(getContext(), "정적 Broadcast 전송 : FILE_DOWNLOADED", Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onStart() {
        super.onStart();
        IntentFilter filter = new IntentFilter(CustomConst.FILE_DOWNLOADED);
        ContextCompat.registerReceiver(requireContext(), receiver, filter, ContextCompat.RECEIVER_EXPORTED);
    }

    @Override
    public void onStop() {
        super.onStop();
        requireContext().unregisterReceiver(receiver);
    }
}
