package com.example.compiler;

import com.example.compiler.Analyzers.LexicalAnalyzer;
import com.example.compiler.tables.IdentifierData;
import com.example.compiler.tables.ResultData;
import com.example.compiler.tables.TableData;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;
import java.util.concurrent.Executors;

public class HelloController {
    @FXML
    private TextArea TASource;

    @FXML
    private TextArea TAlogs;
    @FXML
    private TextField readTxtField;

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
        //analyze(code);
        String source = TASource.getText();
        try {
            String result = LexicalAnalyzer.analyze(source, tableNums, tableIdentifiers, tableRes);
            TAlogs.setText(result);
        }catch (Exception e){
            TAlogs.setText(e.getMessage());
        }

    }


    void loadExample(String file) {
        try(FileReader reader = new FileReader(file))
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
    void onClickLoadExample(ActionEvent event) {
        initTables();
        loadExample("example2.txt");
    }
    @FXML
    void onClickLoadExample2(ActionEvent event) {
        initTables();
        loadExample("example3.txt");
    }
    @FXML
    void onClickLoadExample3(ActionEvent event) {
        initTables();
        loadExample("example4.txt");
    }
    @FXML
    void onClickLoadExample4(ActionEvent event) {
        initTables();
        loadExample("example5.txt");
    }
    private Stage stage; // Для передачи ссылки на Stage

    // Метод для получения Stage
    public void setStage(Stage stage) {
        this.stage = stage;
    }
    @FXML
    void onFileChooser(ActionEvent event) {
        initTables();
        // Создаем объект FileChooser
        FileChooser fileChooser = new FileChooser();

        // Настраиваем фильтр для выбора только текстовых файлов
        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Text Files", "*.txt")
        );

        // Устанавливаем заголовок окна
        fileChooser.setTitle("Выберите текстовый файл");

        // Показываем диалоговое окно и получаем выбранный файл
        File selectedFile = fileChooser.showOpenDialog(new Stage());

        // Если файл выбран, читаем его содержимое
        if (selectedFile != null) {
            try {
                String content = Files.readString(Paths.get(selectedFile.toURI()));
                TASource.setText(content);
            } catch (IOException e) {
                System.err.println("Ошибка при чтении файла: " + e.getMessage());
            }
        } else {
            System.out.println("Файл не выбран.");
        }
        loadExample("example5.txt");
    }
    @FXML
    void onFileSaver(ActionEvent event) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Сохранить файл");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Text Files", "*.txt"));

        // Открываем диалоговое окно для сохранения
        File selectedFile = fileChooser.showSaveDialog(stage);

        if (selectedFile != null) {
            try (FileWriter writer = new FileWriter(selectedFile)) {
                // Сохраняем текст из TextArea в файл
                writer.write(TASource.getText());
                TAlogs.appendText("Файл успешно сохранён: " + selectedFile.getAbsolutePath());
            } catch (IOException e) {
                TAlogs.appendText("Ошибка при сохранении файла: " + e.getMessage());
            }
        } else {
            TAlogs.appendText("Сохранение файла отменено.");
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
                appendLog("Ассемблерный код сгенерирован.");

                // Компиляция и линковка
                String outputFilePath = "program";
                compileAndLinkAssembly(asmFilePath, outputFilePath);




            } catch (Exception e) {
                appendLog("Ошибка: " + e.getMessage());
            }
        });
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
        onClickCompile(null);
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
        // Запуск программы
        appendLog("Запуск программы...");
        //runProgram(outputFilePath, TAlogs, readTxtField);
        runProgramTerminal(outputFilePath);
    }

    void runProgramTerminal(String programPath) throws IOException {
        try {
            // Команда для запуска программы в новом окне терминала Windows

            ProcessBuilder pb = new ProcessBuilder("cmd.exe", "/c", "start", "cmd.exe", "/k", programPath + " & pause");
            pb.start();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    private String runProgram(String programPath, TextArea outputArea, TextField inputField) throws IOException {
        ProcessBuilder run = new ProcessBuilder(programPath + ".exe");
        run.redirectErrorStream(true);

        Process process = run.start();
        BufferedReader processOutputReader = new BufferedReader(new InputStreamReader(process.getInputStream()));
        BufferedWriter processInputWriter = new BufferedWriter(new OutputStreamWriter(process.getOutputStream()));

        // Создаем поток для чтения вывода программы и отображения в TextArea
        new Thread(() -> {
            try {
                String line;
                while ((line = processOutputReader.readLine()) != null) {
                    String finalLine = line;
                    Platform.runLater(() -> outputArea.appendText(finalLine + "\n"));
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }).start();

        // Добавляем обработку ввода в TextField
        inputField.setOnAction(event -> {
            String input = inputField.getText();
            try {
                processInputWriter.write(input + "\n");
                processInputWriter.flush();
                Platform.runLater(inputField::clear);
            } catch (IOException e) {
                e.printStackTrace();
            }
        });

        // Возвращаем поток для вывода (можно не завершать этот метод)
        return "Программа запущена. Вывод отображается в TextArea.";
    }

    private void appendLog(String message) {
        Platform.runLater(() -> TAlogs.appendText(message + "\n"));
    }


}