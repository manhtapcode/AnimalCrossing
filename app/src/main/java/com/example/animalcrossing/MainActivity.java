package com.example.animalcrossing;

import android.animation.ObjectAnimator;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private TextView rabbitScoreTextView, turtleScoreTextView, foxScoreTextView;
    private TextView winnerTextView; // THÊM TEXTVIEW HIỂN THỊ NGƯỜI THẮNG
    private Button playButton;
    private ImageView animal1Image, animal2Image, animal3Image;

    // Scores
    private int rabbitScore = 0;
    private int turtleScore = 0;
    private int foxScore = 0;

    private boolean isRacing = false;
    private Handler handler = new Handler();

    // Animal positions and animators
    private ObjectAnimator[] animators = new ObjectAnimator[3];

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        initializeViews();
        setupButtonClick();
        updateAllScoreDisplays();
    }

    private void initializeViews() {
        rabbitScoreTextView = findViewById(R.id.rabbitScoreTextView);
        turtleScoreTextView = findViewById(R.id.turtleScoreTextView);
        foxScoreTextView = findViewById(R.id.foxScoreTextView);
        winnerTextView = findViewById(R.id.winnerTextView); // KHỞI TẠO WINNER TEXTVIEW
        playButton = findViewById(R.id.playButton);
        animal1Image = findViewById(R.id.animal1Image);
        animal2Image = findViewById(R.id.animal2Image);
        animal3Image = findViewById(R.id.animal3Image);
    }

    private void setupButtonClick() {
        playButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!isRacing) {
                    startRace();
                }
            }
        });
    }

    private void startRace() {
        isRacing = true;
        playButton.setEnabled(false);
        playButton.setText("RACING...");

        // Ẩn thông báo người thắng khi bắt đầu cuộc đua mới
        winnerTextView.setVisibility(View.GONE);

        // Reset animal positions
        resetAnimalPositions();

        // Start all animals with random speeds
        startAnimalAnimation(0, animal1Image); // Pikachu
        startAnimalAnimation(1, animal2Image); // Squirtle
        startAnimalAnimation(2, animal3Image); // Lapras
    }

    private void resetAnimalPositions() {
        animal1Image.setTranslationX(0f);
        animal2Image.setTranslationX(0f);
        animal3Image.setTranslationX(0f);

        // Cancel any existing animations
        for (int i = 0; i < 3; i++) {
            if (animators[i] != null && animators[i].isRunning()) {
                animators[i].cancel();
            }
        }
    }

    private void startAnimalAnimation(final int animalIndex, ImageView animalImage) {
        // Calculate random speed for each animal (different speeds for variety)
        final long duration = 2000 + (long)(Math.random() * 3000);

        // Calculate maximum translation (track width minus animal width and finish line)
        int trackWidth = getTrackWidth();
        float maxTranslation = trackWidth - animalImage.getWidth() - 100; // 100 for margin

        animators[animalIndex] = ObjectAnimator.ofFloat(animalImage, "translationX", maxTranslation);
        animators[animalIndex].setDuration(duration);

        animators[animalIndex].start();

        // Check for winner when this animal finishes
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                if (isRacing) {
                    // This animal won the race
                    declareWinner(animalIndex);
                }
            }
        }, duration);
    }

    private int getTrackWidth() {
        // Estimate track width based on screen width minus padding
        return getResources().getDisplayMetrics().widthPixels - 100;
    }

    private void declareWinner(int winnerIndex) {
        if (!isRacing) return;

        isRacing = false;

        // Stop all animations
        for (int i = 0; i < 3; i++) {
            if (animators[i] != null && animators[i].isRunning()) {
                animators[i].cancel();
            }
        }

        // HIỂN THỊ TÊN CON VẬT CHIẾN THẮNG
        showWinner(winnerIndex);

        // Update scores based on winner
        updateScores(winnerIndex);

        // Enable play button after a delay
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                playButton.setEnabled(true);
                playButton.setText("PLAY AGAIN");
            }
        }, 2000);
    }

    // PHƯƠNG THỨC MỚI: HIỂN THỊ NGƯỜI THẮNG
    private void showWinner(int winnerIndex) {
        String winnerName = "";
        int textColor = Color.BLACK;

        switch (winnerIndex) {
            case 0: // Pikachu wins
                winnerName = "🎉 PIKACHU WINS! 🎉";
                textColor = Color.parseColor("#FF6B35");
                break;
            case 1: // Squirtle wins
                winnerName = "🎉 SQUIRTLE WINS! 🎉";
                textColor = Color.parseColor("#32CD32");
                break;
            case 2: // Lapras wins
                winnerName = "🎉 LAPRAS WINS! 🎉";
                textColor = Color.parseColor("#4682B4");
                break;
        }

        winnerTextView.setText(winnerName);
        winnerTextView.setTextColor(textColor);
        winnerTextView.setVisibility(View.VISIBLE);
    }

    private void updateScores(int winnerIndex) {
        // Update individual scores - CHO PHÉP ĐIỂM ÂM
        switch (winnerIndex) {
            case 0: // Pikachu wins
                rabbitScore += 10;
                turtleScore -= 5;  // Trừ trực tiếp, có thể âm
                foxScore -= 5;     // Trừ trực tiếp, có thể âm
                break;
            case 1: // Squirtle wins
                turtleScore += 10;
                rabbitScore -= 5;  // Trừ trực tiếp, có thể âm
                foxScore -= 5;     // Trừ trực tiếp, có thể âm
                break;
            case 2: // Lapras wins
                foxScore += 10;
                rabbitScore -= 5;  // Trừ trực tiếp, có thể âm
                turtleScore -= 5;  // Trừ trực tiếp, có thể âm
                break;
        }

        // Update all displays
        updateAllScoreDisplays();
    }

    private void updateAllScoreDisplays() {
        rabbitScoreTextView.setText(String.valueOf(rabbitScore));
        turtleScoreTextView.setText(String.valueOf(turtleScore));
        foxScoreTextView.setText(String.valueOf(foxScore));

        // Hiển thị màu cho điểm âm/dương
        setScoreColor(rabbitScoreTextView, rabbitScore);
        setScoreColor(turtleScoreTextView, turtleScore);
        setScoreColor(foxScoreTextView, foxScore);
    }

    private void setScoreColor(TextView textView, int score) {
        if (score < 0) {
            textView.setTextColor(Color.RED);
        } else {
            textView.setTextColor(Color.GREEN);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Clean up handlers to prevent memory leaks
        handler.removeCallbacksAndMessages(null);
    }
}