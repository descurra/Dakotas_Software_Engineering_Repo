package project.api.datastorage;

import java.util.List;

import configurations.InputConfig;
import configurations.OutputConfig;
import project.annotations.ProcessAPI;
import project.api.datastorage.jobhandler.Data;
import project.api.datastorage.jobhandler.Location;
import project.api.datastorage.datastore.WriteResponse;

@ProcessAPI
public interface CompEngDatastoreAPI {
    List<Integer> readData(Location read);
    WriteResponse writeData(Data write);
    List<Integer> read(InputConfig inputConfig);
    List<String> write(OutputConfig outputConfig, List<String> data);
    
//only need read and write
//reading from location
    
}
