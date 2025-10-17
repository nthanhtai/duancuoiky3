package com.example.duancuoiky3;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import java.util.concurrent.Executors;

public class FavoritesActivity extends AppCompatActivity {
    @Override protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_favorites);

        ListView lv = findViewById(R.id.listFav);
        Executors.newSingleThreadExecutor().execute(() -> {
            var data = new FavoritesStore(this).listAll();
            runOnUiThread(() -> lv.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, data)));
        });
    }
}
