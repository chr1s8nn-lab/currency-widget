package com.christeen.bhdinr;
import android.content.Context;
import android.content.SharedPreferences;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;

public class RateStore {
    private static final String PREFS = "bhd_inr_rate";
    public static final String[] POPULAR = {"INR","USD","EUR","GBP","AED","SAR","QAR","KWD","OMR","PKR","BDT","PHP"};

    public static JSONObject parseRates(String json) throws Exception {
        return new JSONObject(json).getJSONObject("rates");
    }
    public static double rateFrom(JSONObject rates, String code) {
        try { return rates.getDouble(code); } catch (Exception e) { return 0; }
    }
    public static JSONObject fetchRates(String base) throws Exception {
        HttpURLConnection c = (HttpURLConnection) new URL("https://open.er-api.com/v6/latest/" + base).openConnection();
        c.setConnectTimeout(10000); c.setReadTimeout(10000);
        c.setRequestProperty("Accept", "application/json");
        if (c.getResponseCode() != 200) throw new Exception("HTTP " + c.getResponseCode());
        BufferedReader r = new BufferedReader(new InputStreamReader(c.getInputStream(), "UTF-8"));
        StringBuilder sb = new StringBuilder(); String line;
        while ((line = r.readLine()) != null) sb.append(line);
        r.close(); c.disconnect();
        return parseRates(sb.toString());
    }
    private static SharedPreferences prefs(Context ctx) {
        return ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }
    public static String fromCode(Context ctx) { return prefs(ctx).getString("from", "BHD"); }
    public static String toCode(Context ctx) { return prefs(ctx).getString("to", "INR"); }
    public static boolean hasChosenPair(Context ctx) {
        return prefs(ctx).contains("from") && prefs(ctx).contains("to");
    }
    // Pair stored per home screen widget instance, so each widget can show
    // different countries. Widgets added before version 1.4 have no stored
    // pair and keep showing the pair selected in the application.
    public static boolean hasWidgetPair(Context ctx, int widgetId) {
        return prefs(ctx).contains("widget_from_" + widgetId)
            && prefs(ctx).contains("widget_to_" + widgetId);
    }
    public static String widgetFromCode(Context ctx, int widgetId) {
        return prefs(ctx).getString("widget_from_" + widgetId, fromCode(ctx));
    }
    public static String widgetToCode(Context ctx, int widgetId) {
        return prefs(ctx).getString("widget_to_" + widgetId, toCode(ctx));
    }
    public static void saveWidgetPair(Context ctx, int widgetId, String from, String to) {
        prefs(ctx).edit()
            .putString("widget_from_" + widgetId, from)
            .putString("widget_to_" + widgetId, to)
            .commit();
        savePair(ctx, from, to);
    }
    public static void deleteWidgetPair(Context ctx, int widgetId) {
        prefs(ctx).edit()
            .remove("widget_from_" + widgetId)
            .remove("widget_to_" + widgetId)
            .apply();
    }
    public static void savePair(Context ctx, String from, String to) {
        prefs(ctx).edit().putString("from", from).putString("to", to).apply();
    }
    public static void saveRates(Context ctx, String base, JSONObject rates) {
        SharedPreferences.Editor e = prefs(ctx).edit();
        e.putString("rates_" + base, rates.toString());
        e.putLong("updated_" + base, System.currentTimeMillis());
        if ("BHD".equals(base)) {
            double inr = rateFrom(rates, "INR");
            if (inr > 0) { e.putString("rate", String.valueOf(inr)); e.putLong("updated", System.currentTimeMillis()); }
        }
        e.apply();
    }
    public static JSONObject loadRates(Context ctx, String base) {
        String s = prefs(ctx).getString("rates_" + base, "");
        if (s.length() == 0) return null;
        try { return new JSONObject(s); } catch (Exception e) { return null; }
    }
    public static double pairRate(Context ctx, String from, String to) {
        if (from.equals(to)) return 1;
        JSONObject rates = loadRates(ctx, from);
        if (rates != null) {
            double r = rateFrom(rates, to);
            if (r > 0) return r;
        }
        if ("BHD".equals(from) && "INR".equals(to)) return loadRate(ctx);
        return 0;
    }
    public static List<String> favourites(Context ctx) {
        List<String> out = new ArrayList<String>();
        String s = prefs(ctx).getString("favourites", "BHD>INR,BHD>USD,BHD>AED");
        if (s.length() == 0) return out;
        for (String p : s.split(",")) if (p.contains(">")) out.add(p);
        return out;
    }
    public static boolean isFavourite(Context ctx, String from, String to) {
        return favourites(ctx).contains(from + ">" + to);
    }
    public static void toggleFavourite(Context ctx, String from, String to) {
        List<String> favs = favourites(ctx);
        String pair = from + ">" + to;
        if (favs.contains(pair)) favs.remove(pair); else favs.add(0, pair);
        StringBuilder sb = new StringBuilder();
        for (String f : favs) { if (sb.length() > 0) sb.append(","); sb.append(f); }
        prefs(ctx).edit().putString("favourites", sb.toString()).apply();
    }
    public static double parseRate(String json) throws Exception { return parseRates(json).getDouble("INR"); }
    public static double fetchRate() throws Exception { return fetchRates("BHD").getDouble("INR"); }
    public static void save(Context ctx, double rate) {
        prefs(ctx).edit().putString("rate", String.valueOf(rate))
            .putLong("updated", System.currentTimeMillis()).apply();
    }
    public static double loadRate(Context ctx) {
        String s = prefs(ctx).getString("rate", "246.153");
        try { return Double.parseDouble(s); } catch (Exception e) { return 246.153; }
    }
    public static long loadUpdated(Context ctx) {
        long t = prefs(ctx).getLong("updated_" + fromCode(ctx), 0);
        if (t == 0) t = prefs(ctx).getLong("updated", 0);
        return t;
    }
    public static String updatedText(Context ctx) { return updatedTextFor(ctx, fromCode(ctx)); }
    public static String updatedTextFor(Context ctx, String base) {
        long t = prefs(ctx).getLong("updated_" + base, 0);
        if (t == 0 && "BHD".equals(base)) t = prefs(ctx).getLong("updated", 0);
        if (t == 0) return "Saved rate. Tap to refresh";
        SimpleDateFormat f = new SimpleDateFormat("d MMM yyyy, h:mm a", Locale.ENGLISH);
        f.setTimeZone(TimeZone.getTimeZone("Asia/Bahrain"));
        return "Updated " + f.format(new Date(t)) + " Bahrain";
    }
    public static String money(double v, int decimals) {
        if (v != 0 && Math.abs(v) < 0.01) decimals = Math.max(decimals, 4);
        return String.format(Locale.ENGLISH, "%,." + decimals + "f", v);
    }
    public static String rateText(double rate) {
        if (rate <= 0) return "—";
        if (rate >= 100) return money(rate, 2);
        if (rate >= 1) return money(rate, 4);
        return money(rate, 6);
    }
}
