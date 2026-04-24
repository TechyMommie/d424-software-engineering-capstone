package com.example.stpgvacationplanner.UI;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.stpgvacationplanner.R;
import com.example.stpgvacationplanner.database.Repository;

public class MainActivity extends AppCompatActivity {

    private Repository repository;
    private EditText txtEditUsername;
    private EditText txtEditPassword;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        SharedPreferences sharedPreferences =
                getSharedPreferences("app_settings", MODE_PRIVATE);

        boolean isDarkMode = sharedPreferences.getBoolean("dark_mode", false);

        if (isDarkMode) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        }

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        ///Bind text editors.
        repository = new Repository(getApplication());
        txtEditUsername = findViewById(R.id.textEditUsername);
        txtEditPassword = findViewById(R.id.textEditPassword);

        Button btnLogin = findViewById(R.id.btnEnter);
        btnLogin.setOnClickListener(new View.OnClickListener(){
            @Override
            public void onClick(View v){
                Log.d("NAV","Button clicked");
                 //Intent intent = new Intent(MainActivity.this, Vacation_View.class);

                String username = txtEditUsername.getText().toString().trim();
                String password = txtEditPassword.getText().toString().trim();

                if(username.isEmpty()){
                    txtEditUsername.setError("Username is required.");
                    txtEditUsername.requestFocus();
                    return;
                }
                else if (password.isEmpty()) {
                    txtEditPassword.setError("Password is required.");
                    txtEditPassword.requestFocus();
                    return;
                }

                boolean isValidUser = isValidCredentials(username, password);

                if(isValidUser){
                    Intent intent = new Intent(MainActivity.this, Vacation_View.class );
                    startActivity(intent);
                }
                else{
                    txtEditPassword.setError("Invalid username or password");
                    txtEditPassword.requestFocus();
                }
            }
        });

        Button btnCreateNewUser = findViewById(R.id.btnNewUser);
        btnCreateNewUser.setOnClickListener(v-> {
            Intent intent = new Intent(MainActivity.this, User_Registration.class);
            startActivity(intent);
        });
    }

    private boolean isValidCredentials(String username, String password){
        return repository.login(username, password);
    }

}