package project.api.computation;

import java.util.List;

import project.api.computation.calculate.Solution;
import project.api.computation.jobhandler.Computation;

public class ConceptualAPIImplementation implements JobHandleCalcAPI{

     private final JobHandleCalcAPI conceptualAPI;

    public ConceptualAPIImplementation(JobHandleCalcAPI conceptualAPI) {
        this.conceptualAPI = conceptualAPI;
    }

  
    public ConceptualAPIImplementation() {
        this.conceptualAPI = null;
    }


    public List<Integer> process(List<Integer> readData) {
        if (readData == null) {
            return List.of(); // Return an empty list if input is null
        }
        return null;
    }


    //Step 1 
    //Validation
    public void doComputeResult(Computation cal){
        computeResult(cal);
    }

    //Step 2
    //Pass intergers to  ConceptualAPI implementation
    @Override
    public Solution computeResult(Computation cal) {
        return conceptualAPI.computeResult(cal);

    }


    

    
}
