package project.api.coordination.user;

import configurations.InputConfig;
import configurations.OutputConfig;

public interface JobRequest {
    String getJobId();
    String getJobDescription();
    InputConfig getInputConfig();
    OutputConfig getOutputConfig();
    char getDelimiter();

    String getInputFilePath();
    String getOutputFilePath();
    Object getComputationType();
}
