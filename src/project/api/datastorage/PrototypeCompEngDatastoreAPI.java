package project.api.datastorage;

import java.util.List;

import project.annotations.ProcessAPIPrototype;
import project.api.datastorage.jobhandler.Data;
import project.api.datastorage.jobhandler.Location;
import project.api.datastorage.datastore.WriteResponse;

public class PrototypeCompEngDatastoreAPI {
    public PrototypeCompEngDatastoreAPI() {
        throw new UnsupportedOperationException("Not supported yet.");
    }
    @ProcessAPIPrototype
    public void prototype(CompEngDatastoreAPI api){
        Location readIn = null;

        //Read from user specified input
        List<Integer> readUserInput = api.readData(readIn);
        Data writeOut = null;

        //Write from user specified input
        WriteResponse writeUserInput = api.writeData(writeOut);

    }

    private CompEngDatastoreAPI data; //Data being read in and written

    public PrototypeCompEngDatastoreAPI(CompEngDatastoreAPI data){ //Return type
        this.data = data;
    }
    
}
