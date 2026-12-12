package configurations;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class FileInputConfig implements InputConfig {
    private final String fileName;

    public FileInputConfig(String fileName) {
        this.fileName = fileName;
    } // constructor initialization for fileName

    @Override
    public List<Integer> getUserInputData() {
        List<Integer> userInput = new ArrayList<>(); //getting user input

        try (Scanner scanner = new Scanner(new File(fileName))) {
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine().trim();

                //If the input isn't empty it will seperate values with the delimeter ","
                if (!line.isEmpty()) {
                    for (String part : line.split(",")) { //Delimeter
                        userInput.add(Integer.parseInt(part.trim()));
                    }
                }

            }
        } catch (FileNotFoundException e) {
            throw new IllegalArgumentException("Could not find input file: " + fileName, e);

            /* 
        } catch (IllegalArgumentException e){
            throw new IllegalArgumentException("Input must be a whole integer");*/
        }

        return userInput;
    }

    public String getFileName() {
        return fileName;
    }

    public String getFilePath() {
        return new File(fileName).getAbsolutePath();
    }
}