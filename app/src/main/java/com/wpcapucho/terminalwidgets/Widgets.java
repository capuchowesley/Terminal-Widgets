package com.wpcapucho.terminalwidgets;

import android.Manifest;
import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.location.Location;
import android.location.LocationManager;
import android.net.Uri;
import android.os.BatteryManager;
import android.provider.CalendarContract;
import android.widget.RemoteViews;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/** Lógica compartilhada dos 4 widgets, no estilo terminal. */
final class Widgets {
    static final String PREFS = "terminal_widgets";
    static final String KEY_THEME = "theme";

    private Widgets() {}

    static String design(Context ctx, String widget) {
        return ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .getString("design_" + widget, "prompt");
    }

    static Themes.Theme theme(Context ctx) {
        SharedPreferences p = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        return Themes.byName(p.getString(KEY_THEME, "matrix"));
    }

    static void refreshAll(Context ctx) {
        AppWidgetManager mgr = AppWidgetManager.getInstance(ctx);
        Class<?>[] providers = {ClockWidget.class, BatteryWidget.class, WeatherWidget.class, AgendaWidget.class};
        for (Class<?> c : providers) {
            int[] ids = mgr.getAppWidgetIds(new ComponentName(ctx, c));
            if (ids.length == 0) continue;
            Intent i = new Intent(ctx, c);
            i.setAction(AppWidgetManager.ACTION_APPWIDGET_UPDATE);
            i.putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids);
            ctx.sendBroadcast(i);
        }
    }

    private static RemoteViews base(Context ctx, String title) {
        return base(ctx, title, false);
    }

    private static RemoteViews base(Context ctx, String title, boolean list) {
        Themes.Theme t = theme(ctx);
        String d = design(ctx, title);
        int layout = "compacto".equals(d) ? R.layout.widget_compact
                : "classico".equals(d) ? R.layout.widget
                : list ? R.layout.widget_prompt_list : R.layout.widget_prompt_big;
        RemoteViews v = new RemoteViews(ctx.getPackageName(), layout);
        v.setInt(R.id.root, "setBackgroundColor", t.bg);
        v.setTextViewText(R.id.title, "prompt".equals(d)
                ? "user@phone:~$ " + title : "$ " + title);
        v.setTextColor(R.id.title, t.accent);
        v.setTextColor(R.id.body, t.fg);
        v.setTextColor(R.id.footer, "prompt".equals(d) && !list ? t.fg : t.dim);
        if ("prompt".equals(d)) v.setTextColor(R.id.extra, t.dim);
        Intent open = new Intent(ctx, MainActivity.class);
        PendingIntent pi = PendingIntent.getActivity(ctx, title.hashCode(), open,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        v.setOnClickPendingIntent(R.id.root, pi);
        return v;
    }

    private static void extra(Context ctx, String title, RemoteViews v, String text) {
        if ("prompt".equals(design(ctx, title))) v.setTextViewText(R.id.extra, text);
    }

    private static void push(Context ctx, AppWidgetManager mgr, int[] ids, RemoteViews v) {
        for (int id : ids) mgr.updateAppWidget(id, v);
    }

    static void updateClock(Context ctx, AppWidgetManager mgr, int[] ids) {
        // TextClock se atualiza sozinho a cada minuto; aqui só tema e data.
        Themes.Theme t = theme(ctx);
        String d = design(ctx, "clock");
        int layout = "compacto".equals(d) ? R.layout.widget_clock_compact
                : "classico".equals(d) ? R.layout.widget_clock : R.layout.widget_clock_prompt;
        RemoteViews v = new RemoteViews(ctx.getPackageName(), layout);
        v.setInt(R.id.root, "setBackgroundColor", t.bg);
        v.setTextViewText(R.id.title, "prompt".equals(d) ? "user@phone:~$ date" : "$ date");
        v.setTextColor(R.id.title, t.accent);
        v.setTextColor(R.id.clock, t.fg);
        v.setTextColor(R.id.footer, t.dim);
        v.setTextViewText(R.id.footer, new SimpleDateFormat("EEEE, dd 'de' MMMM",
                new Locale("pt", "BR")).format(new Date()));
        if ("prompt".equals(d)) {
            v.setTextColor(R.id.footer, t.fg);
            v.setTextColor(R.id.extra, t.dim);
            v.setTextViewText(R.id.extra, new SimpleDateFormat("dd/MM/yyyy · 'semana' w",
                    new Locale("pt", "BR")).format(new Date()));
        }
        Intent open = new Intent(ctx, MainActivity.class);
        v.setOnClickPendingIntent(R.id.root, PendingIntent.getActivity(ctx, 7, open,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE));
        push(ctx, mgr, ids, v);
    }

    static void updateBattery(Context ctx, AppWidgetManager mgr, int[] ids) {
        Intent sticky = ctx.registerReceiver(null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
        int level = -1, status = BatteryManager.BATTERY_STATUS_UNKNOWN;
        if (sticky != null) {
            int raw = sticky.getIntExtra(BatteryManager.EXTRA_LEVEL, -1);
            int scale = sticky.getIntExtra(BatteryManager.EXTRA_SCALE, 100);
            if (raw >= 0 && scale > 0) level = Math.round(raw * 100f / scale);
            status = sticky.getIntExtra(BatteryManager.EXTRA_STATUS, status);
        }
        String state = status == BatteryManager.BATTERY_STATUS_CHARGING ? "carregando"
                : status == BatteryManager.BATTERY_STATUS_FULL ? "cheia" : "descarregando";
        int filled = level < 0 ? 0 : Math.round(level / 10f);
        StringBuilder bar = new StringBuilder("[");
        for (int i = 0; i < 10; i++) bar.append(i < filled ? '#' : '-');
        bar.append(']');
        RemoteViews v = base(ctx, "battery");
        v.setTextViewText(R.id.body, level < 0 ? "--%" : level + "%");
        v.setTextViewText(R.id.footer, "bateria · " + state);
        extra(ctx, "battery", v, bar.toString());
        push(ctx, mgr, ids, v);
    }

    static void updateAgenda(Context ctx, AppWidgetManager mgr, int[] ids) {
        RemoteViews v = base(ctx, "agenda", true);
        if (ctx.checkSelfPermission(Manifest.permission.READ_CALENDAR)
                != PackageManager.PERMISSION_GRANTED) {
            v.setTextViewText(R.id.body, "sem permissão");
            v.setTextViewText(R.id.footer, "toque para liberar o calendário");
            push(ctx, mgr, ids, v);
            return;
        }
        long now = System.currentTimeMillis();
        Uri uri = CalendarContract.Instances.CONTENT_URI.buildUpon()
                .appendPath(String.valueOf(now))
                .appendPath(String.valueOf(now + 7L * 24 * 3600 * 1000)).build();
        String[] cols = {CalendarContract.Instances.TITLE, CalendarContract.Instances.BEGIN,
                CalendarContract.Instances.ALL_DAY};
        StringBuilder lines = new StringBuilder();
        try (Cursor c = ctx.getContentResolver().query(uri, cols, null, null,
                CalendarContract.Instances.BEGIN + " ASC")) {
            int n = 0;
            while (c != null && c.moveToNext() && n < 4) {
                String title = c.getString(0);
                long begin = c.getLong(1);
                boolean allDay = c.getInt(2) == 1;
                if (lines.length() > 0) lines.append("\n");
                lines.append(dayLabel(begin)).append("  ")
                        .append(allDay ? "dia todo" : new SimpleDateFormat("HH:mm", new Locale("pt", "BR")).format(new Date(begin)))
                        .append("  ").append(title == null || title.isEmpty() ? "(sem título)" : title);
                n++;
            }
        } catch (Exception ignored) {
            lines = new StringBuilder("não deu para ler a agenda");
        }
        v.setTextViewText(R.id.body, lines.length() == 0 ? "nada nos próximos 7 dias" : lines.toString());
        v.setTextViewText(R.id.footer, lines.length() == 0 ? "agenda livre" : "");
        push(ctx, mgr, ids, v);
    }

    private static String dayLabel(long when) {
        java.util.Calendar a = java.util.Calendar.getInstance();
        java.util.Calendar b = java.util.Calendar.getInstance();
        b.setTimeInMillis(when);
        int da = a.get(java.util.Calendar.DAY_OF_YEAR), db = b.get(java.util.Calendar.DAY_OF_YEAR);
        if (a.get(java.util.Calendar.YEAR) == b.get(java.util.Calendar.YEAR) && db == da) return "hoje";
        if (a.get(java.util.Calendar.YEAR) == b.get(java.util.Calendar.YEAR) && db == da + 1) return "amanhã";
        return new SimpleDateFormat("EEE dd", new Locale("pt", "BR")).format(new Date(when)).replace(".", "");
    }

    static void updateWeather(final Context ctx, final AppWidgetManager mgr, final int[] ids) {
        // Rede fora da thread principal; mostra o último valor salvo enquanto busca.
        SharedPreferences p = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        RemoteViews cached = base(ctx, "weather");
        cached.setTextViewText(R.id.body, p.getString("weather_body", "buscando…"));
        cached.setTextViewText(R.id.footer, p.getString("weather_footer", "clima"));
        extra(ctx, "weather", cached, p.getString("weather_extra", ""));
        push(ctx, mgr, ids, cached);

        new Thread(() -> {
            String body, footer, extraText = "";
            try {
                Location loc = lastLocation(ctx);
                if (loc == null) {
                    body = "sem localização";
                    footer = "toque para liberar a localização";
                } else {
                    String url = "https://api.open-meteo.com/v1/forecast?latitude=" + loc.getLatitude()
                            + "&longitude=" + loc.getLongitude()
                            + "&current=temperature_2m,relative_humidity_2m,apparent_temperature,weather_code,wind_speed_10m"
                            + "&daily=temperature_2m_max,temperature_2m_min,precipitation_probability_max"
                            + "&timezone=auto&forecast_days=1";
                    JSONObject root = new JSONObject(fetch(url));
                    JSONObject cur = root.getJSONObject("current");
                    JSONObject daily = root.optJSONObject("daily");
                    double temp = cur.getDouble("temperature_2m");
                    int code = cur.getInt("weather_code");
                    body = Math.round(temp) + "°C";
                    footer = describe(code);
                    StringBuilder ex = new StringBuilder();
                    ex.append("sens. ").append(Math.round(cur.optDouble("apparent_temperature", temp))).append("°")
                      .append(" · umid. ").append(cur.optInt("relative_humidity_2m")).append("%")
                      .append(" · vento ").append(Math.round(cur.optDouble("wind_speed_10m"))).append(" km/h");
                    if (daily != null && daily.optJSONArray("temperature_2m_min") != null) {
                        ex.append("\nmín ").append(Math.round(daily.getJSONArray("temperature_2m_min").optDouble(0))).append("°")
                          .append(" · máx ").append(Math.round(daily.getJSONArray("temperature_2m_max").optDouble(0))).append("°");
                        if (daily.optJSONArray("precipitation_probability_max") != null
                                && !daily.getJSONArray("precipitation_probability_max").isNull(0))
                            ex.append(" · chuva ").append(daily.getJSONArray("precipitation_probability_max").optInt(0)).append("%");
                    }
                    ex.append(" · ").append(new SimpleDateFormat("HH:mm", new Locale("pt", "BR")).format(new Date()));
                    extraText = ex.toString();
                }
            } catch (Exception e) {
                body = "sem conexão";
                footer = "toque para tentar de novo";
            }
            ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
                    .putString("weather_body", body).putString("weather_footer", footer)
                    .putString("weather_extra", extraText).apply();
            RemoteViews v = base(ctx, "weather");
            v.setTextViewText(R.id.body, body);
            v.setTextViewText(R.id.footer, footer);
            extra(ctx, "weather", v, extraText);
            push(ctx, mgr, ids, v);
        }).start();
    }

    private static Location lastLocation(Context ctx) {
        if (ctx.checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) return null;
        LocationManager lm = (LocationManager) ctx.getSystemService(Context.LOCATION_SERVICE);
        if (lm == null) return null;
        Location best = null;
        for (String provider : lm.getProviders(true)) {
            try {
                Location l = lm.getLastKnownLocation(provider);
                if (l != null && (best == null || l.getTime() > best.getTime())) best = l;
            } catch (Exception ignored) {}
        }
        return best;
    }

    private static String fetch(String url) throws Exception {
        HttpURLConnection conn = (HttpURLConnection) new URL(url).openConnection();
        conn.setConnectTimeout(8000);
        conn.setReadTimeout(8000);
        StringBuilder sb = new StringBuilder();
        try (BufferedReader r = new BufferedReader(new InputStreamReader(conn.getInputStream()))) {
            String line;
            while ((line = r.readLine()) != null) sb.append(line);
        } finally {
            conn.disconnect();
        }
        return sb.toString();
    }

    private static String describe(int code) {
        if (code == 0) return "céu limpo";
        if (code <= 2) return "parcialmente nublado";
        if (code == 3) return "nublado";
        if (code == 45 || code == 48) return "neblina";
        if (code >= 51 && code <= 57) return "garoa";
        if (code >= 61 && code <= 67) return "chuva";
        if (code >= 71 && code <= 77) return "neve";
        if (code >= 80 && code <= 82) return "pancadas de chuva";
        if (code >= 95) return "tempestade";
        return "clima";
    }

    abstract static class Base extends AppWidgetProvider {
        abstract void update(Context ctx, AppWidgetManager mgr, int[] ids);
        @Override public void onUpdate(Context ctx, AppWidgetManager mgr, int[] ids) {
            update(ctx, mgr, ids);
        }
    }
}
