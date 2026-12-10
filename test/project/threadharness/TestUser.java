package project.threadharness;


import java.io.File;

import configurations.FileInputConfig;
import configurations.FileOutputConfig;
import project.api.coordination.JobRequestImp;
import project.api.coordination.UserCompEngAPI;
import project.api.coordination.user.JobRequest;


public class TestUser {
	
	// TODO 3: change the type of this variable to the name you're using for your
	// @NetworkAPI interface; also update the parameter passed to the constructor
	private final UserCompEngAPI coordinator;

	public TestUser(UserCompEngAPI coordinator) {
		this.coordinator = coordinator;
	}

	public void run(String outputPath) {
		char delimiter = ';';
		String inputPath = "test" + File.separatorChar + "testInputFile.txt";
		
		// TODO 4: Call the appropriate method(s) on the coordinator to get it to 
		// run the compute job specified by inputPath, outputPath, and delimiter

		JobRequest jobRequest = new JobRequestImp(new FileInputConfig(inputPath), new FileOutputConfig(outputPath), delimiter);
		coordinator.submitJob(jobRequest);

		
	}

}
