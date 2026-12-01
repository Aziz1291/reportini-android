package com.aziz.reportini;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

public class AddReportActivity extends AppCompatActivity {

    EditText editTitle, editDescription;
    Spinner spinnerCategory;
    Button btnGetLocation, btnSubmit;
    TextView txtLocation;

    FirebaseAuth auth;
    FirebaseFirestore db;
    FusedLocationProviderClient fusedLocationClient;

    double latitude = 0.0;
    double longitude = 0.0;
    boolean hasLocation = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add);

        auth = FirebaseAuth.getInstance();
        if (auth.getCurrentUser() == null) {
            startActivity(new Intent(AddReportActivity.this, LoginActivity.class));
            finish();
            return;
        }

        db = FirebaseFirestore.getInstance();
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        editTitle = findViewById(R.id.editTitle);
        spinnerCategory = findViewById(R.id.spinnerCategory);
        editDescription = findViewById(R.id.editDescription);
        btnGetLocation = findViewById(R.id.btnGetLocation);
        txtLocation = findViewById(R.id.txtLocation);
        btnSubmit = findViewById(R.id.btnSubmit);

        String[] categories = {"Déchets", "Voirie", "Éclairage", "Équipement", "Autre"};
        ArrayAdapter<String> catAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, categories);
        catAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategory.setAdapter(catAdapter);

        btnGetLocation.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                getLocation();
            }
        });

        btnSubmit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String title = editTitle.getText().toString().trim();
                String category = spinnerCategory.getSelectedItem().toString();
                String description = editDescription.getText().toString().trim();

                if (title.isEmpty() || description.isEmpty()) {
                    Toast.makeText(AddReportActivity.this, "Veuillez remplir le titre et la description", Toast.LENGTH_SHORT).show();
                    return;
                }

                if (!hasLocation) {
                    Toast.makeText(AddReportActivity.this, "Veuillez récupérer votre position GPS", Toast.LENGTH_SHORT).show();
                    return;
                }

                String userId = auth.getCurrentUser().getUid();
                Report report = new Report(title, category, description, latitude, longitude, "En attente", userId);

                btnSubmit.setEnabled(false);
                db.collection("reports").add(report)
                        .addOnSuccessListener(documentReference -> {
                            Toast.makeText(AddReportActivity.this, "Signalement envoyé", Toast.LENGTH_SHORT).show();
                            finish();
                        })
                        .addOnFailureListener(e -> {
                            btnSubmit.setEnabled(true);
                            Toast.makeText(AddReportActivity.this, "Erreur : " + e.getMessage(), Toast.LENGTH_SHORT).show();
                        });
            }
        });
    }

    private void getLocation() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED
                && ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
            }, 100);
            return;
        }

        fusedLocationClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
                .addOnSuccessListener(location -> {
                    if (location != null) {
                        latitude = location.getLatitude();
                        longitude = location.getLongitude();
                        hasLocation = true;
                        txtLocation.setText("Lat : " + latitude + " , Lng : " + longitude);
                    } else {
                        fusedLocationClient.getLastLocation()
                                .addOnSuccessListener(lastLocation -> {
                                    if (lastLocation != null) {
                                        latitude = lastLocation.getLatitude();
                                        longitude = lastLocation.getLongitude();
                                        hasLocation = true;
                                        txtLocation.setText("Lat : " + latitude + " , Lng : " + longitude);
                                    } else {
                                        Toast.makeText(AddReportActivity.this, "Activez le GPS et réessayez", Toast.LENGTH_SHORT).show();
                                    }
                                });
                    }
                })
                .addOnFailureListener(e ->
                        Toast.makeText(AddReportActivity.this, "Erreur GPS : " + e.getMessage(), Toast.LENGTH_SHORT).show()
                );
    }

    public static boolean hasGrantedPermission(int[] grantResults) {
        if (grantResults == null) {
            return false;
        }
        for (int result : grantResults) {
            if (result == PackageManager.PERMISSION_GRANTED) {
                return true;
            }
        }
        return false;
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == 100 && hasGrantedPermission(grantResults)) {
            getLocation();
        } else {
            Toast.makeText(this, "Permission de localisation refusée", Toast.LENGTH_SHORT).show();
        }
    }
}
