package project.api.computation;

import project.annotations.ConceptualAPI;
import project.api.computation.calculate.Solution;
import project.api.computation.jobhandler.Computation;


@ConceptualAPI 
public interface JobHandleCalcAPI {
    Solution computeResult(Computation cal);
    //Creating solution from computed calculation
    
}
