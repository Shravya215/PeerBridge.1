package com.peerbridge.app.ui;

import android.os.Bundle;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.peerbridge.app.R;
import com.peerbridge.app.util.Ui;

public class AboutSdgActivity extends AppCompatActivity {

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_about_sdg);
        Ui.setupToolbar(this, "About & SDGs");
    }
}
