package com.example.roommvvmdemo.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.RecyclerView;

import com.example.roommvvmdemo.R;
import com.example.roommvvmdemo.data.local.Note;

import java.util.ArrayList;
import java.util.List;

public class NoteAdapter extends RecyclerView.Adapter<NoteAdapter.NoteViewHolder> {

    private final List<Note> notes = new ArrayList<>();
    private OnItemClickListener clickListener;
    private OnItemLongClickListener longClickListener;

    public interface OnItemClickListener {
        void onItemClick(Note note);
    }

    public interface OnItemLongClickListener {
        void onItemLongClick(Note note);
    }

    public void submitNotes(List<Note> newNotes) {
        List<Note> safeNewNotes = newNotes == null ? new ArrayList<>() : new ArrayList<>(newNotes);
        DiffUtil.DiffResult result = DiffUtil.calculateDiff(new NotesDiffCallback(notes, safeNewNotes));
        notes.clear();
        notes.addAll(safeNewNotes);
        result.dispatchUpdatesTo(this);
    }

    public void setNotes(List<Note> notes) {
        submitNotes(notes);
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        clickListener = listener;
    }

    public void setOnItemLongClickListener(OnItemLongClickListener listener) {
        longClickListener = listener;
    }

    @NonNull
    @Override
    public NoteViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.note_item, parent, false);
        return new NoteViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull NoteViewHolder holder, int position) {
        holder.bind(notes.get(position), position);
    }

    @Override
    public int getItemCount() {
        return notes.size();
    }

    class NoteViewHolder extends RecyclerView.ViewHolder {
        private final TextView tvTitle;
        private final TextView tvDescription;
        private final TextView tvNumber;

        NoteViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvDescription = itemView.findViewById(R.id.tvDescription);
            tvNumber = itemView.findViewById(R.id.tvNumber);

            itemView.setOnClickListener(view -> {
                int position = getBindingAdapterPosition();
                if (position != RecyclerView.NO_POSITION && clickListener != null) {
                    clickListener.onItemClick(notes.get(position));
                }
            });

            itemView.setOnLongClickListener(view -> {
                int position = getBindingAdapterPosition();
                if (position != RecyclerView.NO_POSITION && longClickListener != null) {
                    longClickListener.onItemLongClick(notes.get(position));
                    return true;
                }
                return false;
            });
        }

        void bind(Note note, int position) {
            tvNumber.setText(String.valueOf(position + 1));
            tvTitle.setText(note.getTitle());
            tvDescription.setText(note.getDescription());
        }
    }

    private static class NotesDiffCallback extends DiffUtil.Callback {
        private final List<Note> oldList;
        private final List<Note> newList;

        NotesDiffCallback(List<Note> oldList, List<Note> newList) {
            this.oldList = oldList;
            this.newList = newList;
        }

        @Override
        public int getOldListSize() {
            return oldList.size();
        }

        @Override
        public int getNewListSize() {
            return newList.size();
        }

        @Override
        public boolean areItemsTheSame(int oldPosition, int newPosition) {
            return oldList.get(oldPosition).getId() == newList.get(newPosition).getId();
        }

        @Override
        public boolean areContentsTheSame(int oldPosition, int newPosition) {
            Note oldNote = oldList.get(oldPosition);
            Note newNote = newList.get(newPosition);
            return oldNote.getTitle().equals(newNote.getTitle())
                    && oldNote.getDescription().equals(newNote.getDescription());
        }
    }
}
