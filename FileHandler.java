package File;

import java.io.*;
import java.util.*;

public class FileHandler {

    public static List<Operation> readOperationsFromFile(String filename) {
        List<Operation> operations = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new FileReader(filename))) {
            String line;
            while ((line = reader.readLine()) != null) {
                try {
                    line = line.trim();
                    if (line.isEmpty()) continue;

                    String[] parts = line.split(" ");
                    if (parts.length != 3) throw new IllegalArgumentException("Invalid format: " + line);

                    double numOne = Double.parseDouble(parts[0]);
                    String operator = parts[1];
                    double numTwo = Double.parseDouble(parts[2]);

                    double result = performOperation(numOne, numTwo, operator);

                    operations.add(new Operation(numOne, numTwo, operator, result));

                } catch (Exception e) {
                    System.err.println("Skipping invalid line: " + line + " (" + e.getMessage() + ")");
                }
            }
        } catch (IOException e) {
            System.err.println("Error reading file: " + filename + " (" + e.getMessage() + ")");
        }

        return operations;
    }

    private static double performOperation(double a, double b, String op) {
        return switch (op) {
            case "+" -> a + b;
            case "-" -> a - b;
            case "*" -> a * b;
            case "/" -> (b != 0) ? a / b : Double.NaN;
            default -> throw new IllegalArgumentException("Unknown operator: " + op);
        };
    }

    public static void writeOperationsToJson(String filename, List<Operation> operations) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filename))) {
            StringBuilder jsonBuilder = new StringBuilder();
            jsonBuilder.append("[\n");

            for (int i = 0; i < operations.size(); i++) {
                Operation op = operations.get(i);
                jsonBuilder.append("  {\n");
                jsonBuilder.append("    \"numOne\": ").append(op.getNumOne()).append(",\n");
                jsonBuilder.append("    \"numTwo\": ").append(op.getNumTwo()).append(",\n");
                jsonBuilder.append("    \"operator\": \"").append(op.getOperator()).append("\",\n");
                jsonBuilder.append("    \"result\": ").append(op.getResult()).append("\n");
                jsonBuilder.append("  }");

                if (i < operations.size() - 1) jsonBuilder.append(",");
                jsonBuilder.append("\n");
            }

            jsonBuilder.append("]\n");

            writer.write(jsonBuilder.toString());
            System.out.println("JSON file written successfully to " + filename);

        } catch (IOException e) {
            System.err.println("Error writing JSON file: " + e.getMessage());
        }
    }

    public static List<Operation> readOperationsFromJson(String filename) {
        List<Operation> operations = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new FileReader(filename))) {
            String line;
            double numOne = 0, numTwo = 0, result = 0;
            String operator = null;

            while ((line = reader.readLine()) != null) {
                line = line.trim();

                if (line.equals("[") || line.equals("]") || line.equals("],") || line.equals("{") || line.equals("},"))
                    continue;

                if (line.endsWith(",")) line = line.substring(0, line.length() - 1);

                if (line.contains("\"numOne\"")) {
                    numOne = Double.parseDouble(line.split(":")[1].trim());
                } else if (line.contains("\"numTwo\"")) {
                    numTwo = Double.parseDouble(line.split(":")[1].trim());
                } else if (line.contains("\"operator\"")) {
                    operator = line.split(":")[1].trim().replace("\"", "");
                } else if (line.contains("\"result\"")) {
                    result = Double.parseDouble(line.split(":")[1].trim());
                    operations.add(new Operation(numOne, numTwo, operator, result));
                }
            }

        } catch (IOException e) {
            System.err.println("Error reading JSON file: " + e.getMessage());
        }

        return operations;
    }
}