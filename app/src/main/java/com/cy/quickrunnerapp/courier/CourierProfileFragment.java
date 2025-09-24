package com.cy.quickrunnerapp.courier;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.cy.quickrunnerapp.login.LoginActivity;
import com.cy.quickrunnerapp.R;
import com.cy.quickrunnerapp.network.ApiClient;
import com.cy.quickrunnerapp.network.ApiService;
import com.cy.quickrunnerapp.model.UserInfoResponse;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CourierProfileFragment extends Fragment {

    private TextView tvCourierName, tvCourierPhone, tvCourierLoad;
    private Button btnLogout;

    public CourierProfileFragment() {}

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_courier_profile, container, false);

        tvCourierName = view.findViewById(R.id.tvCourierName);
        tvCourierPhone = view.findViewById(R.id.tvCourierPhone);
        tvCourierLoad = view.findViewById(R.id.tvCourierLoad);
        btnLogout = view.findViewById(R.id.btnLogout);

        SharedPreferences sp = getActivity().getSharedPreferences("user_info", Context.MODE_PRIVATE);
        long userId = sp.getLong("userId", -1);

        // 获取服务端用户信息（更精确）
        ApiService api = ApiClient.getRetrofit(getContext()).create(ApiService.class);
        api.getUserInfo().enqueue(new Callback<UserInfoResponse>() {
            @Override
            public void onResponse(Call<UserInfoResponse> call, Response<UserInfoResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    UserInfoResponse user = response.body();
                    tvCourierName.setText("姓名：" + user.getUsername());
                    tvCourierPhone.setText("手机号：" + user.getPhone());
                    tvCourierLoad.setText("当前负载：" + user.getCurrentLoad() + " 单");
                }
            }

            @Override
            public void onFailure(Call<UserInfoResponse> call, Throwable t) {
                Toast.makeText(getContext(), "加载用户信息失败: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });

        btnLogout.setOnClickListener(v -> {

            // 停止跑腿员位置上传服务
            Context context = getContext();
            if (context != null) {
                Intent stopIntent = new Intent(context, CourierLocationService.class);
                context.stopService(stopIntent);
            }

            sp.edit().clear().apply();
            Toast.makeText(getContext(), "已退出登录", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(getContext(), LoginActivity.class));
            getActivity().finish();
        });

        return view;
    }
}
