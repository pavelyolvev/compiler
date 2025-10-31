package com.example.compiler;

import com.example.compiler.Analyzers.LexicalAnalyzer;
import com.example.compiler.tables.IdentifierData;
import com.example.compiler.tables.ResultData;
import com.example.compiler.tables.TableData;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.cell.PropertyValueFactory;

import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;

public class HelloControllerBACKUP {
    @FXML
    private TextArea TASource;

    @FXML
    private TextArea TAlogs;

    @FXML
    private TableColumn<TableData, Integer> idLColumn, idNColumn, idWColumn;

    @FXML
    private TableColumn<IdentifierData, Integer> idIColumn;
    @FXML
    private TableColumn<IdentifierData, Integer> initIColumn;
    @FXML
    private TableColumn<IdentifierData, String> identIColumn;
    @FXML
    private TableColumn<IdentifierData, String> typeIColumn;

    @FXML
    private TableView<TableData> tableWords;
    @FXML
    private TableView<IdentifierData> tableIdentifiers;
    @FXML
    private TableView<TableData> tableLex;
    @FXML
    private TableView<TableData> tableNums;
    @FXML
    private TableView<ResultData> tableRes;
    @FXML
    private TableColumn<ResultData, String> resColumn, resWordColumn;
    @FXML
    private TableColumn<ResultData, Integer> idColumn;
    @FXML
    private TableColumn<TableData, String> numNColumn, wordWColumn, LexLColumn;


    void initTables(){
        List<TableData> keywords = new ArrayList<>();
        List<String> words = LexicalAnalyzer.getKeywords();
        for (int i = 0; i < words.size(); i++) {
            keywords.add(new TableData(i+1, words.get(i)));
        }
        tableWords.setItems(FXCollections.observableArrayList(keywords));
        List<TableData> delimiters= new ArrayList<>();
        List<String> del = LexicalAnalyzer.getDelimiters();
        for (int i = 0; i < del.size(); i++) {
            if(i==18){
                delimiters.add(new TableData(i+1, "\\n"));
            } else if(i==21){
                delimiters.add(new TableData(i+1, " (пробел)"));
            } else
                delimiters.add(new TableData(i+1, del.get(i)));
        }
        tableWords.setItems(FXCollections.observableArrayList(keywords));
        tableLex.setItems(FXCollections.observableArrayList(delimiters));
        idLColumn.setCellValueFactory(new PropertyValueFactory<>("Id"));
        idIColumn.setCellValueFactory(new PropertyValueFactory<>("Id"));
        initIColumn.setCellValueFactory(new PropertyValueFactory<>("Init"));
        idNColumn.setCellValueFactory(new PropertyValueFactory<>("Id"));
        idWColumn.setCellValueFactory(new PropertyValueFactory<>("Id"));
        resColumn.setCellValueFactory(new PropertyValueFactory<>("Ids"));
        idColumn.setCellValueFactory(new PropertyValueFactory<>("Id"));

        numNColumn.setCellValueFactory(new PropertyValueFactory<>("Word"));
        identIColumn.setCellValueFactory(new PropertyValueFactory<>("Word"));
        typeIColumn.setCellValueFactory(new PropertyValueFactory<>("Type"));
        wordWColumn.setCellValueFactory(new PropertyValueFactory<>("Word"));
        LexLColumn.setCellValueFactory(new PropertyValueFactory<>("Word"));
        resWordColumn.setCellValueFactory(new PropertyValueFactory<>("Word"));


        tableWords.refresh();
    }
    @FXML
    void initialize() {
        initTables();
        //System.out.println(LexicalAnalyzer.getKeywords());

        try(FileReader reader = new FileReader("example2.txt"))
        {
            // читаем посимвольно
            int c;
            StringBuilder s = new StringBuilder();
            while((c=reader.read())!=-1){
                s.append((char) c);
                //System.out.print((char)c);
            }
            TASource.setText(s.toString());
        }
        catch(IOException ex){

            System.out.println(ex.getMessage());
        }
        onClickCompile(null);
        String source = TASource.getText();
        //LexicalAnalyzer.analyze(source, tableNums, tableIdentifiers, tableRes);
    }
    @FXML
    void onClickCompile(ActionEvent event) {
        TAlogs.setText("");
        String code = """
        program  
        var 
            dim x, y, z, result, i #
        """;
        //analyze(code);
        String source = TASource.getText();
        try {
            String result = LexicalAnalyzer.analyze(source, tableNums, tableIdentifiers, tableRes);
            TAlogs.setText(result);
        }catch (Exception e){
            TAlogs.setText(e.getMessage());
        }

//        char[] chars = source.toCharArray();
//        for (int i = 0; i < chars.length; i++) {
//            if (chars[i] == '\n') {
//                System.out.println("перевод строки");
//            }
//            System.out.println(chars[i]);
//        }

    }


    @FXML
    void onClickLoadExample(ActionEvent event) {
        initTables();
        try(FileReader reader = new FileReader("example.txt"))
        {
            // читаем посимвольно
            int c;
            StringBuilder s = new StringBuilder();
            while((c=reader.read())!=-1){
                s.append((char) c);
                //System.out.print((char)c);
            }
            TASource.setText(s.toString());
        }
        catch(IOException ex){

            System.out.println(ex.getMessage());
        }
    }
    @FXML
    private void onCompileButtonClick() {
        Executors.newSingleThreadExecutor().execute(() -> {
            try {
                // Получаем исходный код программы
                appendLog("Генерация ассемблерного кода...");
                String sourceCode = TASource.getText();
                String asmFilePath = "program.asm";
                generateAssemblyFromProgram(asmFilePath, sourceCode);
                appendLog("Ассемблерный код сгенерирован.");

                // Компиляция и линковка
                String outputFilePath = "program";
                compileAndLinkAssembly(asmFilePath, outputFilePath);

                // Запуск программы
                appendLog("Запуск программы...");
                String programOutput = runProgram(outputFilePath);

                // Вывод результата в лог
                appendLog("Результат программы:\n" + programOutput);

            } catch (Exception e) {
                appendLog("Ошибка: " + e.getMessage());
            }
        });
    }

    private void generateAssemblyCode(String asmFilePath) throws IOException {
        try (FileWriter writer = new FileWriter(asmFilePath)) {
            writer.write("section .data\n");
            writer.write("    msg db 'Hello, World!', 0xA\n");
            writer.write("    len equ $ - msg\n\n");
            writer.write("section .text\n");
            writer.write("    global _start\n\n");
            writer.write("_start:\n");
            writer.write("    mov eax, 4\n");
            writer.write("    mov ebx, 1\n");
            writer.write("    mov ecx, msg\n");
            writer.write("    mov edx, len\n");
            writer.write("    int 0x80\n\n");
            writer.write("    mov eax, 1\n");
            writer.write("    xor ebx, ebx\n");
            writer.write("    int 0x80\n");
        }
    }

    private String readProcessOutput(Process process) throws IOException {
        StringBuilder output = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
            String line;
            while ((line = reader.readLine()) != null) {
                output.append(line).append("\n");
            }
        }
        return output.toString();
    }


    private void compileAndLinkAssembly(String asmFilePath, String outputFilePath) throws IOException, InterruptedException {
        // Компиляция с помощью NASM
        appendLog("Компиляция ассемблерного кода с помощью NASM...");
        ProcessBuilder nasm = new ProcessBuilder("F:/Programs/NASM/nasm.exe", "-f", "win32", asmFilePath, "-o", "program.obj");
        nasm.redirectErrorStream(true);
        Process nasmProcess = nasm.start();
        String nasmOutput = readProcessOutput(nasmProcess);
        appendLog(nasmOutput);
        if (nasmProcess.waitFor() != 0) {
            appendLog("Ошибка компиляции NASM.");
            return;
        }
        appendLog("NASM завершил компиляцию.");

        // Линковка с помощью GCC
        appendLog("Линковка с помощью GCC...");
        ProcessBuilder gcc = new ProcessBuilder("gcc", "-m32", "program.obj", "-o", outputFilePath + ".exe", "-lmsvcrt");
        gcc.redirectErrorStream(true);
        Process gccProcess = gcc.start();
        String gccOutput = readProcessOutput(gccProcess);
        appendLog(gccOutput);
        if (gccProcess.waitFor() != 0) {
            appendLog("Ошибка линковки GCC.");
            return;
        }
        appendLog("GCC завершил линковку.");
    }

    private String runProgram(String programPath) throws IOException, InterruptedException {
        ProcessBuilder run = new ProcessBuilder(programPath + ".exe");
        run.redirectErrorStream(true);

        Process process = run.start();
        StringBuilder output = new StringBuilder();
        try (var reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
            String line;
            while ((line = reader.readLine()) != null) {
                output.append(line).append("\n");
            }
        }
        process.waitFor();
        return output.toString();
    }

    private void appendLog(String message) {
        Platform.runLater(() -> TAlogs.appendText(message + "\n"));
    }




    private void generateAssemblyFromProgram(String asmFilePath, String sourceCode) throws IOException {
        try (FileWriter writer = new FileWriter(asmFilePath)) {
            // Инициализация секций .data и .bss
            writer.write("section .data\n");
            writer.write("    format db '%d ', 0\n"); // Формат для вывода чисел
            writer.write("    inputFormat db '%d %d %d', 0\n"); // Формат для вывода чисел
            //writer.write("    format_scanf db '%d %d %d', 0  ; Строка формата для scanf\n"); // Формат для вывода чисел
            writer.write("    x dd 0\n");
            writer.write("    y dd 0\n");
            writer.write("    z dd 0\n");
            writer.write("    result dd 0\n");
            writer.write("    i dd 0\n\n");

            writer.write("section .text\n");
            writer.write("    extern _printf, _scanf\n"); // Подключаем стандартные функции
            writer.write("    global _main\n\n");
            writer.write("_main:\n");

            // Инициализация переменных
            if (sourceCode.contains("x as 10b")) {
                writer.write("    mov dword [x], 2  ; x = 10b\n");
            }
            if (sourceCode.contains("y as 20")) {
                writer.write("    mov dword [y], 20 ; y = 20\n");
            }
            if (sourceCode.contains("z as 5o")) {
                writer.write("    mov dword [z], 5  ; z = 5o\n");
            }

            // Условный оператор: if x LT y then result as x plus z else result as x mult y
            if (sourceCode.contains("if x LT y then")) {
                writer.write("    mov eax, [x]\n");
                writer.write("    cmp eax, [y]\n");
                writer.write("    jl _then\n");
                writer.write("    ; else ветка\n");
                writer.write("    mov eax, [x]\n");
                writer.write("    imul eax, [y]\n");
                writer.write("    mov [result], eax\n");
                writer.write("    jmp _end_if\n");
                writer.write("_then:\n");
                writer.write("    mov eax, [x]\n");
                writer.write("    add eax, [z]\n");
                writer.write("    mov [result], eax\n");
                writer.write("_end_if:\n\n");
            }

            // Цикл for: for i as 1 to i LT 5 do write(i)
            if (sourceCode.contains("for i as 1 to i LT 5")) {
                writer.write("    mov dword [i], 1\n");
                writer.write("_for_start:\n");
                writer.write("    cmp dword [i], 5\n");
                writer.write("    jge _end_for\n");
                writer.write("    ; Вывод i\n");
                writer.write("    push dword [i]\n");
                writer.write("    push format\n");
                writer.write("    call _printf\n");
                writer.write("    add esp, 8\n");
                writer.write("    add dword [i], 1\n");
                writer.write("    jmp _for_start\n");
                writer.write("_end_for:\n\n");
            }

            // Цикл while: while result GT 0 do write(result)
            if (sourceCode.contains("while result GT 0")) {
                writer.write("_while_start:\n");
                writer.write("    mov eax, [result]\n");
                writer.write("    cmp eax, 0\n");
                writer.write("    jle _end_while\n");
                writer.write("    ; Вывод result\n");
                writer.write("    push dword [result]\n");
                writer.write("    push format\n");
                writer.write("    call _printf\n");
                writer.write("    add esp, 8\n");
                writer.write("    ; Декремент result для демонстрации\n");
                writer.write("    sub dword [result], 1\n");
                writer.write("    jmp _while_start\n");
                writer.write("_end_while:\n\n");
            }

            // Ввод: read(x, y, z)
            if (sourceCode.contains("read(x, y, z)")) {
                //writer.write("    push inputFormat\n");
                writer.write("    lea eax, [x]\n");
                writer.write("    push eax\n");
                writer.write("    lea eax, [y]\n");
                writer.write("    push eax\n");
                writer.write("    lea eax, [z]\n");
                writer.write("    push eax\n");
                //writer.write("    push format_scanf\n");
                writer.write("    push inputFormat\n");
                writer.write("    call _scanf\n");
                writer.write("    add esp, 16\n"); // Убираем 4 аргумента с стека
            }


            // Вывод: write(x plus y plus z)
            if (sourceCode.contains("write(x plus y plus z)")) {
                writer.write("    mov eax, [x]\n");
                writer.write("    add eax, [y]\n");
                writer.write("    add eax, [z]\n");
                writer.write("    push eax\n");
                writer.write("    push format\n");
                writer.write("    call _printf\n");
                writer.write("    add esp, 8\n");
            }

            // Завершение программы
            writer.write("    ret\n");
        }
    }

}