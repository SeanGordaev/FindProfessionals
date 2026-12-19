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
import com.google.android.material.chip.ChipGroup;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.Calendar;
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

    private ChipGroup timeFilterGroup;

    private MessageAdapter adapter;

    // All messages loaded from Firebase (never filtered)
    private final ArrayList<Message> allMessages = new ArrayList<>();

    // Messages shown on screen (after the time filter)
    private final ArrayList<Message> messageList = new ArrayList<>();

    private DatabaseReference messagesRef;
    private ValueEventListener messagesListener;

    private void init() {
        bottom_navigation = findViewById(R.id.bottom_navigation);
        messagesRecyclerView = findViewById(R.id.messagesRecyclerView);
        emptyState = findViewById(R.id.emptyState);
        messagesProgress = findViewById(R.id.messagesProgress);
        messagesCount = findViewById(R.id.messagesCount);
        timeFilterGroup = findViewById(R.id.timeFilterGroup);

        adapter = new MessageAdapter(messageList);
        messagesRecyclerView.setAdapter(adapter);

        timeFilterGroup.setOnCheckedStateChangeListener((group, checkedIds) -> applyTimeFilter());

        updateUi();
    }

    // ===================== TIME FILTER =====================

    /**
     * Returns the start time (in millis) for the selected chip.
     * 0 = no time limit (the "All" chip).
     */
    private long getFromTimestamp() {
        int checkedId = timeFilterGroup.getCheckedChipId();
        int oneDay = 24 * 60 * 60 * 1000;

        if (checkedId == R.id.chipToday) {
            return startOfToday().getTimeInMillis();
        }

        if (checkedId == R.id.chipWeek) {
            return System.currentTimeMillis() - 7L * oneDay;
        }

        if (checkedId == R.id.chipMonth) {
            return System.currentTimeMillis() - 30L * oneDay;
        }

        return 0L; // All
    }

    private Calendar startOfToday() {
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        return cal;
    }

    private void applyTimeFilter() {
        long from = getFromTimestamp();

        messageList.clear();
        for (Message m : allMessages) {
            if (m.getTimestamp() >= from) {
                messageList.add(m);
            }
        }

        // MessageAdapter copies the list in its constructor,
        // so a new adapter is created with the filtered data
        adapter = new MessageAdapter(messageList);
        messagesRecyclerView.setAdapter(adapter);

        updateUi();
    }

    // ===================== LOADING =====================

    private void loadMessages() {
        User currentUser = StaticMethods.getUser();

        messagesProgress.setVisibility(View.VISIBLE);
        emptyState.setVisibility(View.GONE);

        messagesRef = DbHelper.get_db_firebase(MESSAGES_PATH).child(currentUser.getUid());

        messagesListener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                allMessages.clear();

                for (DataSnapshot child : snapshot.getChildren()) {
                    Message message = child.getValue(Message.class);
                    if (message != null && message.getSenderUid() != null) {
                        allMessages.add(message);
                    }
                }

                // Newest first
                Collections.sort(allMessages, (a, b) -> Long.compare(b.getTimestamp(), a.getTimestamp()));

                messagesProgress.setVisibility(View.GONE);

                applyTimeFilter();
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
