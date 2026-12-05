package com.standtop.launcher;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.Settings;
import android.view.Gravity;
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

    private static final String CACHE_URL = "https://github.com";
    private static final String GAME_DIR = Environment.getExternalStorageDirectory() + "/srceng";

    private double gold = 500.00;
    private String inventoryText = "ВАШ ИНВЕНТАРЬ:\n\n• AKR \"Treasure Hunter\"\n• AWM \"Sport V2\"";

    private TextView txtGold, txtInvList, txtEquipped, txtStatus;
    private ProgressBar progressBar;
    private LinearLayout loaderScreen;
    private Button btnDownloadCache;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        enableFullScreen();
        checkStoragePermission();

        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(Color.parseColor("#12161F"));

        LinearLayout lobby = new LinearLayout(this);
        lobby.setOrientation(LinearLayout.HORIZONTAL);
        root.addView(lobby, new FrameLayout.LayoutParams(-1, -1));

        LinearLayout sidebar = new LinearLayout(this);
        sidebar.setOrientation(LinearLayout.VERTICAL);
        sidebar.setBackgroundColor(Color.parseColor("#0D1017"));
        sidebar.setGravity(Gravity.CENTER_HORIZONTAL);
        sidebar.setPadding(10, 30, 10, 10);
        lobby.addView(sidebar, new LinearLayout.LayoutParams(220, -1));

        Button btnPlay = makeNavBtn("ИГРАТЬ", "#FF9800", "#000000");
        Button btnInv = makeNavBtn("СКЛАД", "#1E2430", "#FFFFFF");
        Button btnShop = makeNavBtn("КЕЙСЫ", "#1E2430", "#FFFFFF");
        Button btnMarket = makeNavBtn("РЫНОК", "#1E2430", "#FFFFFF");
        sidebar.addView(btnPlay);
        sidebar.addView(btnInv);
        sidebar.addView(btnShop);
        sidebar.addView(btnMarket);

        LinearLayout mainArea = new LinearLayout(this);
        mainArea.setOrientation(LinearLayout.VERTICAL);
        mainArea.setPadding(32, 24, 32, 24);
        lobby.addView(mainArea, new LinearLayout.LayoutParams(-1, -1));

        LinearLayout topBar = new LinearLayout(this);
        topBar.setOrientation(LinearLayout.HORIZONTAL);
        topBar.setGravity(Gravity.CENTER_VERTICAL);
        mainArea.addView(topBar, new LinearLayout.LayoutParams(-1, 100));

        TextView title = new TextView(this);
        title.setText("STANDTOP 2   |   Player_1001");
        title.setTextColor(Color.WHITE);
        title.setTextSize(18);
        title.setTypeface(null, Typeface.BOLD);
        topBar.addView(title, new LinearLayout.LayoutParams(0, -2, 1f));

        txtGold = new TextView(this);
        txtGold.setText("G: 500.00");
        txtGold.setTextColor(Color.parseColor("#FFC107"));
        txtGold.setBackgroundColor(Color.parseColor("#1E2430"));
        txtGold.setPadding(24, 12, 24, 12);
        txtGold.setTypeface(null, Typeface.BOLD);
        topBar.addView(txtGold);

        FrameLayout content = new FrameLayout(this);
        mainArea.addView(content, new LinearLayout.LayoutParams(-1, -1));

        RelativeLayout tabPlay = new RelativeLayout(this);
        txtEquipped = new TextView(this);
        txtEquipped.setText("ЭКИПИРОВАНО:\nAKR \"Treasure Hunter\"");
        txtEquipped.setTextColor(Color.WHITE);
        txtEquipped.setTextSize(22);
        txtEquipped.setTypeface(null, Typeface.BOLD);
        RelativeLayout.LayoutParams eqParams = new RelativeLayout.LayoutParams(-2, -2);
        eqParams.addRule(RelativeLayout.CENTER_VERTICAL);
        tabPlay.addView(txtEquipped, eqParams);

        Button btnLaunch = new Button(this);
        btnLaunch.setText("ИГРАТЬ");
        btnLaunch.setBackgroundColor(Color.parseColor("#FF9800"));
        btnLaunch.setTextColor(Color.BLACK);
        btnLaunch.setTextSize(20);
        btnLaunch.setTypeface(null, Typeface.BOLD);
        RelativeLayout.LayoutParams playParams = new RelativeLayout.LayoutParams(420, 130);
        playParams.addRule(RelativeLayout.ALIGN_PARENT_END);
        playParams.addRule(RelativeLayout.ALIGN_PARENT_BOTTOM);
        tabPlay.addView(btnLaunch, playParams);
        content.addView(tabPlay, new FrameLayout.LayoutParams(-1, -1));

        LinearLayout tabInv = new LinearLayout(this);
        tabInv.setOrientation(LinearLayout.VERTICAL);
        tabInv.setVisibility(View.GONE);
        txtInvList = new TextView(this);
        txtInvList.setText(inventoryText);
        txtInvList.setTextColor(Color.WHITE);
        txtInvList.setTextSize(17);
        tabInv.addView(txtInvList);
        content.addView(tabInv, new FrameLayout.LayoutParams(-1, -1));

        LinearLayout tabShop = new LinearLayout(this);
        tabShop.setOrientation(LinearLayout.VERTICAL);
        tabShop.setVisibility(View.GONE);
        Button btnOpenCase = new Button(this);
        btnOpenCase.setText("ОТКРЫТЬ ORIGIN CASE (100 G)");
        btnOpenCase.setBackgroundColor(Color.parseColor("#D32F2F"));
        btnOpenCase.setTextColor(Color.WHITE);
        btnOpenCase.setTypeface(null, Typeface.BOLD);
        tabShop.addView(btnOpenCase, new LinearLayout.LayoutParams(520, 160));
        content.addView(tabShop, new FrameLayout.LayoutParams(-1, -1));

        LinearLayout tabMarket = new LinearLayout(this);
        tabMarket.setOrientation(LinearLayout.VERTICAL);
        tabMarket.setVisibility(View.GONE);
        Button btnBuy = new Button(this);
        btnBuy.setText("КУПИТЬ Karambit \"Gold\" — 350 G");
        btnBuy.setBackgroundColor(Color.parseColor("#2E3748"));
        btnBuy.setTextColor(Color.parseColor("#FFC107"));
        tabMarket.addView(btnBuy, new LinearLayout.LayoutParams(560, 140));
        content.addView(tabMarket, new FrameLayout.LayoutParams(-1, -1));
        loaderScreen = new LinearLayout(this);
        loaderScreen.setOrientation(LinearLayout.VERTICAL);
        loaderScreen.setBackgroundColor(Color.parseColor("#0B0E14"));
        loaderScreen.setGravity(Gravity.CENTER);
        loaderScreen.setPadding(80, 40, 80, 40);

        TextView bigLogo = new TextView(this);
        bigLogo.setText("STANDTOP 2");
        bigLogo.setTextColor(Color.parseColor("#FF9800"));
        bigLogo.setTextSize(38);
        bigLogo.setTypeface(null, Typeface.BOLD);
        loaderScreen.addView(bigLogo);

        txtStatus = new TextView(this);
        txtStatus.setText("Кэш игры не найден в папке srceng");
        txtStatus.setTextColor(Color.parseColor("#B0BEC5"));
        txtStatus.setPadding(0, 24, 0, 24);
        loaderScreen.addView(txtStatus);

        progressBar = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        progressBar.setMax(100);
        loaderScreen.addView(progressBar, new LinearLayout.LayoutParams(-1, 30));

        btnDownloadCache = new Button(this);
        btnDownloadCache.setText("СКАЧАТЬ ИГРУ");
        btnDownloadCache.setBackgroundColor(Color.parseColor("#FF9800"));
        btnDownloadCache.setTextColor(Color.BLACK);
        btnDownloadCache.setTypeface(null, Typeface.BOLD);
        LinearLayout.LayoutParams dlParams = new LinearLayout.LayoutParams(380, 120);
        dlParams.topMargin = 30;
        loaderScreen.addView(btnDownloadCache, dlParams);

        root.addView(loaderScreen, new FrameLayout.LayoutParams(-1, -1));
        setContentView(root);

        File cstrike = new File(GAME_DIR + "/cstrike");
        if (cstrike.exists() && cstrike.isDirectory()) {
            loaderScreen.setVisibility(View.GONE);
        }

        btnPlay.setOnClickListener(v -> showTab(tabPlay, tabInv, tabShop, tabMarket));
        btnInv.setOnClickListener(v -> showTab(tabInv, tabPlay, tabShop, tabMarket));
        btnShop.setOnClickListener(v -> showTab(tabShop, tabPlay, tabInv, tabMarket));
        btnMarket.setOnClickListener(v -> showTab(tabMarket, tabPlay, tabInv, tabShop));
        btnDownloadCache.setOnClickListener(v -> startDownload());

        btnOpenCase.setOnClickListener(v -> {
            if (gold >= 100) {
                gold -= 100;
                String[] drops = {"M4 \"Necromancer\"", "USP \"Genesis\"", "Butterfly \"Legacy\""};
                String win = drops[new Random().nextInt(drops.length)];
                addSkin(win);
                Toast.makeText(this, "Выпало: " + win, Toast.LENGTH_SHORT).show();
            } else Toast.makeText(this, "Недостаточно Gold!", Toast.LENGTH_SHORT).show();
        });

        btnBuy.setOnClickListener(v -> {
            if (gold >= 350) {
                gold -= 350;
                addSkin("Karambit \"Gold\"");
                Toast.makeText(this, "Куплено на рынке!", Toast.LENGTH_SHORT).show();
            } else Toast.makeText(this, "Недостаточно Gold!", Toast.LENGTH_SHORT).show();
        });

        btnLaunch.setOnClickListener(v -> {
            Intent launchIntent = getPackageManager().getLaunchIntentForPackage("com.valvesoftware.source");
            if (launchIntent != null) startActivity(launchIntent);
            else Toast.makeText(this, "Установите APK клиента Source Engine!", Toast.LENGTH_LONG).show();
        });
    }

    private Button makeNavBtn(String text, String bg, String fg) {
        Button b = new Button(this);
        b.setText(text);
        b.setBackgroundColor(Color.parseColor(bg));
        b.setTextColor(Color.parseColor(fg));
        b.setTypeface(null, Typeface.BOLD);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(180, 110);
        p.bottomMargin = 16;
        b.setLayoutParams(p);
        return b;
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

                runOnUiThread(() -> txtStatus.setText("Распаковка файлов..."));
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
