package srinivasa.disha.alphawaves.data;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.TypeConverters;

@Database(entities = {ReceiptEntity.class}, version = 1)
@TypeConverters(ItemListConverter.class) // if needed
public abstract class ReceiptDatabase extends RoomDatabase {
    public abstract ReceiptDao receiptDao();

    private static ReceiptDatabase instance;

    public static synchronized ReceiptDatabase getInstance(Context context) {
        if (instance == null) {
            instance = Room.databaseBuilder(context.getApplicationContext(),
                            ReceiptDatabase.class, "receipt_database")
                    .fallbackToDestructiveMigration(true)
                    .build();
        }
        return instance;
    }
}
