package com.example.hrd;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {
    private GameEngine engine;
    private GameBoardView boardView;
    private TextView tvSteps, tvTime, tvBest;
    private Button btnShuffle, btnReset;

    private int seconds = 0;
    private boolean isGameActive = true;
    private Handler handler = new Handler();

    private SharedPreferences prefs;
    private static final String BEST_KEY = "best_steps";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvSteps = findViewById(R.id.tv_steps);
        tvTime = findViewById(R.id.tv_time);
        tvBest = findViewById(R.id.tv_best);
        btnShuffle = findViewById(R.id.btn_shuffle);
        btnReset = findViewById(R.id.btn_reset);
        boardView = findViewById(R.id.board_view);

        engine = new GameEngine();
        boardView.setEngine(engine);

        prefs = getSharedPreferences("puzzle", MODE_PRIVATE);
        int best = prefs.getInt(BEST_KEY, 9999);
        tvBest.setText("最佳: " + (best == 9999 ? "无" : best) + "步");

        engine.shuffle(100);
        updateUI();
        startTimer();

        btnShuffle.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                engine.shuffle(80);
                seconds = 0;
                updateTimeDisplay();
                updateUI();
                isGameActive = true;
                boardView.refresh();
                Toast.makeText(MainActivity.this, "已洗牌", Toast.LENGTH_SHORT).show();
            }
        });

        btnReset.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                engine.reset();
                seconds = 0;
                updateTimeDisplay();
                updateUI();
                isGameActive = true;
                boardView.refresh();
                Toast.makeText(MainActivity.this, "已重置", Toast.LENGTH_SHORT).show();
            }
        });
    }

    public void onTileClick(int row, int col) {
        if (!isGameActive) return;

        if (engine.move(row, col)) {
            boardView.refresh();
            updateUI();

            if (engine.isWin()) {
                isGameActive = false;
                int steps = engine.getMoveCount();
                String time = formatTime(seconds);

                int best = prefs.getInt(BEST_KEY, 9999);
                if (steps < best) {
                    prefs.edit().putInt(BEST_KEY, steps).apply();
                    tvBest.setText("最佳: " + steps + "步");
                }

                showWinDialog(steps, time);
            }
        }
    }

    private void updateUI() {
        tvSteps.setText("步数: " + engine.getMoveCount());
    }

    private void updateTimeDisplay() {
        tvTime.setText("时间: " + formatTime(seconds));
    }

    private String formatTime(int sec) {
        int min = sec / 60;
        int s = sec % 60;
        return String.format("%02d:%02d", min, s);
    }

    private void startTimer() {
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                if (isGameActive) {
                    seconds++;
                    updateTimeDisplay();
                    handler.postDelayed(this, 1000);
                }
            }
        }, 1000);
    }

    private void showWinDialog(int steps, String time) {
        new AlertDialog.Builder(this)
                .setTitle("🎉 胜利！")
                .setMessage("恭喜通关！\n步数：" + steps + "步\n时间：" + time)
                .setPositiveButton("继续挑战", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        engine.shuffle(80);
                        seconds = 0;
                        updateUI();
                        updateTimeDisplay();
                        isGameActive = true;
                        boardView.refresh();
                    }
                })
                .setNegativeButton("退出", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        finish();
                    }
                })
                .setCancelable(false)
                .show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacksAndMessages(null);
    }
}