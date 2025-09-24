package com.cy.quickrunnerapp.courier;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.widget.ViewPager2;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Switch;
import android.widget.Toast;

import com.cy.quickrunnerapp.R;
import com.cy.quickrunnerapp.network.ApiClient;
import com.cy.quickrunnerapp.network.ApiService;
import com.cy.quickrunnerapp.network.WebSocketManager;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CourierTabHostFragment extends Fragment {

    private TabLayout tabLayout;
    private ViewPager2 viewPager;
    private Switch switchWork;
    private CourierOrdersPagerAdapter pagerAdapter;
    private WebSocketManager webSocketManager;
    private long courierId;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_courier_tab_host, container, false);

        tabLayout = view.findViewById(R.id.tabLayoutCourier);
        viewPager = view.findViewById(R.id.viewPagerCourier);
        switchWork = view.findViewById(R.id.switchWork);
        pagerAdapter = new CourierOrdersPagerAdapter(this);
        viewPager.setAdapter(pagerAdapter);

        new TabLayoutMediator(tabLayout, viewPager, (tab, position) -> {
            switch (position) {
                case 0:
                    tab.setText("待接订单");
                    break;
                case 1:
                    tab.setText("进行中");
                    break;
                case 2:
                    tab.setText("已完成");
                    break;
            }
        }).attach();

        SharedPreferences sp = requireContext().getSharedPreferences("user_info", Context.MODE_PRIVATE);
        courierId = sp.getLong("userId", -1);

        // 默认状态为收工
        switchWork.setChecked(CourierOrdersPagerAdapter.isWorking);


        switchWork.setOnCheckedChangeListener((buttonView, isChecked) -> {
            ApiService api = ApiClient.getRetrofit(requireContext()).create(ApiService.class);
            api.updateWorkingStatus(courierId, isChecked).enqueue(new Callback<Void>() {
                @Override
                public void onResponse(Call<Void> call, Response<Void> response) {
                    CourierOrdersPagerAdapter.isWorking = isChecked;
                    pagerAdapter.refreshAllFragments();
                    Toast.makeText(requireContext(),
                            isChecked ? "✅ 已开工" : "🛑 已收工", Toast.LENGTH_SHORT).show();

                    Intent intent = new Intent(requireContext(), CourierLocationService.class);
                    if (isChecked) {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                            requireContext().startForegroundService(intent);
                        } else {
                            requireContext().startService(intent);
                        }
                    } else {
                        requireContext().stopService(intent);
                    }
                }

                @Override
                public void onFailure(Call<Void> call, Throwable t) {
                    Toast.makeText(requireContext(), "❌ 状态切换失败", Toast.LENGTH_SHORT).show();
                    switchWork.setChecked(!isChecked);
                }
            });
        });

        // WebSocket 启动
        webSocketManager = new WebSocketManager(requireContext(), message -> {
            requireActivity().runOnUiThread(() -> {
                pagerAdapter.refreshAllFragments();

                new AlertDialog.Builder(requireContext())
                        .setTitle("新订单提醒")
                        .setMessage("你有新的可接订单，请查看！")
                        .setPositiveButton("知道了", null)
                        .show();
            });
        });
        webSocketManager.connect(courierId);

        return view;
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (webSocketManager != null) {
            webSocketManager.disconnect();
        }
    }
}
