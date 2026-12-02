//SMOKE TEST FOR API 1
//USER <--> COMPUTE ENGINE
//COORDINATION COMPONENT
//Testing: Job Request and Job Response, 

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;


import project.api.coordination.NetworkAPIImplementation;
import project.api.coordination.UserCompEngAPI;
import project.api.coordination.user.JobRequest;
import project.api.coordination.jobhandler.JobResponse;





//usercomputeapi -> coordination
//webserver -> jobhandler
//UserComputeAPI -> UserCompEngAPI

import static org.mockito.Mockito.when;
public class TestUserCompEngAPI{
    
    //Mocking JobRequest and JobResponse classes to test the PrototypeUserComputeApi class

    @Test
    void testJobRequest() throws Exception{

        UserCompEngAPI mockNetworkAPI = Mockito.mock(UserCompEngAPI.class); //Mocking Network API
        NetworkAPIImplementation jobRequestNAI = new NetworkAPIImplementation(mockNetworkAPI); //Implemeneting mock API, assigning to variable JobRequestNAI

        JobRequest mockJob = Mockito.mock(JobRequest.class); //Mocking Job Request
        when(mockJob.getJobId()).thenReturn("mock_job_id");
        when(mockJob.getJobDescription()).thenReturn("mock_job_description");

        jobRequestNAI.submitJob(mockJob); 

        //Seeting if getJobId and getJobDescription methods work by comparing their outputs with the expected output
        Assertions.assertEquals("mock_job_id", mockJob.getJobId()); 
        Assertions.assertEquals("mock_job_description", mockJob.getJobDescription());
        

        
    }

    @Test
    void testJobResponse() throws Exception{
        UserCompEngAPI mockNetworkAPI = Mockito.mock(UserCompEngAPI.class);
        NetworkAPIImplementation jobResponseNAI = new NetworkAPIImplementation(mockNetworkAPI);

        JobRequest mockJob = Mockito.mock(JobRequest.class); //Mock job to test if reponse works
        JobResponse mockResponse = Mockito.mock(JobResponse.class); //Mocking Job Response
        
        when(mockResponse.getJobId()).thenReturn("mock_job_id");
        when(mockResponse.getJobStatus()).thenReturn("mock_status");
        when(mockResponse.getJobResult()).thenReturn("mock_result");

        when(mockNetworkAPI.submitJob(mockJob)).thenReturn(mockResponse);
        JobResponse actualResponse = jobResponseNAI.submitJob(mockJob);

        Assertions.assertEquals("mock_job_id", mockResponse.getJobId());
        Assertions.assertEquals("mock_status", mockResponse.getJobStatus());
        Assertions.assertEquals("mock_result", mockResponse.getJobResult());
        
        Assertions.assertEquals(mockResponse, actualResponse); //testing response
    }


}
