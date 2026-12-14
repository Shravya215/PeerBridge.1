package com.peerbridge.app.ui;

import android.os.Bundle;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.MaterialAutoCompleteTextView;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.peerbridge.app.R;
import com.peerbridge.app.data.DatabaseHelper;
import com.peerbridge.app.data.SessionManager;
import com.peerbridge.app.model.Resource;
import com.peerbridge.app.util.Ui;

public class AddResourceActivity extends AppCompatActivity {

    private static final String[] SUBJECTS = {"Data Structures", "DBMS", "Operating Systems", "Java",
            "Mathematics", "Web Development", "Mobile App Dev", "Computer Networks", "Other"};

    private TextInputLayout tilTitle, tilSubject, tilType;
    private TextInputEditText etTitle, etDescription, etLink;
    private MaterialAutoCompleteTextView actSubject, actType;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_resource);
        Ui.setupToolbar(this, "Share a Resource");

        tilTitle = findViewById(R.id.tilTitle);
        tilSubject = findViewById(R.id.tilSubject);
        tilType = findViewById(R.id.tilType);
        etTitle = findViewById(R.id.etTitle);
        etDescription = findViewById(R.id.etDescription);
        etLink = findViewById(R.id.etLink);
        actSubject = findViewById(R.id.actSubject);
        actType = findViewById(R.id.actType);

        actSubject.setSimpleItems(SUBJECTS);
        actType.setSimpleItems(Resource.TYPES);

        findViewById(R.id.btnShare).setOnClickListener(v -> save());
    }

    private void save() {
        String title = str(etTitle);
        String subject = actSubject.getText().toString().trim();
        String type = actType.getText().toString().trim();
        tilTitle.setError(title.isEmpty() ? "Enter a title" : null);
        tilSubject.setError(subject.isEmpty() ? "Choose a subject" : null);
        tilType.setError(type.isEmpty() ? "Choose a type" : null);
        if (title.isEmpty() || subject.isEmpty() || type.isEmpty()) return;

        Resource r = new Resource();
        r.title = title;
        r.subject = subject;
        r.type = type;
        r.description = str(etDescription);
        r.link = str(etLink);
        r.sharedBy = new SessionManager(this).getUser();
        DatabaseHelper.getInstance(this).addResource(r);

        Toast.makeText(this, "Resource shared with your peers!", Toast.LENGTH_SHORT).show();
        finish();
    }

    private static String str(TextInputEditText et) {
        return et.getText() == null ? "" : et.getText().toString().trim();
    }
}
