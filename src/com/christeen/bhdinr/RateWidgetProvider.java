package com.christeen.bhdinr;
import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.widget.RemoteViews;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

public class RateWidgetProvider extends AppWidgetProvider {
    public static final String ACTION_REFRESH = "com.christeen.bhdinr.REFRESH";

    @Override public void onUpdate(Context ctx, AppWidgetManager mgr, int[] ids) {
        for (int id : ids) updateWidget(ctx, mgr, id);
        final PendingResult pending = goAsync();
        refreshAsync(ctx, ids, pending);
    }
    @Override public void onEnabled(Context ctx) { updateAll(ctx); }
    @Override public void onDeleted(Context ctx, int[] ids) {
        for (int id : ids) {
            try { RateStore.deleteWidgetPair(ctx, id); } catch (Exception ignored) {}
        }
    }
    @Override public void onReceive(Context ctx, Intent intent) {
        try {
            if (ACTION_REFRESH.equals(intent.getAction())) {
                int id = intent.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID,
                    AppWidgetManager.INVALID_APPWIDGET_ID);
                AppWidgetManager mgr = AppWidgetManager.getInstance(ctx);
                int[] ids;
                if (id != AppWidgetManager.INVALID_APPWIDGET_ID) {
                    ids = new int[]{id};
                    updateWidget(ctx, mgr, id);
                } else {
                    ids = mgr.getAppWidgetIds(new ComponentName(ctx, RateWidgetProvider.class));
                    for (int wid : ids) updateWidget(ctx, mgr, wid);
                }
                final PendingResult pending = goAsync();
                refreshAsync(ctx, ids, pending);
                return;
            }
        } catch (Exception ignored) {}
        super.onReceive(ctx, intent);
    }
    public static void updateAll(Context ctx) {
        try {
            AppWidgetManager mgr = AppWidgetManager.getInstance(ctx);
            int[] ids = mgr.getAppWidgetIds(new ComponentName(ctx, RateWidgetProvider.class));
            for (int id : ids) updateWidget(ctx, mgr, id);
        } catch (Exception ignored) {}
    }
    public static void refreshAsync(Context ctx) {
        try {
            AppWidgetManager mgr = AppWidgetManager.getInstance(ctx);
            refreshAsync(ctx, mgr.getAppWidgetIds(
                new ComponentName(ctx, RateWidgetProvider.class)), null);
        } catch (Exception ignored) {}
    }
    public static void refreshAsync(Context ctx, int[] ids) {
        refreshAsync(ctx, ids, null);
    }
    public static void refreshAsync(final Context ctx, final int[] ids,
                                    final PendingResult pending) {
        final Context app = ctx.getApplicationContext();
        new Thread(new Runnable() { public void run() {
            try {
                Set<String> bases = new HashSet<String>();
                try { bases.add(RateStore.fromCode(app)); } catch (Exception ignored) {}
                if (ids != null) {
                    for (int id : ids) {
                        try { bases.add(RateStore.widgetFromCode(app, id)); }
                        catch (Exception ignored) {}
                    }
                }
                for (String base : bases) {
                    if (base == null || base.length() == 0) continue;
                    try { RateStore.saveRates(app, base, RateStore.fetchRates(base)); }
                    catch (Exception ignored) {}
                }
                updateAll(app);
            } catch (Exception ignored) {
            } finally {
                if (pending != null) {
                    try { pending.finish(); } catch (Exception ignored) {}
                }
            }
        }}).start();
    }
    public static void updateWidget(Context ctx, AppWidgetManager mgr, int id) {
        RemoteViews views = new RemoteViews(ctx.getPackageName(), R.layout.widget_rate);
        try {
            boolean chosen = RateStore.hasWidgetPair(ctx, id) || RateStore.hasChosenPair(ctx);
            if (!chosen) {
                views.setTextViewText(R.id.widget_pair, "CURRENCY WIDGET");
                views.setTextViewText(R.id.widget_one, "CHOOSE COUNTRIES");
                views.setTextViewText(R.id.widget_rate, "-");
                views.setTextViewText(R.id.widget_to, "");
                views.setTextViewText(R.id.widget_hundred, "TAP TO CHOOSE COUNTRIES");
                views.setTextViewText(R.id.widget_updated, "UPDATES EVERY HOUR");
                Intent config = new Intent(ctx, WidgetConfigActivity.class);
                config.putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id);
                config.putExtra("edit_existing", true);
                config.setData(Uri.parse("currencywidget://config/" + id));
                config.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                PendingIntent pi = PendingIntent.getActivity(ctx, 100000 + id, config,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
                views.setOnClickPendingIntent(R.id.widget_root, pi);
            } else {
                String from = RateStore.widgetFromCode(ctx, id);
                String to = RateStore.widgetToCode(ctx, id);
                double rate = RateStore.pairRate(ctx, from, to);
                views.setTextViewText(R.id.widget_pair, from + " to " + to);
                views.setTextViewText(R.id.widget_one,
                    ("1 " + Currencies.byCode(from).name).toUpperCase(Locale.ENGLISH));
                views.setTextViewText(R.id.widget_rate, RateStore.rateText(rate));
                views.setTextViewText(R.id.widget_to, to);
                views.setTextViewText(R.id.widget_hundred, rate > 0
                    ? "100 " + from + " = " + RateStore.money(rate * 100, 0) + " " + to
                    : "OPEN APP TO LOAD RATE");
                views.setTextViewText(R.id.widget_updated,
                    (RateStore.updatedTextFor(ctx, from) + ". Tap to refresh")
                        .toUpperCase(Locale.ENGLISH));
                Intent intent = new Intent(ctx, RateWidgetProvider.class);
                intent.setAction(ACTION_REFRESH);
                intent.putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id);
                intent.setData(Uri.parse("currencywidget://refresh/" + id));
                PendingIntent pi = PendingIntent.getBroadcast(ctx, id, intent,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
                views.setOnClickPendingIntent(R.id.widget_root, pi);
            }
        } catch (Exception ignored) {
            try {
                views.setTextViewText(R.id.widget_hundred, "TAP TO OPEN");
                Intent open = new Intent(ctx, MainActivity.class);
                open.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                PendingIntent pi = PendingIntent.getActivity(ctx, 200000 + id, open,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
                views.setOnClickPendingIntent(R.id.widget_root, pi);
            } catch (Exception ignoredAgain) {}
        }
        try { mgr.updateAppWidget(id, views); } catch (Exception ignored) {}
    }
}
