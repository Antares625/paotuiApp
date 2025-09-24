package com.cy.quickrunnerapp.courier;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.cy.quickrunnerapp.map.InAppNavigationActivity;
import com.cy.quickrunnerapp.R;
import com.cy.quickrunnerapp.model.AcceptOrderRequest;
import com.cy.quickrunnerapp.model.AcceptOrderResponse;
import com.cy.quickrunnerapp.model.OrderDetailResponse;
import com.cy.quickrunnerapp.model.UpdateOrderRequest;
import com.cy.quickrunnerapp.model.UpdateOrderResponse;
import com.cy.quickrunnerapp.network.ApiClient;
import com.cy.quickrunnerapp.network.ApiService;
import com.cy.quickrunnerapp.util.StatusUtil;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CourierOrderDetailActivity extends AppCompatActivity {

    private TextView tvOrderId, tvPickupLocation, tvDropoffLocation, tvOrderStatus,tvRemarks;
    private Button btnAction1, btnAction2;
    private ApiService apiService;

    private Long orderId;
    private String orderStatus;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_courier_order_detail);

        tvOrderId = findViewById(R.id.tvOrderId);
        tvPickupLocation = findViewById(R.id.tvPickupAddress);
        tvDropoffLocation = findViewById(R.id.tvDropoffAddress);
        tvOrderStatus = findViewById(R.id.tvOrderStatus);
        tvRemarks=findViewById(R.id.tvRemarks);
        btnAction1 = findViewById(R.id.btnAction);
        btnAction2 = findViewById(R.id.btnAction2);

        apiService = ApiClient.getRetrofit(this).create(ApiService.class);

        orderId = getIntent().getLongExtra("orderId", -1);
        if (orderId == -1) {
            Toast.makeText(this, "订单信息错误", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        loadOrderDetail();
    }

    private void loadOrderDetail() {
        apiService.getOrderDetail(orderId).enqueue(new Callback<OrderDetailResponse>() {
            @Override
            public void onResponse(Call<OrderDetailResponse> call, Response<OrderDetailResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    OrderDetailResponse order = response.body();
                    orderStatus = order.getOrderStatus();
                    tvOrderId.setText("订单编号：" + order.getOrderId());
                    tvPickupLocation.setText("取货地址：" + order.getPickupLocation());
                    tvDropoffLocation.setText("送达地址：" + order.getDropoffLocation());
                    tvRemarks.setText("备注信息：" + order.getRemarks());
                    tvOrderStatus.setText("订单状态：" + StatusUtil.getLocalizedStatus(order.getOrderStatus()));

                    setupActionButton(order);
                } else {
                    Toast.makeText(CourierOrderDetailActivity.this, "加载订单详情失败", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<OrderDetailResponse> call, Throwable t) {
                Toast.makeText(CourierOrderDetailActivity.this, "网络错误: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setupActionButton(OrderDetailResponse order) {
        btnAction1.setVisibility(View.GONE);
        btnAction2.setVisibility(View.GONE);

        switch (order.getOrderStatus()) {
            case "paid":
                btnAction1.setText("接单");
                btnAction1.setVisibility(View.VISIBLE);
                btnAction1.setOnClickListener(v -> acceptOrder(order.getOrderId()));
                break;

            case "accepted":
                btnAction1.setText("前往取货");
                btnAction2.setText("完成取货");
                btnAction1.setVisibility(View.VISIBLE);
                btnAction2.setVisibility(View.VISIBLE);
                btnAction1.setOnClickListener(v -> navigateToLocation(order.getPickupLat(), order.getPickupLng()));
                btnAction2.setOnClickListener(v -> updateOrderStatus("picked_up"));
                break;

            case "picked_up":
                btnAction1.setText("前往送货");
                btnAction2.setText("已送达");
                btnAction1.setVisibility(View.VISIBLE);
                btnAction2.setVisibility(View.VISIBLE);
                btnAction1.setOnClickListener(v -> navigateToLocation(order.getDropoffLat(), order.getDropoffLng()));
                btnAction2.setOnClickListener(v -> updateOrderStatus("delivering"));
                break;

            case "delivering":
                btnAction1.setText("完成订单");
                btnAction1.setVisibility(View.VISIBLE);
                btnAction1.setOnClickListener(v -> updateOrderStatus("completed"));
                break;
        }
    }


    private void acceptOrder(Long orderId) {
        AcceptOrderRequest request = new AcceptOrderRequest();
        request.setOrderId(orderId);
        // 需要从 SharedPreferences 拿当前跑腿员ID
        Log.d("订单id", "订单id=" + orderId);
        long courierId = getSharedPreferences("user_info", MODE_PRIVATE).getLong("userId", -1);
        Log.d("跑腿员id", "跑腿员id=" + courierId);
        request.setCourierId(courierId);

        apiService.acceptOrder(request).enqueue(new Callback<AcceptOrderResponse>() {
            @Override
            public void onResponse(Call<AcceptOrderResponse> call, Response<AcceptOrderResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Toast.makeText(CourierOrderDetailActivity.this, "接单成功", Toast.LENGTH_SHORT).show();
                    // ➡️ ① 通知 CourierOrdersPagerAdapter 刷新所有页面
                    CourierOrdersPagerAdapter.shouldRefreshAll = true;  // 设置一个标志（后面教你写）

                    // ➡️ ② 回到 CourierActivity，并跳转到进行中标签（第1页）
                    Intent intent = new Intent(CourierOrderDetailActivity.this, CourierActivity.class);
                    intent.putExtra("selectedTab", 1); // 表示切到第1个标签（进行中）
                    intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP); // 清除栈顶
                    startActivity(intent);
                    finish();
                } else {
                    Toast.makeText(CourierOrderDetailActivity.this, "接单失败", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<AcceptOrderResponse> call, Throwable t) {
                Toast.makeText(CourierOrderDetailActivity.this, "网络错误: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void updateOrderStatus(String newStatus) {
        UpdateOrderRequest request = new UpdateOrderRequest();
        request.setOrderId(orderId);
        request.setOrderStatus(newStatus);

        apiService.updateOrderStatus(request).enqueue(new Callback<UpdateOrderResponse>() {
            @Override
            public void onResponse(Call<UpdateOrderResponse> call, Response<UpdateOrderResponse> response) {
                if (response.isSuccessful() && response.body() != null && response.body().getSuccess()) {
                    Toast.makeText(CourierOrderDetailActivity.this, "状态更新成功", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(CourierOrderDetailActivity.this, "状态更新失败", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<UpdateOrderResponse> call, Throwable t) {
                Toast.makeText(CourierOrderDetailActivity.this, "网络错误: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void navigateToLocation(double endLat,double endLng) {


        Intent intent = new Intent(this, InAppNavigationActivity.class);

        intent.putExtra("endLat", endLat);
        intent.putExtra("endLng", endLng);
        startActivity(intent);
    }

}