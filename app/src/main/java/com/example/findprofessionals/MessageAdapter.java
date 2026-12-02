package com.example.findprofessionals;

import android.annotation.SuppressLint;
import android.graphics.Color;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

import de.hdodenhof.circleimageview.CircleImageView;

public class MessageAdapter extends RecyclerView.Adapter<MessageAdapter.ViewHolder> {

    private final ArrayList<Message> messages;
    private StorageReference storageReference;


    public MessageAdapter(ArrayList<Message> messages) {
        this.messages = new ArrayList<>(messages);
        storageReference = FirebaseStorage.getInstance().getReference("profile_img");
    }


    @NonNull
    @Override
    public MessageAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_received_message, parent, false);

        return new MessageAdapter.ViewHolder(view);
    }

    void uploadProfileImage(@NonNull MessageAdapter.ViewHolder holder, String currentUid) {
        ImageView imageView = holder.senderImage;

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
    public void onBindViewHolder(@NonNull MessageAdapter.ViewHolder holder, int position) {
        Message message = messages.get(position);

        uploadProfileImage(holder, message.getSenderUid());

        DatabaseReference userRef = DbHelper.get_db_firebase("Users").child(message.getSenderUid());
        final User[] userData = new User[1];

        userRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @SuppressLint("SetTextI18n")
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {

                if (snapshot.exists()) {

                    User user = snapshot.getValue(User.class);

                    if (user != null) {
                        userData[0] = user;

                        uploadProfileImage(holder, user.getUid());

                        holder.senderName.setText(user.getName() + " " + user.getLastName());
                        holder.requestTitle.setText(message.getMessage().split("\n")[1]);
                        holder.messagePreview.setText(message.getMessage().split("\n")[2]);
                        long timestamp = message.getTimestamp();

                        Date date = new Date(timestamp);

                        SimpleDateFormat formatter = new SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault());

                        String formattedDate = formatter.format(date);

                        holder.messageTime.setText(formattedDate);

                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e("Firebase", error.getMessage());
            }

        });
    }


    @Override
    public int getItemCount() {
        return messages.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        CircleImageView senderImage;
        TextView senderName, requestTitle, messagePreview, messageTime;
        public ViewHolder(@NonNull View itemView) {
            super(itemView);

            senderImage = itemView.findViewById(R.id.senderImage);
            senderName = itemView.findViewById(R.id.senderName);
            requestTitle = itemView.findViewById(R.id.requestTitle);
            messagePreview = itemView.findViewById(R.id.messagePreview);
            messageTime = itemView.findViewById(R.id.messageTime);
        }
    }
}
