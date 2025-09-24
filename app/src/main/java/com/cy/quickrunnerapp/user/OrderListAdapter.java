package com.cy.quickrunnerapp.user;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.cy.quickrunnerapp.pay.OrderPaymentActivity;
import com.cy.quickrunnerapp.R;
import com.cy.quickrunnerapp.model.OrderDetailResponse;
import com.cy.quickrunnerapp.model.AcceptOrderRequest;
import com.cy.quickrunnerapp.model.AcceptOrderResponse;
import com.cy.quickrunnerapp.network.ApiClient;
import com.cy.quickrunnerapp.network.ApiService;
import com.cy.quickrunnerapp.util.StatusUtil;

import java.util.ArrayList;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class OrderListAdapter extends RecyclerView.Adapter<OrderListAdapter.OrderViewHolder> {

    private List<OrderDetailResponse> orders = new ArrayList<>();
    private boolean showAcceptButton; // 是否显示接单按钮

    public OrderListAdapter(boolean showAcceptButton) {
        this.showAcceptButton = showAcceptButton;
    }

    public void setOrders(List<OrderDetailResponse> orders) {
        this.orders = orders;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public OrderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.order_list_item, parent, false);
        return new OrderViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull OrderViewHolder holder, int position) {
        OrderDetailResponse order = orders.get(position);
        holder.tvOrderId.setText("订单编号：" + order.getOrderId());
        holder.tvPickupAddress.setText("起点：" + order.getPickupLocation());
        holder.tvDropoffAddress.setText("终点：" + order.getDropoffLocation());
        holder.tvRemarks.setText("备注：" + order.getRemarks());
        holder.tvOrderStatus.setText("订单状态：" + StatusUtil.getLocalizedStatus(order.getOrderStatus()));
        holder.tvOrderAmount.setText("订单金额：" + order.getTotalAmount());

        holder.itemView.setOnClickListener(v -> {
            String orderStatus=StatusUtil.getLocalizedStatus(order.getOrderStatus());
            if(orderStatus.equals("待取货")||orderStatus.equals("配送中")||orderStatus.equals("送货中")){
                Intent intent = new Intent(holder.itemView.getContext(), UserOrderDetailActivity.class);
                intent.putExtra("orderId", order.getOrderId());
                holder.itemView.getContext().startActivity(intent);
            }

        });


        // 默认隐藏按钮
        holder.btnAccept.setVisibility(View.GONE);

        if (showAcceptButton && "paid".equalsIgnoreCase(order.getOrderStatus())) {
            // 1. 跑腿员界面：接单逻辑
            holder.btnAccept.setVisibility(View.VISIBLE);
            holder.btnAccept.setText("接单");
            holder.btnAccept.setOnClickListener(v -> {
                int pos = holder.getAdapterPosition();
                if (pos == RecyclerView.NO_POSITION) {
                    return;
                }
                OrderDetailResponse currentOrder = orders.get(pos);
                Context context = v.getContext();

                SharedPreferences sp = context.getSharedPreferences("user_info", Context.MODE_PRIVATE);
                long courierId = sp.getLong("userId", -1);
                if (courierId == -1) {
                    Toast.makeText(context, "未获取到跑腿员信息，请重新登录", Toast.LENGTH_SHORT).show();
                    return;
                }

                AcceptOrderRequest request = new AcceptOrderRequest();
                request.setOrderId(currentOrder.getOrderId());
                request.setCourierId(courierId);

                ApiService apiService = ApiClient.getRetrofit(context).create(ApiService.class);
                Call<AcceptOrderResponse> call = apiService.acceptOrder(request);
                call.enqueue(new Callback<AcceptOrderResponse>() {
                    @Override
                    public void onResponse(Call<AcceptOrderResponse> call, Response<AcceptOrderResponse> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            AcceptOrderResponse acceptResponse = response.body();
                            if ("Order accepted successfully".equals(acceptResponse.getMessage())) {
                                Toast.makeText(context, "接单成功", Toast.LENGTH_SHORT).show();
                                currentOrder.setOrderStatus("accepted");
                                notifyItemChanged(pos);
                            } else {
                                Toast.makeText(context, acceptResponse.getMessage(), Toast.LENGTH_SHORT).show();
                            }
                        } else {
                            Toast.makeText(context, "接单失败", Toast.LENGTH_SHORT).show();
                        }
                    }
                    @Override
                    public void onFailure(Call<AcceptOrderResponse> call, Throwable t) {
                        Toast.makeText(context, "错误: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
            });
        } else if (!showAcceptButton && "pending_payment".equalsIgnoreCase(order.getOrderStatus())) {
            // 2. 用户界面：去支付逻辑
            holder.btnAccept.setVisibility(View.VISIBLE);
            holder.btnAccept.setText("去支付");
            holder.btnAccept.setOnClickListener(v -> {
                Context context = v.getContext();
                Intent intent = new Intent(context, OrderPaymentActivity.class);
                intent.putExtra("orderId", order.getOrderId());
                intent.putExtra("price", order.getTotalAmount());
                intent.putExtra("startAddress", order.getPickupLocation());
                intent.putExtra("endAddress", order.getDropoffLocation());
                Log.d("前端接收测试", "收到的creatTime=" + order.getCreateTime());
                intent.putExtra("createTime", order.getCreateTime()); // 这个是订单创建时间
                context.startActivity(intent);

            });
        }
    }


    @Override
    public int getItemCount() {
        return orders.size();
    }

    static class OrderViewHolder extends RecyclerView.ViewHolder {
        TextView tvOrderId, tvPickupAddress, tvDropoffAddress, tvRemarks, tvOrderStatus, tvOrderAmount;
        Button btnAccept;
        public OrderViewHolder(@NonNull View itemView) {
            super(itemView);
            tvOrderId = itemView.findViewById(R.id.tvOrderId);
            tvPickupAddress = itemView.findViewById(R.id.tvPickupAddress);
            tvDropoffAddress = itemView.findViewById(R.id.tvDropoffAddress);
            tvRemarks = itemView.findViewById(R.id.tvRemarks);
            tvOrderStatus = itemView.findViewById(R.id.tvOrderStatus);
            tvOrderAmount = itemView.findViewById(R.id.tvOrderAmount);
            btnAccept = itemView.findViewById(R.id.btnAccept);
        }
    }
}
