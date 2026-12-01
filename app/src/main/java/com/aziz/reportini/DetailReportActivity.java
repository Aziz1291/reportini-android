package com.aziz.reportini;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class DetailReportActivity extends AppCompatActivity {

    TextView txtDetailTitle, txtDetailCategory, txtDetailStatus, txtDetailDescription, txtDetailLocation;
    Button btnOpenMap, btnBack;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);

        txtDetailTitle = findViewById(R.id.txtDetailTitle);
        txtDetailCategory = findViewById(R.id.txtDetailCategory);
        txtDetailStatus = findViewById(R.id.txtDetailStatus);
        txtDetailDescription = findViewById(R.id.txtDetailDescription);
        txtDetailLocation = findViewById(R.id.txtDetailLocation);
        btnOpenMap = findViewById(R.id.btnOpenMap);
        btnBack = findViewById(R.id.btnBack);

        Intent intent = getIntent();
        String title = intent.getStringExtra("title");
        String category = intent.getStringExtra("category");
        String description = intent.getStringExtra("description");
        double latitude = intent.getDoubleExtra("latitude", 0.0);
        double longitude = intent.getDoubleExtra("longitude", 0.0);
        String status = intent.getStringExtra("status");

        txtDetailTitle.setText(title);
        txtDetailCategory.setText("Catégorie : " + category);
        txtDetailStatus.setText("Statut : " + status);
        txtDetailDescription.setText("Description : " + description);
        txtDetailLocation.setText("Position GPS : " + latitude + " , " + longitude);

        btnOpenMap.setOnClickListener(v -> {
            Uri mapUri = Uri.parse("geo:" + latitude + "," + longitude + "?q=" + latitude + "," + longitude + "(" + Uri.encode(title) + ")");
            try {
                startActivity(new Intent(Intent.ACTION_VIEW, mapUri));
            } catch (ActivityNotFoundException e) {
                Toast.makeText(this, "Aucune application de carte trouvée", Toast.LENGTH_SHORT).show();
            }
        });

        btnBack.setOnClickListener(v -> finish());
    }
}
