package com.cy.quickrunnerapp.courier;

import android.util.Log;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.adapter.FragmentStateAdapter;

import java.util.HashMap;
import java.util.Map;

public class CourierOrdersPagerAdapter extends FragmentStateAdapter {

    public static boolean isWorking=false;
    private Map<Integer, CourierOrderStatusFragment> fragmentMap = new HashMap<>();

    public static boolean shouldRefreshAll = false; // 用来标记是否需要刷新


    public CourierOrdersPagerAdapter(@NonNull Fragment fragment) {
        super(fragment);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        CourierOrderStatusFragment fragment;
        switch (position) {
            case 0:
                fragment = CourierOrderStatusFragment.newInstance(new String[]{"paid"}, false);
                break;
            case 1:
                fragment = CourierOrderStatusFragment.newInstance(new String[]{"accepted", "picked_up", "delivering"}, true);
                break;
            case 2:
                fragment = CourierOrderStatusFragment.newInstance(new String[]{"completed", "cancelled"}, true);
                break;
            default:
                fragment = CourierOrderStatusFragment.newInstance(new String[]{"paid"}, false);
        }
        fragmentMap.put(position, fragment);
        return fragment;
    }

    @Override
    public int getItemCount() {
        return 3;
    }

    public void refreshAllFragments() {
        Log.d("CourierOrdersPagerAdapter", "刷新所有订单页面");
        for (CourierOrderStatusFragment fragment : fragmentMap.values()) {
            if (fragment != null) {
                fragment.loadOrders();
            }
        }
    }
}