package project3;

import java.util.ArrayList;
import java.util.List;

abstract class Student {
    private String name;
    private String kkuId;
    private final List<Integer> marks; // variable-length
    private final PassPolicy policy;

    protected Student(String name, String kkuId, int numCourses, PassPolicy policy) {
        this.name = toTitleCase(name);
        this.kkuId = kkuId;
        this.policy = policy;
        this.marks = new ArrayList<>(Math.max(0, numCourses));
        for (int i = 0; i < numCourses; i++) marks.add(0); // pre-size with zeros
    }

    public String getName() { return name; }
    public String getKkuId() { return kkuId; }
    public PassPolicy getPolicy() { return policy; }
    public int getNumCourses() { return marks.size(); }
    public int getMark(int i) { return marks.get(i); }
    public List<Integer> getMarks() { return marks; } // for I/O

    public void setMark(int idx, int mark) {
        if (idx < 0 || idx >= marks.size()) throw new IllegalArgumentException("Invalid course index.");
        if (mark < 0 || mark > 100) throw new IllegalArgumentException("Mark must be 0..100.");
        marks.set(idx, mark);
    }

    public double average() {
        if (marks.isEmpty()) return 0;
        int total = 0;
        for (int m : marks) total += m;
        return (double) total / marks.size();
    }

    public int max() {
        int m = marks.get(0);
        for (int v : marks) if (v > m) m = v;
        return m;
    }

    public int min() {
        int m = marks.get(0);
        for (int v : marks) if (v < m) m = v;
        return m;
    }

    public void printMarksTable(boolean withHeader, boolean avgBeside) {
        if (marks.isEmpty()) { System.out.println("No courses.\n"); return; }
        double avg = average();
        if (withHeader) {
            if (avgBeside)
                System.out.printf("%-8s %-8s %-8s %-8s Avg: %.1f%n","Course","Mark","P/F","Tag",avg);
            else {
                System.out.printf("%-8s %-8s %-8s %-8s%n","Course","Mark","P/F","Tag");
                System.out.println("=".repeat(40));
            }
        }
        int max = max(), min = min();
        for (int i = 0; i < marks.size(); i++) {
            int mk = marks.get(i);
            String pf = policy.isPass(mk) ? "Pass" : "Fail";
            String tag = (mk == max ? "Max" : (mk == min ? "Min" : ""));
            System.out.printf("%-8d %-8d %-8s %-8s%n", i + 1, mk, pf, tag);
        }
        if (!avgBeside) System.out.printf("%nAverage: %.1f%n%n", avg);
        else System.out.println();
    }

    public abstract String level();

    protected static String toTitleCase(String s) {
        String[] w = s.trim().split("\\s+");
        StringBuilder b = new StringBuilder();
        for (String x : w) if (!x.isEmpty())
            b.append(Character.toUpperCase(x.charAt(0)))
             .append(x.substring(1).toLowerCase())
             .append(' ');
        return b.toString().trim();
    }
}
