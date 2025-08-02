package com.appntox.statussavermax;

import android.content.DialogInterface;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.documentfile.provider.DocumentFile;
import androidx.viewpager.widget.ViewPager;


import com.appntox.statussavermax.adapter.PreviewAdapter;
import com.appntox.statussavermax.model.StatusModel;
import com.appntox.statussavermax.util.SharedPrefs;
import com.appntox.statussavermax.util.Utils;
import com.google.android.gms.ads.AdError;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.FullScreenContentCallback;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.gms.ads.interstitial.InterstitialAd;
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback;


import java.io.File;
import java.util.ArrayList;

public class PreviewActivity extends AppCompatActivity {
    ViewPager viewPager;
    ArrayList<StatusModel> imageList;
    int position;
    LinearLayout downloadIV, shareIV, deleteIV, wAppIV;
    PreviewAdapter previewAdapter;
    String statusDownload;
    ImageView backIV;
    LinearLayout container;
    private InterstitialAd interstitialAd;
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_preview);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            getWindow().setStatusBarColor(getResources().getColor(R.color.black, this.getTheme()));
        } else {
            getWindow().setStatusBarColor(getResources().getColor(R.color.black));
        }

        // Load interstitial ad at startup
        loadNewInterstitialAd();


        Utils.setLanguage(PreviewActivity.this, SharedPrefs.getLang(PreviewActivity.this));
        backIV = findViewById(R.id.backIV);
        viewPager = findViewById(R.id.viewPager);
        shareIV = findViewById(R.id.shareIV);
        downloadIV = findViewById(R.id.downloadIV);
        deleteIV = findViewById(R.id.deleteIV);
        wAppIV = findViewById(R.id.repostIV);


        imageList = getIntent().getParcelableArrayListExtra("images");
        position = getIntent().getIntExtra("position", 0);
        statusDownload = getIntent().getStringExtra("statusdownload");


        if (statusDownload.equals("download")) {
            downloadIV.setVisibility(View.GONE);
        } else {
            downloadIV.setVisibility(View.VISIBLE);
        }
        previewAdapter = new PreviewAdapter(PreviewActivity.this, imageList);
        viewPager.setAdapter(previewAdapter);
        viewPager.setCurrentItem(position);
        downloadIV.setOnClickListener(clickListener);
        shareIV.setOnClickListener(clickListener);
        deleteIV.setOnClickListener(clickListener);
        backIV.setOnClickListener(clickListener);
        wAppIV.setOnClickListener(clickListener);
    }
    @Override
    protected void onResume() {
        super.onResume();
    }
    @Override
    protected void onPause() {
        super.onPause();
    }

    private void loadNewInterstitialAd() {
        AdRequest adRequest = new AdRequest.Builder().build();
        InterstitialAd.load(this, "ca-app-pub-5697489208417002/2502278282", adRequest, new InterstitialAdLoadCallback() {
            @Override
            public void onAdLoaded(@NonNull InterstitialAd loadedInterstitialAd) {
                interstitialAd = loadedInterstitialAd;
            }
            @Override
            public void onAdFailedToLoad(@NonNull LoadAdError loadAdError) {
                interstitialAd = null;
            }
        });
    }

    private final View.OnClickListener clickListener = new View.OnClickListener() {
        @Override
        public void onClick(View v) {
            int id = v.getId();
            
            if (id == R.id.backIV) {
                onBackPressed();
            }
            else if (id == R.id.downloadIV) {
                if (imageList.size() > 0) {
                    try {

                        if (interstitialAd != null) {
                            interstitialAd.show(PreviewActivity.this);
                            interstitialAd.setFullScreenContentCallback(new FullScreenContentCallback() {
                                @Override
                                public void onAdDismissedFullScreenContent() {
                                    loadNewInterstitialAd(); // Reload the ad after it is dismissed
                                    interstitialAd = null;
                                }

                                @Override
                                public void onAdFailedToShowFullScreenContent(@NonNull AdError adError) {
                                    interstitialAd = null;
                                    loadNewInterstitialAd();
                                }
                            });
                        } else {
                            // Ad not ready yet
                            Toast.makeText(PreviewActivity.this, "Loading ad... Please wait!", Toast.LENGTH_SHORT).show();
                            loadNewInterstitialAd();  // Reload the ad immediately
                        }
                        Utils.download(PreviewActivity.this, imageList.get(viewPager.getCurrentItem()).getFilePath());
                        Toast.makeText(PreviewActivity.this, getResources().getString(R.string.saved_success), Toast.LENGTH_SHORT).show();

                    } catch (Exception e) {
                        Toast.makeText(PreviewActivity.this, "Sorry, we can't move the file. Please try again with another file.", Toast.LENGTH_LONG).show();
                    }
                } else {
                    finish();
                }
            }

            else if (id == R.id.shareIV) {
                if (imageList.size() > 0) {

                    if (interstitialAd != null) {
                        interstitialAd.show(PreviewActivity.this);
                        interstitialAd.setFullScreenContentCallback(new FullScreenContentCallback() {
                            @Override
                            public void onAdDismissedFullScreenContent() {
                                loadNewInterstitialAd(); // Reload the ad after it is dismissed
                                interstitialAd = null;
                            }

                            @Override
                            public void onAdFailedToShowFullScreenContent(@NonNull AdError adError) {
                                interstitialAd = null;
                                loadNewInterstitialAd();
                            }
                        });
                    } else {
                        // Ad not ready yet
                        Toast.makeText(PreviewActivity.this, "Loading ad... Please wait!", Toast.LENGTH_SHORT).show();
                        loadNewInterstitialAd();  // Reload the ad immediately
                    }
                    
                    Utils.shareFile(PreviewActivity.this, 
                        Utils.isVideoFile(PreviewActivity.this, imageList.get(viewPager.getCurrentItem()).getFilePath()), 
                        imageList.get(viewPager.getCurrentItem()).getFilePath());
                } else {
                    finish();
                }
            } 
            else if (id == R.id.deleteIV) {
                if (imageList.size() > 0) {

                    AlertDialog.Builder alertDialog = new AlertDialog.Builder(PreviewActivity.this);
                    alertDialog.setTitle(R.string.confirm);
                    alertDialog.setMessage(R.string.del_status);
                    alertDialog.setPositiveButton(getResources().getString(R.string.yes), new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            dialog.dismiss();
                            int currentItem = viewPager.getCurrentItem();
    
                            if (statusDownload.equals("download")) {
                                File file = new File(imageList.get(currentItem).getFilePath());
                                if (file.exists()) {
                                    if (interstitialAd != null) {
                                        interstitialAd.show(PreviewActivity.this);
                                        interstitialAd.setFullScreenContentCallback(new FullScreenContentCallback() {
                                            @Override
                                            public void onAdDismissedFullScreenContent() {
                                                loadNewInterstitialAd(); // Reload the ad after it is dismissed
                                                interstitialAd = null;
                                            }

                                            @Override
                                            public void onAdFailedToShowFullScreenContent(@NonNull AdError adError) {
                                                interstitialAd = null;
                                                loadNewInterstitialAd();
                                            }
                                        });
                                    } else {
                                        // Ad not ready yet
                                        Toast.makeText(PreviewActivity.this, "Loading ad... Please wait!", Toast.LENGTH_SHORT).show();
                                        loadNewInterstitialAd();  // Reload the ad immediately
                                    }
                                    boolean del = file.delete();
                                    delete(currentItem);
                                }
                            } else {
                                DocumentFile fromTreeUri = DocumentFile.fromSingleUri(PreviewActivity.this, Uri.parse(imageList.get(currentItem).getFilePath()));
                                if (fromTreeUri != null && fromTreeUri.exists()) {
                                    if (interstitialAd != null) {
                                        interstitialAd.show(PreviewActivity.this);
                                        interstitialAd.setFullScreenContentCallback(new FullScreenContentCallback() {
                                            @Override
                                            public void onAdDismissedFullScreenContent() {
                                                loadNewInterstitialAd(); // Reload the ad after it is dismissed
                                                interstitialAd = null;
                                            }

                                            @Override
                                            public void onAdFailedToShowFullScreenContent(@NonNull AdError adError) {
                                                interstitialAd = null;
                                                loadNewInterstitialAd();
                                            }
                                        });
                                    } else {
                                        // Ad not ready yet
                                        Toast.makeText(PreviewActivity.this, "Loading ad... Please wait!", Toast.LENGTH_SHORT).show();
                                        loadNewInterstitialAd();  // Reload the ad immediately
                                    }
                                    boolean del = fromTreeUri.delete();
                                    delete(currentItem);
                                }
                            }
                        }
                    });
                    alertDialog.setNegativeButton(getResources().getString(R.string.no), new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialogInterface, int i) {
                            dialogInterface.dismiss();
                            if (interstitialAd != null) {
                                interstitialAd.show(PreviewActivity.this);
                                interstitialAd.setFullScreenContentCallback(new FullScreenContentCallback() {
                                    @Override
                                    public void onAdDismissedFullScreenContent() {
                                        loadNewInterstitialAd(); // Reload the ad after it is dismissed
                                        interstitialAd = null;
                                    }

                                    @Override
                                    public void onAdFailedToShowFullScreenContent(@NonNull AdError adError) {
                                        interstitialAd = null;
                                        loadNewInterstitialAd();
                                    }
                                });
                            } else {
                                // Ad not ready yet
                                Toast.makeText(PreviewActivity.this, "Loading ad... Please wait!", Toast.LENGTH_SHORT).show();
                                loadNewInterstitialAd();  // Reload the ad immediately
                            }
                        }
                    });
                    alertDialog.show();
                } else {
                    finish();
                }
            } 
            else if (id == R.id.repostIV) {
                Utils.repostWhatsApp(PreviewActivity.this, 
                    Utils.isVideoFile(PreviewActivity.this, imageList.get(viewPager.getCurrentItem()).getFilePath()), 
                    imageList.get(viewPager.getCurrentItem()).getFilePath());
            } 
            else {
                // Default case if no ID matches
                Toast.makeText(PreviewActivity.this, "Unknown action", Toast.LENGTH_SHORT).show();
            }
        }
    };
    

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }

    void delete(int currentItem){
        if (imageList.size() > 0 && viewPager.getCurrentItem() < imageList.size()) {
            currentItem = viewPager.getCurrentItem();
        }
        imageList.remove(viewPager.getCurrentItem());
        previewAdapter = new PreviewAdapter(PreviewActivity.this, imageList);
        viewPager.setAdapter(previewAdapter);

        Intent intent = new Intent();
        setResult(10, intent);

        if (imageList.size() > 0) {
            viewPager.setCurrentItem(currentItem);
        } else {
            finish();
        }


    }

}
