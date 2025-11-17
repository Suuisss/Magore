package com.example.magoze_app.ui.admin.story;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.magoze_app.R;
import com.example.magoze_app.model.Genre;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class GenreAdapter extends RecyclerView.Adapter<GenreAdapter.GenreViewHolder> {

    private List<Genre> genreList;
    private Set<String> selectedGenreIds;

    public GenreAdapter(List<Genre> genreList, ArrayList<String> preSelectedIds) {
        this.genreList = genreList;
        this.selectedGenreIds = new HashSet<>(preSelectedIds);
    }

    @NonNull
    @Override
    public GenreViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_genre_selection, parent, false);
        return new GenreViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull GenreViewHolder holder, int position) {
        Genre genre = genreList.get(position);
        holder.bind(genre);
    }

    @Override
    public int getItemCount() {
        return genreList.size();
    }

    public ArrayList<String> getSelectedGenreIds() {
        return new ArrayList<>(selectedGenreIds);
    }

    class GenreViewHolder extends RecyclerView.ViewHolder {
        private CheckBox cbGenre;

        public GenreViewHolder(@NonNull View itemView) {
            super(itemView);
            cbGenre = itemView.findViewById(R.id.cb_genre);
        }

        public void bind(final Genre genre) {
            cbGenre.setText(genre.getName());
            cbGenre.setChecked(selectedGenreIds.contains(genre.getId()));

            cbGenre.setOnCheckedChangeListener((buttonView, isChecked) -> {
                if (isChecked) {
                    selectedGenreIds.add(genre.getId());
                } else {
                    selectedGenreIds.remove(genre.getId());
                }
            });
        }
    }
}
