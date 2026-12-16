package com.example.studentcounter;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

public class StudentsActivity extends AppCompatActivity {
    private LinearLayout recordsContainer;
    private ProgressBar progressBar;
    private TextView tvEmpty;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_students);

        db = FirebaseFirestore.getInstance();
        recordsContainer = findViewById(R.id.recordsContainer);
        progressBar = findViewById(R.id.progressBarStudents);
        tvEmpty = findViewById(R.id.tvEmpty);

        Button btnRefresh = findViewById(R.id.btnRefresh);
        Button btnBack = findViewById(R.id.btnBack);
        btnRefresh.setOnClickListener(v -> loadStudents());
        btnBack.setOnClickListener(v -> finish());
        loadStudents();
    }

    private void loadStudents() {
        progressBar.setVisibility(View.VISIBLE);
        tvEmpty.setVisibility(View.GONE);
        recordsContainer.removeAllViews();

        db.collection("students")
                .orderBy("name", Query.Direction.ASCENDING)
                .get()
                .addOnSuccessListener(snapshot -> {
                    progressBar.setVisibility(View.GONE);
                    if (snapshot.isEmpty()) {
                        tvEmpty.setText("No students found yet.\\nAdd your first student.");
                        tvEmpty.setVisibility(View.VISIBLE);
                        return;
                    }
                    for (DocumentSnapshot doc : snapshot.getDocuments()) {
                        addStudentCard(doc.getId(), doc.getString("name"),
                                doc.getString("section"));
                    }
                })
                .addOnFailureListener(error -> {
                    progressBar.setVisibility(View.GONE);
                    tvEmpty.setText("Unable to load records. Check your connection and refresh.");
                    tvEmpty.setVisibility(View.VISIBLE);
                    Toast.makeText(this, "Read failed: " + error.getLocalizedMessage(),
                            Toast.LENGTH_LONG).show();
                });
    }

    private void addStudentCard(String id, String name, String section) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        int pad = dp(16);
        card.setPadding(pad, dp(14), pad, dp(14));
        card.setBackgroundResource(R.drawable.bg_student_card);

        TextView tvId = new TextView(this);
        tvId.setText(id);
        tvId.setTextColor(getColor(R.color.pastel_purple_dark));
        tvId.setTextSize(13);
        tvId.setTypeface(null, android.graphics.Typeface.BOLD);

        TextView tvName = new TextView(this);
        tvName.setText(name == null ? "Name unavailable" : name);
        tvName.setTextColor(getColor(R.color.text_primary));
        tvName.setTextSize(18);
        tvName.setTypeface(null, android.graphics.Typeface.BOLD);
        tvName.setPadding(0, dp(5), 0, dp(3));

        TextView tvSection = new TextView(this);
        tvSection.setText("Section: " + (section == null ? "Not available" : section));
        tvSection.setTextColor(getColor(R.color.text_secondary));
        tvSection.setTextSize(14);

        card.addView(tvId);
        card.addView(tvName);
        card.addView(tvSection);

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        params.bottomMargin = dp(12);
        recordsContainer.addView(card, params);
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }
}
