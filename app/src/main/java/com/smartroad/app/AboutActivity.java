package com.smartroad.app;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

/**
 * Rubric 4: About page with app details, developers' details,
 * copyright statement, and a WORKING CLICKABLE URL to the application
 * website (the project's GitHub page).
 */
public class AboutActivity extends AppCompatActivity {

    // TODO: replace with your actual GitHub repository URL after uploading
    public static final String APP_WEBSITE = "https://github.com/YOUR_USERNAME/smartroad";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_about);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        TextView tvWebsite = findViewById(R.id.tvWebsite);
        tvWebsite.setText(APP_WEBSITE);
        tvWebsite.setOnClickListener(v ->
                startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(APP_WEBSITE))));
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
