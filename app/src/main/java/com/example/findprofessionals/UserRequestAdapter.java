package com.example.findprofessionals;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;

import java.util.ArrayList;

public class UserRequestAdapter extends RecyclerView.Adapter<UserRequestAdapter.ViewHolder> {

    public interface OnRequestActionListener {
        void onToggleStatus(Request request, int position);
        void onDelete(Request request, int position);
    }

    private final ArrayList<Request> requests;
    private final OnRequestActionListener listener;

    public UserRequestAdapter(ArrayList<Request> requests, OnRequestActionListener listener) {
        this.requests = requests;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_user_request, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Request request = requests.get(position);

        holder.title.setText(request.getTitle());
        holder.category.setText(request.getCategory());
        holder.description.setText(request.getDescription());
        holder.date.setText(request.getDateRequest() + " - " + request.getHourRequest());

        boolean relevant = request.isRelevant();
        holder.status.setText(relevant ? "Relevant" : "Non relevant");
        holder.status.setTextColor(Color.parseColor(relevant ? "#1E9E5A" : "#6B7280"));
        holder.statusBackground.setCardBackgroundColor(Color.parseColor(relevant ? "#E6F7EE" : "#ECEDF0"));

        holder.btnToggle.setText(relevant ? "Mark non relevant" : "Mark relevant");

        holder.btnToggle.setOnClickListener(v -> {
            int pos = holder.getBindingAdapterPosition();
            if (pos != RecyclerView.NO_POSITION) listener.onToggleStatus(requests.get(pos), pos);
        });
        holder.btnDelete.setOnClickListener(v -> {
            int pos = holder.getBindingAdapterPosition();
            if (pos != RecyclerView.NO_POSITION) listener.onDelete(requests.get(pos), pos);
        });
    }

    @Override
    public int getItemCount() {
        return requests.size();
    }

    public void updateData(ArrayList<Request> newRequests) {
        requests.clear();
        requests.addAll(newRequests);
        notifyDataSetChanged();
    }

    public void removeAt(int position) {
        requests.remove(position);
        notifyItemRemoved(position);
        notifyItemRangeChanged(position, requests.size() - position);
    }

    public void refreshAt(int position) {
        notifyItemChanged(position);
    }

    public int size() {
        return requests.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final TextView title, category, description, date, status;
        final MaterialCardView statusBackground;
        final MaterialButton btnToggle, btnDelete;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.reqTitle);
            category = itemView.findViewById(R.id.reqCategory);
            description = itemView.findViewById(R.id.reqDescription);
            date = itemView.findViewById(R.id.reqDate);
            status = itemView.findViewById(R.id.reqStatus);
            statusBackground = itemView.findViewById(R.id.reqStatusBackground);
            btnToggle = itemView.findViewById(R.id.btnToggleStatus);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}