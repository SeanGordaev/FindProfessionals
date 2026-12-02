package com.example.findprofessionals;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.material.card.MaterialCardView;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

import java.util.ArrayList;

import de.hdodenhof.circleimageview.CircleImageView;

public class RequestAdapter extends RecyclerView.Adapter<RequestAdapter.ViewHolder> {

    private final ArrayList<Request> requests;
    private StorageReference storageReference;

    public RequestAdapter(ArrayList<Request> requests) {
        this.requests = requests;
        storageReference = FirebaseStorage.getInstance().getReference("profile_img");
    }

    @NonNull
    @Override
    public RequestAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_post, parent, false);

        return new RequestAdapter.ViewHolder(view);
    }

    private void uploadUserImg(@NonNull RequestAdapter.ViewHolder holder, String UID) {
        holder.getPostAuthorImage().setImageResource(R.drawable.base_img);

        storageReference.child(UID).getDownloadUrl().addOnSuccessListener(new OnSuccessListener<Uri>() {
            @Override
            public void onSuccess(Uri uri) {
                Glide.with(holder.itemView.getContext())
                        .load(uri)
                        .placeholder(R.drawable.base_img)
                        .error(R.drawable.base_img)
                        .into(holder.getPostAuthorImage());
            }
        });
    }


    void uploadProfileImage(@NonNull RequestAdapter.ViewHolder holder, String currentUid) {
        ImageView imageView = holder.getPostAuthorImage();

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
    public void onBindViewHolder(@NonNull RequestAdapter.ViewHolder holder, int position) {
        Request request = requests.get(position);
        String userId = request.getUID(); // userId

        uploadUserImg(holder, userId);

        DatabaseReference userRef = DbHelper.get_db_firebase("Users").child(userId);
        final User[] userData = new User[1];

        userRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {

                if (snapshot.exists()) {

                    User user = snapshot.getValue(User.class);

                    if (user != null) {
                        userData[0] = user;

                        uploadProfileImage(holder, user.getUid());

                        holder.getPostAuthorName().setText(user.getName() + " " + user.getLastName());
                        holder.getPostAuthorPhone().setText(user.getPhone());

                        holder.getPostTitle().setText(request.getTitle());
                        holder.getPostCategory().setText(request.getCategory());
                        holder.getPostContent().setText(request.getDescription());

                        holder.getPostDataOfPost().setText(request.getDateRequest() + " - " + request.getHourRequest());

                        boolean relevant = request.isRelevant();

                        holder.getPostIsRelevant().setText(relevant ? "Relevant" : "Non relevant");
                        holder.getPostIsRelevant().setTextColor(Color.parseColor(relevant ? "#1E9E5A" : "#6B7280"));
                        holder.getPostIsRelevantBackground().setCardBackgroundColor(Color.parseColor(relevant ? "#E6F7EE" : "#ECEDF0"));
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e("Firebase", error.getMessage());
            }
        });


        holder.itemView.setOnClickListener(v -> {
            StaticMethods.setTargetUser(userData[0]);

            Intent intent = new Intent(v.getContext(), SendMessageActivity.class);
            v.getContext().startActivity(intent);
            if (v.getContext() instanceof Activity) {
                ((Activity)v.getContext()).finish();
            }
        });
    }

    @Override
    public int getItemCount() {
        return requests.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {

        private CircleImageView postAuthorImage;
        private TextView postAuthorPhone;
        private TextView postAuthorName;

        private TextView postTitle;
        private TextView postCategory;
        private TextView postContent;

        private TextView postDataOfPost;

        private TextView postIsRelevant;

        private MaterialCardView postIsRelevantBackground;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);

            postAuthorImage = itemView.findViewById(R.id.postAuthorImage);
            postAuthorName = itemView.findViewById(R.id.postAuthorName);
            postAuthorPhone = itemView.findViewById(R.id.postAuthorPhone);

            postTitle = itemView.findViewById(R.id.postTitle);
            postCategory = itemView.findViewById(R.id.postCategory);
            postContent = itemView.findViewById(R.id.postContent);

            postDataOfPost = itemView.findViewById(R.id.txtTimeAndDateOfRequest);
            postIsRelevant = itemView.findViewById(R.id.postIsRelevant);
            postIsRelevantBackground = itemView.findViewById(R.id.postIsRelevantBackground);


        }

        public TextView getPostDataOfPost() {
            return postDataOfPost;
        }

        public void setPostDataOfPost(TextView postDataOfPost) {
            this.postDataOfPost = postDataOfPost;
        }

        public TextView getPostAuthorPhone() {
            return postAuthorPhone;
        }

        public void setPostAuthorPhone(TextView postAuthorPhone) {
            this.postAuthorPhone = postAuthorPhone;
        }

        public CircleImageView getPostAuthorImage() {
            return postAuthorImage;
        }

        public void setPostAuthorImage(CircleImageView postAuthorImage) {
            this.postAuthorImage = postAuthorImage;
        }

        public TextView getPostAuthorName() {
            return postAuthorName;
        }

        public void setPostAuthorName(TextView postAuthorName) {
            this.postAuthorName = postAuthorName;
        }

        public TextView getPostTitle() {
            return postTitle;
        }

        public void setPostTitle(TextView postTitle) {
            this.postTitle = postTitle;
        }

        public TextView getPostCategory() {
            return postCategory;
        }

        public void setPostCategory(TextView postCategory) {
            this.postCategory = postCategory;
        }

        public TextView getPostContent() {
            return postContent;
        }

        public void setPostContent(TextView postContent) {
            this.postContent = postContent;
        }

        public TextView getPostIsRelevant() {
            return postIsRelevant;
        }

        public void setPostIsRelevant(TextView postIsRelevant) {
            this.postIsRelevant = postIsRelevant;
        }

        public MaterialCardView getPostIsRelevantBackground() {
            return postIsRelevantBackground;
        }

        public void setPostIsRelevantBackground(MaterialCardView postIsRelevantBackground) {
            this.postIsRelevantBackground = postIsRelevantBackground;
        }
    }

    public void updateData(ArrayList<Request> newPosts) {
        requests.clear();
        requests.addAll(newPosts);
        notifyDataSetChanged();
    }
}
