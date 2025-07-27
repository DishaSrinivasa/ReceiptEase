package srinivasa.disha.alphawaves.data;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "receipts")
public class ReceiptEntity {
    @PrimaryKey(autoGenerate = true)
    public int id;

    public String date;
    public String items;
    public String summary;

    public ReceiptEntity(String date, String items, String summary) {
        this.date = date;
        this.items = items;
        this.summary = summary;
    }

    public String getDate() { return date; }
    public String getItems() { return items; }
    public String getSummary() { return summary; }
}

