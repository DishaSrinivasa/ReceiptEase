package srinivasa.disha.alphawaves;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import srinivasa.disha.alphawaves.data.ReceiptEntity;

public class ReceiptAdapter extends RecyclerView.Adapter<ReceiptAdapter.ViewHolder> {

    private final List<ReceiptEntity> receiptList;

    public ReceiptAdapter(List<ReceiptEntity> receiptList) {
        this.receiptList = receiptList;
    }

    @NonNull
    @Override
    public ReceiptAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_receipt, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ReceiptAdapter.ViewHolder holder, int position) {
        ReceiptEntity receipt = receiptList.get(position);
        holder.dateText.setText(receipt.getDate());
        holder.itemsText.setText(receipt.getItems());
        holder.summaryText.setText(receipt.getSummary());
    }

    @Override
    public int getItemCount() {
        return receiptList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView dateText, itemsText, summaryText;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            dateText = itemView.findViewById(R.id.dateText);
            itemsText = itemView.findViewById(R.id.itemsText);
            summaryText = itemView.findViewById(R.id.summaryText);
        }
    }
}
