package com.standtop.launcher;

import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.Settings;
import android.view.View;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Random;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

public class MainActivity extends AppCompatActivity {

    // Вставь прямую ссылку на свой архив с кэшем в GitHub Releases
    private static final String CACHE_URL = "https://github.com";
    private static final String GAME_DIR = Environment.getExternalStorageDirectory() + "/srceng";

    private double gold = 500.00;
    private String inventoryText = "Ваш инвентарь:\n• AKR \"Treasure Hunter\"\n• AWM \"Sport V2\"";

    private TextView txtGold, txtInvList, txtEquipped, txtStatus;
    private ProgressBar progressBar;
    private LinearLayout loaderScreen;
    private Button btnDownloadCache;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        enableFullScreen();
        setContentView(R.layout.activity_main);
        checkStoragePermission();

        txtGold = findViewById(R.id.txtGold);
        txtInvList = findViewById(R.id.txtInvList);
        txtEquipped = findViewById(R.id.txtEquipped);
        txtStatus = findViewById(R.id.txtStatus);
        progressBar = findViewById(R.id.progressBar);
        loaderScreen = findViewById(R.id.loaderScreen);
        btnDownloadCache = findViewById(R.id.btnDownloadCache);

        // Проверка наличия кэша при запуске
        File cstrike = new File(GAME_DIR + "/cstrike");
        if (cstrike.exists() && cstrike.isDirectory()) {
            loaderScreen.setVisibility(View.GONE);
        }

        btnDownloadCache.setOnClickListener(v -> startDownload());

        // Переключение вкладок
        View tabPlay = findViewById(R.id.tabPlay);
        View tabInv = findViewById(R.id.tabInv);
        View tabShop = findViewById(R.id.tabShop);
        View tabMarket = findViewById(R.id.tabMarket);

        findViewById(R.id.btnTabPlay).setOnClickListener(v -> showTab(tabPlay, tabInv, tabShop, tabMarket));
        findViewById(R.id.btnTabInv).setOnClickListener(v -> showTab(tabInv, tabPlay, tabShop, tabMarket));
        findViewById(R.id.btnTabShop).setOnClickListener(v -> showTab(tabShop, tabPlay, tabInv, tabMarket));
        findViewById(R.id.btnTabMarket).setOnClickListener(v -> showTab(tabMarket, tabPlay, tabInv, tabShop));

        // Открытие кейса
        findViewById(R.id.btnOpenCase).setOnClickListener(v -> {
            if (gold >= 100) {
                gold -= 100;
                String[] drops = {"M4 \"Necromancer\"", "USP \"Genesis\"", "Butterfly \"Legacy\""};
                String win = drops[new Random().nextInt(drops.length)];
                addSkin(win);
                Toast.makeText(this, "Выпал скин: " + win, Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Недостаточно Gold!", Toast.LENGTH_SHORT).show();
            }
        });

        // Покупка на рынке
        findViewById(R.id.btnBuyKarambit).setOnClickListener(v -> {
            if (gold >= 350) {
                gold -= 350;
                addSkin("Karambit \"Gold\"");
                Toast.makeText(this, "Куплено на рынке!", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Недостаточно Gold!", Toast.LENGTH_SHORT).show();
            }
        });

        // Запуск CS: Source Mobile
        findViewById(R.id.btnLaunchGame).setOnClickListener(v -> {
            Intent launchIntent = getPackageManager().getLaunchIntentForPackage("com.valvesoftware.source");
            if (launchIntent != null) {
                startActivity(launchIntent);
            } else {
                Toast.makeText(this, "Установите APK клиента Source Engine!", Toast.LENGTH_LONG).show();
            }
        });
    }

    private void addSkin(String skinName) {
        txtGold.setText(String.format("G: %.2f", gold));
        inventoryText += "\n• " + skinName;
        txtInvList.setText(inventoryText);
        txtEquipped.setText("ЭКИПИРОВАНО:\n" + skinName);
    }

    private void showTab(View active, View... others) {
        active.setVisibility(View.VISIBLE);
        for (View v : others) v.setVisibility(View.GONE);
    }

    private void startDownload() {
        btnDownloadCache.setVisibility(View.GONE);
        new Thread(() -> {
            try {
                File dir = new File(GAME_DIR);
                if (!dir.exists()) dir.mkdirs();
                File zipFile = new File(dir, "cache.zip");

                HttpURLConnection conn = (HttpURLConnection) new URL(CACHE_URL).openConnection();
                conn.connect();
                int fileLength = conn.getContentLength();

                InputStream input = new BufferedInputStream(conn.getInputStream());
                OutputStream output = new FileOutputStream(zipFile);
                byte[] data = new byte[8192];
                long total = 0;
                int count;
                while ((count = input.read(data)) != -1) {
                    total += count;
                    if (fileLength > 0) {
                        int progress = (int) (total * 100 / fileLength);
                        runOnUiThread(() -> {
                            progressBar.setProgress(progress);
                            txtStatus.setText("Скачивание кэша: " + progress + "%");
                        });
                    }
                    output.write(data, 0, count);
                }
                output.flush();
                output.close();
                input.close();

                runOnUiThread(() -> txtStatus.setText("Распаковка файлов игры..."));
                unzip(zipFile, dir);
                zipFile.delete();

                runOnUiThread(() -> loaderScreen.setVisibility(View.GONE));
            } catch (Exception e) {
                runOnUiThread(() -> {
                    txtStatus.setText("Ошибка: " + e.getMessage());
                    btnDownloadCache.setVisibility(View.VISIBLE);
                });
            }
        }).start();
    }

    private void unzip(File zipFile, File targetDir) throws IOException {
        try (ZipInputStream zis = new ZipInputStream(new BufferedInputStream(new FileInputStream(zipFile)))) {
            ZipEntry ze;
            byte[] buffer = new byte[8192];
            while ((ze = zis.getNextEntry()) != null) {
                File file = new File(targetDir, ze.getName());
                if (ze.isDirectory()) file.mkdirs();
                else {
                    file.getParentFile().mkdirs();
                    try (FileOutputStream fout = new FileOutputStream(file)) {
                        int count;
                        while ((count = zis.read(buffer)) != -1) fout.write(buffer, 0, count);
                    }
                }
            }
        }
    }

    private void enableFullScreen() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            getWindow().setDecorFitsSystemWindows(false);
            WindowInsetsController controller = getWindow().getInsetsController();
            if (controller != null) {
                controller.hide(WindowInsets.Type.statusBars() | WindowInsets.Type.navigationBars());
                controller.setSystemBarsBehavior(WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
            }
        } else {
            getWindow().getDecorView().setSystemUiVisibility(
                    View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY | View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION);
        }
    }

    private void checkStoragePermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && !Environment.isExternalStorageManager()) {
            Intent intent = new Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION);
            intent.setData(Uri.parse("package:" + getPackageName()));
            startActivity(intent);
        }
    }
}
