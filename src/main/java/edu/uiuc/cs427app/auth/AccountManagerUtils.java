package edu.uiuc.cs427app.auth;

import android.accounts.Account;
import android.accounts.AccountManager;
import android.content.Context;
import android.util.Log;

import java.util.ArrayList;
import java.util.List;

// Helpers for working with AccountManager
public class AccountManagerUtils {
    
    private static final String ACCOUNT_TYPE = "edu.uiuc.cs427app";
    private static final String TAG = "AccountManagerUtils";
    
    // Get list of all usernames
    public static List<String> getAllAccountNames(Context context) {
        List<String> accountNames = new ArrayList<>();
        AccountManager accountManager = AccountManager.get(context);
        Account[] accounts = accountManager.getAccountsByType(ACCOUNT_TYPE);
        
        for (Account account : accounts) {
            accountNames.add(account.name);
        }
        
        return accountNames;
    }
    
    // Dump all account info to logcat (useful for debugging)
    public static void logAllAccounts(Context context) {
        AccountManager accountManager = AccountManager.get(context);
        Account[] accounts = accountManager.getAccountsByType(ACCOUNT_TYPE);
        
        Log.d(TAG, "=== All Registered Accounts ===");
        Log.d(TAG, "Total accounts: " + accounts.length);
        
        for (Account account : accounts) {
            Log.d(TAG, "Account: " + account.name);
            Log.d(TAG, "  Type: " + account.type);
            
            String layout = accountManager.getUserData(account, "layout");
            Log.d(TAG, "  Layout: " + layout);
        }
        
        Log.d(TAG, "==============================");
    }
    
    // Check if username already exists
    public static boolean accountExists(Context context, String username) {
        AccountManager accountManager = AccountManager.get(context);
        Account[] accounts = accountManager.getAccountsByType(ACCOUNT_TYPE);
        
        for (Account account : accounts) {
            if (account.name.equals(username)) {
                return true;
            }
        }
        
        return false;
    }
    
    // Get specific user data
    public static String getUserData(Context context, String username, String key) {
        AccountManager accountManager = AccountManager.get(context);
        Account[] accounts = accountManager.getAccountsByType(ACCOUNT_TYPE);
        
        for (Account account : accounts) {
            if (account.name.equals(username)) {
                return accountManager.getUserData(account, key);
            }
        }
        
        return null;
    }
    
    // Update user data
    public static boolean updateUserData(Context context, String username, String key, String value) {
        AccountManager accountManager = AccountManager.get(context);
        Account[] accounts = accountManager.getAccountsByType(ACCOUNT_TYPE);
        
        for (Account account : accounts) {
            if (account.name.equals(username)) {
                accountManager.setUserData(account, key, value);
                return true;
            }
        }
        
        return false;
    }
    
    // Get all info about one specific account
    public static AccountInfo getAccountInfo(Context context, String username) {
        AccountManager accountManager = AccountManager.get(context);
        Account[] accounts = accountManager.getAccountsByType(ACCOUNT_TYPE);
        
        for (Account account : accounts) {
            if (account.name.equals(username)) {
                return new AccountInfo(
                    account.name,
                    account.type,
                    accountManager.getUserData(account, "layout"),
                    accountManager.getUserData(account, "created_date")
                );
            }
        }
        
        return null;
    }
    
    // Print one account's details to logcat
    public static void printAccountDetails(Context context, String username) {
        AccountInfo info = getAccountInfo(context, username);
        
        if (info != null) {
            Log.d(TAG, "========== Account Details ==========");
            Log.d(TAG, "Username: " + info.username);
            Log.d(TAG, "Type: " + info.type);
            Log.d(TAG, "Layout: " + (info.layout != null ? info.layout : "Not set"));
            Log.d(TAG, "=====================================");
        } else {
            Log.d(TAG, "Account not found: " + username);
        }
    }
    
    // Holds all info about one account
    public static class AccountInfo {
        public final String username;
        public final String type;
        public final String layout;
        public final String createdDate;
        
        public AccountInfo(String username, String type, String layout, String createdDate) {
            this.username = username;
            this.type = type;
            this.layout = layout;
            this.createdDate = createdDate;
        }
        
        @Override
        public String toString() {
            return "AccountInfo{" +
                    "username='" + username + '\'' +
                    ", type='" + type + '\'' +
                    ", layout='" + layout + '\'' +
                    ", createdDate='" + createdDate + '\'' +
                    '}';
        }
    }
}


