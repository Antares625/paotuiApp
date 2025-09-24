package com.cy.quickrunnerapp.pay;

import android.content.Intent;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.util.Log;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.alipay.sdk.app.EnvUtils;
import com.alipay.sdk.app.PayTask;
import com.cy.quickrunnerapp.R;
import com.cy.quickrunnerapp.model.UpdateOrderRequest;
import com.cy.quickrunnerapp.model.UpdateOrderResponse;
import com.cy.quickrunnerapp.network.ApiClient;
import com.cy.quickrunnerapp.network.ApiService;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class OrderPaymentActivity extends AppCompatActivity {

    private TextView tvStart, tvEnd, tvPrice, tvCountdown;
    private Button btnPay;

    private long orderId;
    private double price;
    private static final long COUNTDOWN_MILLIS = 15 * 60 * 1000; // 15分钟
    private CountDownTimer countDownTimer;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order_payment);

        tvStart = findViewById(R.id.tvStartAddress);
        tvEnd = findViewById(R.id.tvEndAddress);
        tvPrice = findViewById(R.id.tvOrderPrice);
        tvCountdown = findViewById(R.id.tvCountdown);
        btnPay = findViewById(R.id.btnPay);

        Intent intent = getIntent();
        orderId = intent.getLongExtra("orderId", -1);
        price = intent.getDoubleExtra("price", 0);
        String startAddr = intent.getStringExtra("startAddress");
        String endAddr = intent.getStringExtra("endAddress");
        String createTimeStr = intent.getStringExtra("createTime");

        Log.d("支付测试", "收到的createTimeStr=" + createTimeStr);

        if (orderId == -1) {
            Toast.makeText(this, "订单信息错误，无法支付", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        tvStart.setText("起点：" + startAddr);
        tvEnd.setText("终点：" + endAddr);
        tvPrice.setText("跑腿费用：¥" + price);

        long remainingMillis = calculateRemainingTime(createTimeStr);

        if (remainingMillis <= 0) {
            tvCountdown.setText("订单已超时关闭");
            btnPay.setEnabled(false);
            Toast.makeText(this, "订单超时未支付，已关闭", Toast.LENGTH_LONG).show();
        } else {
            startCountdown(remainingMillis);
        }

        btnPay.setOnClickListener(v -> {
            // 1. 切换到沙箱环境（必须在首次 SDK 调用之前）
            EnvUtils.setEnv(EnvUtils.EnvEnum.SANDBOX);

            // 2. 从后端获取 orderInfo 参数
            ApiService apiService = ApiClient.getRetrofit(this).create(ApiService.class);
            apiService.getAlipayOrderInfo(orderId, price).enqueue(new Callback<Map<String, String>>() {
                @Override
                public void onResponse(Call<Map<String, String>> call, Response<Map<String, String>> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        String orderInfo = response.body().get("orderInfo");

                        // 3. 创建支付线程，调用支付宝 SDK
                        Runnable payRunnable = () -> {
                            PayTask alipay = new PayTask(OrderPaymentActivity.this);
                            Map<String, String> result = alipay.payV2(orderInfo, true);

                            // 4. 处理支付结果（主线程）
                            runOnUiThread(() -> {
                                String resultStatus = result.get("resultStatus");
                                if ("9000".equals(resultStatus)) {
                                    UpdateOrderRequest request = new UpdateOrderRequest();
                                    request.setOrderId(orderId);
                                    request.setOrderStatus("paid");

                                    apiService.updateOrderStatus(request).enqueue(new Callback<UpdateOrderResponse>() {
                                        @Override
                                        public void onResponse(Call<UpdateOrderResponse> call, Response<UpdateOrderResponse> response) {
                                            if (response.isSuccessful() && response.body() != null && response.body().getSuccess()) {
                                                finish();
                                            } else {
                                                Toast.makeText(OrderPaymentActivity.this, "状态更新失败", Toast.LENGTH_SHORT).show();

                                            }
                                        }

                                        @Override
                                        public void onFailure(Call<UpdateOrderResponse> call, Throwable t) {
                                            Toast.makeText(OrderPaymentActivity.this, "网络错误: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                                        }
                                    });
                                    Toast.makeText(OrderPaymentActivity.this, "✅ 支付成功", Toast.LENGTH_SHORT).show();
                                    // 可选：调用后端确认订单状态、跳转订单列表
                                    finish();
                                } else {
                                    Toast.makeText(OrderPaymentActivity.this, "❌ 支付失败或取消", Toast.LENGTH_SHORT).show();
                                }
                            });
                        };

                        // 5. 启动支付线程
                        new Thread(payRunnable).start();
                    } else {
                        Toast.makeText(OrderPaymentActivity.this, "无法获取支付信息", Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(Call<Map<String, String>> call, Throwable t) {
                    Toast.makeText(OrderPaymentActivity.this, "网络异常: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
        });




    }

    private void startCountdown(long millisInFuture) {
        countDownTimer = new CountDownTimer(millisInFuture, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                long minutes = millisUntilFinished / 60000;
                long seconds = (millisUntilFinished % 60000) / 1000;
                tvCountdown.setText("剩余支付时间：" + String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds));
            }

            @Override
            public void onFinish() {
                tvCountdown.setText("订单已超时关闭");
                btnPay.setEnabled(false);
                Toast.makeText(OrderPaymentActivity.this, "订单超时未支付，已关闭", Toast.LENGTH_LONG).show();
            }
        }.start();
    }

    private long calculateRemainingTime(String createTimeStr) {
        try {
            // 先清理掉 +08:00 时区后缀
            if (createTimeStr.contains("+")) {
                createTimeStr = createTimeStr.substring(0, createTimeStr.indexOf("+"));
            }
            if (createTimeStr.contains("T")) {
                createTimeStr = createTimeStr.replace("T", " ");
            }

            // 现在 createTimeStr 是标准 yyyy-MM-dd HH:mm:ss 形式
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
            Date createDate = sdf.parse(createTimeStr);

            long elapsedMillis = System.currentTimeMillis() - createDate.getTime();
            long fifteenMinutesMillis = 15 * 60 * 1000;
            long remainingMillis = fifteenMinutesMillis - elapsedMillis;
            return Math.max(remainingMillis, 0);
        } catch (Exception e) {
            e.printStackTrace();
            return 0;
        }
    }




    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (countDownTimer != null) countDownTimer.cancel();
    }
}
