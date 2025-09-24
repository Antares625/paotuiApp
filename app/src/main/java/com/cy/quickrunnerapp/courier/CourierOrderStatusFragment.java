package com.cy.quickrunnerapp.courier;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.cy.quickrunnerapp.R;
import com.cy.quickrunnerapp.model.OrderDetailResponse;
import com.cy.quickrunnerapp.model.OrderListResponse;
import com.cy.quickrunnerapp.network.ApiClient;
import com.cy.quickrunnerapp.network.ApiService;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CourierOrderStatusFragment extends Fragment {

    private static final String ARG_STATUSES = "order_statuses";
    private static final String ARG_TAB_TITLE = "tab_title";

    private String[] orderStatuses;
    private boolean onlyMine;
    private String tabTitle;  //记录当前标签标题

    private RecyclerView recyclerView;
    private CourierOrderListAdapter adapter;
    private SwipeRefreshLayout swipeRefreshLayout;
    private ApiService apiService;
    private long courierId;

    public CourierOrderStatusFragment() {
        // 必须的空构造函数
    }

    public static CourierOrderStatusFragment newInstance(String[] statuses, boolean onlyMine) {
        CourierOrderStatusFragment fragment = new CourierOrderStatusFragment();
        Bundle args = new Bundle();
        args.putStringArray(ARG_STATUSES, statuses);
        args.putBoolean("only_mine", onlyMine);

        // 这里智能推测 tabTitle（你也可以在调用 newInstance 时专门传标题，但为了兼容就不额外改动了）
        if (statuses.length > 0) {
            if ("paid".equalsIgnoreCase(statuses[0])) {
                args.putString(ARG_TAB_TITLE, "待接订单");
            } else if ("accepted".equalsIgnoreCase(statuses[0]) || "picked_up".equalsIgnoreCase(statuses[0]) || "delivering".equalsIgnoreCase(statuses[0])) {
                args.putString(ARG_TAB_TITLE, "进行中");
            } else if ("completed".equalsIgnoreCase(statuses[0])) {
                args.putString(ARG_TAB_TITLE, "已完成");
            }
        }

        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            orderStatuses = getArguments().getStringArray(ARG_STATUSES);
            onlyMine = getArguments().getBoolean("only_mine", false);
            tabTitle = getArguments().getString(ARG_TAB_TITLE);  // ⭐ 读取 tabTitle
        }
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_order_status, container, false);

        swipeRefreshLayout = view.findViewById(R.id.swipeRefreshLayout);
        recyclerView = view.findViewById(R.id.rvOrders);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new CourierOrderListAdapter(new ArrayList<>(), this::onOrderClicked);
        recyclerView.setAdapter(adapter);

        swipeRefreshLayout.setOnRefreshListener(this::loadOrders);

        apiService = ApiClient.getRetrofit(getContext()).create(ApiService.class);

        SharedPreferences sp = getContext().getSharedPreferences("user_info", Context.MODE_PRIVATE);
        courierId = sp.getLong("userId", -1);

        loadOrders();
        return view;
    }

    public void loadOrders() {

        if (!CourierOrdersPagerAdapter.isWorking && !onlyMine) {
            Toast.makeText(getContext(), "请先开工才能查看可接订单", Toast.LENGTH_SHORT).show();
            adapter.setOrders(new ArrayList<>());  // 清空列表
            return;
        }


        if (courierId == -1) {
            Toast.makeText(getContext(), "跑腿员信息异常，请重新登录", Toast.LENGTH_SHORT).show();
            if (swipeRefreshLayout != null) swipeRefreshLayout.setRefreshing(false);
            return;
        }



        Long customerId = null;
        Long courierQueryId = onlyMine ? courierId : null;
        Call<OrderListResponse> call = apiService.getOrderList(customerId, courierQueryId, 1, 50);

        call.enqueue(new Callback<OrderListResponse>() {
            @Override
            public void onResponse(Call<OrderListResponse> call, Response<OrderListResponse> response) {
                if (swipeRefreshLayout != null) swipeRefreshLayout.setRefreshing(false);
                if (response.isSuccessful() && response.body() != null) {
                    List<OrderDetailResponse> allOrders = response.body().getOrders();
                    List<OrderDetailResponse> filtered = new ArrayList<>();
                    for (OrderDetailResponse order : allOrders) {
                        if (shouldShowOrder(order)) {
                            filtered.add(order);
                        }
                    }
                    adapter.setOrders(filtered);
                } else {
                    Toast.makeText(getContext(), "加载订单失败", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<OrderListResponse> call, Throwable t) {
                if (swipeRefreshLayout != null) swipeRefreshLayout.setRefreshing(false);
                Toast.makeText(getContext(), "错误: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private boolean shouldShowOrder(OrderDetailResponse order) {
        if (order == null || order.getOrderStatus() == null) return false;

        if ("待接订单".equals(tabTitle)) {
            // 1. 状态必须是 paid
            if (!"paid".equalsIgnoreCase(order.getOrderStatus())) return false;

            // 2. 当前跑腿员必须在 assigned_couriers 中
            String assigned = order.getAssignedCouriers(); // 后端记得补充这个字段返回
            if (assigned == null || assigned.isEmpty()) return false;

            List<String> assignedIds = Arrays.asList(assigned.split(","));
            return assignedIds.contains(String.valueOf(courierId));
        }

        if ("进行中".equals(tabTitle)) {
            return "accepted".equalsIgnoreCase(order.getOrderStatus()) ||
                    "picked_up".equalsIgnoreCase(order.getOrderStatus()) ||
                    "delivering".equalsIgnoreCase(order.getOrderStatus());
        }

        if ("已完成".equals(tabTitle)) {
            return "completed".equalsIgnoreCase(order.getOrderStatus());
        }

        return false;
    }


    private void onOrderClicked(OrderDetailResponse order) {
        Intent intent = new Intent(getContext(), CourierOrderDetailActivity.class);
        intent.putExtra("orderId", order.getOrderId());
        startActivity(intent);
    }
}
