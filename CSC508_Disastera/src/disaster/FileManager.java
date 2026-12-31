package disaster;

import java.io.*;

public class FileManager {
    private static final String FILE_NAME = "disasters.txt";

    public static int loadDisasters(disaster[] arr) {
        int count = 0;
        File file = new File(FILE_NAME);
        
        if (!file.exists()) {
            return 0;
        }

        try {
            BufferedReader br = new BufferedReader(new FileReader(file));
            String line;
            while ((line = br.readLine()) != null && count < arr.length) {
                line = line.trim();
                if (line.equals("")) continue;

                String[] parts = line.split("\\|");
                if (parts.length == 8) {
                    String id = parts[0].trim();
                    String type = parts[1].trim();
                    String country = parts[2].trim();
                    String location = parts[3].trim();
                    int severity = Integer.parseInt(parts[4].trim());
                    int affected = Integer.parseInt(parts[5].trim());
                    String status = parts[6].trim();
                    String date = parts[7].trim();

                    arr[count] = new disaster(id, type, country, location, severity, affected, status, date);
                    count++;
                }
            }
            br.close();
        } catch (IOException e) {
            System.out.println("Error loading file: " + e.getMessage());
        }
        return count;
    }

    public static void saveDisasters(disaster[] arr, int count) {
        try {
            PrintWriter pw = new PrintWriter(new FileWriter(FILE_NAME));
            for (int i = 0; i < count; i++) {
                pw.println(arr[i].toFileString());
            }
            pw.close();
        } catch (IOException e) {
            System.out.println("Error saving file: " + e.getMessage());
        }
    }

    public static boolean exportReport(disaster[] arr, int count, String outputFile) {
        try {
            PrintWriter pw = new PrintWriter(new FileWriter(outputFile));
            pw.println("==========================================");
            pw.println("      DISASTERA GLOBAL STATUS REPORT      ");
            pw.println("==========================================");
            pw.println("Total Records: " + count);

            int pending = 0;
            int dispatched = 0;
            int resolved = 0;
            int totalAffected = 0;

            for (int i = 0; i < count; i++) {
                totalAffected = totalAffected + arr[i].getAffectedPeople();
                if (arr[i].getStatus().equalsIgnoreCase("Pending")) pending++;
                else if (arr[i].getStatus().equalsIgnoreCase("Dispatched")) dispatched++;
                else if (arr[i].getStatus().equalsIgnoreCase("Resolved")) resolved++;
            }

            pw.println("Pending: " + pending + " | Dispatched: " + dispatched + " | Resolved: " + resolved);
            pw.println("Total Affected People: " + totalAffected);
            pw.println("------------------------------------------");
            for (int i = 0; i < count; i++) {
                disaster d = arr[i];
                pw.println(d.getId() + " | " + d.getType() + " | " + d.getLocation() + ", "
                        + d.getCountry() + " | Sev: " + d.getSeverity() + " | Affected: "
                        + d.getAffectedPeople() + " | " + d.getStatus() + " | " + d.getDate());
            }
            pw.println("==========================================");
            pw.close();
            return true;
        } catch (IOException e) {
            return false;
        }
    }
}
