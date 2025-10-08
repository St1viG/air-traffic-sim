package simulation;

import controller.TrafficController;

import java.awt.Label;

public class SimulationTimer extends Thread{
    private Label label;
    private int min;
    private boolean active;
    private int tick;
    private TrafficController controller;

    public SimulationTimer(TrafficController controller){
        this.tick = 100;
        this.label = new Label("00:00");
        this.controller = controller;
    }

    @Override
    public void run(){
        try{
            while(true){
                synchronized (this){
                    while(!active){
                        wait();
                    }
                }
                while(active){
                    label.setText(toString());
                    label.revalidate();
                    this.min += 1;
                    controller.executeSimulationStep();
                    controller.updateSimTimeDisplay();
                    Thread.sleep(tick);
                }
            }
        }catch(InterruptedException e){

        }
    }

    @Override
    public String toString() {
        return String.format("%02d:%02d", min / 60, min % 60);
    }

    public synchronized void reset(){
        this.min = 0;
    }

    public synchronized void pause(){
        active = false;
    }

    public synchronized void go(){
        active = true;
        this.notify();
    }

    public synchronized void stopTimer(){
        this.min = 0;
        controller.updateSimTimeDisplay();
        this.interrupt();
    }

    public boolean getStatus(){
        return active;
    }
}
