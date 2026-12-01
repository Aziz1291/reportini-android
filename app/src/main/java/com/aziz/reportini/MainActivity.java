package com.aziz.reportini;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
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
            startActivity(new Intent(MainActivity.this, LoginActivity.class));
            finish();
            return;
        }

        db = FirebaseFirestore.getInstance();

        btnNewReport = findViewById(R.id.btnNewReport);
        btnLogout = findViewById(R.id.btnLogout);
        listReports = findViewById(R.id.listReports);

        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, displayList);
        listReports.setAdapter(adapter);

        btnNewReport.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(MainActivity.this, AddReportActivity.class));
            }
        });

        btnLogout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                auth.signOut();
                startActivity(new Intent(MainActivity.this, LoginActivity.class));
                finish();
            }
        });

        listReports.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                Report r = reportList.get(position);
                Intent intent = new Intent(MainActivity.this, DetailReportActivity.class);
                intent.putExtra("id", r.getId());
                intent.putExtra("title", r.getTitle());
                intent.putExtra("category", r.getCategory());
                intent.putExtra("description", r.getDescription());
                intent.putExtra("latitude", r.getLatitude());
                intent.putExtra("longitude", r.getLongitude());
                intent.putExtra("status", r.getStatus());
                intent.putExtra("userId", r.getUserId());
                startActivity(intent);
            }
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
                            r.setId(doc.getId());
                            reportList.add(r);
                            displayList.add(r.getTitle() + " (" + r.getCategory() + ") - " + r.getStatus());
                        }
                    }
                    adapter.notifyDataSetChanged();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(MainActivity.this, "Erreur chargement : " + e.getMessage(), Toast.LENGTH_SHORT).show()
                );
    }
}
