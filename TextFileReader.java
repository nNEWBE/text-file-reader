package File;

import java.util.*;

public class TextFileReader {
    public static void main(String[] args) {
        String inputFile = "src/main/java/File/input.txt";
        String outputFile = "src/main/java/File/output.json";

        System.out.println("Reading operations from " + inputFile + "...");
        List<Operation> operations = FileHandler.readOperationsFromFile(inputFile);

        if (operations.isEmpty()) {
            System.out.println("No valid operations found. Exiting.");
            return;
        }

        System.out.println("Successfully parsed operations. Writing to JSON...");
        FileHandler.writeOperationsToJson(outputFile, operations);

        System.out.println("Reading back from JSON file...");
        List<Operation> finalOperations = FileHandler.readOperationsFromJson(outputFile);

        System.out.println("\n Final Output:");
        for (Operation op : finalOperations) {
            System.out.println(op);
        }
    }
}