package com.example.compiler.Analyzers;

import com.example.compiler.tables.IdentifierData;
import com.example.compiler.tables.ResultData;
import javafx.scene.control.TableView;

import java.io.FileWriter;
import java.io.IOException;
import java.util.*;

public class SyntaxAnalyzer {
    private ArrayList<ResultData> tokens;
    private ArrayList<IdentifierData> identifiersList;
    private Map<String, Integer> keywords = new HashMap<>();
    private Map<String, Integer> delimiters = new HashMap<>();
    private Map<String, Integer> numbers = new LinkedHashMap<>();
    private Map<String, Integer> identifiers = new LinkedHashMap<>();
    private TableView<IdentifierData> identifiersTable;
    List<String> operatorsTypes = new ArrayList<>();
    private int currentTokenIndex = 0;
    private String currentIdentifier, currentIdentifierAssign, currentNumber, type;
    private boolean isCompositeOperator = false;
    private boolean isAssignment = false;
    private int expStart, expEnd, blockStart, blockEnd, elseStart, elseEnd, ifNumBlock=0, forNumBlock=0, whileNumBlock=0;

    public SyntaxAnalyzer(ArrayList<ResultData> tokens, Map<String, Integer> keywords, Map<String, Integer> delimeters, Map<String, Integer> numbers, Map<String, Integer> identifiers, TableView<IdentifierData> identifiersTable, ArrayList<IdentifierData> identifiersList) {
        this.tokens = tokens;
        this.keywords = keywords;
        this.delimiters = delimeters;
        this.numbers = numbers;
        this.identifiers = identifiers;
        this.identifiersList = identifiersList;
        this.identifiersTable = identifiersTable;
    }

    // Получение текущего токена
    private ResultData currentToken() {
        //skipNewlines();
        return currentTokenIndex < tokens.size() ? tokens.get(currentTokenIndex) : null;
    }

    private void skipNewlines() {
        while (currentTokenIndex < tokens.size() && isNewline(tokens.get(currentTokenIndex))) {
            currentTokenIndex++; // Просто пропускаем переводы строк
        }
    }

    // Сдвиг к следующему токену
    private void nextToken() {
        currentTokenIndex++;
        //skipNewlines();
    }

    // Проверка на совпадение токена
    private boolean match(String expected) {
        ResultData token = currentToken();
        if (token != null && token.getWord().equals(expected)) {
            nextToken();
            return true;
        }
        return false;
    }

    // Проверка на перевод строки
    private boolean isNewline(ResultData token) {
        return token != null && token.getWord().equals("\\n");
    }

    // Основной метод для анализа программы
    public String analyze() {
        try {
            Generator.setNumbers(numbers);
            Generator.generateStartProgram();
            if (!match("program")) {
                throw new RuntimeException("Ошибка: ожидалось 'program'");
            }

            if (!match("var")) {
                throw new RuntimeException("Ошибка: ожидалось 'var'");
            }

            parseDescription();

            if (!match("begin")) {
                throw new RuntimeException("Ошибка: ожидалось 'begin'");
            }

            skipNewlines();
            //parseCompositeOperator();
            while (true) {
                parseOperator();
                System.out.println(currentToken().getWord() + " --- " + currentToken().getId());
                if(!match(";")){
                    throw new RuntimeException("Ошибка: ожидалось ';'");
                }
                //nextToken();
                skipNewlines();
                if (match("end")){
                    break;
                }
            }
//            skipNewlines();

//            if (!match("end")) {
//                throw new RuntimeException("Ошибка: ожидалось 'end'");
//            }
            if (!match(".")) {
                throw new RuntimeException("Ошибка: ожидалось '.'");
            }
            skipNewlines();
            if (currentToken() != null) {
                throw new RuntimeException("Ошибка: избыточные токены после 'end.'");
            }

            Generator.generateEndProgram();
            Generator.generateDim(identifiersList, type);
            // Если анализ завершен успешно, генерируем ассемблерный код
            //String assemblyCode = generateAssembly();
            //saveAssemblyToFile("output.asm", assemblyCode);

        } catch (Exception e) {
            System.out.println("previous token: " + tokens.get(Math.max(0, currentTokenIndex - 1)).getWord());
            System.out.println("current token: " + (currentToken() != null ? currentToken().getWord() : "null"));
            throw new RuntimeException(e.getMessage());
        }
        return "Синтаксический анализ завершен\nСемантический анализ завершен\n";
    }

    // <описание>
    private void parseDescription() {
        if (!match("dim")) {
            throw new RuntimeException("Ошибка: ожидалось 'dim'");
        }

        parseIdentifier();

        while (match(",")) {
            parseIdentifier();
        }

        parseType();

    }

    // <тип>
    private void parseType() {
        ResultData token = currentToken();
        if (token != null && (token.getWord().equals("#") || token.getWord().equals("@") || token.getWord().equals("&"))) {
            type = token.getWord();
            for (IdentifierData identifierData : identifiersList) {
                identifierData.setType(token.getWord());
            }
        }
        if (!match("#") && !match("@") && !match("&")) {
            throw new RuntimeException("Ошибка: ожидался тип данных ('#', '@', '&')");
        }
    }

    // <составной оператор>
    private void parseCompositeOperator() {
        System.out.println("-----------START NEW COMPOSITE");
        isCompositeOperator = true;
        parseOperator();
        while (true) {
            if (match(":") || isNewline(currentToken())) {
                skipNewlines();
                parseOperator();

            }
            else {
//                if(match(";")) {
//                    //nextToken();
//                    //skipNewlines();
//                }

                break;
            }
        }
        isCompositeOperator = false;
        System.out.println("-------------current token: " + currentToken().getWord());
        System.out.println("-------------END COMPOSITE");
    }

    // <оператор>
    private void parseOperator() {
        ResultData token = currentToken();
        if (token == null) {
            throw new RuntimeException("Ошибка: неожиданный конец программы");
        }

        if (token.getWord().equals("if")) {
            System.out.println("START IF");
            blockStart = token.getId();
            parseConditionalOperator();
            blockEnd = token.getId();
            System.out.println(tokens.subList(blockEnd, blockStart).stream().map(ResultData::getWord).toList());
        } else if (token.getWord().equals("for")) {
            System.out.println("START FOR");
            blockStart = token.getId();
            parseFixedLoop();
            blockEnd = token.getId();
        } else if (token.getWord().equals("while")) {
            blockStart = token.getId();
            parseWhileLoop();
            blockEnd = token.getId();
        } else if (token.getWord().equals("read")) {
            blockStart = token.getId();
            parseInputOperator();
            blockEnd = token.getId();
        } else if (token.getWord().equals("write")) {
            blockStart = token.getId();
            parseOutputOperator();
            blockEnd = token.getId();
        } else if (token.getWord().equals("end")) {
            return;
        } else {
            System.out.println("START ASSIGN");
            blockStart = token.getId();
            parseAssignmentOperator(); // Если это не ключевое слово, предполагаем присваивание
            blockEnd = token.getId();
//            System.out.println("Выполнение вывода");
//            System.out.println(blockStart);
//            System.out.println(blockEnd);
//            for (int i = blockStart; i < blockEnd; i++) {
//                System.out.println(tokens.get(i).getWord());
//            }
//            List<ResultData> assign = tokens.subList(blockStart, blockEnd);
            //Generator.genExpression(assign, identifiersList, false);
        }
    }

    // <идентификатор>
    private void parseIdentifier() {
        //skipNewlines();
        ResultData token = currentToken();
        if (token == null || !identifiers.containsKey(token.getWord())) {
            throw new RuntimeException("Ошибка: ожидался идентификатор");
        }
        currentIdentifier = token.getWord();
        nextToken();
    }

    // <выражение>
    private void parseExpression() {
        expStart = currentTokenIndex;
        parseOperand();
        while (isRelationOperation(currentToken())) {
            nextToken();
            parseOperand();
        }
        expEnd = currentTokenIndex;

    }

    // <операнд>
    private void parseOperand() {
        parseTerm();
        while (isAdditionOperation(currentToken())) {
            nextToken();
            parseTerm();
        }
    }

    // <слагаемое>
    private void parseTerm() {
        parseFactor();
        while (isMultiplicationOperation(currentToken())) {
            nextToken();
            parseFactor();
        }
    }

    // <множитель>
    private void parseFactor() {
        ResultData token = currentToken();
        if (token == null) {
            throw new RuntimeException("Ошибка: неожиданный конец выражения");
        }

        if (match("(")) {
            parseExpression();
            if (!match(")")) {
                throw new RuntimeException("Ошибка: ожидалась ')'");
            }
        } else if (isUnaryOperation(token)) {
            nextToken();
            parseFactor();
        } else if (isIdentifier(token) || isNumber(token) || isLogicalConstant(token)) {
            if (isNumber(token)) {
                boolean res = SemanticAnalyzer.isCorrectDataType(token.getWord(), type, identifiers);
                if (!res) {
                    throw new RuntimeException("Ошибка: несоответствие типов");
                }
            }

            if (isNumber(token) && isAssignment) {
                currentNumber = token.getWord();
                // Генерация кода для инициализации переменной
                //Generator.initVariable(currentIdentifier, currentNumber);
            }

            nextToken();
        } else {
            throw new RuntimeException("Ошибка: ожидался множитель");
        }
    }

    // Присваивание
    private void parseAssignmentOperator() {
        int assignStart = currentTokenIndex;
        // Разбор идентификатора слева от оператора присваивания
        parseIdentifier();
        currentIdentifierAssign = currentIdentifier;

        if (!match("as")) {
            throw new RuntimeException("Ошибка: ожидался 'as'");
        }

        isAssignment = true;
        parseExpression(); // Разбираем выражение справа от оператора присваивания
        isAssignment = false;
        // Проверка и анализ типов
        String targetType = SemanticAnalyzer.getIdentifierType(currentIdentifierAssign, identifiersList);
        List<ResultData> expression = new ArrayList<>(tokens.subList(expStart, expEnd));
        for (int i = 0; i < expression.size(); i++) {
            if(expression.get(i).getWord().equals("\\n"))
                expression.remove(expression.get(i));
        }
        System.out.println(expression.stream().map(ResultData::getWord).toList());
        System.out.println(tokens.stream().map(ResultData::getWord).toList());
        String expressionType = SemanticAnalyzer.determineExpressionType(expression, identifiers, numbers);
        System.out.println("TARGET TYPE: "+targetType);
        System.out.println("EXPRESSION TYPE: "+expressionType);

        if (!SemanticAnalyzer.isTypeCompatible(targetType, expressionType)) {
            throw new RuntimeException(
                    "Ошибка: несовместимость типов. " +
                            "Идентификатор '" + currentIdentifierAssign + "' имеет тип " + targetType + ", " +
                            "выражение имеет тип " + expressionType
            );
        }

        boolean res = SemanticAnalyzer.isAllIdentifiersInitialized(expression, identifiers, identifiersList, currentIdentifierAssign);
        if (res) {
            int id = identifiers.get(currentIdentifier);
            identifiersList.get(id - 1).setInit(1);
            // Генерация кода присваивания
            List<ResultData> assign = tokens.subList(assignStart, expEnd);

            Generator.genExpression(assign, identifiersList, true, type);
            //System.out.println(currentToken().getId()+ " " + currentToken().getWord());
            //skipNewlines();
            //Generator.assignVariable(currentIdentifierAssign, tokens, expStart, expEnd, identifiersList);
        } else {
            throw new RuntimeException("Ошибка: использование неинициализированной переменной");
        }
    }

    private void relationExpression() {
        parseExpression(); // Парсим выражение условия
        boolean res = SemanticAnalyzer.isRelationExpression(tokens, expStart, expEnd);
        if (!res) {
            StringBuilder str = new StringBuilder();
            for (int i = expStart; i < expEnd; i++) {
                str.append(tokens.get(i).getWord()).append(" ");
            }
            throw new RuntimeException("Ошибка: выражение должно быть логическим:\n " + str);
        }
    }

    // Условный оператор
    private void parseConditionalOperator() {
        ifNumBlock++;
        int currentNumBlock = ifNumBlock;
        if (!match("if")) {
            throw new RuntimeException("Ошибка: ожидался 'if'");
        }

        relationExpression();
        List<ResultData> ifCondition = tokens.subList(expStart, expEnd);

        if (!match("then")) {
            throw new RuntimeException("Ошибка: ожидался 'then'");
        }
        Generator.generateStartConditional(ifCondition, identifiersList, currentNumBlock, type);
//        for (int i = currentTokenIndex; i < tokens.size(); i++) {
//            if(tokens.get(i).getWord().equals(";") && tokens.get(i+1).getWord().equals("\\n") && tokens.get(i+2).getWord().equals("else")){
//                Generator.generateStartConditional(ifCondition, identifiersList, currentNumBlock, type);
//                break;
//            } else if (tokens.get(i).getWord().equals(";") && tokens.get(i+1).getWord().equals("\\n") && !tokens.get(i+2).getWord().equals("else")){
//                Generator.generateStartConditionalNoElse(ifCondition, identifiersList, currentNumBlock, type);
//                break;
//            }
//        }

        blockStart = currentTokenIndex;
        System.out.println("START THEN");
        skipNewlines();
        parseCompositeOperator(); // then блок
        blockEnd = currentTokenIndex;
        System.out.println("END THEN");
        System.out.println(blockEnd);
        List<ResultData> thenCondition = tokens.subList(blockStart, blockEnd);

        if(!match(";"))
            throw new RuntimeException("Ошибка: ожидался ';'");
        skipNewlines();
        List<ResultData> elseCondition = null;
        if (currentToken() != null && currentToken().getWord().equals("else")) {
            Generator.generateThenEndConditional(currentNumBlock, true);
            System.out.println("START ELSE");
            elseStart = currentToken().getId();
            Generator.generateElseStartConditional(currentNumBlock);
            System.out.println(currentToken().getId());
            nextToken();
            skipNewlines();
            System.out.println(currentToken().getId());
            parseCompositeOperator(); // else блок
            System.out.println(currentToken().getId());
            elseEnd = currentToken().getId();
            elseCondition = tokens.subList(elseStart, elseEnd);
            System.out.println("END ELSE");
            Generator.generateEndConditional(currentNumBlock, true);
        }else {
            currentTokenIndex--;
            currentTokenIndex--;
            Generator.generateThenEndConditional(currentNumBlock, false);
            Generator.generateEndConditional(currentNumBlock, false);
        }

        //Generator.generateStartConditional(ifCondition, thenCondition, elseCondition, identifiersList); // Ограничение на условие из 3 токенов

    }

    // Фиксированный цикл for
    private void parseFixedLoop() {
        forNumBlock++;
        int currentNumBlock = forNumBlock;
        if (!match("for")) {
            throw new RuntimeException("Ошибка: ожидался 'for'");
        }
        parseAssignmentOperator();
        if (!match("to")) {
            throw new RuntimeException("Ошибка: ожидался 'to'");
        }

        relationExpression();
        List<ResultData> toExpression = tokens.subList(expStart, expEnd);

        if (!match("do")) {
            throw new RuntimeException("Ошибка: ожидался 'do'");
        }
        skipNewlines();
        Generator.generateStartForLoop(currentIdentifierAssign, toExpression, identifiersList, currentNumBlock, type);
        parseCompositeOperator();

        // Генерация кода цикла for (упрощённо)
        Generator.generateEndForLoop(currentIdentifierAssign, toExpression, identifiersList, currentNumBlock);
    }

    // Цикл while
    private void parseWhileLoop() {
        whileNumBlock++;
        int currentNumBlock = whileNumBlock;
        if (!match("while")) {
            throw new RuntimeException("Ошибка: ожидался 'while'");
        }
        relationExpression();
        List<ResultData> toExpression = tokens.subList(expStart, expEnd);
        Generator.generateWhileLoopStart(toExpression, identifiersList, currentNumBlock, type);
        if (!match("do")) {
            throw new RuntimeException("Ошибка: ожидался 'do'");
        }
        skipNewlines();
        parseCompositeOperator();
        // Генерация кода цикла while
        Generator.generateWhileLoopEnd(toExpression, identifiersList, currentNumBlock);
    }

    // Оператор ввода
    private void parseInputOperator() {
        if (!match("read")) {
            throw new RuntimeException("Ошибка: ожидался 'read'");
        }
        if (!match("(")) {
            throw new RuntimeException("Ошибка: ожидалась '('");
        }
        parseIdentifier();
        // Генерация кода ввода для currentIdentifier
        Generator.generateRead(currentIdentifier);
        while (match(",")) {
            parseIdentifier();
            Generator.generateRead(currentIdentifier);
        }
        Generator.generateReadEnd();
        if (!match(")")) {
            throw new RuntimeException("Ошибка: ожидалась ')'");
        }
    }

    // Оператор вывода
    private void parseOutputOperator() {
        if (!match("write")) {
            throw new RuntimeException("Ошибка: ожидался 'write'");
        }
        if (!match("(")) {
            throw new RuntimeException("Ошибка: ожидалась '('");
        }
        parseExpression();

        //System.out.println("FHJFHJHJ");
        Generator.generateWrite(tokens.subList(expStart, expEnd), identifiersList, type);
        while (match(",")) {
            parseExpression();
            Generator.generateWrite(tokens.subList(expStart, expEnd), identifiersList, type);
        }
        if (!match(")")) {
            throw new RuntimeException("Ошибка: ожидалась ')'");
        }
        Generator.generateWriteEnd(type);
    }

    public static boolean isRelationOperation(ResultData token) {
        return token != null && token.getWord().matches("NE|EQ|LT|LE|GT|GE");
    }

    public static boolean isAdditionOperation(ResultData token) {
        return token != null && token.getWord().matches("plus|min|or");
    }

    public static boolean isMultiplicationOperation(ResultData token) {
        return token != null && token.getWord().matches("mult|div|and");
    }

    public static boolean isUnaryOperation(ResultData token) {
        return token != null && token.getWord().equals("~");
    }

    public boolean isIdentifier(ResultData token) {
        return identifiers.containsKey(token.getWord());
    }

    public boolean isNumber(ResultData token) {
        return numbers.containsKey(token.getWord());
    }

    public static boolean isLogicalConstant(ResultData token) {
        return token != null && (token.getWord().equals("true") || token.getWord().equals("false"));
    }

    /**
     * Генерация ассемблерного кода.
     * Предполагается, что к этому моменту у нас есть вся нужная информация в Generator.
     * Возвращает строку с ассемблерным кодом.
     */
    public String generateAssembly() {
        // Завершаем генерацию кода и получаем итог
        return Generator.getCode();
    }

    /**
     * Сохранение кода в файл .asm
     */
    public void saveAssemblyToFile(String filename, String code) {
        try (FileWriter fw = new FileWriter(filename)) {
            fw.write(code);
        } catch (IOException e) {
            System.err.println("Ошибка при записи в файл: " + e.getMessage());
        }
    }
}