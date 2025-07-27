package srinivasa.disha.alphawaves.data;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

@Dao
public interface ReceiptDao {
    @Insert
    void insert(ReceiptEntity receipt);

    @Query("SELECT * FROM receipts")
    List<ReceiptEntity> getAllReceipts();
}