import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Main {

    public static void main(String[] args) throws Exception {

        // Путь к исходному файлу
        Path inputFile = Paths.get("Test.java");

        if (!Files.exists(inputFile)) {
            System.out.println("Исходный файл не найден");
            return;
        }

        // Читаем весь код
        String sourceCode = Files.readString(inputFile);

        // Удаляем комментарии
        sourceCode = removeComments(sourceCode);

        // Упрощаем форматирование
        sourceCode = compressCode(sourceCode);

        // Обфускация имени класса
        String originalClass = getClassName(sourceCode);
        String obfuscatedClass = "A" + new Random().nextInt(1000);
        sourceCode = sourceCode.replaceAll("\\b" + originalClass + "\\b", obfuscatedClass);

        // Обфускация переменных
        sourceCode = renameVariables(sourceCode);

        // Запись результата
        Path outputFile = inputFile.resolveSibling(obfuscatedClass + ".java");
        Files.writeString(outputFile, sourceCode);

        System.out.println("Обфускация завершена");
        System.out.println("Создан файл: " + outputFile.getFileName());
    }

    // Удаление комментариев
    private static String removeComments(String code) {
        code = code.replaceAll("/\\*(.|\\R)*?\\*/", "");
        code = code.replaceAll("//.*", "");
        return code;
    }

    // Минификация кода
    private static String compressCode(String code) {
        code = code.replaceAll("\\s+", " ");
        code = code.replaceAll("\\s*([{}();=,+\\-*/<>])\\s*", "$1");
        return code.trim();
    }

    // Поиск имени класса
    private static String getClassName(String code) {
        Matcher matcher = Pattern.compile("class\\s+(\\w+)").matcher(code);
        if (!matcher.find()) {
            throw new RuntimeException("Имя класса не найдено");
        }
        return matcher.group(1);
    }

    // Переименование переменных
    private static String renameVariables(String code) {
        Matcher matcher = Pattern.compile(
                "(int|double|float|long|String|boolean|char)\\s+(\\w+)"
        ).matcher(code);

        Map<String, String> map = new HashMap<>();
        int index = 0;

        while (matcher.find()) {
            String var = matcher.group(2);
            if (!map.containsKey(var)) {
                map.put(var, "v" + index++);
            }
        }

        for (Map.Entry<String, String> entry : map.entrySet()) {
            code = code.replaceAll("\\b" + entry.getKey() + "\\b", entry.getValue());
        }

        return code;
    }
}
