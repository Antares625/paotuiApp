package com.cy.quickrunnerapp.user;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.fragment.app.Fragment;

import com.bumptech.glide.Glide;
import com.cy.quickrunnerapp.login.LoginActivity;
import com.cy.quickrunnerapp.R;
import com.cy.quickrunnerapp.model.UserInfoResponse;
import com.cy.quickrunnerapp.network.ApiClient;
import com.cy.quickrunnerapp.network.ApiService;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class PersonalCenterFragment extends Fragment {

    private ImageView imgAvatar;
    private TextView tvNickname, tvUsername, tvPhone, tvRole;
    private Button btnViewOrders, btnChangePassword, btnLogout;

    private ApiService apiService;

    public PersonalCenterFragment() {
        // 必须的空构造函数
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState){
        View view = inflater.inflate(R.layout.fragment_personal_center, container, false);

        imgAvatar = view.findViewById(R.id.imgAvatar);
        tvNickname = view.findViewById(R.id.tvNickname);
        tvUsername = view.findViewById(R.id.tvUsername);
        tvPhone = view.findViewById(R.id.tvPhone);
        tvRole = view.findViewById(R.id.tvRole);
        btnViewOrders = view.findViewById(R.id.btnViewOrders);
        btnChangePassword = view.findViewById(R.id.btnChangePassword);
        btnLogout = view.findViewById(R.id.btnLogout);

        apiService = ApiClient.getRetrofit(getContext()).create(ApiService.class);

        loadUserInfo();

        imgAvatar.setOnClickListener(v -> {
            Toast.makeText(getContext(), "点击更换头像（后续扩展）", Toast.LENGTH_SHORT).show();
            // TODO: 后面可以加图片选择、上传逻辑
        });

        btnViewOrders.setOnClickListener(v -> {
            Toast.makeText(getContext(), "查看我的订单", Toast.LENGTH_SHORT).show();
            // TODO: 可以跳到我的订单
        });

        btnChangePassword.setOnClickListener(v -> {
            Toast.makeText(getContext(), "功能暂未开发", Toast.LENGTH_SHORT).show();
        });

        btnLogout.setOnClickListener(v -> logout());

        return view;
    }

    private void loadUserInfo() {
        Call<UserInfoResponse> call = apiService.getUserInfo();
        call.enqueue(new Callback<UserInfoResponse>() {
            @Override
            public void onResponse(Call<UserInfoResponse> call, Response<UserInfoResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    UserInfoResponse user = response.body();
                    tvNickname.setText(user.getNickname());
                    tvUsername.setText("用户名：" + user.getUsername());
                    tvPhone.setText("手机号：" + (user.getPhone() != null ? user.getPhone() : "未绑定"));
                    tvRole.setText("角色：" + ("courier".equalsIgnoreCase(user.getRole()) ? "跑腿员" : "普通用户"));



                    Glide.with(getContext())
                            .load(R.drawable.ic_default_avatar)
                            .into(imgAvatar);

                } else {
                    Toast.makeText(getContext(), "获取用户信息失败", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<UserInfoResponse> call, Throwable t) {
                Toast.makeText(getContext(), "错误: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void logout() {
        SharedPreferences sp = getContext().getSharedPreferences("user_info", Context.MODE_PRIVATE);
        sp.edit().clear().apply();

        Toast.makeText(getContext(), "已退出登录", Toast.LENGTH_SHORT).show();

        Intent intent = new Intent(getContext(), LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
    }
}
