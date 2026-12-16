package com.example.studentcounter;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;
import com.google.firebase.firestore.Transaction;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class MainActivity extends AppCompatActivity {
    private EditText etStudentName, etSection;
    private Button btnSaveStudent, btnViewStudents;
    private ProgressBar progressBar;
    private TextView tvStatus;
    private FirebaseFirestore db;

    private static final String STUDENTS = "students";
    private static final String COUNTERS = "counters";
    private static final String COUNTER_DOC = "students_counter";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        db = FirebaseFirestore.getInstance();
        etStudentName = findViewById(R.id.etStudentName);
        etSection = findViewById(R.id.etSection);
        btnSaveStudent = findViewById(R.id.btnSaveStudent);
        btnViewStudents = findViewById(R.id.btnViewStudents);
        progressBar = findViewById(R.id.progressBar);
        tvStatus = findViewById(R.id.tvStatus);

        btnSaveStudent.setOnClickListener(v -> saveStudent());
        btnViewStudents.setOnClickListener(v ->
                startActivity(new Intent(this, StudentsActivity.class)));
    }

    private void saveStudent() {
        String name = etStudentName.getText().toString().trim();
        String section = etSection.getText().toString().trim();

        if (TextUtils.isEmpty(name)) {
            etStudentName.setError("Enter student name");
            etStudentName.requestFocus();
            return;
        }
        if (TextUtils.isEmpty(section)) {
            etSection.setError("Enter section");
            etSection.requestFocus();
            return;
        }

        setLoading(true);
        tvStatus.setText("Saving to Firebase…");

        DocumentReference counterRef = db.collection(COUNTERS).document(COUNTER_DOC);

        db.runTransaction((Transaction.Function<String>) transaction -> {
            // Firestore transactions require reads before writes.
            DocumentSnapshot counterSnapshot = transaction.get(counterRef);
            long lastId = 0L;
            if (counterSnapshot.exists()) {
                Long value = counterSnapshot.getLong("lastId");
                if (value != null) lastId = value;
            }

            long nextId = lastId + 1L;
            String studentId = String.format(Locale.US, "Student-%02d", nextId);
            DocumentReference studentRef = db.collection(STUDENTS).document(studentId);

            Map<String, Object> student = new HashMap<>();
            student.put("name", name);
            student.put("section", section);

            Map<String, Object> counter = new HashMap<>();
            counter.put("lastId", nextId);

            // Student and counter update succeed together, or neither is committed.
            transaction.set(studentRef, student);
            transaction.set(counterRef, counter, SetOptions.merge());
            return studentId;
        }).addOnSuccessListener(studentId -> {
            setLoading(false);
            etStudentName.setText("");
            etSection.setText("");
            tvStatus.setText(studentId + " saved successfully.");
            Toast.makeText(this, studentId + " saved successfully",
                    Toast.LENGTH_LONG).show();
        }).addOnFailureListener(error -> {
            setLoading(false);
            tvStatus.setText("Could not save. Please try again.");
            Toast.makeText(this, "Firebase error: " + error.getLocalizedMessage(),
                    Toast.LENGTH_LONG).show();
        });
    }

    private void setLoading(boolean loading) {
        progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
        btnSaveStudent.setEnabled(!loading);
        btnViewStudents.setEnabled(!loading);
    }
}
