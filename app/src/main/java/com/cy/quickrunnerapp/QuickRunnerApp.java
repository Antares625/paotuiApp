package com.cy.quickrunnerapp;

import android.app.Application;

import com.amap.api.maps.MapsInitializer;

public class QuickRunnerApp extends Application {
    @Override
    public void onCreate() {
        super.onCreate();

        // 隐私政策合规设置，必须在使用任何 SDK 之前调用！
        MapsInitializer.updatePrivacyShow(getApplicationContext(), true, true);
        MapsInitializer.updatePrivacyAgree(getApplicationContext(), true);
    }
}
