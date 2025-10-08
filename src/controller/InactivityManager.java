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
        this.timer = new Timer("InactivityTimer", true); // Daemon thread
    }

    /**
     * Resets the inactivity timer. Should be called on any user action.
     */
    public synchronized void reset() {
        if (isPaused) {
            return; // Do not reset if the timer is paused
        }

        if (timer != null) {
            timer.cancel();
        }
        timer = new Timer("InactivityTimer", true);

        // Schedule the warning dialog to appear before the final timeout
        timer.schedule(new TimerTask() {
            @Override
            public void run() {
                showWarningDialog();
            }
        }, (INACTIVITY_TIMEOUT_SECONDS - WARNING_DIALOG_SECONDS) * 1000L);
    }

    /**
     * Pauses the inactivity timer (e.g., during simulation or when an airport is selected).
     */
    public synchronized void pause() {
        if (timer != null) {
            timer.cancel();
            timer = null;
        }
        isPaused = true;
        System.out.println("Inactivity timer paused.");
    }

    /**
     * Resumes the inactivity timer and resets the countdown.
     */
    public synchronized void resume() {
        isPaused = false;
        System.out.println("Inactivity timer resumed.");
        reset();
    }

    private void showWarningDialog() {
        WarningDialog warningDialog = new WarningDialog(parentFrame, this);
        warningDialog.setVisible(true);
    }

    /**
     * Stops the timer completely.
     */
    public synchronized void stop() {
        if (timer != null) {
            timer.cancel();
        }
        isPaused = true;
    }
}