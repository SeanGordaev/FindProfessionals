package com.example.findprofessionals;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;

public class UserRequestActivity extends AppCompatActivity {

    private BottomNavigationView btnNavigation;
    private RecyclerView userRequestsList;
    private LinearLayout emptyState;
    private TextView resultsCount;

    private UserRequestAdapter adapter;
    private DatabaseReference requestsRef;
    private String currentUid;

    private androidx.appcompat.app.AlertDialog deleteDialog;

    private void init() {
        StaticMethods.getPs(this).saveActivity("UserRequestActivity");

        currentUid = StaticMethods.getUser().getUid();

        btnNavigation = findViewById(R.id.btnNavigation);
        userRequestsList = findViewById(R.id.userRequestsList);
        emptyState = findViewById(R.id.emptyState);
        resultsCount = findViewById(R.id.resultsCount);

        requestsRef = DbHelper.get_db_firebase("Requests");

        adapter = new UserRequestAdapter(new ArrayList<>(), new UserRequestAdapter.OnRequestActionListener() {
            @Override
            public void onToggleStatus(Request request, int position) {
                toggleStatus(request, position);
            }

            @Override
            public void onDelete(Request request, int position) {
                confirmDelete(request, position);
            }
        });

        userRequestsList.setLayoutManager(new LinearLayoutManager(this));
        userRequestsList.setAdapter(adapter);
    }

    private void setupNavigationBar() {
        btnNavigation.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.navigation_Logout) {
                startActivity(new Intent(this, LoginActivity.class));
                finish();
                return true;
            }
            if (itemId == R.id.navigation_come_back) {
                String lastActivity = StaticMethods.getPs(this).getLastActivity();
                Intent intent = StaticMethods.getIntel(this, lastActivity);
                if (intent != null) {
                    startActivity(intent);
                    finish();
                } else {
                    startActivity(new Intent(this, LoginActivity.class));
                    finish();
                }
                return true;
            }
            return false;
        });
    }

    private void loadMyRequests() {
        requestsRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                ArrayList<Request> mine = new ArrayList<>();

                for (DataSnapshot child : snapshot.getChildren()) {
                    Request request = child.getValue(Request.class);
                    if (request == null) continue;
                    if (currentUid.equals(request.getUID())) {
                        // ключ узла в базе = идентификатор запроса
                        request.setRID(child.getKey());
                        mine.add(request);
                    }
                }

                adapter.updateData(mine);
                updateEmptyState();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(UserRequestActivity.this,
                        "Failed to load requests", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void toggleStatus(Request request, int position) {
        boolean newValue = !request.isRelevant();

        // getter isRelevant() / setter setRelevant() => поле в Firebase называется "relevant"
        requestsRef.child(request.getRID()).child("relevant").setValue(newValue)
                .addOnSuccessListener(unused -> {
                    request.setRelevant(newValue);
                    adapter.refreshAt(position);
                })
                .addOnFailureListener(e -> Toast.makeText(this,
                        "Could not update status", Toast.LENGTH_SHORT).show());
    }

    private void confirmDelete(Request request, int position) {
        // защита от повторного открытия при многократных нажатиях
        if (deleteDialog != null && deleteDialog.isShowing()) return;

        View view = getLayoutInflater().inflate(R.layout.dialog_confirm_delete, null);
        ((TextView) view.findViewById(R.id.dialogMessage)).setText("\"" + request.getTitle() + "\" will be permanently removed.");

        deleteDialog = new androidx.appcompat.app.AlertDialog.Builder(this).setView(view).create();

        if (deleteDialog.getWindow() != null) {
            deleteDialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }

        view.findViewById(R.id.btnDialogCancel).setOnClickListener(v -> deleteDialog.dismiss());
        view.findViewById(R.id.btnDialogDelete).setOnClickListener(v -> {
            deleteDialog.dismiss();
            deleteRequest(request, position);
        });

        deleteDialog.show();
    }

    private void deleteRequest(Request request, int position) {
        requestsRef.child(request.getRID()).removeValue()
                .addOnSuccessListener(unused -> {
                    adapter.removeAt(position);
                    updateEmptyState();
                })
                .addOnFailureListener(e -> Toast.makeText(this,
                        "Could not delete request", Toast.LENGTH_SHORT).show());
    }

    private void updateEmptyState() {
        int count = adapter.size();
        resultsCount.setText(count + (count == 1 ? " request" : " requests"));
        emptyState.setVisibility(count == 0 ? View.VISIBLE : View.GONE);
        userRequestsList.setVisibility(count == 0 ? View.GONE : View.VISIBLE);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_user_request);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        init();
        setupNavigationBar();
        loadMyRequests();
    }

    @Override
    protected void onDestroy() {
        if (deleteDialog != null && deleteDialog.isShowing()) deleteDialog.dismiss();
        super.onDestroy();
    }
}