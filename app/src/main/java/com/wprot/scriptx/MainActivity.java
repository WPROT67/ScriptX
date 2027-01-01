package com.wprot.scriptx;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;

public class MainActivity extends Activity {
    private final int bg = Color.rgb(13, 15, 25);
    private final int panel = Color.rgb(25, 28, 43);
    private final int accent = Color.rgb(145, 92, 255);
    private Spinner languageSpinner;
    private EditText fileName;
    private EditText editor;
    private TextView status;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        showEditor();
    }

    private GradientDrawable rounded(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(radius);
        return d;
    }

    private TextView text(String value, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return t;
    }

    private Button button(String label) {
        Button b = new Button(this);
        b.setText(label);
        b.setTextColor(Color.WHITE);
        b.setAllCaps(false);
        b.setBackground(rounded(accent, 24));
        return b;
    }

    private void showEditor() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(18, 22, 18, 14);
        root.setBackgroundColor(bg);

        TextView title = text("ScriptX", 28, Color.WHITE, true);
        root.addView(title);
        TextView subtitle = text("Mobile code workspace", 13, Color.LTGRAY, false);
        root.addView(subtitle);

        TextView languageLabel = text("Язык программирования", 14, Color.WHITE, true);
        LinearLayout.LayoutParams labelParams = new LinearLayout.LayoutParams(-1, -2);
        labelParams.topMargin = 20;
        root.addView(languageLabel, labelParams);

        languageSpinner = new Spinner(this);
        String[] languages = {"Python", "JavaScript", "HTML", "CSS", "Java", "C++", "Lua / Luau"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, languages);
        languageSpinner.setAdapter(adapter);
        root.addView(languageSpinner);

        fileName = new EditText(this);
        fileName.setSingleLine(true);
        fileName.setText("main.py");
        fileName.setTextColor(Color.WHITE);
        fileName.setHintTextColor(Color.GRAY);
        fileName.setHint("Имя файла");
        fileName.setPadding(14, 8, 14, 8);
        fileName.setBackground(rounded(panel, 18));
        LinearLayout.LayoutParams nameParams = new LinearLayout.LayoutParams(-1, -2);
        nameParams.topMargin = 12;
        root.addView(fileName, nameParams);

        editor = new EditText(this);
        editor.setGravity(Gravity.TOP | Gravity.START);
        editor.setTextColor(Color.rgb(225, 230, 245));
        editor.setHintTextColor(Color.GRAY);
        editor.setHint("Пиши свой код здесь...");
        editor.setTextSize(14);
        editor.setTypeface(Typeface.MONOSPACE);
        editor.setPadding(14, 14, 14, 14);
        editor.setBackground(rounded(panel, 18));
        editor.setMinLines(12);
        editor.setSingleLine(false);
        editor.setVerticalScrollBarEnabled(true);
        LinearLayout.LayoutParams editorParams = new LinearLayout.LayoutParams(-1, 0, 1);
        editorParams.topMargin = 12;
        editorParams.bottomMargin = 12;
        root.addView(editor, editorParams);

        LinearLayout actions = new LinearLayout(this);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        Button save = button("Сохранить");
        Button open = button("Мои файлы");
        LinearLayout.LayoutParams actionParams = new LinearLayout.LayoutParams(0, -2, 1);
        actionParams.rightMargin = 6;
        actions.addView(save, actionParams);
        LinearLayout.LayoutParams secondParams = new LinearLayout.LayoutParams(0, -2, 1);
        secondParams.leftMargin = 6;
        actions.addView(open, secondParams);
        root.addView(actions);

        Button run = button("Проверить / Запустить");
        LinearLayout.LayoutParams runParams = new LinearLayout.LayoutParams(-1, -2);
        runParams.topMargin = 8;
        root.addView(run, runParams);

        status = text("Готово • Файлы хранятся на устройстве", 12, Color.LTGRAY, false);
        LinearLayout.LayoutParams statusParams = new LinearLayout.LayoutParams(-1, -2);
        statusParams.topMargin = 10;
        root.addView(status, statusParams);

        languageSpinner.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(android.widget.AdapterView<?> parent, View view, int position, long id) {
                String[] extensions = {".py", ".js", ".html", ".css", ".java", ".cpp", ".lua"};
                fileName.setText("main" + extensions[position]);
            }
            @Override public void onNothingSelected(android.widget.AdapterView<?> parent) {}
        });

        save.setOnClickListener(v -> saveFile());
        open.setOnClickListener(v -> showFiles());
        run.setOnClickListener(v -> showRunInfo());

        setContentView(root);
    }

    private void saveFile() {
        String name = fileName.getText().toString().trim();
        if (name.isEmpty() || name.contains("/") || name.contains("\\\\")) {
            Toast.makeText(this, "Укажи корректное имя файла", Toast.LENGTH_SHORT).show();
            return;
        }
        try (FileOutputStream out = openFileOutput(name, MODE_PRIVATE)) {
            out.write(editor.getText().toString().getBytes(StandardCharsets.UTF_8));
            status.setText("Сохранено: " + name);
            Toast.makeText(this, "Файл сохранён", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Toast.makeText(this, "Не удалось сохранить файл", Toast.LENGTH_SHORT).show();
        }
    }

    private void showFiles() {
        File dir = getFilesDir();
        File[] files = dir.listFiles();
        ArrayList<String> names = new ArrayList<>();
        if (files != null) {
            for (File f : files) if (f.isFile()) names.add(f.getName());
        }
        if (names.isEmpty()) {
            new AlertDialog.Builder(this).setTitle("Мои файлы")
                    .setMessage("Пока нет сохранённых файлов.")
                    .setPositiveButton("ОК", null).show();
            return;
        }
        String[] items = names.toArray(new String[0]);
        new AlertDialog.Builder(this).setTitle("Открыть файл")
                .setItems(items, (dialog, which) -> loadFile(items[which])).show();
    }

    private void loadFile(String name) {
        try (FileInputStream in = openFileInput(name)) {
            byte[] data = new byte[in.available()];
            int count = in.read(data);
            editor.setText(new String(data, 0, Math.max(0, count), StandardCharsets.UTF_8));
            fileName.setText(name);
            status.setText("Открыт: " + name);
        } catch (Exception e) {
            Toast.makeText(this, "Не удалось открыть файл", Toast.LENGTH_SHORT).show();
        }
    }

    private void showRunInfo() {
        String language = String.valueOf(languageSpinner.getSelectedItem());
        String message = language.equals("HTML")
                ? "HTML-просмотр добавим следующим этапом. Сейчас код можно писать и сохранять."
                : "Редактор поддерживает запись и сохранение " + language
                + ". Для запуска понадобится отдельная среда выполнения. Она будет добавляться отдельно.";
        new AlertDialog.Builder(this).setTitle("ScriptX")
                .setMessage(message).setPositiveButton("Понятно", null).show();
    }
}
