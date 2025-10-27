package edu.uiuc.cs427app.auth;

import android.accounts.AbstractAccountAuthenticator;
import android.accounts.Account;
import android.accounts.AccountAuthenticatorResponse;
import android.accounts.NetworkErrorException;
import android.content.Context;
import android.os.Bundle;

public class AppAuthenticator extends AbstractAccountAuthenticator {

    private final Context mContext;

    public AppAuthenticator(Context context) {
        super(context);
        mContext = context;
    }

    @Override
    public Bundle editProperties(AccountAuthenticatorResponse response, String accountType) {
        Bundle bundle = new Bundle();
        bundle.putString(android.accounts.AccountManager.KEY_ERROR_MESSAGE, "not supported");
        return bundle;
    }

    @Override
    public Bundle addAccount(AccountAuthenticatorResponse response, String accountType,
                             String authTokenType, String[] requiredFeatures, Bundle options)
            throws NetworkErrorException {
        
        // Account creation is handled by LoginActivity
        Bundle bundle = new Bundle();
        bundle.putString(android.accounts.AccountManager.KEY_ERROR_MESSAGE, "not supported");
        return bundle;
    }

    @Override
    public Bundle confirmCredentials(AccountAuthenticatorResponse response, Account account,
                                     Bundle options) throws NetworkErrorException {
        // Return a bundle indicating that credentials are already confirmed
        Bundle bundle = new Bundle();
        bundle.putBoolean(android.accounts.AccountManager.KEY_BOOLEAN_RESULT, true);
        return bundle;
    }

    @Override
    public Bundle getAuthToken(AccountAuthenticatorResponse response, Account account,
                               String authTokenType, Bundle options)
            throws NetworkErrorException {
        
        // Check if account exists
        android.accounts.AccountManager am = android.accounts.AccountManager.get(mContext);
        Account[] accounts = am.getAccountsByType("edu.uiuc.cs427app");
        
        for (Account acc : accounts) {
            if (acc.equals(account)) {
                // Account exists, return token
                Bundle bundle = new Bundle();
                bundle.putString(android.accounts.AccountManager.KEY_ACCOUNT_NAME, account.name);
                bundle.putString(android.accounts.AccountManager.KEY_ACCOUNT_TYPE, account.type);
                bundle.putString(android.accounts.AccountManager.KEY_AUTHTOKEN, "dummy_auth_token");
                return bundle;
            }
        }
        
        // Account doesn't exist
        Bundle bundle = new Bundle();
        bundle.putString(android.accounts.AccountManager.KEY_ERROR_MESSAGE, "Account not found");
        return bundle;
    }

    @Override
    public String getAuthTokenLabel(String authTokenType) {
        return "Auth Token";
    }

    @Override
    public Bundle updateCredentials(AccountAuthenticatorResponse response, Account account,
                                    String authTokenType, Bundle options)
            throws NetworkErrorException {
        Bundle bundle = new Bundle();
        bundle.putString(android.accounts.AccountManager.KEY_ERROR_MESSAGE, "not supported");
        return bundle;
    }

    @Override
    public Bundle hasFeatures(AccountAuthenticatorResponse response, Account account,
                             String[] features) throws NetworkErrorException {
        Bundle bundle = new Bundle();
        bundle.putBoolean(android.accounts.AccountManager.KEY_BOOLEAN_RESULT, false);
        return bundle;
    }
}

