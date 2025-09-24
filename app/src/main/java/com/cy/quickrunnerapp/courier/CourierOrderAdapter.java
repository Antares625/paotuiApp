package com.cy.quickrunnerapp.courier;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.cy.quickrunnerapp.R;
import com.cy.quickrunnerapp.model.OrderDetailResponse;
import java.util.ArrayList;
import java.util.List;

public class CourierOrderAdapter extends RecyclerView.Adapter<CourierOrderAdapter.CourierOrderViewHolder> {

    private List<OrderDetailResponse> orders = new ArrayList<>();

    public void setOrders(List<OrderDetailResponse> orders) {
        this.orders = orders;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public CourierOrderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.order_list_item, parent, false);
        return new CourierOrderViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CourierOrderViewHolder holder, int position) {
        OrderDetailResponse order = orders.get(position);
        holder.tvOrderId.setText("订单编号：" + order.getOrderId());
        holder.tvOrderStatus.setText("订单状态：" + order.getOrderStatus());
        holder.tvOrderAmount.setText("订单金额：" + order.getTotalAmount());
        // 可在这里设置“接单”按钮事件，例如调用接单接口
        holder.btnAccept.setOnClickListener(v -> {
            // 调用接单逻辑，例如使用 Retrofit 调用后端接口
            // 此处可添加具体代码
            Toast.makeText(v.getContext(), "点击接单，订单编号：" + order.getOrderId(), Toast.LENGTH_SHORT).show();
        });
    }

    @Override
    public int getItemCount() {
        return orders.size();
    }

    static class CourierOrderViewHolder extends RecyclerView.ViewHolder {
        TextView tvOrderId, tvOrderStatus, tvOrderAmount;
        Button btnAccept;
        public CourierOrderViewHolder(@NonNull View itemView) {
            super(itemView);
            tvOrderId = itemView.findViewById(R.id.tvOrderId);
            tvOrderStatus = itemView.findViewById(R.id.tvOrderStatus);
            tvOrderAmount = itemView.findViewById(R.id.tvOrderAmount);
            // 假设在 order_list_item.xml 中添加一个接单按钮

        }
    }
}
