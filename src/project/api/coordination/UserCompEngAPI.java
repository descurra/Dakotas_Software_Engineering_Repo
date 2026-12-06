package project.api.coordination;

import project.annotations.NetworkAPI;
import project.api.coordination.user.JobRequest;
import project.api.coordination.jobhandler.JobResponse;

@NetworkAPI
public interface UserCompEngAPI {
    JobResponse submitJob(JobRequest job);
    //Job response is returned
}
