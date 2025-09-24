package com.cy.quickrunnerapp.courier;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.cy.quickrunnerapp.R;
import com.cy.quickrunnerapp.model.OrderDetailResponse;
import com.cy.quickrunnerapp.util.StatusUtil;

import java.util.List;

public class CourierOrderListAdapter extends RecyclerView.Adapter<CourierOrderListAdapter.ViewHolder> {

    private List<OrderDetailResponse> orders;
    private OnOrderClickListener onOrderClickListener;

    public interface OnOrderClickListener {
        void onOrderClicked(OrderDetailResponse order);
    }

    public CourierOrderListAdapter(List<OrderDetailResponse> orders, OnOrderClickListener listener) {
        this.orders = orders;
        this.onOrderClickListener = listener;
    }

    public void setOrders(List<OrderDetailResponse> orders) {
        this.orders = orders;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public CourierOrderListAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_courier_order, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CourierOrderListAdapter.ViewHolder holder, int position) {
        OrderDetailResponse order = orders.get(position);
        holder.tvOrderId.setText("订单编号：" + order.getOrderId());
        holder.tvPickup.setText("取货地址：" + order.getPickupLocation());
        holder.tvDropoff.setText("收货地址：" + order.getDropoffLocation());
        holder.tvRemark.setText("备注信息：" + order.getRemarks());
        holder.tvAmount.setText("金额：¥" + order.getTotalAmount());
        holder.tvStatus.setText("状态：" + StatusUtil.getLocalizedStatus(order.getOrderStatus()));

        holder.itemView.setOnClickListener(v -> {
            if (onOrderClickListener != null) {
                onOrderClickListener.onOrderClicked(order);
            }
        });
    }

    @Override
    public int getItemCount() {
        return orders == null ? 0 : orders.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvOrderId, tvPickup, tvDropoff, tvAmount, tvStatus,tvRemark;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvOrderId = itemView.findViewById(R.id.tvOrderId);
            tvPickup = itemView.findViewById(R.id.tvPickupAddress);
            tvDropoff = itemView.findViewById(R.id.tvDropoffAddress);
            tvAmount = itemView.findViewById(R.id.tvAmount);
            tvStatus = itemView.findViewById(R.id.tvOrderStatus);
            tvRemark=itemView.findViewById(R.id.tvRemarks);
        }
    }
}
