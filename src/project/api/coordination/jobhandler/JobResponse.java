package project.api.coordination.jobhandler;

public interface JobResponse {
    String getJobId(); 
    String getJobStatus();
    String getJobResult();
    boolean isSuccess();
    String getMessage();
}
