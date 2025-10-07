package gui;

import java.awt.*;

public class SimulationPanel extends Panel {
    private final int mins;
    private final Button startButton;
    private final Button pauseButton;
    private final Button resetButton;
    private final Label timerLabel;

    public  SimulationPanel()
    {
        this.mins = 0;
        Panel timerPanel = new Panel();
        this.timerLabel  = new Label("00:00");
        timerPanel.add(timerLabel);
        this.startButton = new Button("Start");
        this.resetButton = new Button("Reset");
        this.pauseButton = new Button("Pause");

        add(timerPanel);
        add(startButton);
        add(pauseButton);
        add(resetButton);
    }

    public Button getStartButton() {
        return this.startButton;
    }
    public Button getPauseButton() {
        return this.pauseButton;
    }
    public Button getResetButton() {
        return this.resetButton;
    }

    public void updateTime(String newTime) {
        this.timerLabel.setText(newTime);
    }

}
