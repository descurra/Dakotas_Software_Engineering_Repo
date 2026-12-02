//SMOKE TEST FOR API 3
//COMPUTATION COMPONENT
//Components within compute engine
//Testing: Soltion, Comp

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import project.api.computation.calculate.Solution;
import project.api.computation.jobhandler.Computation;
import project.api.computation.JobHandleCalcAPI;
import project.api.computation.ConceptualAPIImplementation;


import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class TestJobHandlerCalcAPI{
    @Test
    void testSolution() throws Exception{
        JobHandleCalcAPI mockConceptualAPI = Mockito.mock(JobHandleCalcAPI.class);
        ConceptualAPIImplementation solutionCAI = new ConceptualAPIImplementation(mockConceptualAPI);

        Computation mockComp = mock(Computation.class);
        Solution mockSolution = mock(Solution.class);
        when(mockSolution.getResult()).thenReturn(30);

        when(mockConceptualAPI.computeResult(mockComp)).thenReturn(mockSolution);
        Solution actualSolution = solutionCAI.computeResult(Mockito.mock(Computation.class));

        Assertions.assertEquals(30, mockSolution.getResult());
        Assertions.assertNotNull(actualSolution);
    }

    @Test
    void testComp() throws Exception{
        JobHandleCalcAPI mockConceptualAPI = Mockito.mock(JobHandleCalcAPI.class);
        ConceptualAPIImplementation compCAI = new ConceptualAPIImplementation(mockConceptualAPI);

        Computation mockComp = mock(Computation.class);
        when(mockComp.getExpression()).thenReturn("mock_expression");

        compCAI.computeResult(mockComp);

        Assertions.assertEquals("mock_expression", mockComp.getExpression());
    }






}