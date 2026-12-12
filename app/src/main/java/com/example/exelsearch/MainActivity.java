
package com.example.exelsearch;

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

        // اتصال ویجت‌ها به فایل XML
        searchInput = findViewById(R.id.searchInput);
        resultText = findViewById(R.id.resultText);
        searchButton = findViewById(R.id.searchButton);

        // وقتی دکمه کلیک شد
        searchButton.setOnClickListener(v -> {
            String query = searchInput.getText().toString();
            
            if (query.isEmpty()) {
                Toast.makeText(this, "لطفاً متن جستجو را وارد کنید", Toast.LENGTH_SHORT).show();
                return;
            }
            
            // شبیه‌سازی جستجو در یک دیتابیس فرضی
            String mockData = "علی - تهران\nرضا - اصفهان\nمریم - شیراز";
            
            if (mockData.contains(query)) {
                resultText.setText("✅ یافت شد: " + query);
                resultText.setTextColor(0xFF008000); // رنگ سبز
            } else {
                resultText.setText("❌ یافت نشد");
                resultText.setTextColor(0xFFFF0000); // رنگ قرمز
            }
        });
    }
}
