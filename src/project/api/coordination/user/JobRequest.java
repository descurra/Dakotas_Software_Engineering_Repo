package project.api.coordination.user;

import configurations.InputConfig;
import configurations.OutputConfig;

public interface JobRequest {
    String getJobId(); //methods for job request
    String getJobDescription();
    InputConfig getInputConfig();
    OutputConfig getOutputConfig();
    char getDelimiter();


    Object getInputFilePath();
    Object getOutputFilePath();
    Object getComputationType();
    
}
