package com.example.mad_project;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class ProfileActivity extends AppCompatActivity {

    ImageView backArrow, profileEditArrow, ratingArrow;
    ImageView phoneEdit, emailEdit, genderEdit, dobEdit;

    TextView nameText, phoneText, emailText, genderText, dobText;

    FirebaseFirestore db;
    FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_profile);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Firebase init
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        // UI references
        backArrow = findViewById(R.id.back_arrow);
        profileEditArrow = findViewById(R.id.profile_arrow);
        ratingArrow = findViewById(R.id.rating_arrow);
        phoneEdit = findViewById(R.id.phone_edit_arrow);
        emailEdit = findViewById(R.id.email_edit_arrow);
        genderEdit = findViewById(R.id.gender_edit_arrow);
        dobEdit = findViewById(R.id.dob_edit_arrow);

        nameText = findViewById(R.id.nameText);
        phoneText = findViewById(R.id.phoneText);
        emailText = findViewById(R.id.emailText);
        genderText = findViewById(R.id.genderText);
        dobText = findViewById(R.id.dobText);

        // Fetch and display user profile data
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser != null) {
            String uid = currentUser.getUid();

            db.collection("Users").document(uid).get()
                    .addOnSuccessListener(documentSnapshot -> {
                        if (documentSnapshot.exists()) {
                            updateUI(documentSnapshot);
                        } else {
                            saveDefaultUserToFirestore(currentUser);
                        }
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(this, "Failed to load data: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    });
        } else {
            Toast.makeText(this, "User not logged in", Toast.LENGTH_SHORT).show();
        }

        // Back to dashboard
        backArrow.setOnClickListener(view -> {
            startActivity(new Intent(ProfileActivity.this, DashboardActivity.class));
            finish();
        });

        // Edit placeholders
        profileEditArrow.setOnClickListener(view -> Toast.makeText(this, "Edit Profile clicked", Toast.LENGTH_SHORT).show());
        ratingArrow.setOnClickListener(view -> Toast.makeText(this, "Rating clicked", Toast.LENGTH_SHORT).show());
        phoneEdit.setOnClickListener(view -> Toast.makeText(this, "Edit Phone Number", Toast.LENGTH_SHORT).show());
        emailEdit.setOnClickListener(view -> Toast.makeText(this, "Edit Email", Toast.LENGTH_SHORT).show());
        genderEdit.setOnClickListener(view -> Toast.makeText(this, "Edit Gender", Toast.LENGTH_SHORT).show());
        dobEdit.setOnClickListener(view -> Toast.makeText(this, "Edit Date of Birth", Toast.LENGTH_SHORT).show());
    }

    private void updateUI(DocumentSnapshot doc) {
        nameText.setText(getSafeString(doc.getString("fullName")));
        phoneText.setText(getSafeString(doc.getString("phone")));
        emailText.setText(getSafeString(doc.getString("email")));
        genderText.setText(getSafeString(doc.getString("gender")));
        dobText.setText(getSafeString(doc.getString("dob")));
    }

    private String getSafeString(String value) {
        return value != null && !value.isEmpty() ? value : "N/A";
    }

    private void saveDefaultUserToFirestore(FirebaseUser user) {
        String uid = user.getUid();

        // You can replace these defaults with actual user input later
        Map<String, Object> userData = new HashMap<>();
        userData.put("fullName", user.getDisplayName() != null ? user.getDisplayName() : "Unknown");
        userData.put("email", user.getEmail());
        userData.put("phone", user.getPhoneNumber() != null ? user.getPhoneNumber() : "1234567890"); // default fallback
        userData.put("gender", ""); // Default empty, user can update later
        userData.put("dob", "");    // Default empty, user can update later

        db.collection("Users").document(uid)
                .set(userData)
                .addOnSuccessListener(unused -> {
                    Toast.makeText(this, "Profile created. Please refresh.", Toast.LENGTH_SHORT).show();
                    Log.d("Profile", "User document created");
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Error creating profile: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    Log.e("Profile", "Error writing user", e);
                });
    }
}
