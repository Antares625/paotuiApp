package com.cy.quickrunnerapp.user;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.adapter.FragmentStateAdapter;

public class OrdersPagerAdapter extends FragmentStateAdapter {

    public OrdersPagerAdapter(@NonNull Fragment fragment) {
        super(fragment);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        switch (position) {
            case 0:
                return OrderStatusFragment.newInstance("all"); // 全部订单
            case 1:
                return OrderStatusFragment.newInstance("pending_payment"); // 待支付
            case 2:
                return OrderStatusFragment.newInstance("in_progress"); // 进行中
            case 3:
                return OrderStatusFragment.newInstance("completed"); // 已完成
            case 4:
                return OrderStatusFragment.newInstance("cancelled"); // 已取消（包括退款）
            default:
                return OrderStatusFragment.newInstance("all");
        }
    }

    @Override
    public int getItemCount() {
        return 5;
    }
}
