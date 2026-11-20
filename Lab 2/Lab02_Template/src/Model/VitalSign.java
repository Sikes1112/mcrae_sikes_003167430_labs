/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Model;

/**
 *
 * @author mdhyn
 */
public class VitalSign {
    //Basic vital signs
    String date;
    float temperature;
    double bloodPressure;
    int pulse;
    boolean isConcious;

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public float getTemperature() {
        return temperature;
    }

    public void setTemperature(float temperature) {
        this.temperature = temperature;
    }

    public double getBloodPressure() {
        return bloodPressure;
    }

    public void setBloodPressure(double bloodPressure) {
        this.bloodPressure = bloodPressure;
    }

    public int getPulse() {
        return pulse;
    }

    public void setPulse(int pulse) {
        this.pulse = pulse;
    }

    public boolean getIsConcious() {
        return isConcious;
    }

    public void setIsConcious(boolean isConcious) {
        this.isConcious = isConcious;
    }
    
    @Override
    public String toString(){
        return getDate();
    }
}
