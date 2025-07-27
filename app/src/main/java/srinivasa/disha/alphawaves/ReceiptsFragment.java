package srinivasa.disha.alphawaves;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import srinivasa.disha.alphawaves.data.ReceiptDatabase;
import srinivasa.disha.alphawaves.data.ReceiptEntity;

public class ReceiptsFragment extends Fragment {

    private RecyclerView recyclerView;
    private ReceiptAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_receipts, container, false);

        recyclerView = view.findViewById(R.id.receiptsRecyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));

        loadReceipts();

        return view;
    }

    private void loadReceipts() {
        new Thread(() -> {
            List<ReceiptEntity> receipts = ReceiptDatabase
                    .getInstance(requireContext().getApplicationContext())
                    .receiptDao()
                    .getAllReceipts();

            requireActivity().runOnUiThread(() -> {
                adapter = new ReceiptAdapter(receipts);
                recyclerView.setAdapter(adapter);
            });
        }).start();
    }
}
