package com.cy.quickrunnerapp.map;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.amap.api.services.core.PoiItem;

import java.util.List;

public class AddressAdapter extends RecyclerView.Adapter<AddressAdapter.AddressViewHolder> {

    private List<PoiItem> pois;
    private OnAddressClickListener onAddressClickListener;

    public interface OnAddressClickListener {
        void onAddressClick(String name, String address);
    }

    public void setOnAddressClickListener(OnAddressClickListener listener) {
        this.onAddressClickListener = listener;
    }

    public List<PoiItem> getData() {
        return pois;
    }


    public void updateData(List<PoiItem> pois) {
        this.pois = pois;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public AddressViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(android.R.layout.simple_list_item_2, parent, false);
        return new AddressViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull AddressViewHolder holder, int position) {
        PoiItem poi = pois.get(position);
        holder.bind(poi.getTitle(), poi.getSnippet());
    }

    @Override
    public int getItemCount() {
        return pois == null ? 0 : pois.size();
    }

    class AddressViewHolder extends RecyclerView.ViewHolder {
        TextView title, subTitle;

        public AddressViewHolder(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(android.R.id.text1);
            subTitle = itemView.findViewById(android.R.id.text2);

            itemView.setOnClickListener(v -> {
                int pos = getAdapterPosition();

                if (onAddressClickListener != null && pois != null && pos >= 0 && pos < pois.size()) {
                    PoiItem poi = pois.get(pos);
                    onAddressClickListener.onAddressClick(poi.getTitle(), poi.getSnippet());
                }
            });
        }

        void bind(String name, String addr) {
            title.setText(name);
            subTitle.setText(addr != null ? addr : "");
        }
    }
}
