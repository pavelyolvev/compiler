package com.example.compiler.Analyzers;

import com.example.compiler.tables.IdentifierData;
import com.example.compiler.tables.ResultData;

import java.io.FileWriter;
import java.io.IOException;
import java.util.*;


public class Generator {
    static String asmFilePath = "program.asm";
    static Map<String, Integer> numbers;
    static List<String> inputFormat = new ArrayList<>();
    static List<Integer> inputNum = new ArrayList<>();
    static List<String> outputFormat = new ArrayList<>();
    static List<Integer> outputNum = new ArrayList<>();

    // Список строк - результат генерации ассемблерного кода
    private static List<String> assemblyCode = new ArrayList<>();


    public static void clear(){
        writeFormatCount = 0;
        readFormatCount = 0;
        inputFormat.clear();
        outputFormat.clear();
        inputNum.clear();
        outputNum.clear();

        try (FileWriter writer = new FileWriter(asmFilePath)) {
            writer.write("");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    static void generateFormat(List<String> format, List<Integer> num, FileWriter writer, String type, boolean isInput) throws IOException {
        for (int j = 0; j < format.size(); j++) {
            writer.write("    " + format.get(j) + " db '");
            for (int i = 0; i < num.get(j); i++) {
                if(i == num.get(j)-1 && isInput){
                    if(type.equals("#") || type.equals("&")){
                        writer.write("%d"); // Формат для вывода чисел
                    } else if(type.equals("@")){
                        writer.write("%f"); // Формат для вывода чисел
                    }
                }else {
                    if(type.equals("#") || type.equals("&")){
                        writer.write("%d "); // Формат для вывода чисел
                    } else if(type.equals("@")){
                        writer.write("%f "); // Формат для вывода чисел
                    }
                }


            }
            writer.write("', 0\n");
        }
    }
    public static void generateStartProgram(){
        try (FileWriter writer = new FileWriter(asmFilePath,true)) {
            writer.write("\nsection .text\n");
            writer.write("    extern _printf, _scanf\n"); // Подключаем стандартные функции
            writer.write("    global _main\n\n");
            writer.write("_main:\n");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    public static void generateDim(ArrayList<IdentifierData> identifiers, String type){
        try (FileWriter writer = new FileWriter(asmFilePath,true)) {
            // Инициализация секций .data и .bss
            writer.write("section .data\n");
            System.out.println(outputFormat.stream().toList());
            System.out.println(outputNum.stream().toList());
            System.out.println(inputFormat.stream().toList());
            System.out.println(inputNum.stream().toList());
            generateFormat(outputFormat, outputNum, writer, type, false);
            generateFormat(inputFormat, inputNum, writer, type, true);

            outputFormat.clear();
            outputNum.clear();
            inputNum.clear();
            inputFormat.clear();

            //writer.write("    inputFormat db '%d %d %d', 0\n"); // Формат для вывода чисел
            writer.write("    value dq 0, 0\n"); // Формат для вывода чисел
            writer.write("    rltValLeft dd 0, 0\n"); // Формат для вывода чисел
            writer.write("    ones dd 0xFFFFFFFF, 0xFFFFFFFF, 0xFFFFFFFF, 0xFFFFFFFF\n"); // Формат для вывода чисел
            writer.write("    rltValRight dd 0, 0\n"); // Формат для вывода чисел
            for (IdentifierData identifier : identifiers) {
                writer.write("    " + identifier.getWord() + " dd 0\n");
            }
            for (Map.Entry<String, String> entry : tempVariables.entrySet()){
                writer.write("    " + entry.getKey() + " dd 0\n");
            }

        }catch (Exception e) {
            e.printStackTrace();
        }
    }

    static String toHexFloat(String number){
        int num = Float.floatToIntBits(Float.parseFloat(number));
        return "0x" + Integer.toHexString(num);
    }
    // Присваивание переменной выражения


    public static void generateRelationOperation(String relation, FileWriter writer, String out, boolean invert, String type) throws IOException {

        Map<String, String> relationMap = new HashMap<>();
        if(type.equals("#")){
            if (invert) {
                relationMap.put("LT", "jge");
                relationMap.put("GT", "jle");
                relationMap.put("LE", "jg");
                relationMap.put("GE", "jle");
                relationMap.put("NE", "je");
                relationMap.put("EQ", "jne");

            }else {
                relationMap.put("LT", "jl");
                relationMap.put("GT", "jg");
                relationMap.put("LE", "jle");
                relationMap.put("GE", "jge");
                relationMap.put("NE", "jne");
                relationMap.put("EQ", "je");

            }
        } else if(type.equals("@")){
            if (invert) {
                relationMap.put("LT", "jae");
                relationMap.put("GT", "jbe");
                relationMap.put("LE", "ja");
                relationMap.put("GE", "jb");
                relationMap.put("NE", "je");
                relationMap.put("EQ", "jne");

            }else {
                relationMap.put("LT", "jb");
                relationMap.put("GT", "ja");
                relationMap.put("LE", "jae");
                relationMap.put("GE", "jbe");
                relationMap.put("NE", "jne");
                relationMap.put("EQ", "je");
            }
        }


            if(relationMap.containsKey(relation)){
                relationMap.get(relation);
                writer.write("    "+relationMap.get(relation)+" "+out+"\n");
            }
    }


    public static void generateOperation(String operation, FileWriter writer, String type) throws IOException {
        if (type.equals("#") || type.equals("&")) { // Булевые операции обрабатываются как целочисленные
            switch (operation) {
                case "plus":
                    writer.write("    add eax, ebx\n");
                    break;
                case "min":
                    writer.write("    sub eax, ebx\n");
                    break;
                case "or":
                    writer.write("    or eax, ebx\n");
                    break;
                case "and":
                    writer.write("    and eax, ebx\n");
                    break;
                case "~":
                    writer.write("    not eax\n");
                    break;
                case "mult":
                    writer.write("    imul eax, ebx\n");
                    break;
                case "div":
                    writer.write("    cdq\n");
                    writer.write("    idiv ebx\n");
                    break;
                default:
                    throw new RuntimeException("Unsupported operation: " + operation);
            }
        } else if (type.equals("@")) {
            switch (operation) {
                case "plus":
                    writer.write("    addss xmm0, xmm1\n");
                    break;
                case "min":
                    writer.write("    subss xmm0, xmm1\n");
                    break;
                case "or":
                    writer.write("    orps xmm0, xmm1\n");
                    break;
                case "and":
                    writer.write("    andps xmm0, xmm1\n");
                    break;
                case "~":
                    writer.write("    movaps xmm1, [ones]\n");
                    writer.write("    xorps xmm0, xmm1\n");
                    break;
                case "mult":
                    writer.write("    mulss xmm0, xmm1\n");
                    break;
                case "div":
                    writer.write("    divss xmm1, xmm0\n");
                    writer.write("    movss xmm0, xmm1\n");
                    break;
                default:
                    throw new RuntimeException("Unsupported operation: " + operation);
            }
        }
    }

    public static List<ResultData> translateToPOLIZ(List<ResultData> tokens, List<IdentifierData> identifiersList) {
        Map<String, Integer> precedence = new HashMap<>();
        precedence.put("~", 3); // Унарный NOT
        precedence.put("mult", 2);
        precedence.put("div", 2);
        precedence.put("and", 2);
        precedence.put("or", 1);
        precedence.put("plus", 1);
        precedence.put("min", 1);

        List<ResultData> output = new ArrayList<>();
        Stack<ResultData> operators = new Stack<>();

        for (ResultData token : tokens) {
            boolean isOperand = false;

            for (IdentifierData identifier : identifiersList) {
                if (identifier.getWord().equals(token.getWord())) {
                    output.add(token);
                    isOperand = true;
                    break;
                }
            }

            if (numbers.containsKey(token.getWord()) || token.getWord().equals("true") || token.getWord().equals("false")) {
                output.add(token);
                isOperand = true;
                continue;
            }

            if (token.getWord().equals("(")) {
                operators.push(token);
                continue;
            }

            if (token.getWord().equals(")")) {
                while (!operators.isEmpty() && !operators.peek().getWord().equals("(")) {
                    output.add(operators.pop());
                }
                if (!operators.isEmpty() && operators.peek().getWord().equals("(")) {
                    operators.pop();
                }
                continue;
            }

            if (precedence.containsKey(token.getWord())) {
                while (!operators.isEmpty() && precedence.containsKey(operators.peek().getWord()) &&
                        precedence.get(operators.peek().getWord()) >= precedence.get(token.getWord())) {
                    output.add(operators.pop());
                }
                operators.push(token);
            }
        }

        while (!operators.isEmpty()) {
            output.add(operators.pop());
        }

        System.out.println(output.stream().map(ResultData::getWord).toList());
        return output;
    }


    public static void genExpression(List<ResultData> expression, List<IdentifierData> identifiersList, boolean isAssign, String type) {
        try (FileWriter writer = new FileWriter(asmFilePath, true)){
            try {
                generateExpression(expression, identifiersList, writer, isAssign, "", type);
            } catch (Exception e) {
                System.out.println(e);
            }

        }catch (IOException e){
            throw new RuntimeException(e);
        }
    }
    static Map<String, String> tempVariables = new HashMap<>(); // Для хранения промежуточных результатов
    static void generateExpression(List<ResultData> expression, List<IdentifierData> identifiersList, FileWriter writer, boolean isAssign, String assignTo, String type) throws IOException {
        Stack<String> stack = new Stack<>();
        List<ResultData> tokensPoliz = translateToPOLIZ(expression, identifiersList);
        int tempVarCounter = 0;

        System.out.println("TokensPoliz:");
        System.out.println(tokensPoliz.stream().map(ResultData::getWord).toList());

        for (ResultData token : tokensPoliz) {
            // Если это операнд (идентификатор или число)
            if (isOperand(token, identifiersList)) {
                String value;

                if (numbers.containsKey(token.getWord())) {
                    if (type.equals("#") || type.equals("&")) { // Добавляем поддержку булевого типа
                        value = token.getWord();
                    } else if (type.equals("@")) {
                        value = "dword [value]";
                        writer.write("    mov dword [value], " + toHexFloat(token.getWord()) + "\n");
                    } else {
                        throw new RuntimeException("Unsupported type: " + type);
                    }
                }else if (isLogicalConstant(token)) { // Для логических констант
                    if (type.equals("&")) {
                        value = token.getWord().equals("true") ? "1" : "0";
                    } else {
                        throw new RuntimeException("Logical constants are not supported for type: " + type);
                    }
                } else {
                    value = "[" + token.getWord() + "]";
                }

                stack.push(value);
            }
            // Если это унарный оператор
            else if (isUnaryOperator(token)) {
                String oper1 = stack.pop();
                String tempVar = "tempVar" + (tempVarCounter++);

                if (type.equals("#") || type.equals("&")) { // Поддержка булевого типа
                    writer.write("    mov eax, " + oper1 + "\n");
                    generateOperation(token.getWord(), writer, type);
                    writer.write("    mov [" + tempVar + "], eax\n");
                } else if (type.equals("@")) {
                    writer.write("    movss xmm0, " + oper1 + "\n");
                    generateOperation(token.getWord(), writer, type);
                    writer.write("    movss dword [" + tempVar + "], xmm0\n");
                }

                tempVariables.put(tempVar, type);
                stack.push("[" + tempVar + "]");
            }
            // Если это бинарный оператор
            else if (isOperator(token)) {
                String oper1 = stack.pop();
                String oper2 = stack.pop();
                String tempVar = "tempVar" + (tempVarCounter++);

                if (type.equals("#") || type.equals("&")) { // Поддержка булевого типа
                    writer.write("    mov eax, " + oper2 + "\n");
                    writer.write("    mov ebx, " + oper1 + "\n");
                    generateOperation(token.getWord(), writer, type);
                    writer.write("    mov [" + tempVar + "], eax\n");
                } else if (type.equals("@")) {
                    writer.write("    movss xmm0, " + oper2 + "\n");
                    writer.write("    movss xmm1, " + oper1 + "\n");
                    generateOperation(token.getWord(), writer, type);
                    writer.write("    movss dword [" + tempVar + "], xmm0\n");
                }

                tempVariables.put(tempVar, type);
                stack.push("[" + tempVar + "]");
            }
        }

        String finalResult = stack.pop();

        if (isAssign && assignTo.isEmpty()) {
            assignTo = tokensPoliz.get(0).getWord();
        }

        if (!assignTo.isEmpty()) {
            if (type.equals("#") || type.equals("&")) {
                writer.write("    mov eax, " + finalResult + "\n");
                writer.write("    mov [" + assignTo + "], eax\n");
            } else if (type.equals("@")) {
                writer.write("    movss xmm0, " + finalResult + "\n");
                writer.write("    movss dword [" + assignTo + "], xmm0\n");
            }
        }
    }
    private static boolean isLogicalConstant(ResultData token) {
        return token.getWord().equals("true") || token.getWord().equals("false");
    }


    private static boolean isUnaryOperator(ResultData token) {
        return token.getWord().equals("~"); // Здесь можно добавить другие унарные операторы
    }

    private static boolean isOperand(ResultData token, List<IdentifierData> identifiersList) {
        for (IdentifierData identifier : identifiersList) {
            if (identifier.getWord().equals(token.getWord())) {
                return true;
            }
        }
        return numbers.containsKey(token.getWord()) || token.getWord().equals("true") || token.getWord().equals("false");
    }

    private static boolean isOperator(ResultData token) {
        return token.getWord().matches("mult|div|plus|min|or|and|LT|LE|GT|GE|EQ|NE");
    }

    static void generateRelation(List<ResultData> ifCondition, FileWriter writer, boolean invert, String jumpTo, String type, List<IdentifierData> identifiersList) throws IOException{
        List<ResultData> left = new ArrayList<>();
        int startRight = 0;
        String operation = null;
        for (int i = 0; i < ifCondition.size(); i++){
            if (ifCondition.get(i).getWord().matches("LT|LE|GT|GE|EQ|NE")){
                startRight = i+1;
                operation = ifCondition.get(i).getWord();
                break;
            } else
                left.add(ifCondition.get(i));
        }
        List<ResultData> right = new ArrayList<>(ifCondition.subList(startRight, ifCondition.size()));
        generateExpression(left, identifiersList, writer, true, "rltValLeft", type);
        generateExpression(right, identifiersList, writer, true, "rltValRight", type);

        if(type.equals("#") || type.equals("&")){
            writer.write("    mov eax, [rltValLeft]\n");
            writer.write("    mov ebx, [rltValRight]\n");
            writer.write("    cmp eax, ebx\n");
        } else if(type.equals("@")){
            writer.write("    movss xmm0, [rltValLeft]\n");
            writer.write("    movss xmm1, [rltValRight]\n");
            writer.write("    comiss xmm0, xmm1\n");
        }


        //writer.write("    jl _then\n");
        generateRelationOperation(operation, writer, jumpTo, invert, type);
    }

    // Генерация кода условия if/then/else
    public static void generateStartConditional(List<ResultData> ifCondition, List<IdentifierData> identifiersList, int numBlock, String type) {
        try (FileWriter writer = new FileWriter(asmFilePath, true)) {
            //generateExpression(ifCondition, identifiersList, writer, "else"+numBlock, true, false, type);
            generateRelation(ifCondition, writer, true, "_else"+numBlock, type, identifiersList);
        }catch (Exception e){
            e.printStackTrace();
        }
    }
    public static void generateStartConditionalNoElse(List<ResultData> ifCondition, List<IdentifierData> identifiersList, int numBlock, String type) {
        try (FileWriter writer = new FileWriter(asmFilePath, true)) {
            //generateExpression(ifCondition, identifiersList, writer, "end_if"+numBlock, true, false, type);
            generateRelation(ifCondition, writer, true, "_end_if"+numBlock, type, identifiersList);
        }catch (Exception e){
            e.printStackTrace();
        }
    }
    public static void generateElseStartConditional(int numBlock) {
        try (FileWriter writer = new FileWriter(asmFilePath, true)) {
            writer.write("_else"+numBlock+":\n");
        }catch (Exception e){
            e.printStackTrace();
        }
    }
    public static void generateEndConditional(int numBlock, boolean elseExist) {
        try (FileWriter writer = new FileWriter(asmFilePath, true)) {
            if(elseExist)
                writer.write("_end_if"+numBlock+":\n");
            else writer.write("_else"+numBlock+":\n");
        }catch (Exception e){
            e.printStackTrace();
        }
    }
    public static void generateEndProgram() {
        try (FileWriter writer = new FileWriter(asmFilePath, true)) {
            writer.write("    mov eax, 0\n");
            writer.write("    ret\n");
        }catch (Exception e){
            e.printStackTrace();
        }
    }
    public static void generateThenEndConditional(int numBlock, boolean elseExist) {
        try (FileWriter writer = new FileWriter(asmFilePath, true)) {
            if(elseExist)
                writer.write("    jmp _end_if"+numBlock+"\n");
            else writer.write("    jmp _else"+numBlock+"\n");
        }catch (Exception e){
            e.printStackTrace();
        }
    }

    // Генерация кода цикла for
    public static void generateStartForLoop(String varName, List<ResultData> toExpression, List<IdentifierData> identifiersList, int numBlock, String type) {
        try (FileWriter writer = new FileWriter(asmFilePath, true)) {
            writer.write("_for_start"+numBlock+":\n"); // ДОБАВИТЬ НОМЕР ДЛЯ КАЖДОЙ ОТДЕЛЬНОЙ КОНСТРУКЦИИ
            generateRelation(toExpression, writer, true,  "_for_end"+numBlock, type, identifiersList);
            //generateExpression(toExpression, identifiersList, writer, "_for_end"+numBlock, true,  false, type);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    public static void generateEndForLoop(String varName, List<ResultData> toExpression, List<IdentifierData> identifiersList, int numBlock) {
        try (FileWriter writer = new FileWriter(asmFilePath, true)) {
            writer.write("    jmp _for_start"+numBlock+"\n");
            writer.write("_for_end"+numBlock+":\n"); // ДОБАВИТЬ НОМЕР ДЛЯ КАЖДОЙ ОТДЕЛЬНОЙ КОНСТРУКЦИИ
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Генерация кода цикла while
    public static void generateWhileLoopStart(List<ResultData> toExpression, List<IdentifierData> identifiersList, int numBlock, String type) {
        try (FileWriter writer = new FileWriter(asmFilePath, true)) {
            writer.write("_while_start"+numBlock+":\n"); // ДОБАВИТЬ НОМЕР ДЛЯ КАЖДОЙ ОТДЕЛЬНОЙ КОНСТРУКЦИИ
            generateRelation(toExpression, writer, true,  "_while_end"+numBlock, type, identifiersList);
            //generateExpression(toExpression, identifiersList, writer, "_while_end"+numBlock, true,  false, type);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    public static void generateWhileLoopEnd(List<ResultData> toExpression, List<IdentifierData> identifiersList, int numBlock) {
        try (FileWriter writer = new FileWriter(asmFilePath, true)) {
            writer.write("    jmp _while_start"+numBlock+"\n"); // ДОБАВИТЬ НОМЕР ДЛЯ КАЖДОЙ ОТДЕЛЬНОЙ КОНСТРУКЦИИ
            writer.write("_while_end"+numBlock+":\n"); // ДОБАВИТЬ НОМЕР ДЛЯ КАЖДОЙ ОТДЕЛЬНОЙ КОНСТРУКЦИИ
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Генерация кода чтения
    static int amountInStack = 0;

    public static void generateRead(String curIdent) {
        try (FileWriter writer = new FileWriter(asmFilePath, true)) {
            writer.write("    lea eax, [" + curIdent + "]\n");
            writer.write("    push eax\n");
            amountInStack++;
            readCount++;
        } catch (IOException e) {
            inputFormat.clear();
            inputNum.clear();
            e.printStackTrace();
        }
    }
    static int readFormatCount = 0;
    static int readCount = 0;
    public static void generateReadEnd() {
        try (FileWriter writer = new FileWriter(asmFilePath, true)) {
            inputFormat.add("inputFormat" + readFormatCount);
            if (readFormatCount < inputFormat.size()) {
                writer.write("    push " + inputFormat.get(readFormatCount) + "\n");
            } else {
                throw new IndexOutOfBoundsException("readFormatCount exceeds inputFormat size");
            }
            readFormatCount++;
            amountInStack++;
            writer.write("    call _scanf\n");
            writer.write("    add esp, " + amountInStack * 4 + "\n");
            amountInStack = 0;
            inputNum.add(readCount);
            readCount = 0;
        } catch (IOException e) {
            e.printStackTrace();
        }
    }


    // Генерация кода вывода
    static int writeFormatCount = 0;
    static int writeCount = 0;
    public static void generateWrite(List<ResultData> tokens, List<IdentifierData> identifiersList, String type) {
        try (FileWriter writer = new FileWriter(asmFilePath, true)) {
            generateExpression(tokens, identifiersList, writer, false,"", type);

            if (type.equals("#") || type.equals("&")){
                //writer.write("    mov eax, edx\n");
                writer.write("    push eax\n");

            } else if (type.equals("@")) {

                writer.write("    cvtss2sd xmm0, xmm0\n");
                writer.write("    movsd [value], xmm0\n");
                writer.write("    push dword [value+4]\n");
                writer.write("    push dword [value]\n");

            }

            writeCount++;

        } catch (IOException e) {
            outputFormat.clear();
            outputNum.clear();
            e.printStackTrace();
        }
    }
    public static void generateWriteEnd(String type) {
        outputFormat.add("outputFormat"+writeFormatCount);
        try (FileWriter writer = new FileWriter(asmFilePath, true)) {
            if (type.equals("#") || type.equals("&")){
                writer.write("    push "+outputFormat.get(writeFormatCount)+"\n");
                writer.write("    call _printf\n");
                writer.write("    add esp, 8\n");
            }else if (type.equals("@")) {
                writer.write("    push "+outputFormat.get(writeFormatCount)+"\n");
                writer.write("    call _printf\n");
                writer.write("    add esp, 12\n");
            }
            writeFormatCount++;

            outputNum.add(writeCount);
            writeCount = 0;

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    public static void setNumbers(Map<String, Integer> nums){
        numbers = nums;
    }
    // Упрощённая функция для преобразования выражения в значение
    // В реальности нужно полноценное вычисление по AST
    private static String evaluateSimpleExpression(List<ResultData> tokens, int start, int end) {
        // Для примера: если токен один и это число, просто вернём его
        if (end - start == 1) {
            return tokens.get(start).getWord();
        }
        // Иначе возвращаем регистр или временную переменную
        return "eax";
    }

    // Получить сгенерированный код
    public static String getCode() {
        return String.join("\n", assemblyCode);
    }
}