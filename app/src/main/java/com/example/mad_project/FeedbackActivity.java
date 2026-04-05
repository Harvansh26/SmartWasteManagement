package com.example.mad_project;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class FeedbackActivity extends AppCompatActivity {

    private static final int PICK_IMAGE_REQUEST = 1;
    private static final String TAG = "FeedbackActivity";

    private EditText editTitle, editComment;
    private ImageButton uploadImageBtn;
    private Uri selectedImageUri = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_feedback);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Initialize views
        editTitle = findViewById(R.id.editTitle);
        editComment = findViewById(R.id.editComment);
        uploadImageBtn = findViewById(R.id.upload_image_container);
        Button submitBtn = findViewById(R.id.submitButton);
        ImageView backArrow = findViewById(R.id.back_arrow);

        // Back arrow click
        backArrow.setOnClickListener(v -> {
            startActivity(new Intent(FeedbackActivity.this, DashboardActivity.class));
            finish();
        });

        // Image picker
        uploadImageBtn.setOnClickListener(v -> openImagePicker());

        // Submit click
        submitBtn.setOnClickListener(v -> submitFeedback());
    }

    private void openImagePicker() {
        Intent intent = new Intent(Intent.ACTION_PICK);
        intent.setType("image/*");
        startActivityForResult(intent, PICK_IMAGE_REQUEST);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK && data != null && data.getData() != null) {
            selectedImageUri = data.getData();
            uploadImageBtn.setImageURI(selectedImageUri); // Show preview
        }
    }

    private void submitFeedback() {
        String title = editTitle.getText().toString().trim();
        String comment = editComment.getText().toString().trim();

        if (TextUtils.isEmpty(title)) {
            editTitle.setError("Title is required");
            return;
        }

        if (TextUtils.isEmpty(comment)) {
            editComment.setError("Comment is required");
            return;
        }

        Toast.makeText(this, "Submitting feedback...", Toast.LENGTH_SHORT).show();
        FirebaseFirestore db = FirebaseFirestore.getInstance();

        if (selectedImageUri != null) {
            String imageName = "feedback_images/" + UUID.randomUUID().toString() + ".jpg";
            StorageReference storageRef = FirebaseStorage.getInstance().getReference().child(imageName);

            storageRef.putFile(selectedImageUri)
                    .continueWithTask(task -> {
                        if (!task.isSuccessful()) {
                            throw task.getException();
                        }
                        return storageRef.getDownloadUrl();
                    })
                    .addOnSuccessListener(uri -> {
                        Log.d(TAG, "Image uploaded: " + uri.toString());
                        saveFeedbackToFirestore(db, title, comment, uri.toString());
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(this, "Image upload failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
                        Log.e(TAG, "Image upload error", e);
                    });
        } else {
            saveFeedbackToFirestore(db, title, comment, null);
        }
    }

    private void saveFeedbackToFirestore(FirebaseFirestore db, String title, String comment, String imageUrl) {
        Map<String, Object> feedback = new HashMap<>();
        feedback.put("title", title);
        feedback.put("comment", comment);
        feedback.put("timestamp", System.currentTimeMillis());

        String userId = FirebaseAuth.getInstance().getCurrentUser() != null
                ? FirebaseAuth.getInstance().getCurrentUser().getUid()
                : "anonymous";

        feedback.put("userId", userId);

        if (imageUrl != null) {
            feedback.put("imageUrl", imageUrl);
        }

        db.collection("feedbacks")
                .add(feedback)
                .addOnSuccessListener(documentReference -> {
                    Toast.makeText(this, "Feedback submitted!", Toast.LENGTH_SHORT).show();
                    resetForm();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Submission failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    Log.e(TAG, "Feedback submission error", e);
                });
    }

    private void resetForm() {
        editTitle.setText("");
        editComment.setText("");
        uploadImageBtn.setImageResource(R.drawable.icons8_upload_50); // default icon
        selectedImageUri = null;
    }
}
