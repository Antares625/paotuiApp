package com.cy.quickrunnerapp.user;

import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.widget.ViewPager2;

import com.cy.quickrunnerapp.R;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

public class MyOrdersFragment extends Fragment {

    private TabLayout tabLayout;
    private ViewPager2 viewPager;
    private OrdersPagerAdapter pagerAdapter;

    public MyOrdersFragment() {
        // 空构造函数
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_my_orders, container, false);
        tabLayout = view.findViewById(R.id.tabLayoutOrders);
        viewPager = view.findViewById(R.id.viewPagerOrders);

        pagerAdapter = new OrdersPagerAdapter(this);
        viewPager.setAdapter(pagerAdapter);

        // 将 TabLayout 与 ViewPager2 绑定
        new TabLayoutMediator(tabLayout, viewPager, (tab, position) -> {
            switch (position) {
                case 0:
                    tab.setText("全部订单");
                    break;
                case 1:
                    tab.setText("待支付");
                    break;
                case 2:
                    tab.setText("进行中");
                    break;
                case 3:
                    tab.setText("已完成");
                    break;
                case 4:
                    tab.setText("已取消");
                    break;
            }
        }).attach();
        // 默认选中第3个标签（索引2："进行中"）
        viewPager.setCurrentItem(2, false); // false表示不启用平滑滚动

        return view;
    }
}
