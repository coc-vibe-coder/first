import java.io.*;
import java.util.*;

public class AsmParser {

    static Set<String> MNEMONICS = new HashSet<>(Arrays.asList(
            "START","END","ORIGIN","EQU","LTORG",
            "LOAD","ADD","SUB","MULT","MOVER","MOVEM","BC","DIV",
            "DC","DS"
    ));

    static HashMap <String,String> opcodeTable = new HashMap<>(){{
        put("STOP", "(IS,00)");
        put("ADD", "(IS,01)");
        put("SUB", "(IS,02)");
        put("MULT", "(IS,03)");
        put("MOVER", "(IS, 04)");
        put("MOVEM", "(IS,05)");
        put("COMP", "(IS, 06)");
        put("BC", "(IS, 07)");
        put("DIV", "(IS, 08)");
        put("READ", "(IS, 09)");
        put("PRINT", "(IS, 10)");
        put("LOAD", "(IS, 11)");
        put("START", "(AD, 01)");
        put("END", "(AD, 02)");
        put("ORIGIN", "(AD, 03)");
        put("EQU", "(AD, 04)");
        put("LTORG", "(AD, 05)");
        put("DS", "(DL, 01)");
        put("DC", "(DL, 02)");
        put("AREG", "(RG, 01)");
        put("BREG","(RG, 02)");
        put("CREG","(RG, 03)");
        put("DREG","(RG, 04)");  
        put("EQ","(CC, 01)");  
        put("LT","(CC, 02)");  
        put("GT","(CC, 03)");  
        put("LE","(CC, 04)");  
        put("GE","(CC, 05)");  
        put("ANY","(CC, 06)");  
    }};


    public static void main(String[] args) {

        String fileName = "assign1.asm";
        int LC = 0;

        Map<String, Integer> symTab = new HashMap<>();
        Map<String, ArrayList<Integer>> litTab = new HashMap<>();


        try (BufferedReader br = new BufferedReader(new FileReader(fileName))) {

            String line;

            System.out.printf("%-3s | %-5s | %-8s | %-8s | %-8s | %s\n",
                    "No", "LC", "Label", "Mnemonic", "Operand","Opcode");
            System.out.println("--------------------------------------------------");

            int lineNo = 1;

            while ((line = br.readLine()) != null) {

                line = line.replaceAll(";.*", "").trim();
                if (line.isEmpty()) continue;

                String label = "-";
                String mnemonic = "-";
                String operand = "-";

                String[] tokens = line.split("\\s+");

                if (tokens[0].startsWith("=")) {
                    operand = tokens[0];
                }
                else if (MNEMONICS.contains(tokens[0].toUpperCase())) {
                    mnemonic = tokens[0];
                    if (tokens.length >= 2) operand = tokens[1];
                }
                else {
                    label = tokens[0];
                    if (tokens.length >= 2) mnemonic = tokens[1];
                    if (tokens.length >= 3) operand = tokens[2];
                }

                if (!label.equals("-") && !mnemonic.equalsIgnoreCase("EQU")) {
                    if (!symTab.containsKey(label)) {
                        symTab.put(label, LC);
                    }
                }

                if (mnemonic.equalsIgnoreCase("START")) {
                    System.out.printf("%-3s | %-5s | %-8s | %-8s | %-8s | %s\n",
                            lineNo++, "-", label, mnemonic, operand,opcodeTable.get(mnemonic));
                    LC = Integer.parseInt(operand);
                    continue;
                }

                if (mnemonic.equalsIgnoreCase("ORIGIN")) {
                    System.out.printf("%-3s | %-5s | %-8s | %-8s | %-8s | %s\n",
                            lineNo++, "-", label, mnemonic, operand,opcodeTable.get(mnemonic));

                    if (operand.contains("+")) {
                        String[] p = operand.split("\\+");
                        String sym = p[0];
                        int val = Integer.parseInt(p[1]);

                        if (symTab.containsKey(sym)) {
                            LC = symTab.get(sym) + val;   
                        }
                    }else LC = Integer.parseInt(operand);
                    continue;
                }

                if (mnemonic.equalsIgnoreCase("EQU")) {
                    System.out.printf("%-3s | %-5s | %-8s | %-8s | %-8s | %s\n",
                            lineNo++, "-", label, mnemonic, operand,opcodeTable.get(mnemonic));

                    if (!label.equals("-") && symTab.containsKey(operand)) {
                        symTab.put(label, symTab.get(operand));
                    }
                    continue;
                }

                if (mnemonic.equalsIgnoreCase("LTORG") || mnemonic.equalsIgnoreCase("END")) {
                    System.out.printf("%-3s | %-5s | %-8s | %-8s | %-8s | %s\n",
                            lineNo++, "-", label, mnemonic, operand,opcodeTable.get(mnemonic));
                    continue;
                }

                System.out.printf("%-3s | %-5s | %-8s | %-8s | %-8s | %s\n",
                        lineNo++, LC, label, mnemonic, operand,opcodeTable.get(mnemonic));

                if(tokens[0].startsWith("=")){ 
                    if (!litTab.containsKey(operand)) {
                        litTab.put(operand, new ArrayList<>(Arrays.asList(LC)));
                    }
                    // else{
                    //     ArrayList temp = new ArrayList<>()
                    // }
                }
                if (mnemonic.equalsIgnoreCase("DS")) {
                    LC += Integer.parseInt(operand);
                } else {
                    LC += 1;
                }
            }

            System.out.println("\nSymbol Table:");
            for (var e : symTab.entrySet()) {
                System.out.println(e.getKey() + " -> " + e.getValue());
            }

            System.out.println("Literal table");
            for(var e : litTab.entrySet()) {
                System.out.println(e.getKey() + " -> " + e.getValue());
            }

        } catch (IOException e) {
            System.out.println("File Error: " + e.getMessage());
        }
    }
}
