package com.example.javalearn.controllers;

import com.example.javalearn.models.Problem;
import com.example.javalearn.utils.CodeRunner;
import com.example.javalearn.utils.SyntaxHighlighter;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.layout.VBox;
import org.fxmisc.richtext.CodeArea;
import org.fxmisc.richtext.LineNumberFactory;
import org.fxmisc.richtext.StyleClassedTextArea;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Pattern;

public class PracticeSectionController {
    ///  center display
    public Label problemDifficulty;
    public Label problemTitle;
    public Label problemStatement;
    public Button btnEditor;
    public Button btnSolution;
    public CodeArea codeArea;
    public Button resetBtn;
    public Button checkBtn;
    public Button runBtn;
    public TextArea outputArea;
    public VBox terminal;
    public Button closeBtn;

    /// left side display
    @FXML private ComboBox<Problem> basic;
    @FXML private  ComboBox<Problem> variables;
    @FXML private  ComboBox<Problem> controlFlow;
    @FXML private  ComboBox<Problem> loops;
    @FXML private  ComboBox<Problem> arrays;
    @FXML private  ComboBox<Problem> oop;

    /// problems stored in maps
    private final Map<String, Problem[]> problems = new HashMap<>();

    private Problem currentProblem = null;
    private boolean showingSolution = false;

    boolean isOutputAreaVisible = false;
    boolean isBtnSelected = false;

    private final String defaultTemplate =
            "public class Main {\n" +
                    "    public static void main(String[] args) {\n" +
                    "        // write your code here\n" +
                    "    }\n" +
                    "}\n";

    private String userCode = defaultTemplate;

    ///  java keywords highlighting
    private final String[] keywords = new String[]{
            "abstract","assert","boolean","break","byte","case","catch","char","class","const","continue","default",
            "do","double","else","enum","extends","final","finally","float","for","goto","if","implements","import",
            "instanceof","int","interface","long","native","new","package","private","protected","public","return",
            "short","static","strictfp","super","switch","synchronized","this","throw","throws","transient","try",
            "void","volatile","while","true","false","null"
    };

    private final Pattern patternKeywords = Pattern.compile("\\b("+ String.join("|", keywords) + ")\\b");


    @FXML public void initialize() {
        loadProblems();
        loadComboBox();
        setupListener();

        terminal.setVisible(isOutputAreaVisible);
        if(!isOutputAreaVisible){
            codeArea.setPrefHeight(2000);
        }
        /// richtext add the line numbers
        codeArea.setParagraphGraphicFactory(LineNumberFactory.get(codeArea));
        /// auto indent on ENTER
        codeArea.setOnKeyPressed(event -> {
            switch (event.getCode()){
                case ENTER -> autoIndent();
            }
        });

        codeArea.replaceText(defaultTemplate);

        codeArea.textProperty().addListener((obs, oldText, newText) -> {
            if(!showingSolution){
                userCode = newText;
            }
            highlightSyntax(newText);
        });
    }

    private void loadProblems(){
        problems.put("basic", new Problem[]{
                new Problem("Hello World!",
                        "Write a java program that prints 'Hello World!' to the console.",
                        "easy",
                        // Starter code for printing "Hello World!"
                        "public class Main {\n" +
                                "    public static void main(String[] args) {\n" +
                                "        // Your code here\n" +
                                "    }\n" +
                                "}",
                        "Hello World!"
                ),
                new Problem("Concatenate two words",
                        "Write a java program that concatenates the word 'Hello' and 'World!' to print 'Hello World!' to the console.",
                        "easy",
                        // Starter code demonstrating concatenation
                        "public class Main {\n" +
                                "    public static void main(String[] args) {\n" +
                                "        String word1 = \"Hello\";\n" +
                                "        String word2 = \" World!\";\n" +
                                "        // Concatenate word1 and word2 here\n" +
                                "        System.out.println(word1 + word2);\n" +
                                "    }\n" +
                                "}",
                        "Hello World!"
                )
        });
                problems.put("variables", new Problem[]{
                        new Problem("Variable Swap",
                                "Swap the values of two integer variables without using a third variable. Assume initial values are a=10 and b=5.",
                                "medium",
                                // Starter code for variable swap challenge
                                "public class Main {\n" +
                                        "    public static void main(String[] args) {\n" +
                                        "        int a = 10;\n" +
                                        "        int b = 5;\n" +
                                        "        // Swap the values of a and b here\n" +
                                        "        \n" +
                                        "        System.out.println(\"a: \" + a + \", b: \" + b);\n" +
                                        "    }\n" +
                                        "}",
                                "a: 5, b: 10"), // Expected output after swap: a=5, b=10

                        new Problem("Currency Converter",
                                "Convert 100 Philippine Peso (PHP) to US Dollar (USD). Use a conversion rate of 1 USD = 55 PHP.",
                                "easy",
                                // Starter code for currency conversion
                                "public class Main {\n" +
                                        "    public static void main(String[] args) {\n" +
                                        "        double php = 100.0;\n" +
                                        "        double rate = 55.0;\n" +
                                        "        // Calculate USD here\n" +
                                        "        double usd = php / rate;\n" +
                                        "        System.out.printf(\"USD: %.2f\", usd);\n" +
                                        "    }\n" +
                                        "}",
                                "USD: 1.82" // Expected output (100 / 55 ≈ 1.818)
                        ),
                });
                problems.put("controlFlow", new Problem[]{
                        new Problem("Even or Odd",
                                "Write a program that checks if the integer 'number' is even or odd.",
                                "easy",
                                // Starter code for Even or Odd check
                                "public class Main {\n" +
                                        "    public static void main(String[] args) {\n" +
                                        "        int number = 7;\n" +
                                        "        // Use an if/else statement to check if 'number' is even or odd\n" +
                                        "        if (number % 2 == 0) {\n" +
                                        "            System.out.println(\"Even\");\n" +
                                        "        } else {\n" +
                                        "            System.out.println(\"Odd\");\n" +
                                        "        }\n" +
                                        "    }\n" +
                                        "}",
                                "Odd"),

                        new Problem("Grade Checker",
                                "Given a score, output the corresponding grade (e.g., 90+ is A, 80-89 is B). Assume the score is 85.",
                                "medium",
                                // Starter code for Grade Checker
                                "public class Main {\n" +
                                        "    public static void main(String[] args) {\n" +
                                        "        int score = 85;\n" +
                                        "        String grade = \"F\";\n" +
                                        "        // Use if-else if structure to assign grade\n" +
                                        "        if (score >= 90) {\n" +
                                        "            grade = \"A\";\n" +
                                        "        } else if (score >= 80) {\n" +
                                        "            grade = \"B\";\n" +
                                        "        }\n" +
                                        "        System.out.println(\"Grade: \" + grade);\n" +
                                        "    }\n" +
                                        "}",
                                "Grade: B"),
                });
                problems.put("loops", new Problem[]{
                        new Problem("Factorial",
                                "Compute the factorial of the integer 'n' (n=5) using a loop.",
                                "medium",
                                // Starter code for Factorial calculation
                                "public class Main {\n" +
                                        "    public static void main(String[] args) {\n" +
                                        "        int n = 5;\n" +
                                        "        long factorial = 1;\n" +
                                        "        // Write a for or while loop here\n" +
                                        "        for (int i = 1; i <= n; i++) {\n" +
                                        "            factorial *= i;\n" +
                                        "        }\n" +
                                        "        System.out.println(\"Factorial: \" + factorial);\n" +
                                        "    }\n" +
                                        "}",
                                "Factorial: 120"), // 5! = 120

                        new Problem("Multiplication Table",
                                "Print the multiplication table for the number 3 (from 1 to 5).",
                                "easy",
                                // Starter code for multiplication table
                                "public class Main {\n" +
                                        "    public static void main(String[] args) {\n" +
                                        "        int num = 3;\n" +
                                        "        // Use a loop to print '3 x 1 = 3' ... '3 x 5 = 15'\n" +
                                        "        for (int i = 1; i <= 5; i++) {\n" +
                                        "            System.out.println(num + \" x \" + i + \" = \" + (num * i));\n" +
                                        "        }\n" +
                                        "    }\n" +
                                        "}",
                                "3 x 1 = 3\n3 x 2 = 6\n3 x 3 = 9\n3 x 4 = 12\n3 x 5 = 15"),
                });
                problems.put("arrays", new Problem[]{
                        new Problem("Find Max",
                                "Find the largest number inside the integer array {3, 9, 2, 8, 5}.",
                                "easy",
                                // Starter code for finding the maximum element in an array
                                "public class Main {\n" +
                                        "    public static void main(String[] args) {\n" +
                                        "        int[] numbers = {3, 9, 2, 8, 5};\n" +
                                        "        int max = numbers[0];\n" +
                                        "        // Loop through the array to find max\n" +
                                        "        for (int i = 1; i < numbers.length; i++) {\n" +
                                        "            if (numbers[i] > max) {\n" +
                                        "                max = numbers[i];\n" +
                                        "            }\n" +
                                        "        }\n" +
                                        "        System.out.println(\"Max: \" + max);\n" +
                                        "    }\n" +
                                        "}",
                                "Max: 9"),

                        new Problem("Reverse Array",
                                "Reverse the elements of the array {1, 2, 3, 4, 5} and print them.",
                                "medium",
                                """
                                        public class Main {
                                            public static void main(String[] args) {
                                                int[] original = {1, 2, 3, 4, 5};
                                                // Code to reverse array here
                                                
                                                // Print the reversed array elements separated by space
                                                for (int i = original.length - 1; i >= 0; i--) {
                                                    System.out.print(original[i] + " ");
                                                }
                                            }
                                        }""",
                                "5 4 3 2 1 "),
                });
                problems.put("oop", new Problem[]{
                        new Problem("Class Person",
                                "Create a Person class with name and age fields, then create an instance and print details.",
                                "easy",
                                """
                                        class Person {
                                            String name = "Alice";
                                            int age = 30;
                                        }
                                        public class Main {
                                            public static void main(String[] args) {
                                                Person p = new Person();
                                                System.out.println(p.name + " is " + p.age);
                                            }
                                        }""",
                                "Alice is 30"),

                        new Problem("Bank Account",
                                "Create a BankAccount class with deposit and withdraw methods. Initial balance is 1000. Deposit 200, withdraw 500.",
                                "medium",
                                """
                                        class BankAccount {
                                            private int balance = 1000;
                                            public void deposit(int amount) { balance += amount; }
                                            public void withdraw(int amount) { balance -= amount; }
                                            public int getBalance() { return balance; }
                                        }
                                        public class Main {
                                            public static void main(String[] args) {
                                                BankAccount account = new BankAccount();
                                                account.deposit(200);
                                                account.withdraw(500);
                                                System.out.println("Final Balance: " + account.getBalance());
                                            }
                                        }""",
                                "Final Balance: 700"),
                });

    }

    ///  combo box items
    private void loadComboBox() {
        basic.getItems().addAll(problems.get("basic"));
        variables.getItems().addAll(problems.get("variables"));
        controlFlow.getItems().addAll(problems.get("controlFlow"));
        loops.getItems().addAll(problems.get("loops"));
        arrays.getItems().addAll(problems.get("arrays"));
        oop.getItems().addAll(problems.get("oop"));

    }

    /// click listener handle
    private void setupListener(){
        basic.setOnAction(e -> showProblem(basic.getValue()));
        variables.setOnAction(e -> showProblem(variables.getValue()));
        controlFlow.setOnAction(e-> showProblem(controlFlow.getValue()));
        loops.setOnAction(e -> showProblem(loops.getValue()));
        arrays.setOnAction(e -> showProblem(arrays.getValue()));
        oop.setOnAction(e -> showProblem(oop.getValue()));
    }

    ///  update
    private void showProblem(Problem p){
        if(p == null) {
            return;
        }

        /// only reset code if user selects a new problem
        if (currentProblem != p && !showingSolution){
            userCode = defaultTemplate;
            codeArea.replaceText(userCode);
        }
        currentProblem = p;

        problemTitle.setText(p.getTitle());
        problemStatement.setText(p.getStatement());
        problemDifficulty.setText(p.getDifficulty());


        switch (p.getDifficulty()){
            case "easy":
                problemDifficulty.setStyle("-fx-text-fill: #05a000;");
                break;
            case "medium":
                problemDifficulty.setStyle("-fx-text-fill: #d9a300;");
                break;
            case "hard":
                problemDifficulty.setStyle("-fx-text-fill: #d10000;");
                break;
        }

        /// if currently showing solution, immediately update the textArea
        if(showingSolution){
            codeArea.replaceText(p.getSolutionCode());
            codeArea.setEditable(false);
        }
    }
    private void clearCenterDisplay() {
        problemTitle.setText("Select a problem...");
        problemStatement.setText("");
        problemDifficulty.setText("");
        problemDifficulty.setStyle("-fx-text-fill: black;");
        // Clear the other combo boxes so events fire properly
        basic.getSelectionModel().clearSelection();
        variables.getSelectionModel().clearSelection();
        controlFlow.getSelectionModel().clearSelection();
        loops.getSelectionModel().clearSelection();
        arrays.getSelectionModel().clearSelection();
        oop.getSelectionModel().clearSelection();
    }
    @FXML private void showEditor(ActionEvent event){
        showingSolution = false;
        codeArea.setEditable(true);
        codeArea.setStyle("-fx-control-inner-background: white;");

        /// switching to code editor
        codeArea.replaceText(userCode);
    }

    @FXML private void showSolution(ActionEvent event) {
        if(currentProblem == null) {
            return;
        }
        showingSolution = true;
        codeArea.setEditable(false);
        codeArea.setStyle("-fx-control-inner-background: #e8e8e8;");
        codeArea.replaceText(currentProblem.getSolutionCode());
    }

    public void resetEditor(ActionEvent event) {
        userCode = defaultTemplate;
        codeArea.replaceText(userCode);
        outputArea.setText("");
        codeArea.setEditable(true);
    }

    public void checkAnswer(ActionEvent event) {
        if(currentProblem == null) {
            outputArea.setText("Please select a problem first");
            return;
        }
        String result = CodeRunner.runJavaCode(codeArea.getText());
        outputArea.setText(result);

        ///  compare the output of user's code to the solutions output
        String cleanedUserOutput = result.trim();
        String expectedOutput = currentProblem.getSolutionOutput().trim();

        if(cleanedUserOutput.contains(expectedOutput)){
            outputArea.appendText("\n\n Correct output");
        } else {
            outputArea.appendText("\n\n Incorrect output.\nexpected Output: " + expectedOutput);
        }
    }

    public void runCode(ActionEvent event) {
        if(codeArea.getText().trim().isEmpty()){
            outputArea.setText("Please write a code first.");
            return;
        }
        String result = CodeRunner.runJavaCode(codeArea.getText());
        outputArea.setText(result);
        codeArea.setPrefHeight(300);
        isOutputAreaVisible = true;
        terminal.setVisible(isOutputAreaVisible);
    }

    private void autoIndent() {
        int caret = codeArea.getCaretPosition();
        int currentParagraph = codeArea.getCurrentParagraph();
        String prevLine = codeArea.getParagraph(currentParagraph - 1).getText();

        String indent = prevLine.substring(0, prevLine.indexOf(prevLine.stripLeading()));

        codeArea.insertText(caret, indent);
    }


    // Syntax highlighting for Java keywords
    private void highlightSyntax(String text) {
        codeArea.setStyleSpans(0, SyntaxHighlighter.computeHighlighting(text));
    }

    public void closebtn(ActionEvent event) {
        terminal.setVisible(!isOutputAreaVisible);
        codeArea.setPrefHeight(1500);
    }
}
