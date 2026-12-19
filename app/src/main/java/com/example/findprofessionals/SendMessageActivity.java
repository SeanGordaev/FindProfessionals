package com.example.findprofessionals;

import android.app.ProgressDialog;
import android.content.ActivityNotFoundException;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import android.content.Intent;
import android.net.Uri;
import android.widget.Toast;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.database.FirebaseDatabase;

public class SendMessageActivity extends AppCompatActivity {

    private TextView title;
    private EditText editReason, editDetails;
    private Button btnSendMessage, btnCall;

    private final User targetUser = StaticMethods.getTargetUser();
    private final User currentUser = StaticMethods.getUser();

    private BottomNavigationView bottom_navigation;


    private ProgressDialog progressDialog;

    private void init() {
        title = findViewById(R.id.title);
        editReason = findViewById(R.id.editReason);
        editDetails = findViewById(R.id.editDetails);
        btnSendMessage = findViewById(R.id.btnSendMessage);
        btnCall = findViewById(R.id.btnCall);

        title.setText("Send a message to " + targetUser.getName() + " " + targetUser.getLastName());

        bottom_navigation = findViewById(R.id.bottom_navigation);


        //Create ProgressDialog
        progressDialog = new ProgressDialog(SendMessageActivity.this);
        progressDialog.setMessage("Please Wait...");
        progressDialog.setCancelable(false);
    }

    private Message getUserMessage() {
        String text =
                "Hello, my name is " + currentUser.getName() + " " + currentUser.getLastName() +
                "\nReason: " + editReason.getText().toString().trim() +
                "\n" + editDetails.getText().toString().trim();

        Message message = new Message(currentUser.getUid(), text, System.currentTimeMillis());

        return message;
    }

    private String targetPhone() {
        String phone = targetUser.getPhone();

        if (phone == null || phone.trim().isEmpty()) return "";

        if (phone.startsWith("0")) phone = "972" + phone.substring(1);

        return phone;
    }

    private void sendMessage() {
        progressDialog.show();

        String finalPhone = targetPhone();
        if (finalPhone.isEmpty()) {
            Toast.makeText(this, "Phone number is missing", Toast.LENGTH_SHORT).show();
            return;
        }

        Message message = getUserMessage();

        String uniqueID = FirebaseDatabase.getInstance().getReference().push().getKey();
        assert uniqueID != null;

        DbHelper.get_db_firebase("Messages/" + targetUser.getUid()).child(uniqueID).setValue(message).addOnCompleteListener(new OnCompleteListener<Void>() {
            @Override
            public void onComplete(@NonNull Task<Void> task) {
                progressDialog.dismiss();
                if (task.isSuccessful()) {
                    String url = "https://wa.me/" + finalPhone + "?text=" + Uri.encode(message.getMessage());
                    Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                    startActivity(intent);
                }
            }
        }).addOnFailureListener(new OnFailureListener() {
            @Override
            public void onFailure(@NonNull Exception e) {
                progressDialog.dismiss();
                Toast.makeText(SendMessageActivity.this, "Something goes wrong: " + e.getMessage(), Toast.LENGTH_LONG).show();
            }
        });

    }

    private boolean thereIsEmpty() {
        return editReason.getText().toString().trim().isEmpty() && editDetails.getText().toString().trim().isEmpty();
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
        startActivity(new Intent(SendMessageActivity.this, LoginActivity.class));
        finish();
    }





    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_send_message);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        init();
        setupNavigationBar();

        btnSendMessage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (!thereIsEmpty()) sendMessage();
                else Toast.makeText(SendMessageActivity.this, "Fill all fields", Toast.LENGTH_SHORT).show();
            }
        });

        btnCall.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                try {
                    String finalPhone = targetPhone();
                    Intent intent = new Intent(Intent.ACTION_DIAL, Uri.parse("tel:+"+finalPhone));
                    startActivity(intent);
                } catch (ActivityNotFoundException e) {
                    Toast.makeText(SendMessageActivity.this, "No phone app found", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }
}