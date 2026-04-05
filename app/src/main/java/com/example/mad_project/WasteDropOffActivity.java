package com.example.mad_project;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.Timestamp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class WasteDropOffActivity extends AppCompatActivity {

    Button proceedButton;
    EditText addressInput;
    FirebaseFirestore db;
    FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_waste_drop_off);

        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        proceedButton = findViewById(R.id.proceedButton);
        addressInput = findViewById(R.id.addressInput);

        proceedButton.setOnClickListener(v -> {
            saveDropOffData();
        });
    }

    private void saveDropOffData() {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser != null) {
            String uid = currentUser.getUid();
            String wasteType = getIntent().getStringExtra("wasteType");

            String address = addressInput.getText().toString().trim();
            if (address.isEmpty()) {
                address = "Not provided";
            }

            Map<String, Object> dropOffData = new HashMap<>();
            dropOffData.put("uid", uid);
            dropOffData.put("wasteType", wasteType);
            dropOffData.put("timestamp", Timestamp.now());
            dropOffData.put("location", address);

            db.collection("waste_dropoffs")
                    .add(dropOffData)
                    .addOnSuccessListener(documentReference -> {
                        Toast.makeText(this, "Drop-off logged", Toast.LENGTH_SHORT).show();
                        Intent intent = new Intent(WasteDropOffActivity.this, PaymentActivity.class);
                        startActivity(intent);
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    });

        } else {
            Toast.makeText(this, "User not logged in", Toast.LENGTH_SHORT).show();
        }
    }
}
