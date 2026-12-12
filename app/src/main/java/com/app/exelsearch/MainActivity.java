package com.app.exelsearch;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private EditText searchInput;
    private TextView resultText;
    private Button searchButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        searchInput = findViewById(R.id.searchInput);
        resultText = findViewById(R.id.resultText);
        searchButton = findViewById(R.id.searchButton);

        searchButton.setOnClickListener(v -> {
            String query = searchInput.getText().toString();
            if (query.isEmpty()) {
                Toast.makeText(MainActivity.this, "متن جستجو خالی است", Toast.LENGTH_SHORT).show();
                return;
            }
            
            // شبیه‌سازی نتیجه جستجو
            if (query.length() > 3) {
                resultText.setText("✅ نتیجه: داده‌های مربوط به '" + query + "' یافت شد.");
            } else {
                resultText.setText("❌ نتیجه: موردی یافت نشد.");
            }
        });
    }
}
