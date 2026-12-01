package com.aziz.reportini;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    Button btnNewReport, btnLogout;
    ListView listReports;
    FirebaseAuth auth;
    FirebaseFirestore db;

    ArrayList<Report> reportList = new ArrayList<>();
    ArrayList<String> displayList = new ArrayList<>();
    ArrayAdapter<String> adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        auth = FirebaseAuth.getInstance();
        if (auth.getCurrentUser() == null) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        db = FirebaseFirestore.getInstance();

        btnNewReport = findViewById(R.id.btnNewReport);
        btnLogout = findViewById(R.id.btnLogout);
        listReports = findViewById(R.id.listReports);

        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, displayList);
        listReports.setAdapter(adapter);

        btnNewReport.setOnClickListener(v -> startActivity(new Intent(this, AddReportActivity.class)));

        btnLogout.setOnClickListener(v -> {
            auth.signOut();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });

        listReports.setOnItemClickListener((parent, view, position, id) -> {
            Report r = reportList.get(position);
            Intent intent = new Intent(this, DetailReportActivity.class);
            intent.putExtra("title", r.title);
            intent.putExtra("category", r.category);
            intent.putExtra("description", r.description);
            intent.putExtra("latitude", r.latitude);
            intent.putExtra("longitude", r.longitude);
            intent.putExtra("status", r.status);
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (auth.getCurrentUser() != null) {
            loadReports();
        }
    }

    private void loadReports() {
        db.collection("reports").get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    reportList.clear();
                    displayList.clear();
                    for (DocumentSnapshot doc : queryDocumentSnapshots) {
                        Report r = doc.toObject(Report.class);
                        if (r != null) {
                            reportList.add(r);
                            displayList.add(r.title + " (" + r.category + ") - " + r.status);
                        }
                    }
                    adapter.notifyDataSetChanged();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Erreur chargement : " + e.getMessage(), Toast.LENGTH_SHORT).show()
                );
    }
}
