package com.mycompany.login;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class MainTest {

    private final InputStream originalIn = System.in;
    private final PrintStream originalOut = System.out;
    private ByteArrayOutputStream testOut;

    @BeforeEach
    public void setUpOutputStreams() {
        testOut = new ByteArrayOutputStream();
        System.setOut(new PrintStream(testOut));
    }

    @AfterEach
    public void restoreSystemStreams() {
        System.setIn(originalIn);
        System.setOut(originalOut);
    }

    private void provideInput(String data) {
        ByteArrayInputStream testIn = new ByteArrayInputStream(data.getBytes());
        System.setIn(testIn);
    }

    private String getOutput() {
        return testOut.toString();
    }

    @Test
    public void testMain_FullSuccessfulFlow() {
        // Simulated User Input: 
        // FirstName, LastName, ValidUsername, ValidPassword, ValidPhone, CorrectLoginUser, CorrectLoginPass
        String simulatedInput = "John\n"
                              + "Doe\n"
                              + "johndoe123\n"
                              + "P@ssword1\n"
                              + "+27123456789\n"
                              + "johndoe123\n"
                              + "P@ssword1\n";
        
        provideInput(simulatedInput);
        
        // Execute the main method
        Main.main(new String[]{});
        
        String output = getOutput();
        
        // Assertions checking if terminal workflow hit the correct success markers
        assertTrue(output.contains("Registration successful!"));
        assertTrue(output.contains("Login successful! Welcome John Doe"));
    }

    @Test
    public void testMain_LoginFailureAndLockout() {
        // Simulated User Input: 
        // Reg details success, then 3 consecutive wrong login credentials
        String simulatedInput = "Jane\n"
                              + "Smith\n"
                              + "janesmith\n"
                              + "Secure!99\n"
                              + "+27987654321\n"
                              + "janesmith\n" + "wrongpass1\n"  // Attempt 1
                              + "janesmith\n" + "wrongpass2\n"  // Attempt 2
                              + "janesmith\n" + "wrongpass3\n"; // Attempt 3
        
        provideInput(simulatedInput);
        
        Main.main(new String[]{});
        
        String output = getOutput();
        
        assertTrue(output.contains("Registration successful!"));
        assertTrue(output.contains("Incorrect details. Attempts left: 2"));
        assertTrue(output.contains("Incorrect details. Attempts left: 1"));
        assertTrue(output.contains("Incorrect details. Attempts left: 0"));
        assertTrue(output.contains("Too many failed attempts. Access denied."));
        assertFalse(output.contains("Login successful!"));
    }
}