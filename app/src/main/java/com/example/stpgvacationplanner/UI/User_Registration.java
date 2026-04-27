package com.example.stpgvacationplanner.UI;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;

import com.example.stpgvacationplanner.R;
import com.example.stpgvacationplanner.dao.UserDAO;
import com.example.stpgvacationplanner.database.Repository;
import com.example.stpgvacationplanner.entities.User;

public class User_Registration extends AppCompatActivity {

    private Repository repository;
    private EditText txtEditNewUsername;
    private EditText txtEditNewPassword1;
    private EditText txtEditNewPassword2;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_user_registration);

        repository = new Repository(getApplication());

        ///Bind text editors.
        txtEditNewUsername = findViewById(R.id.txtEditNewUsername);
        txtEditNewPassword1 = findViewById(R.id.txtEditNewUserPass1);
        txtEditNewPassword2 = findViewById(R.id.txtEditNewUserPass2);

        Button btnSaveNewUser = findViewById(R.id.btnSaveNewUser);
        Button btnCancelNewUser = findViewById(R.id.btnCancelNewUser);

        //Check if password is empty.
        btnSaveNewUser.setOnClickListener(v->{
            String username = txtEditNewUsername.getText().toString().trim();
            String password1 = txtEditNewPassword1.getText().toString().trim();
            String password2 = txtEditNewPassword2.getText().toString().trim();

            if(password1.isEmpty()){
                txtEditNewPassword1.setError("Password is required.");
                txtEditNewPassword1.requestFocus();
                return;
            }
            else if (password2.isEmpty()) {
                txtEditNewPassword2.setError("Password is required.");
                txtEditNewPassword2.requestFocus();
                return;
            }
            else if (!password2.equals(password1)) {
                txtEditNewPassword2.setError("Passwords must match.");
                txtEditNewPassword2.requestFocus();
                return;
            }

            if (!isValidPassword(password1)) {
                txtEditNewPassword1.setError("Password must be at least 6 characters and include uppercase, lowercase, and a number");
                txtEditNewPassword1.requestFocus();
                return;
            }

            User newUser = new User();

            ///Set new user and password.
            newUser.setUsername(username);
            newUser.setPassword(password1);

            long newUserId = repository.insertUserReturnId(newUser);


            //repository.insertUser(newUser);
            Toast.makeText(this, "User registered successfully", Toast.LENGTH_SHORT).show();

            Intent intent = new Intent(User_Registration.this, User_Profile.class);
            intent.putExtra("USER_ID", (int)newUserId);
            startActivity(intent);
            finish();
        });
        btnCancelNewUser.setOnClickListener(v-> finish());
    }

    ///***
    /// Validates the password.
    /// ***
    private boolean isValidPassword(String password){
        if (password.length() < 6)
            return false;

        boolean hasUpper = false;
        boolean hasLower = false;
        boolean hasDigit = false;

        for(char c : password.toCharArray()){
            if (Character.isUpperCase(c)) hasUpper = true;
            else if (Character.isLowerCase(c)) hasLower = true;
            else if (Character.isDigit(c)) hasDigit = true;
        }
        return hasUpper && hasLower && hasDigit;
    }

    @Override
    protected void onResume(){
        super.onResume();
    }
}
