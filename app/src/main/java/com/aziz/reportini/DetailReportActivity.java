package com.aziz.reportini;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

public class DetailReportActivity extends AppCompatActivity {

    TextView txtDetailTitle, txtDetailCategory, txtDetailStatus, txtDetailDescription, txtDetailLocation;
    Button btnOpenMap, btnDelete, btnBack;

    FirebaseAuth auth;
    FirebaseFirestore db;

    String reportId;
    String title;
    double latitude;
    double longitude;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        txtDetailTitle = findViewById(R.id.txtDetailTitle);
        txtDetailCategory = findViewById(R.id.txtDetailCategory);
        txtDetailStatus = findViewById(R.id.txtDetailStatus);
        txtDetailDescription = findViewById(R.id.txtDetailDescription);
        txtDetailLocation = findViewById(R.id.txtDetailLocation);

        btnOpenMap = findViewById(R.id.btnOpenMap);
        btnDelete = findViewById(R.id.btnDelete);
        btnBack = findViewById(R.id.btnBack);

        Intent intent = getIntent();
        reportId = intent.getStringExtra("id");
        title = intent.getStringExtra("title");
        String category = intent.getStringExtra("category");
        String description = intent.getStringExtra("description");
        latitude = intent.getDoubleExtra("latitude", 0.0);
        longitude = intent.getDoubleExtra("longitude", 0.0);
        String status = intent.getStringExtra("status");
        String userId = intent.getStringExtra("userId");

        txtDetailTitle.setText(title);
        txtDetailCategory.setText("Catégorie : " + category);
        txtDetailStatus.setText("Statut : " + status);
        txtDetailDescription.setText("Description : " + description);
        txtDetailLocation.setText("Position GPS : " + latitude + " , " + longitude);

        if (auth.getCurrentUser() == null || !auth.getCurrentUser().getUid().equals(userId)) {
            btnDelete.setVisibility(View.GONE);
        }

        btnOpenMap.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Uri mapUri = Uri.parse("geo:" + latitude + "," + longitude + "?q=" + latitude + "," + longitude + "(" + Uri.encode(title) + ")");
                Intent mapIntent = new Intent(Intent.ACTION_VIEW, mapUri);
                try {
                    startActivity(mapIntent);
                } catch (ActivityNotFoundException e) {
                    Toast.makeText(DetailReportActivity.this, "Aucune application de carte trouvée", Toast.LENGTH_SHORT).show();
                }
            }
        });

        btnDelete.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (reportId == null) {
                    return;
                }
                db.collection("reports").document(reportId).delete()
                        .addOnSuccessListener(unused -> {
                            Toast.makeText(DetailReportActivity.this, "Signalement supprimé", Toast.LENGTH_SHORT).show();
                            finish();
                        })
                        .addOnFailureListener(e ->
                                Toast.makeText(DetailReportActivity.this, "Erreur : " + e.getMessage(), Toast.LENGTH_SHORT).show()
                        );
            }
        });

        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }
}
