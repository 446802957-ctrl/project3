package project3;

import java.io.*;
import java.util.*;

class RegistrationSystem {
    private final Map<String, Student> byId = new LinkedHashMap<>();
    private static final String DATA_FILE = "students.csv";

    public boolean addStudent(Student s) {
        if (byId.containsKey(s.getKkuId())) return false;
        byId.put(s.getKkuId(), s);
        return true;
    }
    public Student find(String id) { return byId.get(id); }

    public void listAll() {
        if (byId.isEmpty()) { System.out.println("No students yet.\n"); return; }
        System.out.printf("%-12s %-26s %-13s %-8s %-17s%n",
                "ID","Name","Level","Courses","Policy Threshold");
        System.out.println("---------------------------------------------------------------------");
        for (Student s : byId.values()) {
            System.out.printf("%-12s %-26s %-13s %-8d %-17s%n",
                    s.getKkuId(), s.getName(), s.level(), s.getNumCourses(), s.getPolicy().threshold() + "%");
        }
        System.out.println();
    }

    /* ---------- File I/O ---------- */

    // Read students from CSV at startup
    public void loadFromFile() {
        File f = new File(DATA_FILE);
        if (!f.exists()) return; // nothing yet
        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String line;
            while ((line = br.readLine()) != null) {
                // id,name,level,numCourses,marks(semicolon)
                // e.g., 446802957,Mohammad Ali,UG,3,78;87;77
                String[] parts = line.split(",", 5);
                if (parts.length < 5) continue;
                String id = parts[0].trim();
                String name = parts[1].trim();
                String level = parts[2].trim();
                int n = Integer.parseInt(parts[3].trim());
                String marksStr = parts[4].trim();

                Student s = level.equalsIgnoreCase("UG")
                        ? new UndergradStudent(name, id, n)
                        : new GradStudent(name, id, n);

                if (!marksStr.isEmpty()) {
                    String[] ms = marksStr.split(";");
                    for (int i = 0; i < Math.min(ms.length, s.getNumCourses()); i++) {
                        try { s.setMark(i, Integer.parseInt(ms[i].trim())); } catch (Exception ignored) {}
                    }
                }
                addStudent(s);
            }
        } catch (IOException e) {
            System.out.println("Load error: " + e.getMessage());
        }
    }

    // Write students to CSV (call on Exit)
    public void saveToFile() {
        try (PrintWriter pw = new PrintWriter(new FileWriter(DATA_FILE))) {
            for (Student s : byId.values()) {
                String levelTag = (s instanceof UndergradStudent) ? "UG" : "GR";
                StringBuilder marks = new StringBuilder();
                List<Integer> list = s.getMarks();
                for (int i = 0; i < list.size(); i++) {
                    if (i > 0) marks.append(';');
                    marks.append(list.get(i));
                }
                pw.printf("%s,%s,%s,%d,%s%n",
                        s.getKkuId(), s.getName(), levelTag, s.getNumCourses(), marks);
            }
        } catch (IOException e) {
            System.out.println("Save error: " + e.getMessage());
        }
    }
}
