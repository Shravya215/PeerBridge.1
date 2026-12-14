package com.peerbridge.app.ui;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.peerbridge.app.R;
import com.peerbridge.app.auth.LoginActivity;
import com.peerbridge.app.auth.SignupActivity;
import com.peerbridge.app.ui.fragments.HomeFragment;
import com.peerbridge.app.ui.fragments.ProfileFragment;
import com.peerbridge.app.ui.fragments.ResourcesFragment;
import com.peerbridge.app.ui.fragments.SessionsFragment;
import com.peerbridge.app.ui.fragments.ToolsFragment;

public class MainActivity extends AppCompatActivity {

    private BottomNavigationView bottomNav;
    private String pendingResourceQuery;

    private final ActivityResultLauncher<String> notificationPermission =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> {
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        bottomNav = findViewById(R.id.bottomNav);
        bottomNav.setOnItemSelectedListener(item -> {
            showTab(item.getItemId());
            return true;
        });
        bottomNav.setOnItemReselectedListener(item -> {
        });

        if (savedInstanceState == null) {
            showTab(R.id.nav_home);
            showLoginMessage();
        }
        requestNotificationPermission();
    }

    private void showTab(int itemId) {
        Fragment fragment;
        if (itemId == R.id.nav_resources) {
            fragment = ResourcesFragment.newInstance(pendingResourceQuery);
            pendingResourceQuery = null;
        } else if (itemId == R.id.nav_sessions) {
            fragment = new SessionsFragment();
        } else if (itemId == R.id.nav_tools) {
            fragment = new ToolsFragment();
        } else if (itemId == R.id.nav_profile) {
            fragment = new ProfileFragment();
        } else {
            fragment = new HomeFragment();
        }
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.fragmentContainer, fragment)
                .commit();
    }

    public void openTab(int itemId) {
        bottomNav.setSelectedItemId(itemId);
    }

    public void openResources(String query) {
        pendingResourceQuery = query;
        if (bottomNav.getSelectedItemId() == R.id.nav_resources) {
            showTab(R.id.nav_resources);
        } else {
            bottomNav.setSelectedItemId(R.id.nav_resources);
        }
    }

    /** Lab Program 5: the next activity displays the "Successful Login" message from the Bundle. */
    private void showLoginMessage() {
        Bundle extras = getIntent().getExtras();
        if (extras == null || !extras.containsKey(LoginActivity.KEY_LOGIN_MESSAGE)) return;
        String user = extras.getString(SignupActivity.KEY_USERNAME);
        new MaterialAlertDialogBuilder(this)
                .setIcon(R.drawable.ic_check)
                .setTitle(extras.getString(LoginActivity.KEY_LOGIN_MESSAGE))
                .setMessage("Welcome to PeerBridge, " + user + "!\nStart sharing and learning with your peers.")
                .setPositiveButton("Let's go", null)
                .show();
    }

    private void requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                && ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS);
        }
    }
}
