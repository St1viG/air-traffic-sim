package simulation;

import controller.TrafficController;
import model.Airport;

public class Simulator{

    private  SimulationTimer worker = null;
    private final TrafficController controller;
    public Simulator(TrafficController controller){
        this.controller = controller;
    }

    public void startSim(){
        if(worker == null){
            this.worker = new SimulationTimer(controller);
            worker.start();
            worker.go();
        }else if(!worker.getStatus()){
            worker.go();
        }
    }

    public void pauseSim(){
        if (worker != null && worker.getStatus()) {
            worker.pause();
        }
    }

    public void resetSim(){
        if (worker != null) {
            worker.stopTimer();
            try {
                worker.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }

        this.worker = null;
    }

    public boolean isRunning() {
        return worker != null && worker.isAlive();
    }

    public boolean isPaused() {
        return worker != null && !worker.getStatus();
    }

    public String getCurrentTime() {
        return (worker != null) ? worker.toString() : "00:00";
    }
}


