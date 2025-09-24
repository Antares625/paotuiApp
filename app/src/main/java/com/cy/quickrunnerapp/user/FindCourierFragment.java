package com.cy.quickrunnerapp.user;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.amap.api.maps.AMapException;
import com.amap.api.maps.model.LatLng;
import com.amap.api.navi.AMapNavi;
import com.amap.api.navi.AMapNaviListener;
import com.amap.api.navi.model.AMapCalcRouteResult;
import com.amap.api.navi.model.AMapLaneInfo;
import com.amap.api.navi.model.AMapModelCross;
import com.amap.api.navi.model.AMapNaviCameraInfo;
import com.amap.api.navi.model.AMapNaviCross;
import com.amap.api.navi.model.AMapNaviLocation;
import com.amap.api.navi.model.AMapNaviPath;
import com.amap.api.navi.model.AMapNaviRouteNotifyData;
import com.amap.api.navi.model.AMapNaviTrafficFacilityInfo;
import com.amap.api.navi.model.AMapServiceAreaInfo;
import com.amap.api.navi.model.AimLessModeCongestionInfo;
import com.amap.api.navi.model.AimLessModeStat;
import com.amap.api.navi.model.NaviInfo;
import com.amap.api.navi.model.NaviLatLng;
import com.cy.quickrunnerapp.map.MapSelectActivity;
import com.cy.quickrunnerapp.pay.OrderPaymentActivity;
import com.cy.quickrunnerapp.R;
import com.cy.quickrunnerapp.model.CreateOrderRequest;
import com.cy.quickrunnerapp.model.OrderResponse;
import com.cy.quickrunnerapp.network.ApiClient;
import com.cy.quickrunnerapp.network.ApiService;

import java.util.HashMap;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class FindCourierFragment extends Fragment implements AMapNaviListener {

    private static final int REQ_START = 1001;
    private static final int REQ_END = 1002;

    private EditText etStartAddress, etEndAddress, etRemark;
    private TextView tvPrice;
    private Button btnPlaceOrder;
    private ApiService apiService;

    private LatLng startLatLng, endLatLng;
    private AMapNavi aMapNavi;

    double price;

    public FindCourierFragment() {}

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_find_courier, container, false);

        etStartAddress = view.findViewById(R.id.etStartAddress);
        etEndAddress = view.findViewById(R.id.etEndAddress);
        etRemark = view.findViewById(R.id.etRemark);
        tvPrice = view.findViewById(R.id.tvPrice);
        btnPlaceOrder = view.findViewById(R.id.btnPlaceOrder);

        apiService = ApiClient.getRetrofit(getContext()).create(ApiService.class);

        etStartAddress.setFocusable(false);
        etStartAddress.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), MapSelectActivity.class);
            intent.putExtra("type", "start");
            startActivityForResult(intent, REQ_START);
        });

        etEndAddress.setFocusable(false);
        etEndAddress.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), MapSelectActivity.class);
            intent.putExtra("type", "end");
            startActivityForResult(intent, REQ_END);
        });

        btnPlaceOrder.setOnClickListener(v -> placeOrder());

        try {
            aMapNavi = AMapNavi.getInstance(getActivity().getApplicationContext());
        } catch (AMapException e) {
            throw new RuntimeException(e);
        }
        aMapNavi.setUseInnerVoice(true);
        aMapNavi.addAMapNaviListener(this);

        return view;
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode != Activity.RESULT_OK || data == null) return;

        switch (requestCode) {
            case REQ_START:
                double sLat = data.getDoubleExtra("startLat", 0);
                double sLng = data.getDoubleExtra("startLng", 0);
                String sAddr = data.getStringExtra("startAddr");
                startLatLng = new LatLng(sLat, sLng);
                etStartAddress.setText(sAddr);
                break;
            case REQ_END:
                double eLat = data.getDoubleExtra("endLat", 0);
                double eLng = data.getDoubleExtra("endLng", 0);
                String eAddr = data.getStringExtra("endAddr");
                endLatLng = new LatLng(eLat, eLng);
                etEndAddress.setText(eAddr);
                break;
        }

        if (startLatLng != null && endLatLng != null) {
            NaviLatLng start = new NaviLatLng(startLatLng.latitude, startLatLng.longitude);
            NaviLatLng end = new NaviLatLng(endLatLng.latitude, endLatLng.longitude);
            aMapNavi.calculateRideRoute(start, end);
        }
    }

    private void placeOrder() {
        String startAddress = etStartAddress.getText().toString().trim();
        String endAddress = etEndAddress.getText().toString().trim();
        String remark = etRemark.getText().toString().trim();


        if (startAddress.isEmpty() || endAddress.isEmpty()) {
            Toast.makeText(getActivity(), "请输入起点和终点地址", Toast.LENGTH_SHORT).show();
            return;
        }

        SharedPreferences sp = getActivity().getSharedPreferences("user_info", Context.MODE_PRIVATE);
        long userId = sp.getLong("userId", -1);
        if (userId == -1) {
            Toast.makeText(getActivity(), "未获取到用户信息，请重新登录", Toast.LENGTH_SHORT).show();
            return;
        }

        CreateOrderRequest request = new CreateOrderRequest();
        request.setCustomerId(userId);
        request.setPickupLocation(startAddress);
        request.setDropoffLocation(endAddress);
        request.setRemarks(remark);
        request.setOrderStatus("pending_payment");

        if (startLatLng != null) {
            request.setPickupLat(startLatLng.latitude);
            request.setPickupLng(startLatLng.longitude);
        }
        if (endLatLng != null) {
            request.setDropoffLat(endLatLng.latitude);
            request.setDropoffLng(endLatLng.longitude);
        }
        request.setTotalAmount(price);

        apiService.createOrder(request).enqueue(new Callback<OrderResponse>() {
            @Override
            public void onResponse(Call<OrderResponse> call, Response<OrderResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    long orderId = response.body().getOrderId();
                    Intent intent = new Intent(getActivity(), OrderPaymentActivity.class);
                    intent.putExtra("orderId", orderId);
                    intent.putExtra("price", price);
                    intent.putExtra("startAddress", startAddress);
                    intent.putExtra("endAddress", endAddress);
                    intent.putExtra("createTime",response.body().getCreateTime());
                    startActivity(intent);
                } else {
                    Toast.makeText(getActivity(), "下单失败", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<OrderResponse> call, Throwable t) {
                Toast.makeText(getActivity(), "错误: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private double calculatePrice(int distance) {
        if (distance <= 1000) return 3.0;
        if (distance <= 3000) return 5.0;
        if (distance <= 5000) return 8.0;
        return 8.0 + Math.ceil((distance - 5000) / 1000.0);
    }

    @Override
    public void onCalculateRouteSuccess(AMapCalcRouteResult result) {
        HashMap<Integer, AMapNaviPath> paths = aMapNavi.getNaviPaths();
        if (paths != null && !paths.isEmpty()) {
            AMapNaviPath path = paths.values().iterator().next();
            int distance = path.getAllLength();
            price = calculatePrice(distance);
            tvPrice.setText("预计跑腿费：¥" + price);
        }
    }

    @Override public void onCalculateRouteFailure(AMapCalcRouteResult result) {
        tvPrice.setText("路线规划失败");
        Toast.makeText(getActivity(), "路径规划失败：" + result.getErrorCode(), Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onNaviRouteNotify(AMapNaviRouteNotifyData aMapNaviRouteNotifyData) {

    }

    @Override
    public void onGpsSignalWeak(boolean b) {

    }

    @Override public void onLocationChange(AMapNaviLocation location) {}
    @Override public void onInitNaviFailure() {}
    @Override public void onInitNaviSuccess() {}
    @Override public void onStartNavi(int type) {}
    @Override public void onTrafficStatusUpdate() {}
    @Override public void onGetNavigationText(int type, String text) {}

    @Override
    public void onGetNavigationText(String s) {

    }

    @Override public void onEndEmulatorNavi() {}
    @Override public void onArriveDestination() {}
    @Override public void onCalculateRouteSuccess(int[] ints) {}

    @Override
    public void notifyParallelRoad(int i) {

    }

    @Override
    public void OnUpdateTrafficFacility(AMapNaviTrafficFacilityInfo[] aMapNaviTrafficFacilityInfos) {

    }

    @Override
    public void OnUpdateTrafficFacility(AMapNaviTrafficFacilityInfo aMapNaviTrafficFacilityInfo) {

    }

    @Override
    public void updateAimlessModeStatistics(AimLessModeStat aimLessModeStat) {

    }

    @Override
    public void updateAimlessModeCongestionInfo(AimLessModeCongestionInfo aimLessModeCongestionInfo) {

    }

    @Override
    public void onPlayRing(int i) {

    }

    @Override public void onCalculateRouteFailure(int i) {}
    @Override public void onReCalculateRouteForYaw() {}
    @Override public void onReCalculateRouteForTrafficJam() {}

    @Override
    public void onArrivedWayPoint(int i) {

    }

    @Override public void onNaviInfoUpdate(NaviInfo info) {}

    @Override
    public void updateCameraInfo(AMapNaviCameraInfo[] aMapNaviCameraInfos) {

    }

    @Override
    public void updateIntervalCameraInfo(AMapNaviCameraInfo aMapNaviCameraInfo, AMapNaviCameraInfo aMapNaviCameraInfo1, int i) {

    }

    @Override
    public void onServiceAreaUpdate(AMapServiceAreaInfo[] aMapServiceAreaInfos) {

    }

    @Override
    public void showCross(AMapNaviCross aMapNaviCross) {

    }

    @Override
    public void hideCross() {

    }

    @Override
    public void showModeCross(AMapModelCross aMapModelCross) {

    }

    @Override
    public void hideModeCross() {

    }

    @Override
    public void showLaneInfo(AMapLaneInfo[] aMapLaneInfos, byte[] bytes, byte[] bytes1) {

    }

    @Override
    public void showLaneInfo(AMapLaneInfo aMapLaneInfo) {

    }

    @Override
    public void hideLaneInfo() {

    }

    @Override public void onGpsOpenStatus(boolean enabled) {}

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (aMapNavi != null) {
            aMapNavi.removeAMapNaviListener(this);
            aMapNavi.destroy();
        }
    }
}
