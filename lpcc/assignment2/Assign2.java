import java.util.*;
import java.io.*;

class MNTEntry {
    String name;
    int index;
    int numArgs;

    MNTEntry(String name, int index, int numArgs) {
        this.name = name;
        this.index = index;
        this.numArgs = numArgs;
    }
}

public class Assign2 {
    static List<MNTEntry> mnt = new ArrayList<>();
    static List<String> mdt = new ArrayList<>();
    static List<String> intermediateCode = new ArrayList<>();
    static List<String> expandedCode = new ArrayList<>();

    public static void main(String[] args) {
        try {
            BufferedReader br = new BufferedReader(new FileReader("assign2_input.asm"));
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = br.readLine()) != null) {
                sb.append(line).append("\n");
            }
            br.close();

            pass1(sb.toString());
            pass2();
            printTables();
        } catch (IOException e) {
            System.out.println("Error reading file: " + e.getMessage());
        }
    }

    static void pass1(String input) {
        String[] lines = input.split("\n");
        boolean isDefinition = false;
        
        for (int i = 0; i < lines.length; i++) {
            String line = lines[i].trim();
            if (line.startsWith("MACRO")) {
                isDefinition = true;
                
                String prototype;
                if (line.length() > 5 && line.charAt(5) == ' ') {
                    prototype = line.substring(5).trim();
                } else {
                    i++;
                    prototype = lines[i].trim();
                }
                
                String[] parts = prototype.split("\\s+");
                String name = parts[0];
                
                String[] params = parts.length > 1 ? parts[1].split(",") : new String[0];
                mnt.add(new MNTEntry(name, mdt.size() + 1, params.length));
                
                
                while (!(line = lines[++i].trim()).equalsIgnoreCase("MEND")) {
                    
                    for (int j = 0; j < params.length; j++) {
                        line = line.replace(params[j].trim(), "#" + (j + 1));
                    }
                    
                    String[] callParts = line.split("\\s+");
                    MNTEntry nested = findMNT(callParts[0]);
                    if (nested != null) {
                        expandToMDT(nested, callParts.length > 1 ? callParts[1].split(",") : new String[0]);
                    } else {
                        mdt.add(line);
                    }
                }
                mdt.add("MEND");
                isDefinition = false;
            } else {
                intermediateCode.add(line);
            }
        }
    }

    static void pass2() {
        for (String line : intermediateCode) {
            String[] parts = line.split("\\s+");
            MNTEntry entry = findMNT(parts[0]);
            
            if (entry != null) {  
                String[] args = parts.length > 1 ? parts[1].split(",") : new String[0];
                expandCall(entry, args);
            } else {
                expandedCode.add(line);
            }
        }
    }

    static void expandCall(MNTEntry entry, String[] args) {
        int idx = entry.index - 1;
        while (!mdt.get(idx).equalsIgnoreCase("MEND")) {
            String mdtLine = mdt.get(idx);
            for (int i = 0; i < args.length; i++) {
                mdtLine = mdtLine.replace("#" + (i + 1), args[i].trim());
            }
            expandedCode.add(mdtLine);
            idx++;
        }
    }

    static void expandToMDT(MNTEntry entry, String[] args) {
        int idx = entry.index - 1;
        while (!mdt.get(idx).equalsIgnoreCase("MEND")) {
            String mdtLine = mdt.get(idx);
            for (int i = 0; i < args.length; i++) {
                mdtLine = mdtLine.replace("#" + (i + 1), args[i].trim());
            }
            mdt.add(mdtLine);
            idx++;
        }
    }

    static MNTEntry findMNT(String name) {
        for (MNTEntry e : mnt) {
            if (e.name.equalsIgnoreCase(name)) return e;
        }
        return null;
    }

    static void printTables() {
        System.out.println("--- MNT ---");
        System.out.println("Name\tArgs\tIndex");
        for (MNTEntry e : mnt) System.out.println(e.name + "\t" + e.numArgs + "\t" + e.index);

        System.out.println("\n--- MDT ---");
        for (int i = 0; i < mdt.size(); i++) System.out.println((i + 1) + " " + mdt.get(i));

        System.out.println("\n--- Intermediate Code ---");
        for (String s : intermediateCode) System.out.println(s);

        System.out.println("\n--- Expanded Code ---");
        for (String s : expandedCode) System.out.println(s);
    }
}