package project.api.datastorage.datastore;

import java.util.List;

public interface WriteResponse {
    List<Integer> getOutput();
    String getMessage();
    String getStatus();
}
