package com.cy.quickrunnerapp.user;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import com.cy.quickrunnerapp.R;
import com.cy.quickrunnerapp.model.OrderDetailResponse;
import com.cy.quickrunnerapp.model.OrderListResponse;
import com.cy.quickrunnerapp.network.ApiClient;
import com.cy.quickrunnerapp.network.ApiService;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class OrderStatusFragment extends Fragment {

    private static final String ARG_STATUS = "order_status";
    private String orderStatus;

    private RecyclerView recyclerView;
    private OrderListAdapter adapter;
    private SwipeRefreshLayout swipeRefreshLayout;

    private ApiService apiService;

    public OrderStatusFragment() {
        // 必须空构造函数
    }

    public static OrderStatusFragment newInstance(String status) {
        OrderStatusFragment fragment = new OrderStatusFragment();
        Bundle args = new Bundle();
        args.putString(ARG_STATUS, status);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            orderStatus = getArguments().getString(ARG_STATUS);
        }
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_order_status, container, false);

        swipeRefreshLayout = view.findViewById(R.id.swipeRefreshLayout); // ⭐加SwipeRefreshLayout
        recyclerView = view.findViewById(R.id.rvOrders);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new OrderListAdapter(false);
        recyclerView.setAdapter(adapter);

        apiService = ApiClient.getRetrofit(getContext()).create(ApiService.class);

        swipeRefreshLayout.setOnRefreshListener(this::loadOrders); // ⭐设置下拉监听

        loadOrders();

        return view;
    }

    private void loadOrders() {
        SharedPreferences sp = getContext().getSharedPreferences("user_info", Context.MODE_PRIVATE);
        long userId = sp.getLong("userId", -1);
        if (userId == -1) {
            Toast.makeText(getContext(), "未获取到用户信息，请重新登录", Toast.LENGTH_SHORT).show();
            if (swipeRefreshLayout != null) swipeRefreshLayout.setRefreshing(false);
            return;
        }

        Call<OrderListResponse> call = apiService.getOrderList(userId, null, 1, 50);
        call.enqueue(new Callback<OrderListResponse>() {
            @Override
            public void onResponse(Call<OrderListResponse> call, Response<OrderListResponse> response) {
                if (swipeRefreshLayout != null) swipeRefreshLayout.setRefreshing(false);
                if (response.isSuccessful() && response.body() != null) {
                    List<OrderDetailResponse> allOrders = response.body().getOrders();
                    List<OrderDetailResponse> filtered = new ArrayList<>();
                    for (OrderDetailResponse order : allOrders) {
                        if (order.getOrderStatus() != null && shouldInclude(order.getOrderStatus())) {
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

    private boolean shouldInclude(String status) {
        switch (orderStatus) {
            case "all":
                return true;
            case "pending_payment":
                return "pending_payment".equalsIgnoreCase(status);
            case "in_progress":
                return "paid".equalsIgnoreCase(status) ||
                        "awaiting_courier".equalsIgnoreCase(status) ||
                        "accepted".equalsIgnoreCase(status) ||
                        "picking_up".equalsIgnoreCase(status) ||
                        "delivering".equalsIgnoreCase(status) ||
                        "delivered".equalsIgnoreCase(status);
            case "completed":
                return "completed".equalsIgnoreCase(status);
            case "cancelled":
                return "cancelled".equalsIgnoreCase(status) ||
                        "refunded".equalsIgnoreCase(status);
            default:
                return false;
        }
    }
}
