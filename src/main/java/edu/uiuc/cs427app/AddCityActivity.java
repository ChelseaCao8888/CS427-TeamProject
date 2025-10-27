package edu.uiuc.cs427app;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import edu.uiuc.cs427app.data.DatabaseManager;

public class AddCityActivity extends AppCompatActivity implements View.OnClickListener {

    private Context ctx = this;

    private long user_id;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.dialog_add_city); // Set layout to dialog_add_city.xml

        // Get username from Intent
        String username = getIntent().getStringExtra("username");
        
        // Get user_id from database
        if (username != null && !username.isEmpty()) {
            user_id = DatabaseManager.getUserIdByUsername(this, username);
            Log.d("AddCityActivity", "Using user_id: " + user_id + " for user: " + username);
        } else {
            user_id = 100;  // Fallback
            Log.w("AddCityActivity", "No username, using default user_id: 100");
        }

        // Connect buttons with the layout ID
        Button confirmBtn = findViewById(R.id.btnConfirmAdd);
        Button cancelBtn = findViewById(R.id.btnCancelAdd);
        confirmBtn.setOnClickListener(this);
        cancelBtn.setOnClickListener(this);
    }

    // Handling add city / submit button
    @Override
    public void onClick(View view) {
        if (view.getId() == R.id.btnConfirmAdd) {
            // Get cityName from textView / text form
            EditText cityForm = findViewById(R.id.etNewCity);
            String newCity = cityForm.getText().toString();

            if (!newCity.isEmpty()) {
                // Add city to database
                long cityId = DatabaseManager.addCity(ctx, user_id, newCity);
            } else {
                Toast.makeText(ctx, "Please enter a city name", Toast.LENGTH_SHORT).show();
                return;
            }
        }

        finish();
    }
}
