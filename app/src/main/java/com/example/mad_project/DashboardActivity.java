package com.example.mad_project;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class DashboardActivity extends AppCompatActivity {

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    private DrawerLayout drawerLayout;
    private LinearLayout rightDrawer;
    private String selectedWasteType = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        // Initialize Firebase
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        drawerLayout = findViewById(R.id.drawerLayout);
        rightDrawer = findViewById(R.id.rightDrawer);

        RecyclerView drawerRecyclerView = findViewById(R.id.drawerRecyclerView);
        drawerRecyclerView.setLayoutManager(new LinearLayoutManager(this));

        List<String> drawerItems = new ArrayList<>();
        drawerItems.add("Profile");
        drawerItems.add("History");
        drawerItems.add("Feedback");
        drawerItems.add("Logout");

        DrawerAdapter adapter = new DrawerAdapter(drawerItems, new DrawerAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(String item) {
                switch (item) {
                    case "Profile":
                        startActivity(new Intent(DashboardActivity.this, ProfileActivity.class));
                        break;
                    case "History":
                        startActivity(new Intent(DashboardActivity.this, HistoryActivity.class));
                        break;
                    case "Feedback":
                        startActivity(new Intent(DashboardActivity.this, FeedbackActivity.class));
                        break;
                    case "Logout":
                        Toast.makeText(DashboardActivity.this, "Logged out", Toast.LENGTH_SHORT).show();
                        Intent intent = new Intent(DashboardActivity.this, MainActivity.class);
                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(intent);
                        finish();
                        break;
                }
                drawerLayout.closeDrawer(rightDrawer);
            }
        });

        drawerRecyclerView.setAdapter(adapter);

        ImageButton menuButton = findViewById(R.id.menuButton);
        menuButton.setOnClickListener(view -> {
            if (drawerLayout.isDrawerOpen(rightDrawer)) {
                drawerLayout.closeDrawer(rightDrawer);
            } else {
                drawerLayout.openDrawer(rightDrawer);
            }
        });

        // Waste buttons
        Button btnPlastic = findViewById(R.id.btnplastic);
        Button btnFoam = findViewById(R.id.btnfoam);
        Button btnGlass = findViewById(R.id.btnglass);
        Button btnRags = findViewById(R.id.btnrags);
        Button btnMetals = findViewById(R.id.btnmetals);
        Button btnPaper = findViewById(R.id.btnpapper);
        Button btnOrganic = findViewById(R.id.btnorganic);
        Button btnContinue = findViewById(R.id.getStartedButton);

        View.OnClickListener wasteTypeClickListener = v -> {
            Button clicked = (Button) v;
            selectedWasteType = clicked.getText().toString();
            Toast.makeText(DashboardActivity.this, selectedWasteType + " selected", Toast.LENGTH_SHORT).show();
        };

        btnPlastic.setOnClickListener(wasteTypeClickListener);
        btnFoam.setOnClickListener(wasteTypeClickListener);
        btnGlass.setOnClickListener(wasteTypeClickListener);
        btnRags.setOnClickListener(wasteTypeClickListener);
        btnMetals.setOnClickListener(wasteTypeClickListener);
        btnPaper.setOnClickListener(wasteTypeClickListener);
        btnOrganic.setOnClickListener(wasteTypeClickListener);

        btnContinue.setOnClickListener(v -> {
            if (selectedWasteType.isEmpty()) {
                Toast.makeText(DashboardActivity.this, "Please select a waste type", Toast.LENGTH_SHORT).show();
            } else {
                FirebaseUser currentUser = mAuth.getCurrentUser();
                if (currentUser != null) {
                    String uid = currentUser.getUid();

                    // Prepare data
                    HashMap<String, Object> data = new HashMap<>();
                    data.put("selectedWasteType", selectedWasteType);

                    // FIX: Write to "Users" collection (with capital U to match rules)
                    db.collection("Users").document(uid)
                            .set(data, SetOptions.merge())
                            .addOnSuccessListener(aVoid -> {
                                Toast.makeText(DashboardActivity.this, "Waste type saved successfully", Toast.LENGTH_SHORT).show();
                                Intent intent = new Intent(DashboardActivity.this, WasteDropOffActivity.class);
                                intent.putExtra("wasteType", selectedWasteType);
                                startActivity(intent);
                            })
                            .addOnFailureListener(e -> {
                                Toast.makeText(DashboardActivity.this, "Permission error: Please try again later.", Toast.LENGTH_LONG).show();
                            });
                } else {
                    Toast.makeText(DashboardActivity.this, "User not logged in", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }
}
