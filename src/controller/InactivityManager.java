package controller;

import gui.WarningDialog;
import java.awt.Frame;
import java.util.Timer;
import java.util.TimerTask;

public class InactivityManager {
    private static final int INACTIVITY_TIMEOUT_SECONDS = 60;
    private static final int WARNING_DIALOG_SECONDS = 5;

    private Timer timer;
    private final Frame parentFrame;
    private boolean isPaused = false;

    public InactivityManager(Frame parentFrame) {
        this.parentFrame = parentFrame;
        this.timer = new Timer("InactivityTimer", true);
    }

    public synchronized void reset() {
        if (isPaused) {
            return;
        }

        if (timer != null) {
            timer.cancel();
        }
        timer = new Timer("InactivityTimer", true);

        timer.schedule(new TimerTask() {
            @Override
            public void run() {
                showWarningDialog();
            }
        }, (INACTIVITY_TIMEOUT_SECONDS - WARNING_DIALOG_SECONDS) * 1000L);
    }

    public synchronized void pause() {
        if (timer != null) {
            timer.cancel();
            timer = null;
        }
        isPaused = true;
        System.out.println("Inactivity timer paused.");
    }

    public synchronized void resume() {
        isPaused = false;
        System.out.println("Inactivity timer resumed.");
        reset();
    }

    private void showWarningDialog() {
        WarningDialog warningDialog = new WarningDialog(parentFrame, this);
        warningDialog.setVisible(true);
    }

    public synchronized void stop() {
        if (timer != null) {
            timer.cancel();
        }
        isPaused = true;
    }
}