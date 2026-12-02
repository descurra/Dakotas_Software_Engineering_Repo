package project.api.datastorage;

import java.util.List;

import configurations.InputConfig;
import configurations.OutputConfig;
import project.api.datastorage.jobhandler.Data;
import project.api.datastorage.jobhandler.Location;
import project.api.datastorage.datastore.WriteResponse;

public class ProcessAPIImplementation implements CompEngDatastoreAPI{

    private final CompEngDatastoreAPI processAPI;

    public ProcessAPIImplementation(CompEngDatastoreAPI processAPI) {
        this.processAPI = processAPI;
    }

    
    public ProcessAPIImplementation() {
        this.processAPI = null;
        //TODO Auto-generated constructor stub
    }


    // Request ProcessAPI implementation to write output
    //Write to user specified location
    @Override
    public WriteResponse writeData(Data write) {
        return processAPI.writeData(write);
    }

    //put in process api implementations


    //Read in data
    @Override
    public List<Integer> readData(Location read) {
        return processAPI.readData(read);
    }


    @Override
    public List<Integer> read(InputConfig inputConfig) {
        return processAPI.read(inputConfig);

    }


    @Override
    public boolean write(OutputConfig outputConfig, List<String> data) {
        return processAPI.write(outputConfig, data);

    }
    
}
