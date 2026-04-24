package com.example.stpgvacationplanner.UI;

import android.Manifest;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Switch;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.example.stpgvacationplanner.R;
import com.example.stpgvacationplanner.database.Repository;
import com.example.stpgvacationplanner.entities.UserProfile;

public class User_Profile  extends AppCompatActivity {
    private static final int PICK_IMAGE_REQUEST = 100;
    private static final int CAMERA_REQUEST = 101;
    private static final int CAMERA_PERMISSION_REQUEST = 102;

    private Repository repository;

    private ImageView profileImageView;
    private EditText editFirstName, editLastName, editEmail, editPhone;
    private Switch switchDarkMode;
    private SharedPreferences sharedPreferences;
    private Button btnSelectFromGallery, btnTakePhoto, btnSaveProfileChanges, btnCancelProfileChanges;

    private String selectedImageUriString = null;

    private static final String PREFS_NAME = "app_settings";
    private static final String DARK_MODE_KEY = "dark_mode";

    //ASN Temporary: Replace this with the logged-in user id
    private int currentUserId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_user_profile);

        repository = new Repository(getApplication());

        profileImageView = findViewById(R.id.ivProfilePicture);
        editFirstName = findViewById(R.id.txtEditFirstName);
        editLastName = findViewById(R.id.txtEditLastName);
        editEmail = findViewById(R.id.txtEditEmail);
        editPhone = findViewById(R.id.txtEditPhone);
        btnSelectFromGallery = findViewById(R.id.btnSelectFromGallery);
        btnTakePhoto = findViewById(R.id.btnTakePhoto);
        btnSaveProfileChanges = findViewById(R.id.btnSaveProfileChanges);
        switchDarkMode = findViewById(R.id.switchDarkMode);
        btnCancelProfileChanges = findViewById(R.id.btnCancelProfileChanges);

        btnSelectFromGallery.setOnClickListener(v -> openGallery());
        btnTakePhoto.setOnClickListener(v -> checkCameraPermissionAndOpenCamera());
        btnSaveProfileChanges.setOnClickListener(v -> saveProfile());
        btnCancelProfileChanges.setOnClickListener(v->{
            setResult(RESULT_CANCELED);
            finish();
        });
        switchDarkMode = findViewById(R.id.switchDarkMode);
        sharedPreferences = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);

        boolean isDarkMode = sharedPreferences.getBoolean(DARK_MODE_KEY, false);

        //Set switch position
        switchDarkMode.setChecked(isDarkMode);

        switchDarkMode.setOnCheckedChangeListener((buttonView, isChecked) -> {
            sharedPreferences.edit()
                    .putBoolean(DARK_MODE_KEY, isChecked)
                    .apply();

            if (isChecked) {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
            } else {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
            }
        });

        currentUserId = getIntent().getIntExtra("USER_ID", -1);

        if(currentUserId == -1){
            Toast.makeText(this, "User ID was not found.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        loadProfile();
    }

    private void loadProfile() {
        UserProfile profile = repository.getProfileByUserId(currentUserId);

        if (profile != null) {
            editFirstName.setText(profile.getFirstName());
            editLastName.setText(profile.getLastName());
            editEmail.setText(profile.getEmail());
            editPhone.setText(profile.getPhone());

            if (profile.getImageUri() != null && !profile.getImageUri().isEmpty()) {
                selectedImageUriString = profile.getImageUri();
                profileImageView.setImageURI(Uri.parse(selectedImageUriString));
            }
            else{
                profileImageView.setImageResource(R.drawable.default_profile);
            }
        }
        else{
            profileImageView.setImageResource(R.drawable.default_profile);
        }
    }

    private void saveProfile() {
        String firstName = editFirstName.getText().toString().trim();
        String lastName = editLastName.getText().toString().trim();
        String email = editEmail.getText().toString().trim();
        String phone = editPhone.getText().toString().trim();

        UserProfile profile = new UserProfile(
                currentUserId,
                firstName,
                lastName,
                email,
                phone,
                selectedImageUriString
        );
        repository.saveUserProfile(profile);
        Toast.makeText(this, "Profile saved.", Toast.LENGTH_SHORT).show();
        finish();
    }

    private void openGallery() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        startActivityForResult(intent, PICK_IMAGE_REQUEST);
    }

    private void checkCameraPermissionAndOpenCamera() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                != PackageManager.PERMISSION_GRANTED) {

            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.CAMERA},
                    CAMERA_PERMISSION_REQUEST);
        } else {
            openCamera();
        }
    }

    private void openCamera() {
        Intent cameraIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        startActivityForResult(cameraIntent, CAMERA_REQUEST);
    }

   @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull  int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if(requestCode == CAMERA_PERMISSION_REQUEST){
            if(grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED){
                openCamera();
            }
            else{
                Toast.makeText(this, "Camera permission denied.", Toast.LENGTH_SHORT).show();
            }
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data){
       super.onActivityResult(requestCode, resultCode, data);
        if(resultCode == RESULT_OK && data != null){
            if(requestCode == PICK_IMAGE_REQUEST){
                Uri imageUri = data.getData();
                if (imageUri != null){
                    selectedImageUriString = imageUri.toString();
                    profileImageView.setImageURI(imageUri);
                } else if (requestCode == CAMERA_REQUEST) {
                    Bundle extras = data.getExtras();
                    if(extras != null){
                        Object imageBitmap = extras.get("data");
                        if (imageBitmap  instanceof android.graphics.Bitmap){
                            android.graphics.Bitmap bitmap = (android.graphics.Bitmap) imageBitmap;
                            profileImageView.setImageBitmap(bitmap);
                        }
                    }

                }
            }
        }
    }
}

