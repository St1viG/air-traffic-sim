package gui;

import controller.InactivityManager;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.Timer;
import java.util.TimerTask;

public class WarningDialog extends Dialog {
    private static final int COUNTDOWN_SECONDS = 5;
    private int remainingSeconds = COUNTDOWN_SECONDS;
    private final Timer countdownTimer;
    private final Label messageLabel;
    private final InactivityManager inactivityManager;

    public WarningDialog(Frame owner, InactivityManager manager) {
        super(owner, "Inactivity Warning", true);
        this.inactivityManager = manager;
        this.countdownTimer = new Timer("WarningCountdown", true);

        setLayout(new BorderLayout(10, 10));
        setSize(350, 150);
        setLocationRelativeTo(owner);

        messageLabel = new Label("", Label.CENTER);
        messageLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        add(messageLabel, BorderLayout.CENTER);

        Panel buttonPanel = new Panel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        Button continueButton = new Button("Continue Working");
        buttonPanel.add(continueButton);
        add(buttonPanel, BorderLayout.SOUTH);

        continueButton.addActionListener(e -> {
            countdownTimer.cancel();
            inactivityManager.reset();
            dispose();
        });

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                countdownTimer.cancel();
                inactivityManager.reset();
                dispose();
            }
        });

        startCountdown();
    }

    private void startCountdown() {
        countdownTimer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                if (remainingSeconds > 0) {
                    messageLabel.setText("Application will close in " + remainingSeconds + " seconds due to inactivity.");
                    remainingSeconds--;
                } else {
                    messageLabel.setText("Closing application...");
                    System.exit(0);
                }
            }
        }, 0, 1000L);
    }
}