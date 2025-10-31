package com.example.compiler.Analyzers;

import com.example.compiler.tables.IdentifierData;
import com.example.compiler.tables.ResultData;
import javafx.scene.control.TableView;

import java.util.*;

public class SyntaxAnalyzerBACKUP {
    private ArrayList<ResultData> tokens;
    private ArrayList<IdentifierData> identifiersList;
    private Map<String, Integer> keywords = new HashMap<>();
    private Map<String, Integer> delimiters = new HashMap<>();
    private Map<String, Integer> numbers = new LinkedHashMap<>();
    private Map<String, Integer> identifiers = new LinkedHashMap<>();
    private TableView<IdentifierData> identifiersTable;
    private int currentTokenIndex = 0;
    private String currentIdentifier, currentIdentifierAssign, currentNumber, type;
    private  boolean isCompositeOperator = false;
    private  boolean isAssignment = false;
    private int expStart, expEnd, blockStart, blockEnd, elseStart, elseEnd;

    public SyntaxAnalyzerBACKUP(ArrayList<ResultData> tokens, Map<String, Integer> keywords, Map<String, Integer> delimeters, Map<String, Integer> numbers, Map<String, Integer> identifiers, TableView<IdentifierData> identifiersTable, ArrayList<IdentifierData> identifiersList) {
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
        skipNewlines(); // Пропускаем переводы строк
        ////System.out.println(tokens.get(currentTokenIndex).getWord());
        return currentTokenIndex < tokens.size() ? tokens.get(currentTokenIndex) : null;
    }
    private void skipNewlines() {
//        if(isCompositeOperator){
//
//        }
        while (currentTokenIndex < tokens.size() && isNewline(tokens.get(currentTokenIndex))) {
            currentTokenIndex++; // Просто пропускаем переводы строк
        }
    }

    // Сдвиг к следующему токену
    private void nextToken() {
        currentTokenIndex++;
        skipNewlines(); // Пропускаем переводы строк при переходе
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

            //System.out.println("BEGIN");

            parseCompositeOperator();

            if (!match("end")) {
                throw new RuntimeException("Ошибка: ожидалось 'end'");
            }
            if (!match(".")) {
                throw new RuntimeException("Ошибка: ожидалось '.'");
            }

            if(!(tokens.get(currentTokenIndex-1).getWord().equals(".") && tokens.get(currentTokenIndex-2).getWord().equals("end"))){
                throw new RuntimeException("Ошибка: избыточные токены после 'end.'");
            }
        } catch (Exception e) {
            System.out.println("previous token: " + tokens.get(Math.max(0, currentTokenIndex - 1)).getWord());
            System.out.println("current token: " + (currentToken() != null ? currentToken().getWord() : "null"));
            throw e;
        }
        return "Синтаксический анализ завершен\n";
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

    // <составной>
    private void parseCompositeOperator() {
        parseOperator();

        isCompositeOperator = true;
        //System.out.println("составной оператор начало");
        while (true) {
            if (match(";") || match(":") || isNewline(currentToken())) {
                //System.out.println("составной оператор цикл");
                parseOperator();
            } else {
                break;
            }
        }
        isCompositeOperator = false;
    }



    // <оператор>
    private void parseOperator() {
        ResultData token = currentToken();
        if (token == null) {
            throw new RuntimeException("Ошибка: неожиданный конец программы");
        }

        if (token.getWord().equals("if")) {
            blockStart = token.getId();
            //System.out.println("оператор: if");
            parseConditionalOperator();
            blockEnd = token.getId();

        } else if (token.getWord().equals("for")) {
            blockStart = token.getId();
            //System.out.println("оператор: for");
            parseFixedLoop();
            blockEnd = token.getId();
        } else if (token.getWord().equals("while")) {
            blockStart = token.getId();
            //System.out.println("оператор: while");
            parseWhileLoop();
            blockEnd = token.getId();
        } else if (token.getWord().equals("read")) {
            blockStart = token.getId();
            //System.out.println("оператор: read");
            parseInputOperator();
            blockEnd = token.getId();
        } else if (token.getWord().equals("write")) {
            blockStart = token.getId();
            //System.out.println("оператор: write");
            parseOutputOperator();
            blockEnd = token.getId();
        } else if (token.getWord().equals("end")) {
            return;
        } else {
            //System.out.println("оператор: allignment");
            skipNewlines();
            blockStart = token.getId();
            parseAssignmentOperator(); // Если это не ключевое слово, это присваивание
            blockEnd = token.getId();

        }
    }




    // <идентификатор>
    private void parseIdentifier() {
        skipNewlines();
        ResultData token = currentToken();
        if (token == null || !identifiers.containsKey(token.getWord())) {
            throw new RuntimeException("Ошибка: ожидался идентификатор");
        }
        //System.out.println("идентификатор: " + token.getWord());
        currentIdentifier = token.getWord();
        nextToken();
    }

    // <выражение>
    private void parseExpression() {
        //System.out.println("выражение");
        expStart = currentTokenIndex;
        //System.out.println("Выражение");
        //System.out.println(expStart);
        //System.out.println(currentToken().getWord());
        parseOperand();
        while (isRelationOperation(Objects.requireNonNull(currentToken()))) {
            nextToken();
            //Диапазон для сравнения

            //System.out.println(currentToken().getId());
            parseOperand();
        }
        expEnd = currentTokenIndex;

        //nextToken();
    }

    // <операнд>
    private void parseOperand() {
        System.out.println("полное выражение");
        System.out.println(currentToken().getId());
        parseTerm();
        while (isAdditionOperation(currentToken())) {
            nextToken();
            parseTerm();
            System.out.println(currentToken().getId());
        }
    }

    // <слагаемое>
    private void parseTerm() {
        System.out.println("умножение выражение");
        System.out.println(currentToken().getId());
        parseFactor();
        while (isMultiplicationOperation(currentToken())) {
            nextToken();
            parseFactor();
            System.out.println(currentToken().getId());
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
            if(isNumber(token)){
                boolean res = SemanticAnalyzer.isCorrectDataType(token.getWord(), type, identifiers);
                if (!res) {
                    throw new RuntimeException("Ошибка: несоответствие типов");
                }
            }
            if(isNumber(token) && isAssignment){
                currentNumber = token.getWord();
                Generator.initVariable(currentIdentifier, currentNumber);
                System.out.println("одиночное выражение: "+currentToken().getWord());
            }
//            else if (isIdentifier(token)) {
//                for (IdentifierData identifierData : identifiersList) {
//                    if (identifierData.getWord().equals(currentIdentifier)) {
//                        //System.out.println( "Переменная на проверку инициализации: " + identifierData.getWord());
//                        if (identifierData.getInit() == 0) {
//                            throw new RuntimeException("Ошибка: переменная не инициализирована");
//                        }
//                    }
//                }
//            }

            //System.out.println("одиночное выражение: "+currentToken().getWord());

            nextToken();
        } else {
            throw new RuntimeException("Ошибка: ожидался множитель");
        }
    }

    // Присваивание
    private void parseAssignmentOperator() {
        parseIdentifier();
        currentIdentifierAssign = currentIdentifier;
        ////System.out.println(currentToken().getWord());
        if (!match("as")) {
            throw new RuntimeException("Ошибка: ожидался 'as'");
        }



        isAssignment = true;
        parseExpression();
        isAssignment = false;
//        int id = identifiers.get(currentIdentifier);
//        identifiersList.get(id-1).setInit(1);
        boolean res = SemanticAnalyzer.isAllIdentifiersInitialized(tokens, identifiers, identifiersList, currentIdentifierAssign, expStart, expEnd);
        if (res){
            int id = identifiers.get(currentIdentifier);
            identifiersList.get(id-1).setInit(1);

        } else {
            throw new RuntimeException("Ошибка: использование неинициализированной переменной");
        }



    }

    private void relationExpression(){
        parseExpression(); // Парсим выражение условия
        boolean res = SemanticAnalyzer.isRelationExpression(tokens, expStart, expEnd);
        if (!res) {
            StringBuilder str = new StringBuilder();
            for (int i = expStart; i < expEnd; i++){
                str.append(tokens.get(i).getWord()).append(" ");
            }
            throw new RuntimeException("Ошибка: выражение должно быть логическим:\n " + str);
        }

    }
    // Условный оператор
    private void parseConditionalOperator() {
        if (!match("if")) {
            throw new RuntimeException("Ошибка: ожидался 'if'");
        }

        relationExpression();
        List<ResultData> ifCondition = tokens.subList(expStart, expEnd);

        //Generator.generateConditionalExpression(tokens, expStart, expEnd, identifiersList);

        if (!match("then")) {
            throw new RuntimeException("Ошибка: ожидался 'then'");
        }


        //System.out.println("start then");
        blockStart = currentTokenIndex;
        parseOperator(); // Парсим блок после then
        blockEnd = currentTokenIndex;

        List<ResultData> thenCondition = tokens.subList(blockStart, blockEnd);
        //System.out.println("end then");
        ////System.out.println(currentToken().getWord());
        //nextToken();

        skipNewlines();
        List<ResultData> elseCondition = null;
        // Если встречается else, связываем его с текущим if
        if (currentToken() != null && currentToken().getWord().equals("else")) {
            System.out.println("start else");
            elseStart = currentToken().getId();
            skipNewlines();
            nextToken(); // Переход к оператору после else
            parseOperator(); // Парсим блок после else
            elseEnd= currentToken().getId();
            elseCondition = tokens.subList(elseStart, elseEnd);
            //System.out.println("end else");
        }
        Generator.generateConditional(ifCondition, thenCondition, elseCondition, identifiersList);

    }





    // Фиксированный цикл
    private void parseFixedLoop() {
        if (!match("for")) {
            throw new RuntimeException("Ошибка: ожидался 'for'");
        }
        parseAssignmentOperator();
        if (!match("to")) {
            throw new RuntimeException("Ошибка: ожидался 'to'");
        }
        relationExpression();
        if (!match("do")) {
            throw new RuntimeException("Ошибка: ожидался 'do'");
        }
        parseOperator();
    }

    // Цикл с условием
    private void parseWhileLoop() {
        if (!match("while")) {
            throw new RuntimeException("Ошибка: ожидался 'while'");
        }
        relationExpression();
        if (!match("do")) {
            throw new RuntimeException("Ошибка: ожидался 'do'");
        }
        parseOperator();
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
        while (match(",")) {
            parseIdentifier();
        }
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
        while (match(",")) {
            parseExpression();
        }
        if (!match(")")) {
            throw new RuntimeException("Ошибка: ожидалась ')'");
        }
    }

    // Проверка токена на операции
    private boolean isRelationOperation(ResultData token) {
        //System.out.println("RELATION: "+token.getWord());
        return token != null && token.getWord().matches("NE|EQ|LT|LE|GT|GE");
    }

    private boolean isAdditionOperation(ResultData token) {
        return token != null && token.getWord().matches("plus|min|or");
    }

    private boolean isMultiplicationOperation(ResultData token) {
        return token != null && token.getWord().matches("mult|div|and");
    }

    private boolean isUnaryOperation(ResultData token) {
        return token != null && token.getWord().equals("~");
    }

    private boolean isIdentifier(ResultData token) {
        return identifiers.containsKey(token.getWord());
    }

    private boolean isNumber(ResultData token) {
        return numbers.containsKey(token.getWord());
    }

    private boolean isLogicalConstant(ResultData token) {
        return token != null && (token.getWord().equals("true") || token.getWord().equals("false"));
    }
}