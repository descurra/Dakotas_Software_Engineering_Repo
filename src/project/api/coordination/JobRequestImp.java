package project.api.coordination;

import configurations.FileInputConfig;
import configurations.FileOutputConfig;
import configurations.InputConfig;
import configurations.OutputConfig;
import project.api.coordination.user.JobRequest;

public class JobRequestImp implements JobRequest {
    private final String jobId;
    private final String jobDescription;
    private final InputConfig inputConfig;
    private final OutputConfig outputConfig;
    private final char delimiter;

    public JobRequestImp(InputConfig inputConfig, OutputConfig outputConfig, char delimiter) {
        this("manual-job", "Computation request", inputConfig, outputConfig, delimiter);
    }

    public JobRequestImp(String jobId, String jobDescription, InputConfig inputConfig, OutputConfig outputConfig, char delimiter) {
        this.jobId = jobId;
        this.jobDescription = jobDescription;
        this.inputConfig = inputConfig;
        this.outputConfig = outputConfig;
        this.delimiter = delimiter;
    }

    @Override
    public String getJobId() {
        return jobId;
    }

    @Override
    public String getJobDescription() {
        return jobDescription;
    }

    @Override
    public InputConfig getInputConfig() {
        return inputConfig;
    }

    @Override
    public OutputConfig getOutputConfig() {
        return outputConfig;
    }

    @Override
    public char getDelimiter() {
        return delimiter;
    }

    @Override
    public Object getComputationType() {
        return "right-triangle-perimeter";
    }

    @Override
    public String getInputFilePath() {
        if (inputConfig instanceof FileInputConfig fileInput) {
            return fileInput.getFileName();
        }
        return null;
    }

    @Override
    public String getOutputFilePath() {
        if (outputConfig instanceof FileOutputConfig fileOutput) {
            return fileOutput.getFileName();
        }
        return null;
    }
}