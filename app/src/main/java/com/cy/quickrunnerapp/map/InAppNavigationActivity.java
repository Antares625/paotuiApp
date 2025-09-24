package com.cy.quickrunnerapp.map;

import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.amap.api.location.AMapLocation;
import com.amap.api.location.AMapLocationClient;
import com.amap.api.location.AMapLocationClientOption;
import com.amap.api.maps.AMapException;
import com.amap.api.navi.AMapNavi;
import com.amap.api.navi.AMapNaviListener;
import com.amap.api.navi.AMapNaviView;
import com.amap.api.navi.AMapNaviViewOptions;
import com.amap.api.navi.enums.NaviType;
import com.amap.api.navi.model.AMapCalcRouteResult;
import com.amap.api.navi.model.NaviLatLng;
import com.cy.quickrunnerapp.R;

import java.util.ArrayList;
import java.util.List;

public class InAppNavigationActivity extends AppCompatActivity {

    private AMapNavi aMapNavi;

    private AMapNaviView naviView;

    private final List<NaviLatLng> startList = new ArrayList<>();
    private final List<NaviLatLng> endList = new ArrayList<>();

    private AMapLocationClient locationClient;
    private AMapLocation currentLocation;

    private double endLat,endLng;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_in_app_navigation);

        endLat = getIntent().getDoubleExtra("endLat", 0);
        endLng = getIntent().getDoubleExtra("endLng", 0);




        naviView=findViewById(R.id.navView);
        naviView.onCreate(savedInstanceState);
        naviView.setViewOptions(getCustomOptions());

        // 设置导航界面监听器（UI 联动）



// 可选：设置UI风格
        //naviView.getViewOptions().setLayoutVisible(true);


        try {
            AMapNavi.getInstance(getApplicationContext()).setIsNaviTravelView(true);
        } catch (AMapException e) {
            throw new RuntimeException(e);
        }
        try {
            aMapNavi = AMapNavi.getInstance(getApplicationContext());
        } catch (AMapException e) {
            throw new RuntimeException(e);
        }



        //aMapNavi.setUseInnerVoice(false); // 禁用内置播报

        aMapNavi.stopSpeak();



        aMapNavi.addAMapNaviListener(new AMapNaviListener() {
            @Override
            public void onCalculateRouteSuccess(AMapCalcRouteResult result) {
                Toast.makeText(InAppNavigationActivity.this, "路径规划成功，开始导航", Toast.LENGTH_SHORT).show();
                aMapNavi.startNavi(NaviType.GPS);
            }

            @Override
            public void onCalculateRouteFailure(AMapCalcRouteResult result) {
                Toast.makeText(InAppNavigationActivity.this, "路径规划失败", Toast.LENGTH_SHORT).show();
                finish();
            }

            // 其余方法保留空实现
            @Override public void onInitNaviSuccess() {}
            @Override public void onInitNaviFailure() {}
            @Override public void onServiceAreaUpdate(com.amap.api.navi.model.AMapServiceAreaInfo[] infos) {}
            @Override public void onLocationChange(com.amap.api.navi.model.AMapNaviLocation location) {}
            @Override public void onStartNavi(int i) {}
            @Override public void onEndEmulatorNavi() {}
            @Override public void onArriveDestination() {}

            @Override
            public void onCalculateRouteFailure(int i) {

            }

            @Override public void onReCalculateRouteForYaw() {}
            @Override public void onReCalculateRouteForTrafficJam() {}
            @Override public void onTrafficStatusUpdate() {}
            @Override public void onGpsSignalWeak(boolean b) {}
            @Override public void onNaviInfoUpdate(com.amap.api.navi.model.NaviInfo info) {}
            @Override public void onGetNavigationText(int type, String text) {}
            @Override public void onGetNavigationText(String s) {}
            @Override public void onArrivedWayPoint(int index) {}

            @Override
            public void onGpsOpenStatus(boolean b) {

            }

            @Override public void onPlayRing(int type) {}
            @Override public void onNaviRouteNotify(com.amap.api.navi.model.AMapNaviRouteNotifyData data) {}
            @Override public void notifyParallelRoad(int parallelRoadType) {}
            @Override public void updateAimlessModeStatistics(com.amap.api.navi.model.AimLessModeStat stat) {}
            @Override public void updateAimlessModeCongestionInfo(com.amap.api.navi.model.AimLessModeCongestionInfo info) {}
            @Override public void showCross(com.amap.api.navi.model.AMapNaviCross cross) {}
            @Override public void hideCross() {}
            @Override public void showModeCross(com.amap.api.navi.model.AMapModelCross cross) {}
            @Override public void hideModeCross() {}
            @Override public void showLaneInfo(com.amap.api.navi.model.AMapLaneInfo[] laneInfos, byte[] laneBackground, byte[] laneRecommended) {}
            @Override public void showLaneInfo(com.amap.api.navi.model.AMapLaneInfo laneInfo) {}
            @Override public void hideLaneInfo() {}

            @Override
            public void onCalculateRouteSuccess(int[] ints) {

            }

            @Override public void updateCameraInfo(com.amap.api.navi.model.AMapNaviCameraInfo[] infos) {}
            @Override public void updateIntervalCameraInfo(com.amap.api.navi.model.AMapNaviCameraInfo info, com.amap.api.navi.model.AMapNaviCameraInfo info1, int index) {}
            @Override public void OnUpdateTrafficFacility(com.amap.api.navi.model.AMapNaviTrafficFacilityInfo[] infos) {}
            @Override public void OnUpdateTrafficFacility(com.amap.api.navi.model.AMapNaviTrafficFacilityInfo info) {}
        });

        try {
            initLocationAndStartRoute();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }


    }

    private AMapNaviViewOptions getCustomOptions() {
        AMapNaviViewOptions options = new AMapNaviViewOptions();
        options.setLayoutVisible(true); // 显示默认UI
        options.setNaviArrowVisible(true); // 显示箭头
        options.setTrafficBarEnabled(true); // 显示交通拥堵条
        options.setSettingMenuEnabled(true); // 显示设置按钮
        options.setCameraInfoUpdateEnabled(true); // 摄像头提示
        options.setScreenAlwaysBright(true); // 常亮
        options.setAutoDrawRoute(true); // 自动绘制路线
        return options;
    }

    private void initLocationAndStartRoute() throws Exception {
        locationClient = new AMapLocationClient(getApplicationContext());
        AMapLocationClientOption option = new AMapLocationClientOption();
        option.setLocationMode(AMapLocationClientOption.AMapLocationMode.Hight_Accuracy);
        option.setOnceLocation(true); // 只定位一次
        locationClient.setLocationOption(option);

        locationClient.setLocationListener(location -> {
            if (location != null && location.getErrorCode() == 0) {
                currentLocation = location;

                NaviLatLng startLatLng = new NaviLatLng(location.getLatitude(), location.getLongitude());
                NaviLatLng endLatLng = new NaviLatLng(endLat, endLng);

                startList.clear();
                endList.clear();
                startList.add(startLatLng);
                endList.add(endLatLng);
                Log.d("导航调试", "start: " + startLatLng.getLatitude() + "," + startLatLng.getLongitude());
                Log.d("导航调试", "end: " + endLatLng.getLatitude() + "," + endLatLng.getLongitude());


                aMapNavi.calculateRideRoute(startLatLng, endLatLng);
            } else {
                Toast.makeText(this, "定位失败，无法规划路线", Toast.LENGTH_SHORT).show();
            }
        });

        locationClient.startLocation();
    }


    @Override
    protected void onResume() {
        super.onResume();
        if (naviView != null) naviView.onResume();
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (naviView != null) naviView.onPause();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (aMapNavi != null) {
            aMapNavi.stopNavi();
            aMapNavi.destroy();
        }
        if (naviView != null) naviView.onDestroy();
    }

}
