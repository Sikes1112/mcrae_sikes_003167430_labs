/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Model;
import java.util.ArrayList;

/**
 *
 * @author mdhyn
 */
public class VitalSignHistory {
    ArrayList<VitalSign> history;
    
    public VitalSignHistory(){
        this.history = new ArrayList<>();
    }
    
    public ArrayList<VitalSign> getHistory() {
        return history;
    }
    
    public void setHistory(ArrayList<VitalSign> history) {
        this.history = history;
    }
    
    public VitalSign addNewVital(){
        // Step 1: Instantiate the Vital Sign
            VitalSign newVital = new VitalSign();
        
        // Step 2: Put the new object in the arrylist
            history.add(newVital);
        
        // Step 3: Return the Vital Sign
            return newVital;
        
    }

    public void deleteVital(VitalSign selectedVital) {
        history.remove(selectedVital);
    }
}
