package ru.makasheva.backgrounddemo;

import android.os.AsyncTask;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import java.util.Random;

public class BackgroundDemoActivity extends AppCompatActivity {
    // Таймер
    private TextView mTimerText;
    private Button mStartTimerButton;
    private Button mStopTimerButton;
    private Handler mHandler = new Handler();
    private int mSeconds = 0;
    private boolean mTimerRunning = false;

    // Фоновая загрузка
    private ProgressBar mProgressBar;
    private TextView mProgressText;
    private TextView mResultText;
    private TextView mErrorText;
    private Button mStartLoadingButton;
    private Button mCancelLoadingButton;
    private LoadingTask mLoadingTask;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_background_demo);
        initTimerUI();
        initLoadingUI();
    }

    private void initTimerUI() {
        mTimerText = findViewById(R.id.timer_text);
        mStartTimerButton = findViewById(R.id.start_timer_button);
        mStopTimerButton = findViewById(R.id.stop_timer_button);

        mStartTimerButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startTimer();
            }
        });

        mStopTimerButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                stopTimer();
            }
        });
    }

    private void startTimer() {
        mTimerRunning = true;
        mSeconds = 0;
        mStartTimerButton.setEnabled(false);
        mStopTimerButton.setEnabled(true);
        // Запускаем обновление таймера
        runTimer();
    }

    private void runTimer() {
        mHandler.post(new Runnable() {
            @Override
            public void run() {
                if (mTimerRunning) {
                    mSeconds++;
                    mTimerText.setText(mSeconds + " секунд");
                    // Запускаем снова через 1 секунду
                    mHandler.postDelayed(this, 1000);
                }
            }
        });
    }

    private void stopTimer() {
        mTimerRunning = false;
        mStartTimerButton.setEnabled(true);
        mStopTimerButton.setEnabled(false);
    }

    private void initLoadingUI() {
        mProgressBar = findViewById(R.id.progress_bar);
        mProgressText = findViewById(R.id.progress_text);
        mResultText = findViewById(R.id.result_text);
        mErrorText = findViewById(R.id.error_text);
        mStartLoadingButton = findViewById(R.id.start_loading_button);
        mCancelLoadingButton = findViewById(R.id.cancel_loading_button);

        mStartLoadingButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startLoading();
            }
        });

        mCancelLoadingButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                cancelLoading();
            }
        });
    }

    private void startLoading() {
        mStartLoadingButton.setEnabled(false);
        mCancelLoadingButton.setEnabled(true);
        mResultText.setText("");
        mErrorText.setVisibility(View.GONE);
        mErrorText.setText("");
        mProgressBar.setProgress(0);
        mProgressText.setText("Прогресс: 0%");
        mLoadingTask = new LoadingTask();
        mLoadingTask.execute(100); // Эмулируем загрузку 100 единиц
    }

    private void cancelLoading() {
        if (mLoadingTask != null && !mLoadingTask.isCancelled()) {
            mLoadingTask.cancel(true);
            mCancelLoadingButton.setEnabled(false);
        }
    }

    // AsyncTask: <Params, Progress, Result>
    private class LoadingTask extends AsyncTask<Integer, Integer, String> {
        private Random random = new Random();

        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            mResultText.setText("Начинаем загрузку...");
        }

        @Override
        protected String doInBackground(Integer... params) {
            int max = params[0];
            try {
                for (int i = 1; i <= max; i++) {
                    // Проверяем, не была ли задача отменена
                    if (isCancelled()) {
                        return "Загрузка отменена пользователем";
                    }

                    // Эмулируем длительную операцию
                    Thread.sleep(100);

                    // Эмулируем ошибку сети с вероятностью 20% (на 50-м элементе)
                    if (i == 50 && random.nextInt(100) < 20) {
                        throw new NetworkException("Ошибка сети: потеря соединения");
                    }

                    // Публикуем прогресс
                    publishProgress(i, max);
                }
            } catch (InterruptedException e) {
                return "Загрузка прервана";
            } catch (NetworkException e) {
                return e.getMessage();
            }
            return "Загрузка завершена! Загружено " + max + " элементов";
        }

        @Override
        protected void onProgressUpdate(Integer... values) {
            int current = values[0];
            int total = values[1];
            int percent = (current * 100) / total;
            mProgressBar.setProgress(percent);
            mProgressText.setText("Прогресс: " + percent + "% (" + current + "/" + total + ")");
        }

        @Override
        protected void onPostExecute(String result) {
            if (result.contains("ошибка") || result.contains("прервана") || result.contains("отменена")) {
                // Это ошибка или отмена
                if (result.contains("отменена")) {
                    mResultText.setText(result);
                    mErrorText.setVisibility(View.GONE);
                } else {
                    mResultText.setText("Ошибка при загрузке");
                    mErrorText.setText(result);
                    mErrorText.setVisibility(View.VISIBLE);
                }
            } else {
                // Успешное завершение
                mResultText.setText(result);
                mErrorText.setVisibility(View.GONE);
            }
            mStartLoadingButton.setEnabled(true);
            mCancelLoadingButton.setEnabled(false);
            mLoadingTask = null;
        }

        @Override
        protected void onCancelled(String result) {
            mResultText.setText(result != null ? result : "Загрузка отменена");
            mErrorText.setVisibility(View.GONE);
            mStartLoadingButton.setEnabled(true);
            mCancelLoadingButton.setEnabled(false);
            mProgressBar.setProgress(0);
            mProgressText.setText("Прогресс: 0%");
            mLoadingTask = null;
        }
    }

    // Класс для ошибки сети
    private static class NetworkException extends Exception {
        public NetworkException(String message) {
            super(message);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Останавливаем таймер и отменяем задачу
        mTimerRunning = false;
        if (mLoadingTask != null) {
            mLoadingTask.cancel(true);
        }
    }
}