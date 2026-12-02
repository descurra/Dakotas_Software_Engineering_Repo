package project.api.coordination;

import project.api.compdatastoreapi.ComputeDatabaseAPI;
import project.api.coordination.user.JobRequest;
import project.api.coordination.jobhandler.JobResponse;
import project.api.webservercalcapi.WebCalculateAPI;

public class NetworkAPIImplementation implements UserCompEngAPI{

    private final UserCompEngAPI networkAPI;


    //Recieve request to start computation and return result status
    public NetworkAPIImplementation( UserCompEngAPI networkAPI) {
        this.networkAPI = networkAPI;
    }

    public NetworkAPIImplementation(ComputeDatabaseAPI processAPI, WebCalculateAPI conceptualAPI) {
        this.networkAPI = null;
        //TODO Auto-generated constructor stub
    }


    //Step 1 
    //Validation
    public void doSubmitJob(JobRequest job){
        submitJob(job);
    }


    // Step 2
    // Request ProcessAPI implementation to read in input from user specified location
    @Override
    public JobResponse submitJob(JobRequest job) {
        return networkAPI.submitJob(job);
        

        //Process API runs readData method
        //Submit job
        //Submit job to job handler (webserver) da
        
    }

    
}
