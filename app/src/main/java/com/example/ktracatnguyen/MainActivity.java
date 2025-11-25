package com.example.ktracatnguyen;


import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import java.util.Random;

public class MainActivity extends AppCompatActivity {

    ImageView duck1, duck2, duck3;
    TextView score1, score2, score3, tvName;
    Button btnStart;
    Button btnReset;
    Handler handler = new Handler();
    Runnable gameRunnable;



    float[] posX = new float[3];
    float[] speed = new float[3];
    int[] scores = new int[3];
    boolean running = false;

    Random random = new Random();
    int finishX;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        duck1 = findViewById(R.id.duck1);
        duck2 = findViewById(R.id.duck2);
        duck3 = findViewById(R.id.duck3);

        score1 = findViewById(R.id.score1);
        score2 = findViewById(R.id.score2);
        score3 = findViewById(R.id.score3);


        tvName = findViewById(R.id.tvName);
        btnStart = findViewById(R.id.btnStart);

        duck1.post(new Runnable() {
            @Override
            public void run() {
                resetPositions();
            }
        });

        btnStart.setOnClickListener(v -> {
            if (!running) startRace();
            else stopRace();
        });

        setupGameLoop();

        btnReset = findViewById(R.id.btnReset);

        btnReset.setOnClickListener(v -> resetGame());
    }

    private void resetPositions() {
        posX[0] = duck1.getX();
        posX[1] = duck2.getX();
        posX[2] = duck3.getX();

        // reset tốc độ mặc định
        for (int i = 0; i < 3; i++) {
            speed[i] = 0;
            scores[i] = 100; // mỗi vịt bắt đầu 100 điểm
        }
        updateScoreViews();

        finishX = ((int)((duck1.getRootView().getWidth()) - duck1.getWidth() - 16));
    }

    private void startRace() {
        running = true;
        btnStart.setText("STOP");

        for (int i = 0; i < 3; i++) {
            speed[i] = 4 + random.nextFloat() * 6f;
        }
        handler.post(gameRunnable);
    }

    private void stopRace() {
        running = false;
        btnStart.setText("START");
        handler.removeCallbacks(gameRunnable);
    }

    private void setupGameLoop() {
        gameRunnable = new Runnable() {
            @Override
            public void run() {
                if (!running) return;

                // cập nhật vị trí mỗi vịt
                for (int i = 0; i < 3; i++) {
                    speed[i] += (random.nextFloat() - 0.45f) * 0.8f; // +- small change
                    if (speed[i] < 1f) speed[i] = 1f;
                    if (speed[i] > 20f) speed[i] = 20f;

                    posX[i] += speed[i];
                }

                duck1.setX(posX[0]);
                duck2.setX(posX[1]);
                duck3.setX(posX[2]);

                for (int i = 0; i < 3; i++) {
                    if (posX[i] >= finishX) {
                        // Con vịt về đích
                        scores[i] += 10; // +10 điểm

                        // 2 con còn lại trừ 5 điểm (không âm)
                        for (int j = 0; j < 3; j++) {
                            if (j != i) {
                                scores[j] -= 5;
                                if (scores[j] < 0) scores[j] = 0;
                            }
                        }

                        updateScoreViews();

                        Toast.makeText(MainActivity.this, "Duck " + (i+1) + " wins!", Toast.LENGTH_SHORT).show();

                        resetForNextRound();
                        running = false;
                        btnStart.setText("START");
                        handler.removeCallbacks(this);
                        return;
                    }
                }

                handler.postDelayed(this, 16);
            }
        };
    }

    private void resetForNextRound() {
        // Reset vị trí nhưng giữ điểm
        duck1.setX(8);
        duck2.setX(8);
        duck3.setX(8);
        posX[0] = duck1.getX();
        posX[1] = duck2.getX();
        posX[2] = duck3.getX();

        for (int i = 0; i < 3; i++) speed[i] = 0;
    }


    private void updateScoreViews() {
        score1.setText("Duck1: " + scores[0]);
        score2.setText("Duck2: " + scores[1]);
        score3.setText("Duck3: " + scores[2]);
    }





    private void resetGame() {
        // Dừng race nếu đang chạy
        running = false;
        handler.removeCallbacks(gameRunnable);
        btnStart.setText("START");

        // Reset scores về 100
        for (int i = 0; i < 3; i++) {
            scores[i] = 100;
        }
        updateScoreViews();

        // Reset vị trí vịt về đầu đường đua
        duck1.setX(8);
        duck2.setX(8);
        duck3.setX(8);

        posX[0] = duck1.getX();
        posX[1] = duck2.getX();
        posX[2] = duck3.getX();

        for (int i = 0; i < 3; i++) {
            speed[i] = 0;
        }

        Toast.makeText(this, "Reset thành công!", Toast.LENGTH_SHORT).show();
    }


}
