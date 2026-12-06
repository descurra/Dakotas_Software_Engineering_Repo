package project.checkpointtests;

import project.api.computation.JobHandleCalcAPI;
import project.api.computation.ConceptualAPIImplementation;

import project.api.coordination.UserCompEngAPI;
import project.api.coordination.user.JobRequest;
import project.api.coordination.NetworkAPIImplementation;

import project.api.datastorage.CompEngDatastoreAPI;
import project.api.datastorage.ProcessAPIImplementation;
import configurations.InputConfig;
import configurations.OutputConfig; 

import project.api.coordination.user.JobRequest;
import project.api.coordination.JobRequestImp;

import configurations.FileInputConfig;
import configurations.FileOutputConfig;



 




public class ManualTestingFramework {
    
    public static final String INPUT = "manualTestInput.txt";
    public static final String OUTPUT = "manualTestOutput.txt";

    public static final char DEL = ',';

    public static void main(String[] args) {
        // TODO 1:
        // Instantiate a real (ie, class definition lives in the src/ folder) implementation 
        // of all 3 APIs

        //Conceptual API implementation 
        JobHandleCalcAPI conceptualAPI = new ConceptualAPIImplementation();
       
        //Process API Implementation
        CompEngDatastoreAPI processAPI = new ProcessAPIImplementation();

        //Network API Implementation
        UserCompEngAPI networkAPI = new NetworkAPIImplementation(processAPI, conceptualAPI);




        //
        // TODO 2:
        // Run a computation with an input file of <root project dir>/manualTestInput.txt
        // and an output of <root project dir>/manualTestOutput.txt, with a delimiter of ',' 
        //
        //
        // Helpful hint: the working directory of this program is <root project dir>,
        // so you can refer to the files just using the INPUT/OUTPUT constants. You do not 
        // need to (and should not) actually create those files in your repo

        InputConfig inputConfig = new FileInputConfig(INPUT);
        OutputConfig outputConfig = new FileOutputConfig(OUTPUT);
        JobRequest job = new JobRequestImp(inputConfig, outputConfig, DEL, "fileName");

        networkAPI.submitJob(job);
    }
}
