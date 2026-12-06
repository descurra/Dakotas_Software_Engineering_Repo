import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import configurations.InputConfig;
import configurations.OutputConfig;
import project.api.datastorage.CompEngDatastoreAPI;
import project.api.datastorage.jobhandler.Data;
import project.api.datastorage.jobhandler.Location;
import project.api.datastorage.datastore.WriteResponse;

public class InMemoryDataStore implements CompEngDatastoreAPI {

    public InMemoryDataStore() {
    }

    @Override
    public List<Integer> read(InputConfig inputConfig) {
        if (inputConfig == null || inputConfig.getUserInputData() == null) {
            return Collections.emptyList();
        }
        return inputConfig.getUserInputData();
    }

    @Override
    public List<String> write(OutputConfig outputConfig, List<String> data) {
        if (outputConfig == null || data == null) {
            return Collections.emptyList();
        }

        List<String> output = outputConfig.getDataOutput();
        if (output == null) {
            return new ArrayList<>(data);
        }

        try {
            // Store the values in the OutputConfig itself so callers can inspect
            // the in-memory output after the write completes.
            output.addAll(data);
            return output;
        } catch (UnsupportedOperationException e) {
            return new ArrayList<>(data);
        }
    }

    @Override
    public List<Integer> readData(Location read) {
        return Collections.emptyList();
    }

    @Override
    public WriteResponse writeData(Data write) {
        List<Integer> output = (write != null && write.getDataContent() != null)
            ? Collections.unmodifiableList(new ArrayList<>(write.getDataContent()))
            : Collections.emptyList();

        return new WriteResponse() {
            @Override
            public List<Integer> getOutput() {
                return output;
            }

            @Override
            public String getMessage() {
                return "Stored in memory";
            }

            @Override
            public String getStatus() {
                return "SUCCESS";
            }
        }; //
    }
}
