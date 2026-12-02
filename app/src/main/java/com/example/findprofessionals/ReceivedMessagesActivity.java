package com.example.findprofessionals;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.Collections;

public class ReceivedMessagesActivity extends AppCompatActivity {

    // Expected structure: Messages/{professionalUid}/{messageId} -> Message
    private static final String MESSAGES_PATH = "Messages";
    // =====================================================

    private BottomNavigationView bottom_navigation;
    private RecyclerView messagesRecyclerView;
    private LinearLayout emptyState;
    private ProgressBar messagesProgress;
    private TextView messagesCount;

    private MessageAdapter adapter;
    private final ArrayList<Message> messageList = new ArrayList<>();

    private DatabaseReference messagesRef;
    private ValueEventListener messagesListener;

    private void init() {
        bottom_navigation = findViewById(R.id.bottom_navigation);
        messagesRecyclerView = findViewById(R.id.messagesRecyclerView);
        emptyState = findViewById(R.id.emptyState);
        messagesProgress = findViewById(R.id.messagesProgress);
        messagesCount = findViewById(R.id.messagesCount);

        // LayoutManager is already set in the XML (LinearLayoutManager)
        adapter = new MessageAdapter(messageList);
        messagesRecyclerView.setAdapter(adapter);

        updateUi();
    }

    private void loadMessages() {
        User currentUser = StaticMethods.getUser();

        messagesProgress.setVisibility(View.VISIBLE);
        emptyState.setVisibility(View.GONE);

        messagesRef = DbHelper.get_db_firebase(MESSAGES_PATH).child(currentUser.getUid());

        messagesListener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                messageList.clear();

                for (DataSnapshot child : snapshot.getChildren()) {
                    Message message = child.getValue(Message.class);
                    if (message != null && message.getSenderUid() != null) {
                        messageList.add(message);
                    }
                }

                // Newest first
                Collections.sort(messageList, (a, b) -> Long.compare(b.getTimestamp(), a.getTimestamp()));

                // MessageAdapter copies the list in its constructor,
                // so a new adapter is created with the fresh data
                adapter = new MessageAdapter(messageList);
                messagesRecyclerView.setAdapter(adapter);

                messagesProgress.setVisibility(View.GONE);
                updateUi();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e("Firebase", error.getMessage());
                messagesProgress.setVisibility(View.GONE);
                updateUi();
            }
        };

        messagesRef.addValueEventListener(messagesListener);
    }

    private void updateUi() {
        messagesCount.setText(String.valueOf(messageList.size()));

        boolean isEmpty = messageList.isEmpty();
        emptyState.setVisibility(isEmpty && messagesProgress.getVisibility() != View.VISIBLE ? View.VISIBLE : View.GONE);
        messagesRecyclerView.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
    }



    private void setupNavigationBar() {
        bottom_navigation.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId(); // Получаем ID нажатой иконки
            if (itemId == R.id.navigation_Logout) {
                logout();
                return true;
            }
            if (itemId == R.id.navigation_come_back) {
                String lastActivity = StaticMethods.getPs(this).getLastActivity();
                Intent intent = StaticMethods.getIntel(this, lastActivity);
                goToPage(intent);
                return true;
            }
            return false;
        });
    }

    private void goToPage(Intent intent) {
        if (intent != null) {
            startActivity(intent);
            finish();
        } else {
            logout();
        }
    }
    private void logout() {
        startActivity(new Intent(ReceivedMessagesActivity.this, LoginActivity.class));
        finish();
    }





    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_received_messages);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        init();
        setupNavigationBar();
        loadMessages();
    }
    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (messagesRef != null && messagesListener != null) {
            messagesRef.removeEventListener(messagesListener);
        }
    }

}
