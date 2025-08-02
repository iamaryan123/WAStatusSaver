package com.appntox.statussavermax.fragment;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.os.storage.StorageManager;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.GridView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.RequiresApi;
import androidx.core.content.ContextCompat;
import androidx.documentfile.provider.DocumentFile;
import androidx.fragment.app.Fragment;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.appntox.statussavermax.R;
import com.appntox.statussavermax.adapter.RecentAdapter;
import com.appntox.statussavermax.model.StatusModel;
import com.appntox.statussavermax.util.SharedPrefs;
import com.appntox.statussavermax.util.Utils;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class RecentWappBus extends Fragment implements RecentAdapter.OnCheckboxListener {

    // Constants
    private static final int PERMISSION_REQUEST_CODE = 123;
    private static final int REQUEST_ACTION_OPEN_DOCUMENT_TREE = 1001;
    private static final String TAG = "RecentWappBus";

    // Views
    private GridView imageGrid;
    private ArrayList<StatusModel> f = new ArrayList<>();
    private RecentAdapter myAdapter;
    private ArrayList<StatusModel> filesToDelete = new ArrayList<>();
    private LinearLayout actionLay, downloadIV, deleteIV;
    private CheckBox selectAll;
    private RelativeLayout loaderLay, emptyLay;
    private SwipeRefreshLayout swipeToRefresh;
    private LinearLayout sAccessBtn;

    // Async task
    private loadDataAsync async;

    @RequiresApi(api = Build.VERSION_CODES.LOLLIPOP)
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View rootView = inflater.inflate(R.layout.recent_fragment, container, false);

        initializeViews(rootView);
        setupRefreshListener();
        setupClickListeners(rootView);
        checkPermissionsAndLoad();

        return rootView;
    }

    private void initializeViews(View rootView) {
        loaderLay = rootView.findViewById(R.id.loaderLay);
        emptyLay = rootView.findViewById(R.id.emptyLay);
        imageGrid = rootView.findViewById(R.id.WorkImageGrid);
        swipeToRefresh = rootView.findViewById(R.id.swipeToRefresh);
        actionLay = rootView.findViewById(R.id.actionLay);
        deleteIV = rootView.findViewById(R.id.deleteIV);
        downloadIV = rootView.findViewById(R.id.downloadIV);
        selectAll = rootView.findViewById(R.id.selectAll);
        sAccessBtn = rootView.findViewById(R.id.sAccessBtn);
    }

    private void setupRefreshListener() {
        swipeToRefresh.setOnRefreshListener(() -> {
            if (checkPermissionsAndLoad()) {
                resetSelection();
                populateGrid();
            }
            swipeToRefresh.setRefreshing(false);
        });
    }

    private void setupClickListeners(View rootView) {
        deleteIV.setOnClickListener(this::handleDelete);
        downloadIV.setOnClickListener(this::handleDownload);
        setupSelectAllCheckbox();
        setupAccessButton();
    }

    private void handleDelete(View view) {
        if (!filesToDelete.isEmpty()) {
            showDeleteConfirmationDialog();
        }
    }

    private void showDeleteConfirmationDialog() {
        new AlertDialog.Builder(requireContext())
                .setMessage(getString(R.string.delete_alert))
                .setNegativeButton(getString(R.string.yes), (dialog, which) -> performDeletion())
                .setPositiveButton(getString(R.string.no), null)
                .show();
    }

    private void performDeletion() {
        int success = -1;
        ArrayList<StatusModel> deletedFiles = new ArrayList<>();

        for (StatusModel details : filesToDelete) {
            DocumentFile file = DocumentFile.fromSingleUri(requireContext(), Uri.parse(details.getFilePath()));
            if (file != null && file.exists() && file.delete()) {
                deletedFiles.add(details);
                success = 1;
            } else {
                success = 0;
            }
        }

        handleDeletionResult(success, deletedFiles);
    }

    private void handleDeletionResult(int success, ArrayList<StatusModel> deletedFiles) {
        filesToDelete.removeAll(deletedFiles);
        f.removeAll(deletedFiles);
        myAdapter.notifyDataSetChanged();

        if (success == 0) {
            showToast(getString(R.string.delete_error));
        } else if (success == 1) {
            showToast(getString(R.string.delete_success));
        }

        resetActionState();
    }

    private void handleDownload(View view) {
        if (!filesToDelete.isEmpty()) {
            performDownload();
        }
    }

    private void performDownload() {
        int success = -1;
        ArrayList<StatusModel> downloadedFiles = new ArrayList<>();

        for (StatusModel details : filesToDelete) {
            if (Utils.download(requireContext(), details.getFilePath())) {
                downloadedFiles.add(details);
                success = 1;
            } else {
                success = 0;
            }
        }

        handleDownloadResult(success, downloadedFiles);
    }

    private void handleDownloadResult(int success, ArrayList<StatusModel> downloadedFiles) {
        filesToDelete.removeAll(downloadedFiles);
        myAdapter.notifyDataSetChanged();

        if (success == 0) {
            showToast(getString(R.string.save_error));
        } else if (success == 1) {
            showToast(getString(R.string.save_success));
        }

        resetActionState();
    }

    private void setupSelectAllCheckbox() {
        selectAll.setOnCheckedChangeListener((button, isChecked) -> {
            if (!button.isPressed()) return;

            filesToDelete.clear();

            if (isChecked) {
                for (StatusModel item : f) {
                    item.selected = true;
                    filesToDelete.add(item);
                }
            } else {
                for (StatusModel item : f) {
                    item.selected = false;
                }
                actionLay.setVisibility(View.GONE);
            }
            myAdapter.notifyDataSetChanged();
        });
    }

    private void setupAccessButton() {
        sAccessBtn.setOnClickListener(v -> {
            if (Utils.appInstalledOrNot(requireContext(), "com.whatsapp.w4b")) {
                Intent intent = createDocumentTreeIntent("com.whatsapp.w4b");
                startActivityForResult(intent, REQUEST_ACTION_OPEN_DOCUMENT_TREE);
            } else {
                showToast("Please Install WhatsApp Business");
            }
        });
    }

    private void requestDocumentTreeAccess() {
        try {
            Intent intent = createDocumentTreeIntent("com.whatsapp.w4b");
            startActivityForResult(intent, REQUEST_ACTION_OPEN_DOCUMENT_TREE);
        } catch (Exception e) {
            Log.e(TAG, "Error requesting document tree access", e);
            showToast("Error accessing storage");
        }
    }

    private Intent createDocumentTreeIntent(String appPackage) {
        StorageManager sm = (StorageManager) requireContext().getSystemService(Context.STORAGE_SERVICE);
        Intent intent;

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            intent = sm.getPrimaryStorageVolume().createOpenDocumentTreeIntent();
            Uri initialUri = intent.getParcelableExtra("android.provider.extra.INITIAL_URI");
            String scheme = initialUri.toString().replace("/root/", "/document/");

            // Different paths for WhatsApp vs Business
            String statusDir = appPackage.equals("com.whatsapp.w4b") ?
                    getWhatsupFolder() : // For Business
                    "Android%2Fmedia%2Fcom.whatsapp%2FWhatsApp%2FMedia%2F.Statuses"; // For regular

            scheme += "%3A" + statusDir;
            intent.putExtra("android.provider.extra.INITIAL_URI", Uri.parse(scheme));
        } else {
            intent = new Intent(Intent.ACTION_OPEN_DOCUMENT_TREE);
            String statusDir = appPackage.equals("com.whatsapp.w4b") ?
                    getWhatsupFolder() :
                    "WhatsApp%2FMedia%2F.Statuses";
            intent.putExtra("android.provider.extra.INITIAL_URI",
                    Uri.parse("content://com.android.externalstorage.documents/document/primary%3A" + statusDir));
        }

        // Add required flags
        intent.addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        intent.addFlags(Intent.FLAG_GRANT_PREFIX_URI_PERMISSION);
        intent.addFlags(Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);

        return intent;
    }

    private Uri buildInitialUri(Intent intent) {
        String statusDir = getWhatsupFolder();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            Uri baseUri = intent.getParcelableExtra("android.provider.extra.INITIAL_URI");
            if (baseUri != null) {
                String scheme = baseUri.toString()
                        .replace("/root/", "/document/") + "%3A" + statusDir;
                return Uri.parse(scheme);
            }
        }
        return Uri.parse("content://com.android.externalstorage.documents/document/primary%3A" + statusDir);
    }

    private void addDocumentTreeFlags(Intent intent) {
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION |
                Intent.FLAG_GRANT_WRITE_URI_PERMISSION |
                Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION |
                Intent.FLAG_GRANT_PREFIX_URI_PERMISSION);
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == REQUEST_ACTION_OPEN_DOCUMENT_TREE && resultCode == Activity.RESULT_OK && data != null) {
            handleDocumentTreeResult(data.getData());
        }
    }

    private void handleDocumentTreeResult(Uri uri) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
                requireContext().getContentResolver().takePersistableUriPermission(
                        uri,
                        Intent.FLAG_GRANT_READ_URI_PERMISSION |
                                Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                );
            }
            SharedPrefs.setWBTree(requireContext(), uri.toString());
            populateGrid();
        } catch (Exception e) {
            Log.e(TAG, "Error handling document tree result", e);
            showToast("Error saving access permission");
        }
    }

    private boolean checkPermissionsAndLoad() {
        if (Utils.hasPermissions(requireContext(), Utils.permissions)) {
            if (!SharedPrefs.getWBTree(requireContext()).isEmpty()) {
                populateGrid();
                return true;
            } else {
                // Show access button when permission not granted
                sAccessBtn.setVisibility(View.VISIBLE);
                emptyLay.setVisibility(View.GONE);
                return false;
            }
        } else {
            requestPermissions(Utils.permissions, PERMISSION_REQUEST_CODE);
            return false;
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == PERMISSION_REQUEST_CODE) {
            if (Utils.verifyPermissions(grantResults)) {
                populateGrid();
            } else {
                showToast("Permissions required");
            }
        }
    }

    public void populateGrid() {
        if (async != null && async.getStatus() == AsyncTask.Status.RUNNING) {
            async.cancel(true);
        }
        async = new loadDataAsync();
        async.execute();
    }

    private String[] getWhatsAppBusinessPaths() {
        return new String[]{
                Environment.getExternalStorageDirectory() + "/WhatsApp Business/Media/.Statuses",
                Environment.getExternalStorageDirectory() + "/Android/media/com.whatsapp.w4b/WhatsApp Business/Media/.Statuses",
                Environment.getExternalStorageDirectory() + "/Android/media/com.whatsapp.w4b/Media/.Statuses",
                Environment.getExternalStorageDirectory() + "/WhatsApp Business/.Statuses"
        };
    }

    public String getWhatsupFolder() {
        // Check WhatsApp Business specific paths first
        String[] businessPaths = {
                "Android%2Fmedia%2Fcom.whatsapp.w4b%2FWhatsApp%20Business%2FMedia%2F.Statuses",
                "WhatsApp%20Business%2FMedia%2F.Statuses",
                "Android%2Fmedia%2Fcom.whatsapp.w4b%2FMedia%2F.Statuses"
        };

        // Check each path exists
        for (String path : businessPaths) {
            String fullPath = Environment.getExternalStorageDirectory() + File.separator +
                    path.replace("%2F", File.separator).replace("%20", " ");
            if (new File(fullPath).isDirectory()) {
                return path;
            }
        }

        // Default to the most common path
        return "WhatsApp%20Business%2FMedia%2F.Statuses";
    }

    private String convertToUriPath(String path) {
        String uriPath = path.replace(Environment.getExternalStorageDirectory().getAbsolutePath(), "")
                .replace("/", "%2F");
        return uriPath.startsWith("%2F") ? uriPath.substring(1) : uriPath;
    }

    private void resetSelection() {
        filesToDelete.clear();
        selectAll.setChecked(false);
        actionLay.setVisibility(View.GONE);
        if (myAdapter != null) {
            myAdapter.notifyDataSetChanged();
        }
    }

    private void resetActionState() {
        actionLay.setVisibility(View.GONE);
        selectAll.setChecked(false);
    }

    private void showToast(String message) {
        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (async != null) {
            async.cancel(true);
        }
    }

    @Override
    public void onCheckboxListener(View view, List<StatusModel> list) {
        filesToDelete.clear();
        for (StatusModel details : list) {
            if (details.isSelected()) {
                filesToDelete.add(details);
            }
        }

        if (filesToDelete.size() == f.size()) {
            selectAll.setChecked(true);
        }

        actionLay.setVisibility(filesToDelete.isEmpty() ? View.GONE : View.VISIBLE);
    }

    private class loadDataAsync extends AsyncTask<Void, Void, DocumentFile[]> {
        @Override
        protected void onPreExecute() {
            loaderLay.setVisibility(View.VISIBLE);
            imageGrid.setVisibility(View.GONE);
            sAccessBtn.setVisibility(View.GONE);
            emptyLay.setVisibility(View.GONE);
        }

        @Override
        protected DocumentFile[] doInBackground(Void... voids) {
            String treeUri = SharedPrefs.getWBTree(requireContext());
            if (treeUri == null || treeUri.isEmpty()) return null;

            DocumentFile fromTreeUri = DocumentFile.fromTreeUri(requireContext(), Uri.parse(treeUri));
            if (fromTreeUri == null || !fromTreeUri.exists()) return null;

            return fromTreeUri.listFiles();
        }

        @Override
        protected void onPostExecute(DocumentFile[] allFiles) {
            new Handler().postDelayed(() -> {
                f.clear();
                if (allFiles != null) {
                    for (DocumentFile file : allFiles) {
                        if (file != null && !file.getUri().toString().contains(".nomedia")) {
                            f.add(new StatusModel(file.getUri().toString()));
                        }
                    }
                }

                updateUI();
            }, 1000);
        }

        private void updateUI() {
            if (getActivity() == null) return;

            if (f.isEmpty()) {
                emptyLay.setVisibility(View.VISIBLE);
                sAccessBtn.setVisibility(View.GONE); // Hide access button when no statuses
                imageGrid.setVisibility(View.GONE);
            } else {
                myAdapter = new RecentAdapter(RecentWappBus.this, f, RecentWappBus.this);
                imageGrid.setAdapter(myAdapter);
                imageGrid.setVisibility(View.VISIBLE);
                emptyLay.setVisibility(View.GONE);
                sAccessBtn.setVisibility(View.GONE); // Also hide button when statuses exist
            }
            loaderLay.setVisibility(View.GONE);
        }
    }
}