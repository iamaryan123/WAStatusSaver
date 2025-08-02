package com.appntox.statussavermax;

import android.app.AlertDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.appntox.statussavermax.util.SharedPrefs;
import com.appntox.statussavermax.util.Utils;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.HashMap;

public class DChatActivity extends AppCompatActivity {

    ImageView back;
    EditText edtPhoneNumber, msg_edt;
    LinearLayout wapp;
    Spinner countrySpinner;
    ArrayList<String> countryList = new ArrayList<>();
    HashMap<String, String> countryCodeMap = new HashMap<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dchat);

        // Set language and status bar color
        Utils.setLanguage(this, SharedPrefs.getLang(this));
        getWindow().setStatusBarColor(getResources().getColor(R.color.your_status_bar_color));

        // Initialize views
        back = findViewById(R.id.back);
        edtPhoneNumber = findViewById(R.id.phone_number_edt);
        msg_edt = findViewById(R.id.msg_edt);
        wapp = findViewById(R.id.wapp);
        countrySpinner = findViewById(R.id.country_spinner);

        // Set back button listener
        back.setOnClickListener(v -> onBackPressed());

        // Load country codes and setup spinner
        loadCountryCodes();

        // Set WhatsApp click listener
        wapp.setOnClickListener(v -> redirect());
    }

    private void loadCountryCodes() {
        try {
            // Read the JSON file from assets
            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(getAssets().open("country_codes.json"))
            );
            StringBuilder jsonBuilder = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                jsonBuilder.append(line);
            }
            reader.close();

            // Parse JSON and populate lists
            JSONArray jsonArray = new JSONArray(jsonBuilder.toString());
            for (int i = 0; i < jsonArray.length(); i++) {
                JSONObject country = jsonArray.getJSONObject(i);
                String countryName = country.getString("code");
                String dialCode = country.getString("dial_code");

                countryList.add(countryName + " (" + dialCode + ")");
                countryCodeMap.put(countryName, dialCode);
            }

            // Populate spinner
            ArrayAdapter<String> adapter = new ArrayAdapter<>(this, R.layout.spinner_chat, countryList);
            adapter.setDropDownViewResource(R.layout.spinner_chat); // Use the same custom layout for dropdown items
            countrySpinner.setAdapter(adapter);


        } catch (Exception e) {
            Log.e("DChatActivity", "Error loading country codes: " + e.getMessage());
        }
    }

    private void redirect() {
        String phoneNumber = edtPhoneNumber.getText().toString();
        if (TextUtils.isEmpty(phoneNumber)) {
            Toast.makeText(this, R.string.enter_phone_number, Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            // Get selected country and dial code
            String selectedCountry = countrySpinner.getSelectedItem().toString();
            String countryName = selectedCountry.split(" \\(")[0]; // Extract country name
            String dialCode = countryCodeMap.get(countryName);

            if (dialCode == null) {
                Toast.makeText(this, "Invalid country selection!", Toast.LENGTH_SHORT).show();
                return;
            }

            // Combine dial code with phone number
            String fullNumber = dialCode + phoneNumber;
            String message = msg_edt.getText().toString();

            // Show app selection dialog
            new AlertDialog.Builder(this)
                    .setTitle("Select Application")
                    .setMessage("Choose the application you want to use for messaging:")
                    .setPositiveButton("WhatsApp", (dialog, which) -> openWhatsApp(fullNumber, message, false))
                    .setNegativeButton("WhatsApp Business", (dialog, which) -> openWhatsApp(fullNumber, message, true))
                    .show();

        } catch (Exception e) {
            Toast.makeText(this, "Install WhatsApp First...", Toast.LENGTH_SHORT).show();
        }
    }

    private void openWhatsApp(String fullNumber, String message, boolean isBusiness) {
        String url = "https://wa.me/" + fullNumber + "?text=" + Uri.encode(message);
        String packageName = isBusiness ? "com.whatsapp.w4b" : "com.whatsapp";

        // Check if the app is installed
        if (isAppInstalled(packageName)) {
            // Create intent with the specific package
            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setData(Uri.parse(url));
            intent.setPackage(packageName); // Specify the package
            try {
                startActivity(intent);
            } catch (Exception e) {
                Toast.makeText(this, "Unable to open the app", Toast.LENGTH_SHORT).show();
            }
        } else {
            // Show a toast if the app is not installed
            String appName = isBusiness ? "WhatsApp Business" : "WhatsApp";
            Toast.makeText(this, appName + " is not installed on your device", Toast.LENGTH_SHORT).show();
        }
    }




    private boolean isAppInstalled(String packageName) {
        try {
            getPackageManager().getPackageInfo(packageName, 0);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

}
