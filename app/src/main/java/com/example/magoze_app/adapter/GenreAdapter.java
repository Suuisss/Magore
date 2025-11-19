package com.example.magoze_app.adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.magoze_app.databinding.ItemGenreSelectionBinding;
import com.example.magoze_app.model.Genre;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class GenreAdapter extends RecyclerView.Adapter<GenreAdapter.GenreViewHolder> {

    private List<Genre> genreList;
    private final Set<String> selectedGenreIds;
    private final OnGenreClickListener onGenreClickListener;

    public interface OnGenreClickListener {
        void onGenreClick(String genreId, boolean isChecked);
    }

    public GenreAdapter(List<Genre> genreList, List<String> preSelectedIds,
                        OnGenreClickListener onGenreClickListener) {
        this.genreList = genreList;
        this.selectedGenreIds = new HashSet<>(preSelectedIds);
        this.onGenreClickListener = onGenreClickListener;
    }

    @NonNull
    @Override
    public GenreViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemGenreSelectionBinding binding = ItemGenreSelectionBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new GenreViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull GenreViewHolder holder, int position) {
        holder.bind(genreList.get(position));
    }

    @Override
    public int getItemCount() {
        return genreList.size();
    }

    public void setGenres(List<Genre> genres) {
        this.genreList = genres;
        notifyDataSetChanged();
    }

    public ArrayList<String> getSelectedGenreIds() {
        return new ArrayList<>(selectedGenreIds);
    }

    class GenreViewHolder extends RecyclerView.ViewHolder {
        private final ItemGenreSelectionBinding binding;

        public GenreViewHolder(@NonNull ItemGenreSelectionBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(Genre genre) {
            binding.cbGenre.setText(genre.getName());

            // Bỏ listener cũ trước khi setChecked để tránh trigger khi recycle
            binding.cbGenre.setOnCheckedChangeListener(null);
            binding.cbGenre.setChecked(selectedGenreIds.contains(genre.getId()));

            // Listener checkbox
            binding.cbGenre.setOnCheckedChangeListener((buttonView, isChecked) -> {
                if (isChecked) selectedGenreIds.add(genre.getId());
                else selectedGenreIds.remove(genre.getId());

                if (onGenreClickListener != null) {
                    onGenreClickListener.onGenreClick(genre.getId(), isChecked);
                }
            });

            // Click vào toàn bộ item toggle checkbox
            binding.getRoot().setOnClickListener(v ->
                    binding.cbGenre.setChecked(!binding.cbGenre.isChecked()));
        }
    }
}
