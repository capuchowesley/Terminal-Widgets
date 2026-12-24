package com.wpcapucho.terminalwidgets;

import android.Manifest;
import android.app.Activity;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/** Tela simples: escolher o tema e liberar permissões dos widgets. */
public class MainActivity extends Activity {
    private LinearLayout root;

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ScrollView scroll = new ScrollView(this);
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        int pad = dp(20);
        root.setPadding(pad, pad, pad, pad);
        scroll.addView(root);
        setContentView(scroll);
        render();
    }

    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }

    private TextView text(String s, int color, float size) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextColor(color);
        t.setTextSize(size);
        t.setTypeface(Typeface.MONOSPACE);
        t.setPadding(0, dp(6), 0, dp(6));
        return t;
    }

    private void render() {
        root.removeAllViews();
        Themes.Theme theme = Widgets.theme(this);
        root.setBackgroundColor(theme.bg);

        root.addView(text("$ terminal-widgets", theme.accent, 22));
        root.addView(text("Widgets: relógio, bateria, clima e agenda.\n"
                + "Adicione pela tela inicial: segure um espaço vazio → Widgets → Terminal Widgets.",
                theme.fg, 15));
        root.addView(text("tema atual: " + theme.name, theme.dim, 15));

        Button perms = new Button(this);
        perms.setText("Liberar calendário e localização");
        perms.setTypeface(Typeface.MONOSPACE);
        perms.setOnClickListener(v -> requestPermissions(new String[]{
                Manifest.permission.READ_CALENDAR,
                Manifest.permission.ACCESS_COARSE_LOCATION}, 1));
        root.addView(perms, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        root.addView(text("$ design", theme.accent, 18));
        root.addView(text("3 designs para cada widget: prompt (user@phone:~$), clássico e compacto.",
                theme.dim, 13));
        String[][] widgetNames = {{"clock", "relógio"}, {"battery", "bateria"},
                {"weather", "clima"}, {"agenda", "agenda"}};
        String[] designs = {"prompt", "classico", "compacto"};
        for (String[] w : widgetNames) {
            root.addView(text(w[1] + ":", theme.fg, 15));
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            for (String d : designs) {
                Button b = new Button(this);
                boolean active = d.equals(Widgets.design(this, w[0]));
                b.setText((active ? "● " : "○ ") + d.replace("classico", "clássico"));
                b.setTypeface(Typeface.MONOSPACE);
                b.setTextColor(theme.fg);
                b.setBackgroundColor(theme.surface);
                b.setOnClickListener(v -> {
                    getSharedPreferences(Widgets.PREFS, MODE_PRIVATE).edit()
                            .putString("design_" + w[0], d).apply();
                    Widgets.refreshAll(this);
                    render();
                });
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                        0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
                lp.rightMargin = dp(6);
                row.addView(b, lp);
            }
            root.addView(row);
        }

        root.addView(text("$ theme", theme.accent, 18));
        for (Themes.Theme t : Themes.ALL) {
            Button b = new Button(this);
            b.setText((t.name.equals(theme.name) ? "● " : "○ ") + t.name);
            b.setTypeface(Typeface.MONOSPACE);
            b.setTextColor(t.fg);
            b.setBackgroundColor(t.surface);
            b.setOnClickListener(v -> {
                getSharedPreferences(Widgets.PREFS, MODE_PRIVATE).edit()
                        .putString(Widgets.KEY_THEME, t.name).apply();
                Widgets.refreshAll(this);
                render();
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.topMargin = dp(6);
            root.addView(b, lp);
        }
    }

    @Override public void onRequestPermissionsResult(int code, String[] perms, int[] results) {
        super.onRequestPermissionsResult(code, perms, results);
        Widgets.refreshAll(this);
    }
}
