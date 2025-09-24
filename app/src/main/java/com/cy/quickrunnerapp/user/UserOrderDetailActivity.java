package com.cy.quickrunnerapp.user;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.location.Location;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.util.TypedValue;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.amap.api.maps.AMap;
import com.amap.api.maps.CameraUpdateFactory;
import com.amap.api.maps.MapView;
import com.amap.api.maps.model.BitmapDescriptor;
import com.amap.api.maps.model.BitmapDescriptorFactory;
import com.amap.api.maps.model.LatLng;
import com.amap.api.maps.model.Marker;
import com.amap.api.maps.model.MarkerOptions;
import com.cy.quickrunnerapp.R;
import com.cy.quickrunnerapp.model.OrderDetailResponse;
import com.cy.quickrunnerapp.network.ApiClient;
import com.cy.quickrunnerapp.network.ApiService;

import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class UserOrderDetailActivity extends AppCompatActivity {

    private MapView mapView;
    private AMap aMap;
    private Marker courierMarker,pickupMarker,dropoffMarker;
    private Handler handler = new Handler();
    private Runnable updateTask;

    private long courierId;
    private long orderId;
    private double pickupLat, pickupLng,dropoffLat,dropoffLng;
    private String orderStatus;

    private TextView tvCourierDistance;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_order_detail);

        mapView = findViewById(R.id.mapView);
        mapView.onCreate(savedInstanceState);
        aMap = mapView.getMap();

        tvCourierDistance = findViewById(R.id.tvCourierDistance);

        orderId = getIntent().getLongExtra("orderId", -1);
        if (orderId == -1) {
            Toast.makeText(this, "订单信息有误", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        fetchOrderDetail();
    }

    private void fetchOrderDetail() {
        ApiService api = ApiClient.getRetrofit(this).create(ApiService.class);
        api.getOrderDetail(orderId).enqueue(new Callback<OrderDetailResponse>() {
            @Override
            public void onResponse(Call<OrderDetailResponse> call, Response<OrderDetailResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    OrderDetailResponse order = response.body();
                    courierId = order.getCourierId();
                    pickupLat = order.getPickupLat();
                    pickupLng = order.getPickupLng();
                    dropoffLat = order.getDropoffLat();
                    dropoffLng = order.getDropoffLng();
                    orderStatus = order.getOrderStatus();

                    if ("accepted".equals(orderStatus) || "picked_up".equals(orderStatus) || "delivering".equals(orderStatus)) {
                        startTrackingCourier();
                    } else {
                        Toast.makeText(UserOrderDetailActivity.this, "当前订单状态无需定位", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(UserOrderDetailActivity.this, "获取订单详情失败", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<OrderDetailResponse> call, Throwable t) {
                Toast.makeText(UserOrderDetailActivity.this, "网络错误: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void startTrackingCourier() {
        updateTask = new Runnable() {
            @Override
            public void run() {
                ApiService api = ApiClient.getRetrofit(UserOrderDetailActivity.this).create(ApiService.class);
                api.getCourierLocation(courierId).enqueue(new Callback<Map<String, Double>>() {
                    @Override
                    public void onResponse(Call<Map<String, Double>> call, Response<Map<String, Double>> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            Double lat = response.body().get("lat");
                            Double lng = response.body().get("lng");

                            if (lat == null || lng == null) return;

                            LatLng courierLatLng = new LatLng(lat, lng);
                            if (courierMarker == null) {
                                courierMarker = aMap.addMarker(new MarkerOptions()
                                        .position(courierLatLng)
                                        .title("跑腿员位置")
                                        .icon(resizeMarkerIcon(UserOrderDetailActivity.this, R.drawable.ic_marker_courier, 32, 32)));
                                aMap.moveCamera(CameraUpdateFactory.newLatLngZoom(courierLatLng, 16));
                            } else {
                                courierMarker.setPosition(courierLatLng);
                            }

// 添加取货点图标（缩放后）
                            if (pickupMarker == null) {
                                LatLng pickupLatLng = new LatLng(pickupLat, pickupLng);
                                pickupMarker = aMap.addMarker(new MarkerOptions()
                                        .position(pickupLatLng)
                                        .title("取货点")
                                        .icon(resizeMarkerIcon(UserOrderDetailActivity.this, R.drawable.ic_marker_pickup, 32, 32)));
                            }

// 添加送货点图标（缩放后）
                            if (dropoffMarker == null) {
                                LatLng dropoffLatLng = new LatLng(dropoffLat, dropoffLng);
                                dropoffMarker = aMap.addMarker(new MarkerOptions()
                                        .position(dropoffLatLng)
                                        .title("送货点")
                                        .icon(resizeMarkerIcon(UserOrderDetailActivity.this, R.drawable.ic_marker_dropoff, 32, 32)));
                            }




                            float[] results = new float[1];
                            double targetLat = "accepted".equals(orderStatus) ? pickupLat : dropoffLat;
                            double targetLng = "accepted".equals(orderStatus) ? pickupLng : dropoffLng;
                            String targetLabel = "accepted".equals(orderStatus) ? "取货点" : "送达点";

                            Location.distanceBetween(lat, lng, targetLat, targetLng, results);
                            float distance = results[0];
                            tvCourierDistance.setText("距离" + targetLabel + "：" + (int) distance + " 米");

                        }
                    }

                    @Override
                    public void onFailure(Call<Map<String, Double>> call, Throwable t) {
                        Log.e("位置更新失败", t.getMessage());
                    }
                });

                handler.postDelayed(this, 10000); // 每10秒刷新
            }
        };

        handler.post(updateTask);
    }

    private BitmapDescriptor resizeMarkerIcon(Context context, int resId, int widthDp, int heightDp) {
        int widthPx = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, widthDp, context.getResources().getDisplayMetrics());
        int heightPx = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, heightDp, context.getResources().getDisplayMetrics());

        Bitmap originalBitmap = BitmapFactory.decodeResource(context.getResources(), resId);
        Bitmap resizedBitmap = Bitmap.createScaledBitmap(originalBitmap, widthPx, heightPx, false);
        return BitmapDescriptorFactory.fromBitmap(resizedBitmap);
    }


    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacks(updateTask);
        mapView.onDestroy();
    }

    @Override
    protected void onResume() {
        super.onResume();
        mapView.onResume();
    }

    @Override
    protected void onPause() {
        super.onPause();
        mapView.onPause();
    }
}
