package com.example.compiler.Analyzers;

import com.example.compiler.tables.IdentifierData;
import com.example.compiler.tables.ResultData;
import com.example.compiler.tables.TableData;
import javafx.collections.FXCollections;
import javafx.scene.control.TableView;

import java.util.*;

public class LexicalAnalyzer {
    private static final Map<String, Integer> keywords = new HashMap<>();
    private static final Map<String, Integer> delimiters = new HashMap<>();
    private static final Map<String, Integer> numbers = new LinkedHashMap<>();
    private static final Map<String, Integer> identifiers = new LinkedHashMap<>();
    static ArrayList<String> keywordsList = new ArrayList<>();
    static ArrayList<String> delimitersList = new ArrayList<>();
    static ArrayList<IdentifierData> identifiersList = new ArrayList<>();
    static ArrayList<TableData> numbersList = new ArrayList<>();
    static ArrayList<ResultData> results = new ArrayList<>();
    private static int numberId = 1;
    private static int identifierId = 1;
    private static boolean isDimSection = false;

    static {
        String[] keywordList = {
                "program", "var", "begin", "end", "if", "then", "else",
                "for", "to", "do", "while", "read", "write", "#", "@", "&",
                "true", "false", "dim"
        };
        for (int i = 0; i < keywordList.length; i++) {
            keywords.put(keywordList[i], i + 1);
            keywordsList.add(keywordList[i]);
        }

        String[] delimiterList = {
                "as", "NE", "EQ", "LT", "LE", "GT", "GE", "plus", "min",
                "or", "mult", "div", "and", "~", ";", ".", ",", ":", "\n",
                "(", ")", " "
        };
        for (int i = 0; i < delimiterList.length; i++) {
            delimiters.put(delimiterList[i], i + 1);
            delimitersList.add(delimiterList[i]);
        }
    }
    public static ArrayList<String> getKeywords() {
        return keywordsList;
    }
    public static ArrayList<String> getDelimiters() {
        return delimitersList;
    }
    public static String analyze(String code, TableView<TableData> numbersTable, TableView<IdentifierData> identifiersTable, TableView<ResultData> tableRes) {
        clearPreviousData();
        StringBuilder token = new StringBuilder();
        List<String> output = new ArrayList<>();
        int commentDepth = 0; // Счётчик открытых комментариев

        for (int i = 0; i < code.length(); i++) {
            char c = code.charAt(i);
            // Обработка начала комментария
            if (c == '/' && i + 1 < code.length() && code.charAt(i + 1) == '*') {
                commentDepth++;
                i++; // Пропустить '*' после '/'
                continue;
            }
            // Обработка закрытия комментария
            if (c == '*' && i + 1 < code.length() && code.charAt(i + 1) == '/') {
                if (commentDepth > 0) {
                    commentDepth--; // Уменьшаем уровень вложенности
                } else {
                    throw new RuntimeException("Ошибка: закрывающий комментарий без соответствующего открывающего");
                }
                i++; // Пропустить '/' после '*'
                continue;
            }
            // Если в комментарии, пропускаем текущий символ
            if (commentDepth > 0) {
                continue;
            }
            // Если текущий символ - разделитель или пробел
            if (isDelimiter(String.valueOf(c)) || Character.isWhitespace(c)) {
                if (c == '.' && isPartOfNumber(code, i)) {
                    // Если точка является частью числа
                    token.append(c);
                } else {
                    if (token.length() > 0) {
                        processToken(token.toString(), output);
                        token.setLength(0);
                    }
                    // Обработка разделителей
                    if (isDelimiter(String.valueOf(c))) {
                        if (c == '\n') {
                            output.add("(2, 19)");
                            results.add(new ResultData(results.size(),2, 19, "\\n"));
                        }else {
                            output.add("(2, " + delimiters.get(String.valueOf(c)) + ")");
                            results.add(new ResultData(results.size(),2, delimiters.get(String.valueOf(c)), String.valueOf(c)));
                        }

                    }
                }
            } else {
                token.append(c);
            }
        }

        // Проверка незакрытых комментариев после завершения анализа
        if (commentDepth > 0) {
            throw new RuntimeException("Ошибка: незакрытый комментарий");
        }

        // Обработка последнего токена
        if (token.length() > 0) {
            processToken(token.toString(), output);
            System.out.println(token);
        }
        numbersTable.setItems(FXCollections.observableArrayList(numbersList));
        identifiersTable.setItems(FXCollections.observableArrayList(identifiersList));
        tableRes.setItems(FXCollections.observableArrayList(results));

        SyntaxAnalyzer analyzer = new SyntaxAnalyzer(results, keywords, delimiters, numbers, identifiers, identifiersTable, identifiersList);
        String result = analyzer.analyze();
        identifiersTable.refresh();
        return "Лексический анализ успешно завершен \n" + result;
    }



    private static void processToken(String token, List<String> output) {
        if (keywords.containsKey(token)) {
            output.add("(1, " + keywords.get(token) + ")");
            results.add(new ResultData(results.size(),1, keywords.get(token), token));
            if (token.equals("dim")) {
                isDimSection = true;
            }
        } else if (isDimSection) {
            if (Character.isDigit(token.charAt(0))) {
                throw new RuntimeException("Ошибка: идентификатор не может начинаться с цифры: " + token);
            }
            if (!identifiers.containsKey(token)) {
                identifiersList.add(new IdentifierData(identifierId, token, 0, null));
                identifiers.put(token, identifierId++);
            } else {
                throw new RuntimeException("Ошибка: идентификатор уже существует: " + token);
            }
            output.add(token + " (4, " + identifiers.get(token) + ")");
            results.add(new ResultData(results.size(),4, identifiers.get(token), token));
        } else if (delimiters.containsKey(token)) {
            output.add(token + " (2, " + delimiters.get(token) + ")");
            results.add(new ResultData(results.size(),2, delimiters.get(token), token));
        } else if (isValidNumber(token)) {
            if (!numbers.containsKey(token)) {
                numbersList.add(new TableData(numberId, token));
                numbers.put(token, numberId++);
            }
            output.add(token + " (3, " + numbers.get(token) + ")");
            results.add(new ResultData(results.size(),3, numbers.get(token), token));
        } else if (identifiers.containsKey(token)) {
            output.add(token + " (4, " + identifiers.get(token) + ")");
            results.add(new ResultData(results.size(),4, identifiers.get(token), token));
        } else if (token.equals("end")) {
            return;
        }
        else {
            throw new RuntimeException("Неуместный токен: " + token);
        }

        if (token.equals("#") ||token.equals("@") ||token.equals("&") || token.equals("begin")) {
            isDimSection = false;
        }
    }

    private static void clearPreviousData() {
        Generator.clear();
        numbers.clear();
        identifiers.clear();
        numbersList.clear();
        identifiersList.clear();
        results.clear();
        numberId = 1;
        identifierId = 1;
        isDimSection = false;
    }

    private static boolean isDelimiter(String token) {
        return delimiters.containsKey(token) && !token.equals(" ");
    }

    private static boolean isValidNumber(String token) {
        // Проверка на различные форматы чисел
        return token.matches("[01]+[Bb]") ||                // Двоичное
                token.matches("[0-7]+[Oo]") ||               // Восьмеричное
                token.matches("[0-9]+[A-Fa-f]?[Hh]") ||      // Шестнадцатеричное
                token.matches("\\d+\\.\\d*([eE][+-]?\\d+)?") ||  // Десятичное с точкой и экспонентой
                token.matches("\\d+([eE][+-]?\\d+)?") ||     // Десятичное целое с экспонентой
                token.matches("\\.\\d+([eE][+-]?\\d+)?") ||  // Дробное с точкой
                token.matches("\\d+");                      // Десятичное целое

    }

    private static boolean isPartOfNumber(String code, int index) {
        // Проверяем, является ли точка частью числа
        if (index == 0 || index == code.length() - 1) {
            return false;
        }
        char before = code.charAt(index - 1);
        char after = code.charAt(index + 1);
        return Character.isDigit(before) || Character.isDigit(after);
    }

}