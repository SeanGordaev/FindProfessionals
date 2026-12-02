package com.example.findprofessionals;


import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

import java.util.ArrayList;

import de.hdodenhof.circleimageview.CircleImageView;

public class ProfessionalsAdapter extends RecyclerView.Adapter<ProfessionalsAdapter.ViewHolder> {

    private final ArrayList<User> professionals;
    private StorageReference storageReference;

    public ProfessionalsAdapter(ArrayList<User> professionals) {
        this.professionals = new ArrayList<>(professionals);
        storageReference = FirebaseStorage.getInstance().getReference("profile_img");
    }

    @NonNull
    @Override
    public ProfessionalsAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_professional, parent, false);

        return new ProfessionalsAdapter.ViewHolder(view);
    }

    void uploadProfileImage(@NonNull ProfessionalsAdapter.ViewHolder holder, String currentUid) {
        ImageView imageView = holder.getProfessionalImage();

        Glide.with(imageView.getContext()).clear(imageView);

        imageView.setImageResource(R.drawable.base_img);


        imageView.setTag(currentUid);

        storageReference.child(currentUid).getDownloadUrl()
                .addOnSuccessListener(uri -> {

                    if (currentUid.equals(imageView.getTag())) {

                        Glide.with(imageView.getContext())
                                .load(uri)
                                .placeholder(R.drawable.base_img)
                                .error(R.drawable.base_img)
                                .into(imageView);
                    }
                });
    }

    @Override
    public void onBindViewHolder(@NonNull ProfessionalsAdapter.ViewHolder holder, int position) {
        User professional = professionals.get(position);

        /// /// ///  Init data of professional on card
        // set image
        uploadProfileImage(holder, professional.getUid());

        holder.getProfessionalName().setText(professional.getName() + " " + professional.getLastName());
        double averageScore = professional.getScoreTimes() == 0 ? 0.0 : (double) professional.getScore() / professional.getScoreTimes();
        String ratingFormatted = String.format(java.util.Locale.US, "%.1f", averageScore);

        holder.getProfessionalRating().setText("★ " + ratingFormatted + " - " + professional.getScoreTimes() + " reviews");

        holder.getProfessionalCategories().setText(professional.getTags());
        holder.getProfessionalAddress().setText(professional.getAddress());
        holder.getProfessionalPhone().setText(professional.getPhone()); // this is 66 line

        holder.itemView.setOnClickListener(v -> {
            StaticMethods.setTargetUser(professional);
            Intent intent = new Intent(v.getContext(), SendMessageActivity.class);
            v.getContext().startActivity(intent);
            if (v.getContext() instanceof Activity) {
                ((Activity)v.getContext()).finish();
            }
        });
    }

    @Override
    public int getItemCount() {
        return professionals.size();
    }

    public void updateData(ArrayList<User> newProfessionals) {
        professionals.clear();
        professionals.addAll(newProfessionals);
        notifyDataSetChanged();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        private CircleImageView professionalImage;
        private TextView professionalName;
        private TextView professionalRating;
        private TextView professionalCategories;
        private TextView professionalAddress;

        private TextView professionalPhone;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);

            professionalImage = itemView.findViewById(R.id.professionalImage);
            professionalName = itemView.findViewById(R.id.professionalName);
            professionalRating = itemView.findViewById(R.id.professionalRating);
            professionalCategories = itemView.findViewById(R.id.professionalCategories);
            professionalAddress = itemView.findViewById(R.id.professionalAddress);
            professionalPhone = itemView.findViewById(R.id.professionalPhone);
        }

        public TextView getProfessionalPhone() {
            return professionalPhone;
        }

        public void setProfessionalPhone(TextView professionalPhone) {
            this.professionalPhone = professionalPhone;
        }

        public CircleImageView getProfessionalImage() {
            return professionalImage;
        }

        public void setProfessionalImage(CircleImageView professionalImage) {
            this.professionalImage = professionalImage;
        }

        public TextView getProfessionalName() {
            return professionalName;
        }

        public void setProfessionalName(TextView professionalName) {
            this.professionalName = professionalName;
        }

        public TextView getProfessionalRating() {
            return professionalRating;
        }

        public void setProfessionalRating(TextView professionalRating) {
            this.professionalRating = professionalRating;
        }

        public TextView getProfessionalCategories() {
            return professionalCategories;
        }

        public void setProfessionalCategories(TextView professionalCategories) {
            this.professionalCategories = professionalCategories;
        }

        public TextView getProfessionalAddress() {
            return professionalAddress;
        }

        public void setProfessionalAddress(TextView professionalAddress) {
            this.professionalAddress = professionalAddress;
        }
    }
}
