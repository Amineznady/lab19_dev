package com.example.roommvvmdemo.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.roommvvmdemo.R;
import com.example.roommvvmdemo.data.local.Note;
import com.example.roommvvmdemo.viewmodel.NoteViewModel;
import com.google.android.material.button.MaterialButton;

public class MainActivity extends AppCompatActivity {

    private NoteViewModel noteViewModel;
    private NoteAdapter adapter;

    private EditText etTitle;
    private EditText etDescription;
    private MaterialButton btnAdd;
    private MaterialButton btnDeleteAll;
    private TextView tvCounter;
    private TextView tvEmpty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        initViews();
        setupRecyclerView();
        setupViewModel();
        setupActions();
    }

    private void initViews() {
        etTitle = findViewById(R.id.etTitle);
        etDescription = findViewById(R.id.etDescription);
        btnAdd = findViewById(R.id.btnAdd);
        btnDeleteAll = findViewById(R.id.btnDeleteAll);
        tvCounter = findViewById(R.id.tvCounter);
        tvEmpty = findViewById(R.id.tvEmpty);
    }

    private void setupRecyclerView() {
        RecyclerView recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setHasFixedSize(true);

        adapter = new NoteAdapter();
        recyclerView.setAdapter(adapter);
    }

    private void setupViewModel() {
        noteViewModel = new ViewModelProvider(this).get(NoteViewModel.class);
        noteViewModel.getAllNotes().observe(this, notes -> {
            adapter.submitNotes(notes);
            int total = notes == null ? 0 : notes.size();
            refreshEmptyState(total);
        });
    }

    private void setupActions() {
        btnAdd.setOnClickListener(view -> addNewNote());

        btnDeleteAll.setOnClickListener(view -> {
            noteViewModel.deleteAllNotes();
            Toast.makeText(this, "Liste nettoyée avec succès", Toast.LENGTH_SHORT).show();
        });

        adapter.setOnItemClickListener(note ->
                Toast.makeText(this, note.getTitle(), Toast.LENGTH_SHORT).show()
        );

        adapter.setOnItemLongClickListener(note -> {
            noteViewModel.delete(note);
            Toast.makeText(this, "Note supprimée", Toast.LENGTH_SHORT).show();
        });
    }

    private void addNewNote() {
        String title = etTitle.getText().toString().trim();
        String description = etDescription.getText().toString().trim();

        if (title.isEmpty()) {
            etTitle.setError("Titre obligatoire");
            etTitle.requestFocus();
            return;
        }

        if (description.isEmpty()) {
            etDescription.setError("Description obligatoire");
            etDescription.requestFocus();
            return;
        }

        Note note = new Note(title, description);
        noteViewModel.insert(note);
        clearForm();

        Toast.makeText(this, "Nouvelle note enregistrée", Toast.LENGTH_SHORT).show();
    }

    private void clearForm() {
        etTitle.setText("");
        etDescription.setText("");
        etTitle.clearFocus();
        etDescription.clearFocus();
    }

    private void refreshEmptyState(int totalNotes) {
        tvCounter.setText(totalNotes + (totalNotes > 1 ? " notes enregistrées" : " note enregistrée"));
        tvEmpty.setVisibility(totalNotes == 0 ? View.VISIBLE : View.GONE);
    }
}
