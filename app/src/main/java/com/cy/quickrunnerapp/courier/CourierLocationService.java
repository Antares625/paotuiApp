package com.cy.quickrunnerapp.courier;

import android.annotation.SuppressLint;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.IBinder;
import android.util.Log;

import androidx.annotation.Nullable;
import androidx.core.app.NotificationCompat;

import com.amap.api.location.AMapLocation;
import com.amap.api.location.AMapLocationClient;
import com.amap.api.location.AMapLocationClientOption;
import com.cy.quickrunnerapp.R;
import com.cy.quickrunnerapp.network.ApiClient;
import com.cy.quickrunnerapp.network.ApiService;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CourierLocationService extends Service {

    private AMapLocationClient locationClient;

    @Override
    public void onCreate() {
        super.onCreate();

        Log.d("CourierLocationService", "服务已启动");


        AMapLocationClientOption option = new AMapLocationClientOption();
        option.setLocationMode(AMapLocationClientOption.AMapLocationMode.Hight_Accuracy);
        option.setInterval(60 * 1000); // 每 60 秒上传一次
        option.setOnceLocation(false);

        try {
            locationClient = new AMapLocationClient(getApplicationContext());
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        locationClient.setLocationOption(option);
        locationClient.setLocationListener(location -> {
            if (location != null && location.getErrorCode() == 0) {
                uploadLocation(location);
            }
        });

        locationClient.startLocation();
    }

    private void uploadLocation(AMapLocation location) {
        SharedPreferences sp = getSharedPreferences("user_info", MODE_PRIVATE);
        long userId = sp.getLong("userId", -1);
        if (userId == -1) return;

        String locationStr = location.getLatitude() + "," + location.getLongitude();
        ApiService api = ApiClient.getRetrofit(this).create(ApiService.class);
        api.updateCourierLocation(userId, locationStr).enqueue(new Callback<Void>() {
            @Override public void onResponse(Call<Void> call, Response<Void> response) {
                Log.d("位置信息", "上传成功");
            }
            @Override public void onFailure(Call<Void> call, Throwable t) {
                Log.e("位置信息", "上传失败: " + t.getMessage());
            }
        });
    }

    @SuppressLint("ForegroundServiceType")
    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        // 🔔 创建前台通知
        NotificationChannel channel = new NotificationChannel(
                "location_channel_id",
                "定位服务通知",
                NotificationManager.IMPORTANCE_LOW
        );
        NotificationManager manager = getSystemService(NotificationManager.class);
        if (manager != null) {
            manager.createNotificationChannel(channel);
        }

        Notification notification = new NotificationCompat.Builder(this, "location_channel_id")
                .setContentTitle("位置服务运行中")
                .setContentText("正在上报骑手位置...")
                .setSmallIcon(R.drawable.ic_person) // 你需要有一个图标资源
                .build();

        // 🚀 启动前台服务（避免被系统杀掉）
        startForeground(1, notification);

        return START_STICKY;
    }


    @Override
    public void onDestroy() {
        super.onDestroy();
        if (locationClient != null) locationClient.stopLocation();
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
