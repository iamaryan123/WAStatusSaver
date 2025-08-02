package com.appntox.statussavermax;

import android.Manifest;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.app.ActivityCompat;

import com.appntox.statussavermax.util.SharedPrefs;
import com.appntox.statussavermax.util.Utils;
public class SplashActivity extends AppCompatActivity {

    private static final long SPLASH_DELAY = 3000; // Splash screen delay time in milliseconds
//    String[] permissionsList = new String[]{Manifest.permission.READ_EXTERNAL_STORAGE,
//            Manifest.permission.WRITE_EXTERNAL_STORAGE};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            getWindow().setStatusBarColor(getResources().getColor(R.color.your_status_bar_color));
        }

        AppCompatDelegate.setDefaultNightMode(SharedPrefs.getAppNightDayMode(this));

        Utils.setLanguage(SplashActivity.this, SharedPrefs.getLang(SplashActivity.this));
//        if (Utils.hasPermissions(this, permissionsList)) {
//            new Handler().postDelayed(() -> {
//                ActivityCompat.requestPermissions(this,  Utils.permissions, Utils.perRequest);
//            }, 400);
//        } else {
//
//        }

        gotoNext();
        Animation fadeInAnimation = AnimationUtils.loadAnimation(this, R.anim.fade_in);
        ImageView logo = findViewById(R.id.icon);
        logo.startAnimation(fadeInAnimation);
        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                Intent intent = new Intent(SplashActivity.this, MainActivity.class);
                startActivity(intent);
                finish();
            }
        }, SPLASH_DELAY);
    }

    void gotoNext() {
        new Handler().postDelayed(() -> {
            startActivity(new Intent(SplashActivity.this, MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP));
            finish();
        }, 600);
    }

    @Override
    public void onBackPressed() {
    }

//     @Override
//     public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
//         super.onRequestPermissionsResult(requestCode, permissions, grantResults);
//         if (requestCode == Utils.perRequest) {
//             if (Utils.hasPermissions(this, permissionsList)) {
//                 ActivityCompat.requestPermissions(this,  Utils.permissions, Utils.perRequest);
//             } else {
//                 gotoNext();
//             }
//         }
//     }

}
