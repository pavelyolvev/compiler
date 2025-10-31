package com.example.compiler.Analyzers;

import com.example.compiler.tables.IdentifierData;
import com.example.compiler.tables.ResultData;

import java.io.FileWriter;
import java.io.Writer;
import java.util.ArrayList;
import java.util.List;

public class GeneratorBACKUP {
    static String asmFilePath = "program.asm";
    public static Writer writer;

    public static void clear(){
        try (FileWriter writer = new FileWriter(asmFilePath)) {
            writer.write("");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    public static void generateDim(ArrayList<IdentifierData> identifiers){
        try (FileWriter writer = new FileWriter(asmFilePath,true)) {
            // Инициализация секций .data и .bss
            writer.write("section .data\n");
            writer.write("    format db '%d ', 0\n"); // Формат для вывода чисел
            writer.write("    inputFormat db '%d %d %d', 0\n"); // Формат для вывода чисел
            for (IdentifierData identifier : identifiers) {
                writer.write("    " + identifier.getWord() + " dd 0\n");
            }
            writer.write("\nsection .text\n");
            writer.write("    extern _printf, _scanf\n"); // Подключаем стандартные функции
            writer.write("    global _main\n\n");
            writer.write("_main:\n");
        }catch (Exception e) {
            System.out.println("не удалось записать в файл"+e.getMessage());
        }
    }

    public static void initVariable(String identifier, String number){
        try (FileWriter writer = new FileWriter(asmFilePath, true)) {
            writer.write("    mov dword ["+identifier+"], "+number+"\n");
        }catch (Exception e) {
            System.out.println("не удалось записать в файл"+e.getMessage());
        }
    }
    //
    //
    // ИСПРАВИТЬ
    // должна быть возможность ввода сложных условий типа x LT y plus z
    // сейчас поддерживаются только x LT y
    //
    // то, что ниже
    public static void generateConditionalExpression(ArrayList<ResultData> tokens, int expStart, int expEnd, ArrayList<IdentifierData> identifiers){
        try (FileWriter writer = new FileWriter(asmFilePath, true)) {
            writer.write("    mov eax, ["+tokens.get(expStart).getWord()+"]\n");
            writer.write("    mov ebx, ["+tokens.get(expEnd-1).getWord()+"]\n");
            writer.write("    cmp eax, ebx\n");
            switch (tokens.get(expStart+1).getWord()){
                case "LT":
                    writer.write("    jl _then\n");
                    break;
                case "GT":
                    writer.write("    jg _then\n");
                    break;
                case "LE":
                    writer.write("    jle _then\n");
                    break;
                case "GE":
                    writer.write("    jge _then\n");
                    break;
                case "NE":
                    writer.write("    jne _then\n");
                    break;
                case "EQ":
                    writer.write("    je _then\n");
                    break;
                default:
                    throw new RuntimeException("Неизвестный оператор");
            }


        }catch (Exception e) {
            System.out.println("не удалось записать в файл"+e.getMessage());
        }

    }
    public static void generateAssignmentExpression(List<ResultData> tokens, ArrayList<IdentifierData> identifiers){
        try (FileWriter writer = new FileWriter(asmFilePath, true)) {
            writer.write("    mov eax, ["+tokens.get(2).getWord()+"]\n");
            for (int i = 2; i < tokens.size(); i++) {

            }
            for (IdentifierData identifier : identifiers) {
                if(tokens.get(0).getWord().equals(identifier.getWord())){
                    writer.write("    mov eax, ["+tokens.get(0).getWord()+"]\n");
                }
            }
        }catch (Exception e){
            System.out.println("не удалось записать в файл"+e.getMessage());
        }


    }
    public static void generateConditional(List<ResultData> ifCondition, List<ResultData> thenCondition, List<ResultData> elseCondition, ArrayList<IdentifierData> identifiers){
        System.out.println("ASDASDASDASD");
        try (FileWriter writer = new FileWriter(asmFilePath, true)) {
            writer.write("    mov eax, ["+ifCondition.get(0).getWord()+"]\n");
            writer.write("    mov ebx, ["+ifCondition.get(2).getWord()+"]\n");
            writer.write("    cmp eax, ebx\n");
            switch (ifCondition.get(1).getWord()){
                case "LT":
                    writer.write("    jl _then\n");
                    break;
                case "GT":
                    writer.write("    jg _then\n");
                    break;
                case "LE":
                    writer.write("    jle _then\n");
                    break;
                case "GE":
                    writer.write("    jge _then\n");
                    break;
                case "NE":
                    writer.write("    jne _then\n");
                    break;
                case "EQ":
                    writer.write("    je _then\n");
                    break;
                default:
                    throw new RuntimeException("Неизвестный оператор");
            }

            writer.write("_then:\n");
        }catch (Exception e) {
            System.out.println("не удалось записать в файл"+e.getMessage());
        }
        thenCondition.forEach(token -> {
            System.out.println(token.getWord());
        });
        if (elseCondition != null)
            elseCondition.forEach(token -> {
                System.out.println(token.getWord());
            });


    }
}
