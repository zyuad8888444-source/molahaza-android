package com.mh.molahaza;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class NotesAdapter extends RecyclerView.Adapter<NotesAdapter.VH> {
    public interface Listener {
        void onClick(Note note);
        void onLongClick(Note note);
    }

    private final List<Note> items = new ArrayList<>();
    private final Listener listener;
    private final SimpleDateFormat fmt = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault());

    public NotesAdapter(Listener listener) {
        this.listener = listener;
    }

    public void setItems(List<Note> notes) {
        items.clear();
        items.addAll(notes);
        notifyDataSetChanged();
    }

    public Note get(int pos) { return items.get(pos); }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_note, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        final Note n = items.get(position);
        String title = n.title == null ? "" : n.title.trim();
        String body = n.body == null ? "" : n.body.trim();
        if (title.isEmpty()) title = body.isEmpty() ? "(ملاحظة فارغة)" : firstLine(body);
        h.title.setText(title);
        h.body.setText(body.isEmpty() ? "بدون محتوى" : preview(body));
        h.date.setText(fmt.format(new Date(n.updatedAt)));
        h.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) { listener.onClick(n); }
        });
        h.itemView.setOnLongClickListener(new View.OnLongClickListener() {
            @Override
            public boolean onLongClick(View v) { listener.onLongClick(n); return true; }
        });
    }

    @Override
    public int getItemCount() { return items.size(); }

    private static String firstLine(String s) {
        int i = s.indexOf('\n');
        return i >= 0 ? s.substring(0, i) : s;
    }

    private static String preview(String s) {
        String one = s.replace('\n', ' ').trim();
        return one.length() > 120 ? one.substring(0, 120) + "..." : one;
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView title, body, date;
        VH(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.noteTitle);
            body = itemView.findViewById(R.id.noteBody);
            date = itemView.findViewById(R.id.noteDate);
        }
    }
}
