package project.api.coordination;

import project.annotations.NetworkAPIPrototype;
import project.api.coordination.user.JobRequest;
import project.api.coordination.jobhandler.JobResponse;

public class PrototypeUserCompEngAPI {

    public PrototypeUserCompEngAPI() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @NetworkAPIPrototype
    public void prototype(UserCompEngAPI api){
        JobRequest newJob = null; //new job request
        JobResponse jobRes = api.submitJob(newJob); 

        //api takes in the UserComputeAPI object
        //Calls UserComputeAPI object to return the response of the job submission
    } 
    
    private UserCompEngAPI submit; //user submits job

    public PrototypeUserCompEngAPI(UserCompEngAPI submit){ //Return type
        this.submit = submit;
    }
}
