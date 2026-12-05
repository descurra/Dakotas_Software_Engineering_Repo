package project.api.computation.calculate;

import java.util.List;

public interface Solution {
    int getResult();
    List<Integer> getOutput();
    String getMessage();
    String getStatus();

    // Interface for the solution of a computation
    // This can be implemented to provide different types of solutions
}
