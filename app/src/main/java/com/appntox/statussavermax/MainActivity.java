package com.appntox.statussavermax;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.widget.SwitchCompat;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentPagerAdapter;
import androidx.viewpager.widget.ViewPager;

import android.annotation.SuppressLint;
import android.app.Dialog;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.IntentSender;
import android.content.pm.PackageManager;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.bumptech.glide.Glide;

import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdView;
import com.google.android.gms.ads.FullScreenContentCallback;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.gms.ads.interstitial.InterstitialAd;
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.tabs.TabLayout;

import com.appntox.statussavermax.font.FontActivity;
import com.appntox.statussavermax.fragment.RecentWapp;
import com.appntox.statussavermax.fragment.RecentWappBus;
import com.appntox.statussavermax.util.SharedPrefs;
import com.appntox.statussavermax.util.Utils;
import com.appntox.statussavermax.waweb.WAWebActivity;
import com.google.android.play.core.appupdate.AppUpdateInfo;
import com.google.android.play.core.appupdate.AppUpdateManager;
import com.google.android.play.core.appupdate.AppUpdateManagerFactory;
import com.google.android.play.core.install.InstallStateUpdatedListener;
import com.google.android.play.core.install.model.AppUpdateType;
import com.google.android.play.core.install.model.InstallStatus;
import com.google.android.play.core.install.model.UpdateAvailability;
import com.google.firebase.analytics.FirebaseAnalytics;
import com.google.firebase.remoteconfig.FirebaseRemoteConfig;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import com.appntox.statussavermax.R;
import slidingrootnav.SlidingRootNav;
import slidingrootnav.SlidingRootNavBuilder;

public class MainActivity extends AppCompatActivity {
    public static final String KEY_UPDATE_REQUIRED = "flexible_update_required";
    private FirebaseAnalytics mFirebaseAnalytics;
    private SlidingRootNav slidingRootNav;
    ImageView whatsIV, navIV, nTop;
    LinearLayout nWapp, nWbapp, nSaved, nLang, nShare, nRate, nPrivacy, nMore, nHow, nWeb, nChat, nFont;
    RelativeLayout nDark,forsnack;
    ImageView niWapp, niWbapp, niSaved,niDark, niLang, niShare, niRate, niPrivacy, niMore, niHow, niWeb, niChat, niFont;
    TextView ntWapp, ntWbapp, ntSaved, ntDark, ntLang, ntShare, ntRate, ntPrivacy, ntMore, ntHow, ntWeb, ntChat, ntFont;
    SwitchCompat modeSwitch;
    TabLayout tabLayout;
    ViewPager viewPager;
    String[] tabs;
    Dialog dialog, dialogLang;
    private InterstitialAd interstitialAd;
    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        mFirebaseAnalytics = FirebaseAnalytics.getInstance(this);
        Utils.setLanguage(MainActivity.this, SharedPrefs.getLang(MainActivity.this));
        setContentView(R.layout.activity_main);
        InAppUpdateFunction();
        viewPager = findViewById(R.id.viewpager);
        setupViewPager(viewPager);
        getWindow().setStatusBarColor(getResources().getColor(R.color.your_status_bar_color));
        AdView mAdView = findViewById(R.id.adView);
        AdRequest adRequest = new AdRequest.Builder().build();
        mAdView.loadAd(adRequest);
        // Load Interstitial Ad
        loadInterstitialAd();
        tabs = new String[2];
        tabs[0] = getResources().getString(R.string.wapp);
        tabs[1] = getResources().getString(R.string.wbapp);
        tabLayout = findViewById(R.id.tablayout);
        tabLayout.setupWithViewPager(viewPager);
        for (int i = 0; i < tabLayout.getTabCount(); i++) {
            TabLayout.Tab tab = tabLayout.getTabAt(i);
            tab.setCustomView(getTabViewUn(i));
        }
        setupTabIcons();
        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                viewPager.setCurrentItem(tab.getPosition());
                TabLayout.Tab tabs = tabLayout.getTabAt(tab.getPosition());
                tabs.setCustomView(null);
                tabs.setCustomView(getTabView(tab.getPosition()));
                if (tab.getPosition() == 0) {
                    if (isOpenWapp) {
                        isOpenWapp = false;
                        if (!SharedPrefs.getWATree(MainActivity.this).equals("")) {
                            ((RecentWapp) MainActivity.this.getSupportFragmentManager().findFragmentByTag("android:switcher:" + viewPager.getId() + ":" + tab.getPosition())).populateGrid();
                        }
                    }
                }
                if (tab.getPosition() == 1) {
                    if (isOpenWbApp) {
                        isOpenWbApp = false;
                        if (!SharedPrefs.getWBTree(MainActivity.this).equals("")) {
                            ((RecentWappBus) MainActivity.this.getSupportFragmentManager().findFragmentByTag("android:switcher:" + viewPager.getId() + ":" + tab.getPosition())).populateGrid();
                        }
                    }
                }
            }
            @Override
            public void onTabUnselected(TabLayout.Tab tab) {
                TabLayout.Tab tabs = tabLayout.getTabAt(tab.getPosition());
                tabs.setCustomView(null);
                tabs.setCustomView(getTabViewUn(tab.getPosition()));
            }
            @Override
            public void onTabReselected(TabLayout.Tab tab) {
            }
        });
        navIV = findViewById(R.id.navIV);
        navIV.setOnClickListener(v -> {
                        slidingRootNav.openMenu(true);
      });

        slidingRootNav = new SlidingRootNavBuilder(this)
                .withMenuOpened(false)
                .withContentClickableWhenMenuOpened(false)
                .withSavedState(savedInstanceState)
                .withMenuLayout(R.layout.menu_left_drawer)
                .inject();
        nTop = findViewById(R.id.nTop);
        Glide.with(this)
                .load(R.drawable.mtp)
                .into(nTop);

       initDrawer();

        wAppAlert();
        whatsIV = findViewById(R.id.whatsIV);
        whatsIV.setOnClickListener(v -> {
            dialog.show();
        });
        langAlert();
    }

    private InterstitialAd mInterstitialAd;

    private void loadInterstitialAd() {
        AdRequest adRequest = new AdRequest.Builder().build();

        InterstitialAd.load(this, "ca-app-pub-3940256099942544/1033173712", adRequest,
                new InterstitialAdLoadCallback() {
                    @Override
                    public void onAdLoaded(@NonNull InterstitialAd interstitialAd) {
                        mInterstitialAd = interstitialAd;
                    }

                    @Override
                    public void onAdFailedToLoad(@NonNull LoadAdError loadAdError) {
                        mInterstitialAd = null;
                    }
                });
    }
    private void InAppUpdateFunction() {
        AppUpdateManager appUpdateManager;
        Task<AppUpdateInfo> appUpdateInfoTask;
        appUpdateManager = AppUpdateManagerFactory.create(getApplicationContext());
        appUpdateInfoTask  = appUpdateManager.getAppUpdateInfo();

        appUpdateInfoTask.addOnSuccessListener(appUpdateInfo -> {
            if(appUpdateInfo.updateAvailability() == UpdateAvailability.UPDATE_AVAILABLE)
            {
                final FirebaseRemoteConfig firebaseRemoteConfig = FirebaseRemoteConfig.getInstance();
                Map<String, Object> remoteConfigDefaults = new HashMap();
                remoteConfigDefaults.put(KEY_UPDATE_REQUIRED, false);
                firebaseRemoteConfig.setDefaultsAsync(remoteConfigDefaults);
                firebaseRemoteConfig.fetch(5) // fetch every minutes
                        .addOnCompleteListener(new OnCompleteListener<Void>() {
                            @Override
                            public void onComplete(@NonNull Task<Void> task) {
                                if (task.isSuccessful()) {
                                    Log.d("onComplete", "remote config is fetched.");
                                    firebaseRemoteConfig.activate();
                                }
                            }
                        });
                boolean funValue = check();
                if(funValue == true)
                {
                    Log.d(" checkFlexibleUpdate", String.valueOf(funValue));

                    checkFlexibleUpdate(appUpdateInfo,appUpdateManager, appUpdateInfoTask);


                }
                else{
                    Log.d(" checkForceUpdate", String.valueOf(funValue));
                    checkForceUpdate(appUpdateInfo,appUpdateManager, appUpdateInfoTask);
                }
            }
            else
            {Log.d("UpdateAvailability", "There's no update");}
        }).addOnFailureListener(new OnFailureListener() {
            @Override
            public void onFailure(@NonNull Exception e) {
                Log.d("UpdateAvailability", e.getMessage());
            }
        });
    }
    public boolean check() {
        final FirebaseRemoteConfig remoteConfig = FirebaseRemoteConfig.getInstance();
        boolean whatTypeOfUpdate;
        Log.d("myapppppppppp", "in check function");

        {
            whatTypeOfUpdate = remoteConfig.getBoolean(KEY_UPDATE_REQUIRED);
            Log.d("whatTypeOfUpdate", String.valueOf(whatTypeOfUpdate));

        }
        return whatTypeOfUpdate;
    }
    private void checkFlexibleUpdate(AppUpdateInfo appUpdateInfo, AppUpdateManager appUpdateManager, Task<AppUpdateInfo> appUpdateInfoTask) {
        InstallStateUpdatedListener listener = installState -> {
            if (installState.installStatus() == InstallStatus.DOWNLOADED)
            {if (appUpdateManager != null) {
                    appUpdateManager.completeUpdate();
                }
                Toast.makeText(getApplicationContext(), "Downloaded Update Successfully ", Toast.LENGTH_LONG).show();
            }
            else if (installState.installStatus() == InstallStatus.DOWNLOADING) {
                Toast.makeText(getApplicationContext(), "Downloading Update ", Toast.LENGTH_LONG).show();
            }
            else if (installState.installStatus() == InstallStatus.FAILED)
            {
                popupSnackBarForfAILEDUpdate();
            }
        };
        appUpdateManager.registerListener(listener);
        try {
            appUpdateManager.startUpdateFlowForResult(appUpdateInfo, AppUpdateType.FLEXIBLE, MainActivity.this, 123);
        } catch (IntentSender.SendIntentException e) {
            e.printStackTrace();
            Log.d("UpdateError", "onSuccess: " + e.getMessage());
        }
        appUpdateInfoTask.addOnFailureListener(new OnFailureListener() {
            @Override
            public void onFailure(@NonNull Exception e) {
                Log.d("onFailure", "onFailure: " + e.getMessage());

            }
        });
    }
    private void checkForceUpdate(AppUpdateInfo appUpdateInfo, AppUpdateManager appUpdateManager, Task<AppUpdateInfo> appUpdateInfoTask) {
        try {
            appUpdateManager.startUpdateFlowForResult(appUpdateInfo, AppUpdateType.IMMEDIATE, MainActivity.this, 123);
        } catch (IntentSender.SendIntentException e) {
            e.printStackTrace();
            Log.d("ÜpdateError", "onSuccess: " + e.toString());
        }

        appUpdateInfoTask.addOnFailureListener(new OnFailureListener() {
            @Override
            public void onFailure(@NonNull Exception e) {
                Log.d("onFailure", "onFailure: " + e.getMessage());

            }
        });
    }
    private void popupSnackBarForfAILEDUpdate() {
        Snackbar.make(forsnack, "Update Failed!", Snackbar.LENGTH_INDEFINITE)
                .setActionTextColor(getResources().getColor(R.color.purple_500))
                .show();
    }

    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 123) {
            if (resultCode == RESULT_CANCELED) {
                Toast.makeText(getApplicationContext(), "Update canceled by user!  " , Toast.LENGTH_LONG).show();
            } else if (resultCode == RESULT_OK) {
                Toast.makeText(getApplicationContext(),"Update is starting!  " , Toast.LENGTH_LONG).show();}
            else {
                Toast.makeText(getApplicationContext(), "Update Failed!  " , Toast.LENGTH_LONG).show();
            }
        }
    }

    @Override
    protected void onResume() {
        super.onResume();

    }
    @Override
    protected void onPause() {
        super.onPause();
    }

    boolean isOpenWapp = false, isOpenWbApp = false;
    void wAppAlert() {
        dialog = new Dialog(MainActivity.this);
        dialog.setContentView(R.layout.popup_lay);

        dialog.getWindow().setBackgroundDrawable(
                new ColorDrawable(android.graphics.Color.TRANSPARENT));

        RelativeLayout btnWapp = dialog.findViewById(R.id.btn_wapp);
        RelativeLayout btnWappBus = dialog.findViewById(R.id.btn_wapp_bus);

        btnWapp.setOnClickListener(arg0 -> {
            try {
                isOpenWapp = true;
                startActivity(getPackageManager().getLaunchIntentForPackage("com.whatsapp"));
            } catch (Exception e) {
                e.printStackTrace();
                Toast.makeText(MainActivity.this, "Please Install WhatsApp For Download Status!!!!!", Toast.LENGTH_SHORT).show();
            }
            dialog.dismiss();

        });

        btnWappBus.setOnClickListener(arg0 -> {
            try {
                isOpenWbApp = true;
                startActivity(getPackageManager().getLaunchIntentForPackage("com.whatsapp.w4b"));
            } catch (Exception e) {
                e.printStackTrace();
                Toast.makeText(MainActivity.this, "Please Install WhatsApp Business For Download Status!!!!!", Toast.LENGTH_SHORT).show();
            }
            dialog.dismiss();

        });
    }


      void langAlert() {
        dialogLang = new Dialog(MainActivity.this);
        dialogLang.setContentView(R.layout.lang_lay);

        dialogLang.getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));
        TextView txtEn = dialogLang.findViewById(R.id.txt_en);
        TextView txtHi = dialogLang.findViewById(R.id.txt_hi);
        TextView txtAr = dialogLang.findViewById(R.id.txt_ar);
        txtEn.setOnClickListener(arg0 -> {
            SharedPrefs.setWATree(MainActivity.this,"eng");
            SharedPrefs.setLang(MainActivity.this, "en");
            dialogLang.dismiss();
            refresh();
        });
        txtHi.setOnClickListener(arg0 -> {
            SharedPrefs.setLang(MainActivity.this, "hi");
            dialogLang.dismiss();
            refresh();
        });
        txtAr.setOnClickListener(arg0 -> {
            SharedPrefs.setLang(MainActivity.this, "ar");
            dialogLang.dismiss();
            refresh();
        });

    }
    void refresh() {
        finish();
        startActivity(getIntent());
    }
    @Override
    protected void onDestroy() {
        super.onDestroy();
    }

    ViewPagerAdapter adapter;

    private void setupViewPager(ViewPager viewPager) {
        adapter = new ViewPagerAdapter(
                getSupportFragmentManager());

        adapter.addFragment(new RecentWapp(), "Whatsapp");
        adapter.addFragment(new RecentWappBus(), "WA Business");
        viewPager.setAdapter(adapter);
    }
    static class ViewPagerAdapter extends FragmentPagerAdapter {
        private final List<Fragment> mFragmentList = new ArrayList<>();
        private final List<String> mFragmentTitleList = new ArrayList<>();

        public ViewPagerAdapter(FragmentManager fm) {
            super(fm);
        }

        @Override
        public Fragment getItem(int arg0) {
            return this.mFragmentList.get(arg0);
        }

        @Override
        public int getCount() {
            return this.mFragmentList.size();
        }

        public void addFragment(Fragment fragment, String title) {
            this.mFragmentList.add(fragment);
            this.mFragmentTitleList.add(title);
        }

        @Override
        public CharSequence getPageTitle(int position) {
            return this.mFragmentTitleList.get(position);
        }
    }
    private void setupTabIcons() {
        View v = LayoutInflater.from(this).inflate(R.layout.custom_tab, null);
        TextView txt = v.findViewById(R.id.tab);
        txt.setText(tabs[0]);
        txt.setTextColor(getResources().getColor(R.color.tab_txt_press));
        txt.setBackgroundResource(R.drawable.tab);
        FrameLayout.LayoutParams tabp = new FrameLayout.LayoutParams(getResources().getDisplayMetrics().widthPixels * 438 / 1080,
                getResources().getDisplayMetrics().heightPixels * 140 / 1920);
        txt.setLayoutParams(tabp);
    }
    public View getTabView(int pos) {
        View v = LayoutInflater.from(MainActivity.this).inflate(R.layout.custom_tab, null);
        TextView txt = v.findViewById(R.id.tab);
        txt.setText(tabs[pos]);
        txt.setTextColor(getResources().getColor(R.color.tab_txt_press));
        txt.setBackgroundResource(R.drawable.tab);
        FrameLayout.LayoutParams tab = new FrameLayout.LayoutParams(getResources().getDisplayMetrics().widthPixels * 438 / 1080,
                getResources().getDisplayMetrics().heightPixels * 140 / 1920);
        txt.setLayoutParams(tab);
        return v;
    }

    public View getTabViewUn(int pos) {
        View v = LayoutInflater.from(MainActivity.this).inflate(R.layout.custom_tab, null);
        TextView txt = v.findViewById(R.id.tab);
        txt.setText(tabs[pos]);
        txt.setTextColor(getResources().getColor(R.color.tab_txt_unpress));
        txt.setBackgroundResource(R.drawable.unpress_tab);
        FrameLayout.LayoutParams tab = new FrameLayout.LayoutParams(getResources().getDisplayMetrics().widthPixels * 438 / 1080,
                getResources().getDisplayMetrics().heightPixels * 140 / 1920);
        txt.setLayoutParams(tab);
        return v;
    }

    public void initDrawer() {
        nWapp = findViewById(R.id.nWapp);
        nSaved = findViewById(R.id.nSaved);
        nDark = findViewById(R.id.nDark);
        nShare = findViewById(R.id.nShare);
        nHow = findViewById(R.id.nHow);
        nWeb = findViewById(R.id.nWeb);
        nChat = findViewById(R.id.nChat);
        nFont = findViewById(R.id.nFont);

        niWapp = findViewById(R.id.niWapp);
      //niWbapp = findViewById(R.id.niWbapp);
        niSaved = findViewById(R.id.niSaved);
        niDark = findViewById(R.id.niDark);

        niShare = findViewById(R.id.niShare);

        niHow = findViewById(R.id.niHow);
        niWeb = findViewById(R.id.niWeb);
        niChat = findViewById(R.id.niChat);
        niFont = findViewById(R.id.niFont);

        ntWapp = findViewById(R.id.ntWapp);
        ntSaved = findViewById(R.id.ntSaved);
        ntDark = findViewById(R.id.ntDark);
        ntShare = findViewById(R.id.ntShare);
     ;
        ntHow = findViewById(R.id.ntHow);
        ntWeb = findViewById(R.id.ntWeb);
        ntChat = findViewById(R.id.ntChat);
        ntFont = findViewById(R.id.ntFont);
        nWapp.setOnClickListener(new ClickListener());
        nSaved.setOnClickListener(new ClickListener());
        nDark.setOnClickListener(new ClickListener());
//        nLang.setOnClickListener(new ClickListener());
    //    nShare.setOnClickListener(new ClickListener());
      //  nRate.setOnClickListener(new ClickListener());
   //     nPrivacy.setOnClickListener(new ClickListener());
    //    nMore.setOnClickListener(new ClickListener());
        nHow.setOnClickListener(new ClickListener());
        nWeb.setOnClickListener(new ClickListener());
        nChat.setOnClickListener(new ClickListener());
        nFont.setOnClickListener(new ClickListener());

        modeSwitch = findViewById(R.id.modeSwitch);
        int mode = SharedPrefs.getAppNightDayMode(this);
        if (mode == AppCompatDelegate.MODE_NIGHT_YES) {
            modeSwitch.setChecked(true);
        } else {
            modeSwitch.setChecked(false);
        }
        modeSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
                SharedPrefs.setInt(this, SharedPrefs.PREF_NIGHT_MODE, AppCompatDelegate.MODE_NIGHT_YES);
            } else {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
                SharedPrefs.setInt(this, SharedPrefs.PREF_NIGHT_MODE, AppCompatDelegate.MODE_NIGHT_NO);
            }
        });
    }

    void setUnpress() {
        setPress(niWapp, ntWapp, R.color.drawer_unpress);
        setPress(niSaved, ntSaved, R.color.drawer_unpress);
        setPress(niSaved, ntSaved, R.color.drawer_unpress);
        setPress(niHow, ntHow, R.color.drawer_unpress);
        setPress(niWeb, ntWeb, R.color.drawer_unpress);
        setPress(niChat, ntChat, R.color.drawer_unpress);
        setPress(niFont, ntFont, R.color.drawer_unpress);
    }
    void setPress(ImageView imageView, TextView textView, int color) {
       imageView.setColorFilter(ContextCompat.getColor(MainActivity.this, color), android.graphics.PorterDuff.Mode.SRC_IN);
       textView.setTextColor(getResources().getColor(color));
    }
    private class ClickListener implements View.OnClickListener {

        @SuppressLint("NonConstantResourceId")
        @Override
        public void onClick(View v) {
            handleNavigation(v.getId());
        }

        private void handleNavigation(int viewId) {
            if (viewId == R.id.nWapp) {
                setUnpress();
                setPress(niWapp, ntWapp, R.color.drawer_press);
                slidingRootNav.closeMenu();
            }else if (viewId == R.id.nSaved) {
                setPress(niSaved, ntSaved, R.color.drawer_press);

                // Check if permissions are granted
                if (!Utils.hasPermissions(MainActivity.this, Utils.permissions)) {
                    // Request permissions if not granted
                    ActivityCompat.requestPermissions(MainActivity.this, Utils.permissions, Utils.perRequest);
                } else {
                    // Permissions are already granted, move to the page
                    navigateToMyStatusActivity();
                }

                slidingRootNav.closeMenu();
            } else if (viewId == R.id.nWeb) {
                setUnpress();
                setPress(niWeb, ntWeb, R.color.drawer_press);
                if (Utils.hasPermissions(MainActivity.this, Utils.permissions)) {
                    ActivityCompat.requestPermissions(MainActivity.this, Utils.permissions, Utils.perRequest);
                } else {
                    startActivity(new Intent(MainActivity.this, WAWebActivity.class));
                }
                slidingRootNav.closeMenu();
            }else if (viewId == R.id.nChat) {
                setUnpress();
                setPress(niChat, ntChat, R.color.drawer_press);
                startActivity(new Intent(MainActivity.this, DChatActivity.class));
                slidingRootNav.closeMenu();
            } else if (viewId == R.id.nFont) {
                setUnpress();
                setPress(niFont, ntFont, R.color.drawer_press);
                if (Utils.hasPermissions(MainActivity.this, Utils.permissions)) {
                    ActivityCompat.requestPermissions(MainActivity.this, Utils.permissions, Utils.perRequest);
                } else {
                    startActivity(new Intent(MainActivity.this, FontActivity.class));
                }
                slidingRootNav.closeMenu();
            } else if (viewId == R.id.nDark) {
                slidingRootNav.closeMenu();
            } else if (viewId == R.id.nHow) {
                setUnpress();
                setPress(niHow, ntHow, R.color.drawer_press);
                startActivity(new Intent(MainActivity.this, HelpActivity.class));
                slidingRootNav.closeMenu();
            }
            // Uncomment and modify the code below to enable additional cases
//        else if (v.getId() == R.id.nLang) {
//            setUnpress();
//            setPress(niLang, ntLang, R.color.drawer_press);
//            dialogLang.show();
//            slidingRootNav.closeMenu();
//        } else if (v.getId() == R.id.nShare) {
//            setUnpress();
//            setPress(niShare, ntShare, R.color.drawer_press);
//            slidingRootNav.closeMenu();
//            shareApp();
//        } else if (v.getId() == R.id.nRate) {
//            setUnpress();
//            setPress(niRate, ntRate, R.color.drawer_press);
//            slidingRootNav.closeMenu();
//            rateUs();
//        } else if (v.getId() == R.id.nMore) {
//            setUnpress();
//            setPress(niMore, ntMore, R.color.drawer_press);
//            slidingRootNav.closeMenu();
//            moreApp();
//        } else if (v.getId() == R.id.nPrivacy) {
//            setUnpress();
//            setPress(niPrivacy, ntPrivacy, R.color.drawer_press);
//            slidingRootNav.closeMenu();
//            startActivity(new Intent(MainActivity.this, PolicyActivity.class));
//        }
        }
    }

    // Helper method to navigate to the activity
    private void navigateToMyStatusActivity() {
        startActivity(new Intent(MainActivity.this, MyStatusActivity.class));
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == Utils.perRequest) {
            boolean allGranted = true;

            // Check if all requested permissions were granted
            for (int grantResult : grantResults) {
                if (grantResult != PackageManager.PERMISSION_GRANTED) {
                    allGranted = false;
                    break;
                }
            }

            if (allGranted) {
                // All permissions granted, move to the activity
                navigateToMyStatusActivity();
            } else {
                // Show a message if permissions are denied
                Toast.makeText(this, "Permissions are required to proceed", Toast.LENGTH_SHORT).show();
            }
        }
    }


//    public void wAppAlert() {
//        dialog = new Dialog(MainActivity.this);
//        dialog.setContentView(R.layout.popup_lay);
//
//        dialog.getWindow().setBackgroundDrawable(
//                new ColorDrawable(android.graphics.Color.TRANSPARENT));
//
//        RelativeLayout btnWapp = dialog.findViewById(R.id.btn_wapp);
//        RelativeLayout btnWappBus = dialog.findViewById(R.id.btn_wapp_bus);
//
//        btnWapp.setOnClickListener(arg0 -> {
//            try {
//                isOpenWapp = true;
//                startActivity(getPackageManager().getLaunchIntentForPackage("com.whatsapp"));
//            } catch (Exception e) {
//                e.printStackTrace();
//                Toast.makeText(MainActivity.this, "Please Install WhatsApp For Download Status!!!!!", Toast.LENGTH_SHORT).show();
//            }
//            dialog.dismiss();
//
//        });
//
//        btnWappBus.setOnClickListener(arg0 -> {
//            try {
//                isOpenWbApp = true;
//                startActivity(getPackageManager().getLaunchIntentForPackage("com.whatsapp.w4b"));
//            } catch (Exception e) {
//                e.printStackTrace();
//                Toast.makeText(MainActivity.this, "Please Install WhatsApp Business For Download Status!!!!!", Toast.LENGTH_SHORT).show();
//            }
//            dialog.dismiss();
//
//        });
//    }



    public void shareApp() {
        Intent myapp = new Intent(Intent.ACTION_SEND);
        myapp.setType("text/plain");
        myapp.putExtra(Intent.EXTRA_TEXT, "Download this awesome app\n https://play.google.com/store/apps/details?id=" + getPackageName() + " \n");
        startActivity(myapp);
    }

    public void rateUs() {
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=" + getPackageName())));
        } catch (ActivityNotFoundException e) {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store/apps/details?id=" + getPackageName())));
        }
    }
    public void moreApp() {
        startActivity(new Intent(
                Intent.ACTION_VIEW,
                Uri.parse("https://play.google.com/store/apps/dev?id=6594152517871520088&hl=en")));
    }

    private long mLastBackClick = 0;
    @Override
    public void onBackPressed() {
        if (System.currentTimeMillis() - mLastBackClick < 1100) {
            super.onBackPressed();
        } else {
            Toast.makeText(MainActivity.this, getResources().getString(R.string.exit_alert), Toast.LENGTH_SHORT).show();
            mLastBackClick = System.currentTimeMillis();
        }
    }
}

