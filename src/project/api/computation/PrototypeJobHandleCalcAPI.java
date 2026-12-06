package project.api.computation;

import project.annotations.ConceptualAPIPrototype;
import project.api.computation.calculate.Solution;
import project.api.computation.jobhandler.Computation;

public class PrototypeJobHandleCalcAPI {
    
    private JobHandleCalcAPI compute; //compute result of calculation

    public PrototypeJobHandleCalcAPI(JobHandleCalcAPI compute){ //Return type
        this.compute = compute;
    }

    public PrototypeJobHandleCalcAPI() {
       // throw new UnsupportedOperationException("Not supported yet.");
    }
    
    @ConceptualAPIPrototype
    public void prototype(JobHandleCalcAPI api){
        if (api != null) {
            Computation cal = null; // new calculation request
            Solution sol = api.computeResult(cal);
        }

        //sol takes in the compute object
        //Calls Solution object to return the computed result of the calculation

    }
}
