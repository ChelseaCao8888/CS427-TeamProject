package edu.uiuc.cs427app;

import android.accounts.Account;
import android.accounts.AccountManager;
import android.os.Bundle;
import android.content.Context;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

import android.database.Cursor;
import android.util.Log;
import android.content.Intent;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.genai.types.GenerateContentResponse;

import edu.uiuc.cs427app.data.DatabaseManager;
import edu.uiuc.cs427app.data.AppContract;
import edu.uiuc.cs427app.adapter.CityListAdapter;
import edu.uiuc.cs427app.llm.LlmService;
import edu.uiuc.cs427app.llm.util.JsonUtils;

public class MainActivity extends AppCompatActivity implements View.OnClickListener, CityListAdapter.OnCityActionListener {
    private Context ctx;
    private long user_id;
    private String username;
    private String selectedLayout;
    private TextView tvHeaderTitle;

    private ArrayList<String> cityNames = new ArrayList<>();

    private CityListAdapter city_adapter;

    private final Executor backgroundExecutor = Executors.newSingleThreadExecutor();

    // Getting city list from database and refresh the recyclerView with the new city list
    private void refreshCityList() {
        cityNames.clear();

        Cursor cursor = DatabaseManager.getCitiesForUser(ctx, user_id);

        if (cursor != null) {
            while (cursor.moveToNext()) {
                int columnIndex = cursor.getColumnIndex(AppContract.CityEntry.COLUMN_CITY_NAME);
                if (columnIndex != -1) {
                    String cityName = cursor.getString(columnIndex);
                    cityNames.add(cityName);
                }
            }
            cursor.close();
        }

        city_adapter.notifyDataSetChanged();
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        // Check authentication - if no username in intent, redirect to login
        Intent intent = getIntent();
        username = intent.getStringExtra("username");
        selectedLayout = intent.getStringExtra("layout");
        
        if (username == null || username.isEmpty()) {
            // No authentication, redirect to login
            Intent loginIntent = new Intent(this, LoginActivity.class);
            startActivity(loginIntent);
            finish();
            return;
        }
        
        // Get layout preference if available
        if (selectedLayout == null || selectedLayout.isEmpty()) {
            AccountManager accountManager = AccountManager.get(this);
            Account[] accounts = accountManager.getAccountsByType("edu.uiuc.cs427app");
            for (Account account : accounts) {
                if (account.name.equals(username)) {
                    selectedLayout = accountManager.getUserData(account, "layout");
                    break;
                }
            }
            if (selectedLayout == null || selectedLayout.isEmpty()) {
                selectedLayout = "Default";
            }
        }
        
        Log.d("MainActivity", "User: " + username + ", Layout: " + selectedLayout);
        
        // Generate user_id from username
        user_id = generateUserId(username);
        Log.d("MainActivity", "Generated user_id: " + user_id);
        
        // Save username and user_id to SQL database
        DatabaseManager.saveUser(this, user_id, username, selectedLayout);
        
        // Debug: Print all users in SQL database
        DatabaseManager.logAllUsers(this);
        
        setContentView(R.layout.activity_city_list); // Change layout to activity_city_list

        // Network call must be made in a background thread and not interrupt the main UI thread.
        // To be moved somewhere else; only a proof of concept at the moment to show that the API
        // call works.
        CompletableFuture<GenerateContentResponse> responseFuture = LlmService.fetchGeneratedTheme("beach");

        responseFuture
                .thenAcceptAsync(result -> {
                    String resultText = result.text();
                    Optional<Map<String, Object>> extractedJsonOptional = JsonUtils.extractJsonObject(resultText);

                    if (extractedJsonOptional.isPresent()) {
                        Map<String, Object> jsonMap = extractedJsonOptional.get();
                        Map<String, String> colorTheme = JsonUtils.keepValidColorsOrFallbackOnDefault(jsonMap);
                        Log.d("NETWORK CALL", "Extracted colorTheme: " + colorTheme.toString());
                    } else {
                        Log.w("NETWORK CALL", "Could not find or parse a valid JSON object in LLM response.");
                    }

                }, backgroundExecutor)

                .exceptionally(error -> {
                    Log.e("NETWORK CALL", "FAILURE (CompletableFuture): ", error);
                    return null;
                });

        Log.d("NETWORK CALL", "onCreate: GenAI call has been dispatched. The UI is not blocked.");

        ctx = this;
        
        // Set header title with username
        tvHeaderTitle = findViewById(R.id.tvHeaderTitle);
        tvHeaderTitle.setText("Team 406 - " + username);
        
        // Setup logout button
        Button logoutButton = findViewById(R.id.btnLogout);
        if (logoutButton == null) {
            Log.e("MainActivity", "btnLogout button not found!");
        } else {
            Log.d("MainActivity", "Logout button found, setting listener");
            logoutButton.setOnClickListener(view -> {
                Log.d("MainActivity", "Logout button clicked!");
                handleLogout();
            });
        }
        
        RecyclerView recyclerView = findViewById(R.id.rvCities);
        recyclerView.setLayoutManager(new LinearLayoutManager(ctx));

        // Create a list of cities
        city_adapter = new CityListAdapter(ctx, cityNames, this);
        recyclerView.setAdapter(city_adapter);

        Button addCityButton = findViewById(R.id.btnAddCity);
        addCityButton.setOnClickListener(this); // Add onClick listener to addCityButton

        refreshCityList();
    }
    
    private void handleLogout() {
        Log.d("MainActivity", "handleLogout() called");
        // Navigate to LoginActivity
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    @Override
    protected void onResume() {
        super.onResume();

        // Re-render city list after getting back from AddCityActivity or any other activities
        if (city_adapter != null) {
            refreshCityList();

            RecyclerView recyclerView = findViewById(R.id.rvCities);

            recyclerView.invalidate();
            recyclerView.requestLayout();
        }
    }

    // Go to AddCityActivity page after clicking Add City button
    @Override
    public void onClick(View view) {
        Intent intent = new Intent(this, AddCityActivity.class);
        intent.putExtra("username", username);  // Pass username so AddCityActivity can get user_id
        startActivity(intent);
    }

    // onClick listener for weather button in CityListAdapter
    @Override
    public void onViewWeather(int position, String cityName) {
        Log.d("MainActivity", "View Weather for: " + cityName);
    }

    // onClick listener for map button in CityListAdapter
    @Override
    public void onViewMap(int position, String cityName) {
        Log.d("MainActivity", "View Map for: " + cityName);
    }

    // onClick listener for delete button in CityListAdapter
    @Override
    public void onDeleteCity(int position, String cityName) {
        // Delete city from the database
        int rows = DatabaseManager.removeCity(ctx, user_id, cityName);

        // Re-render the city list after deletion (if there is any row affected)
        if (rows > 0) {
            refreshCityList();
        }
    }
    
    // Generate consistent user_id from username
    private long generateUserId(String username) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = md.digest(username.getBytes("UTF-8"));
            
            // Convert first 8 bytes to long
            long userId = 0;
            for (int i = 0; i < 8 && i < hashBytes.length; i++) {
                userId = (userId << 8) + (hashBytes[i] & 0xFF);
            }
            
            // Make sure it's positive
            return Math.abs(userId);
        } catch (Exception e) {
            Log.e("MainActivity", "Error generating user_id", e);
            // Fallback: use simple hash
            return Math.abs(username.hashCode());
        }
    }
}
