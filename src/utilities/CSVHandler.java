package utilities;
import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class CSVHandler {

    // Assumed delimiter for CSV
    private static final String DELIMITER = ",";

    public List<String[]> getData(String path) {

        List<String[]> data = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new FileReader(path))){

        } catch(IOException e){

        }

        return data;
    }
}