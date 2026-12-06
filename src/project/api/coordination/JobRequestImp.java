package project.api.coordination;

import configurations.FileInputConfig;
import configurations.FileOutputConfig;
import configurations.InputConfig;
import configurations.OutputConfig;
import project.api.coordination.user.JobRequest;

public class JobRequestImp implements JobRequest{
    private final String jobId;
    private final String jobDescription;
    private final InputConfig inputConfig;
    private final OutputConfig outputConfig;
    private final char delimiter;
    private final String fileName;


    public JobRequestImp(InputConfig inputConfig, OutputConfig outputConfig, char delimiter, String fileName) {
        this("manual-job", "Computation request", inputConfig, outputConfig, delimiter, fileName);
    }

    public JobRequestImp(String jobId, String jobDescription, InputConfig inputConfig, OutputConfig outputConfig, char delimiter, String fileName) {
        this.jobId = jobId;
        this.jobDescription = jobDescription;
        this.inputConfig = inputConfig;
        this.outputConfig = outputConfig;
        this.delimiter = delimiter;
        this.fileName = fileName;
    }

    
    public String getJobId() {
        return jobId;
    }


    public String getJobDescription() {
        return jobDescription;
    }


    public InputConfig getInputConfig() {
        return inputConfig;
    }

    public OutputConfig getOutputConfig() {
        return outputConfig;
    }

    public char getDelimiter() {
        return delimiter;
    }

    // Inside FileInputConfig.java (and FileOutputConfig.java)
    public String getFileName() {
        return fileName;
    }


    @Override
    public Object getComputationType() {
        return "right-triangle-perimeter";
    }

    @Override
    public String getInputFilePath() {
        if (inputConfig instanceof FileInputConfig) {
            return ((FileInputConfig) inputConfig).getFileName();
        }
        return null;
    }

    @Override
    public String getOutputFilePath() {
        if (outputConfig instanceof FileOutputConfig) {
            return ((FileOutputConfig) outputConfig).getFileName();
        }
        return null;
    }

    
}
