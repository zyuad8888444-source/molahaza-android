package com.mh.molahaza;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity implements NotesAdapter.Listener {

    private NotesStore store;
    private NotesAdapter adapter;
    private List<Note> all = new ArrayList<>();
    private EditText searchInput;
    private TextView emptyView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        store = new NotesStore(this);
        all = store.load();

        RecyclerView rv = findViewById(R.id.recycler);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new NotesAdapter(this);
        rv.setAdapter(adapter);

        searchInput = findViewById(R.id.searchInput);
        emptyView = findViewById(R.id.emptyView);
        FloatingActionButton fab = findViewById(R.id.fab);

        fab.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) { openEditor(null); }
        });

        searchInput.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { applyFilter(); }
            @Override public void afterTextChanged(Editable s) {}
        });

        applyFilter();
    }

    private void applyFilter() {
        String q = searchInput.getText().toString().trim().toLowerCase();
        List<Note> filtered = new ArrayList<>();
        for (Note n : all) {
            String t = n.title == null ? "" : n.title.toLowerCase();
            String b = n.body == null ? "" : n.body.toLowerCase();
            if (q.isEmpty() || t.contains(q) || b.contains(q)) filtered.add(n);
        }
        NotesStore.sort(filtered);
        adapter.setItems(filtered);
        emptyView.setVisibility(filtered.isEmpty() ? View.VISIBLE : View.GONE);
    }

    @Override
    public void onClick(Note note) { openEditor(note); }

    @Override
    public void onLongClick(final Note note) {
        new AlertDialog.Builder(this)
                .setTitle("حذف الملاحظة")
                .setMessage("متأكد إنك عايز تحذف الملاحظة دي؟")
                .setPositiveButton("حذف", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        all.remove(findById(note.id));
                        store.save(all);
                        applyFilter();
                        Toast.makeText(MainActivity.this, "اتحذفت", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("إلغاء", null)
                .show();
    }

    private Note findById(String id) {
        for (Note n : all) if (n.id.equals(id)) return n;
        return null;
    }

    private void openEditor(final Note existing) {
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_edit_note, null, false);
        final EditText titleInput = view.findViewById(R.id.editTitle);
        final EditText bodyInput = view.findViewById(R.id.editBody);
        if (existing != null) {
            titleInput.setText(existing.title);
            bodyInput.setText(existing.body);
        }

        AlertDialog.Builder b = new AlertDialog.Builder(this)
                .setTitle(existing == null ? "ملاحظة جديدة" : "تعديل الملاحظة")
                .setView(view)
                .setPositiveButton("حفظ", null)
                .setNegativeButton("إلغاء", null);
        if (existing != null) {
            b.setNeutralButton("حذف", new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {
                    all.remove(findById(existing.id));
                    store.save(all);
                    applyFilter();
                }
            });
        }
        final AlertDialog dialog = b.create();
        dialog.show();
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String title = titleInput.getText().toString().trim();
                String body = bodyInput.getText().toString().trim();
                if (title.isEmpty() && body.isEmpty()) {
                    Toast.makeText(MainActivity.this, "اكتب حاجة الأول", Toast.LENGTH_SHORT).show();
                    return;
                }
                if (existing == null) {
                    all.add(new Note(title, body));
                } else {
                    Note target = findById(existing.id);
                    if (target != null) {
                        target.title = title;
                        target.body = body;
                        target.updatedAt = System.currentTimeMillis();
                    }
                }
                NotesStore.sort(all);
                store.save(all);
                applyFilter();
                dialog.dismiss();
            }
        });
    }
}
