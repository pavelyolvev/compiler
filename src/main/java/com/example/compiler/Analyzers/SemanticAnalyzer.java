package com.example.compiler.Analyzers;

import com.example.compiler.tables.IdentifierData;
import com.example.compiler.tables.ResultData;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;


import static com.example.compiler.Analyzers.SyntaxAnalyzer.isLogicalConstant;
import static com.example.compiler.Analyzers.SyntaxAnalyzer.isUnaryOperation;

public class SemanticAnalyzer {
    public static boolean isAllIdentifiersInitialized(List<ResultData> tokens, Map<String, Integer> identifiers, ArrayList<IdentifierData> identifierList, String assignIdentifier) {
        for(int i = 0; i < tokens.size(); i++){
            for (IdentifierData ident: identifierList){
                if(tokens.get(i).getWord().equals(ident.getWord())){
                    if (ident.getInit() == 0){
                        return false;
                    }
                }
            }
        }

        return true;
    }

    public static String getIdentifierType(String identifier, ArrayList<IdentifierData> identifiersList) {
        for (IdentifierData data : identifiersList) {
            if (data.getWord().equals(identifier)) {
                return data.getType();
            }
        }
        throw new RuntimeException("Ошибка: не удалось определить тип идентификатора '" + identifier + "'");
    }
    public static boolean isTypeCompatible(String targetType, String expressionType) {
        if (targetType.equals(expressionType)) {
            return true;
        }

        if (targetType.equals("@") && expressionType.equals("#")) {
            return true;
        }

        // Несовместимые типы
        return false;
    }
    public static String determineExpressionType(
            List<ResultData> tokens,
            Map<String, Integer> identifiers,
            Map<String, Integer> numbers
    ) {
        boolean containsReal = false;
        boolean containsLogical = false;
        boolean containsString = false;
        boolean containsRelationOperator = false;

        System.out.println("START expression");
        for (int i = 0; i < tokens.size(); i++) {
            ResultData token = tokens.get(i);

            System.out.println(token.getWord());
            if (numbers.containsKey(token.getWord())) {
                if (token.getWord().contains(".") || token.getWord().contains("e") || token.getWord().contains("E")) {
                    containsReal = true;
                }
            } else if (isLogicalConstant(token) || isUnaryOperation(token)) {
                containsLogical = true;
            } else if (numbers.containsKey(token.getWord())) {
                if (!token.getWord().contains(".")) {
                    containsReal = true;
                }
            } else if (isAdditionOperation(token) || isMultiplicationOperation(token)) {
                // Пропускаем арифметические операции
            } else if (isRelationOperation(token) || token.getWord().contains("~")|| token.getWord().contains("(")|| token.getWord().contains(")")) {
                containsRelationOperator = true;
            } else if (!identifiers.containsKey(token.getWord())) {
                throw new RuntimeException("Ошибка: некорректный токен в выражении: " + token.getWord());
            }
        }

        // Проверка типов, если в выражении есть оператор сравнения
        if (containsRelationOperator) {
            if (containsString || containsReal) {
                throw new RuntimeException("Ошибка: операции сравнения допустимы только для логического типа '@'");
            }
            return "&"; // Выражения с операциями сравнения всегда логические
        }

        // Определение типа на основе содержимого
        if (containsString) return "#";
        if (containsLogical && !containsReal) return "&";
        if (containsReal) return "@";

        return "#"; // По умолчанию считаем, что это целое число
    }

    public static boolean isCorrectDataType(String token, String type, Map<String, Integer> identifiers) {
        switch (type) {
            case "#":
                //integer
                return token.matches("\\d+")||token.matches("[01]+[Bb]") ||                // Двоичное
                        token.matches("[0-7]+[Oo]") ||               // Восьмеричное
                        token.matches("[0-9A-Fa-f]+[Hh]");
            case "@":
                //real
                return token.matches("\\d+\\.\\d*([eE][+-]?\\d+)?") ||  // Десятичное с точкой и экспонентой
                        token.matches("\\d+([eE][+-]?\\d+)?") ||     // Десятичное целое с экспонентой
                        token.matches("\\.\\d+([eE][+-]?\\d+)?");  // Дробное с точкой
            case "&":
                //boolean
                return token.matches("true|false");
            default:
                break;

        }
        System.out.println("Data Type CHECK:");
        return false;
    }
    public static boolean isRelationExpression(ArrayList<ResultData> tokens, int expStart, int expEnd) {

        int current = expStart;
        System.out.println("Relation Expression CHECK:");
        while (current < expEnd) {
            if(isRelationOperation(tokens.get(current))) {
                System.out.println("Relation Expression CHECK END TRUE");
                return true;

            }
            System.out.println(tokens.get(current).getWord());
            current++;
        }
        System.out.println("Relation Expression CHECK END FALSE");
        return false;
    }

    private static boolean isRelationOperation(ResultData token) {
        System.out.println("RELATION: "+token.getWord());
        return token != null && token.getWord().matches("NE|EQ|LT|LE|GT|GE");
    }

    private static boolean isAdditionOperation(ResultData token) {
        return token != null && token.getWord().matches("plus|min");
    }

    private static boolean isMultiplicationOperation(ResultData token) {
        return token != null && token.getWord().matches("mult|div");
    }
}
