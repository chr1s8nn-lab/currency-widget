package com.christeen.bhdinr;
import android.app.Activity;
import android.appwidget.AppWidgetManager;
import android.content.ComponentName;
import android.content.Intent;
import android.app.AlertDialog;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MainActivity extends Activity {
    private static final int BLACK = Color.rgb(10,10,10);
    private static final int GREY = Color.rgb(138,138,138);
    private static final int LINE = Color.rgb(227,227,227);
    private TextView pairText, oneLabel, rateText, toLabel, hundredText, updatedText, resultText;
    private TextView fromBtnText, toBtnText, favBtnText;
    private LinearLayout favRow, popularBox, widgetBox;
    private EditText fromInput, toInput;
    private boolean editing;
    private String from, to;
    private double rate;

    private GradientDrawable rounded(int fill, int stroke, float radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(fill); d.setCornerRadius(radius);
        if (stroke != 0) d.setStroke(2, stroke);
        return d;
    }
    private TextView text(String s, int size, boolean bold, int color) {
        TextView t = new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color);
        t.setTypeface(Typeface.MONOSPACE, bold ? Typeface.BOLD : Typeface.NORMAL);
        t.setPadding(0, 8, 0, 8); return t;
    }
    private TextView label(String s, int color) {
        TextView t = text(s, 11, true, color); t.setLetterSpacing(0.28f); return t;
    }
    private Button blackButton(String s) {
        Button b = new Button(this); b.setText(s);
        b.setTypeface(Typeface.MONOSPACE, Typeface.BOLD); b.setLetterSpacing(0.14f);
        b.setTextColor(Color.WHITE); b.setBackground(rounded(BLACK, 0, 999f));
        b.setPadding(24, 26, 24, 26); b.setStateListAnimator(null);
        return b;
    }
    private Button whiteButton(String s) {
        Button b = new Button(this); b.setText(s);
        b.setTypeface(Typeface.MONOSPACE, Typeface.BOLD); b.setLetterSpacing(0.08f);
        b.setTextColor(BLACK); b.setBackground(rounded(Color.WHITE, LINE, 999f));
        b.setPadding(24, 26, 24, 26); b.setStateListAnimator(null);
        return b;
    }
    private EditText input(String hint, String value, boolean number) {
        EditText e = new EditText(this); e.setHint(hint); e.setText(value); e.setTextSize(number ? 22 : 17);
        e.setTypeface(Typeface.MONOSPACE, Typeface.BOLD); e.setTextColor(BLACK);
        e.setHintTextColor(Color.rgb(190,190,190));
        if (number) e.setInputType(android.text.InputType.TYPE_CLASS_NUMBER | android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL);
        e.setPadding(36, 28, 36, 28);
        e.setBackground(rounded(Color.WHITE, LINE, 48f));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, 8, 0, 24); e.setLayoutParams(lp);
        return e;
    }
    private View divider() {
        View v = new View(this); v.setBackgroundColor(LINE);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, 2);
        lp.setMargins(0, 28, 0, 28); v.setLayoutParams(lp); return v;
    }

    @Override protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        getWindow().setStatusBarColor(Color.WHITE);
        getWindow().setNavigationBarColor(Color.WHITE);
        getWindow().getDecorView().setSystemUiVisibility(
            View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
        from = RateStore.fromCode(this); to = RateStore.toCode(this);
        rate = RateStore.pairRate(this, from, to);
        ScrollView scroll = new ScrollView(this); scroll.setBackgroundColor(Color.rgb(250,250,250));
        LinearLayout root = new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(44, 52, 44, 56); scroll.addView(root);

        LinearLayout card = new LinearLayout(this); card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(48, 44, 48, 44);
        card.setBackground(rounded(BLACK, 0, 72f));
        LinearLayout top = new LinearLayout(this); top.setOrientation(LinearLayout.HORIZONTAL);
        top.setGravity(Gravity.CENTER_VERTICAL);
        TextView dots = text("● ○ ○", 11, false, Color.WHITE);
        pairText = label("", Color.WHITE); pairText.setPadding(24, 8, 0, 8);
        TextView pill = text(" 1H ", 11, true, BLACK);
        pill.setBackground(rounded(Color.WHITE, 0, 999f)); pill.setGravity(Gravity.CENTER);
        top.addView(dots);
        LinearLayout.LayoutParams pairLp = new LinearLayout.LayoutParams(0,
            LinearLayout.LayoutParams.WRAP_CONTENT, 1f); pairText.setLayoutParams(pairLp);
        top.addView(pairText); top.addView(pill);
        card.addView(top);
        oneLabel = label("", Color.rgb(160,160,160));
        oneLabel.setPadding(0, 36, 0, 0); card.addView(oneLabel);
        LinearLayout rateRow = new LinearLayout(this); rateRow.setOrientation(LinearLayout.HORIZONTAL);
        rateRow.setGravity(Gravity.BOTTOM);
        rateText = text("", 48, true, Color.WHITE); rateText.setPadding(0, 0, 0, 0);
        toLabel = label("", Color.rgb(160,160,160)); toLabel.setPadding(20, 0, 0, 16);
        rateRow.addView(rateText); rateRow.addView(toLabel);
        card.addView(rateRow);
        hundredText = text("", 15, true, Color.WHITE); card.addView(hundredText);
        updatedText = text("", 11, false, Color.rgb(160,160,160));
        updatedText.setLetterSpacing(0.14f); card.addView(updatedText);
        root.addView(card);

        root.addView(divider());
        root.addView(label("○ EVERY COUNTRY · " + Currencies.count() + " CURRENCIES", BLACK));
        LinearLayout pickRow = new LinearLayout(this); pickRow.setOrientation(LinearLayout.HORIZONTAL);
        pickRow.setGravity(Gravity.CENTER_VERTICAL);
        Button fromBtn = whiteButton(""); fromBtnText = null;
        fromBtn.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){ pickCurrency(true); }});
        Button swapBtn = blackButton("⇄");
        swapBtn.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){
            String t = from; from = to; to = t; onPairChanged(true);
        }});
        Button toBtn = whiteButton("");
        toBtn.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){ pickCurrency(false); }});
        LinearLayout.LayoutParams half = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        fromBtn.setLayoutParams(half); toBtn.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        LinearLayout.LayoutParams swapLp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        swapLp.setMargins(14, 0, 14, 0); swapBtn.setLayoutParams(swapLp);
        pickRow.addView(fromBtn); pickRow.addView(swapBtn); pickRow.addView(toBtn);
        root.addView(pickRow);
        // keep references through tags
        fromBtn.setTag("fromBtn"); toBtn.setTag("toBtn");
        root.setTag(new Button[]{fromBtn, toBtn});

        LinearLayout actionRow = new LinearLayout(this); actionRow.setOrientation(LinearLayout.HORIZONTAL);
        Button refresh = blackButton("REFRESH RATE");
        refresh.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){ refreshRate(true); }});
        Button fav = whiteButton("☆ FAVOURITE");
        fav.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){
            RateStore.toggleFavourite(MainActivity.this, from, to); showFavourites(); updateFavButton(fav);
        }});
        LinearLayout.LayoutParams a1 = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        a1.setMargins(0, 22, 10, 8); refresh.setLayoutParams(a1);
        LinearLayout.LayoutParams a2 = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        a2.setMargins(10, 22, 0, 8); fav.setLayoutParams(a2);
        actionRow.addView(refresh); actionRow.addView(fav);
        root.addView(actionRow);
        fav.setTag("favBtn");

        root.addView(label("FAVOURITES", GREY));
        favRow = new LinearLayout(this); favRow.setOrientation(LinearLayout.VERTICAL);
        root.addView(favRow);

        root.addView(divider());
        root.addView(label("○ CONVERTER", BLACK));
        root.addView(label("FROM AMOUNT", GREY));
        fromInput = input("Amount", "100", true); root.addView(fromInput);
        root.addView(label("TO AMOUNT", GREY));
        toInput = input("Amount", "", true); root.addView(toInput);
        resultText = text("", 15, true, BLACK); root.addView(resultText);
        fromInput.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s,int a,int b,int c){}
            public void onTextChanged(CharSequence s,int a,int b,int c){}
            public void afterTextChanged(Editable s){ if(!editing) convert(true); }
        });
        toInput.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s,int a,int b,int c){}
            public void onTextChanged(CharSequence s,int a,int b,int c){}
            public void afterTextChanged(Editable s){ if(!editing) convert(false); }
        });

        root.addView(divider());
        root.addView(label("○ POPULAR · 1 BHD", BLACK));
        popularBox = new LinearLayout(this); popularBox.setOrientation(LinearLayout.VERTICAL);
        root.addView(popularBox);

        root.addView(divider());
        root.addView(label("○ CHOOSE WIDGET COUNTRIES", BLACK));
        root.addView(text("Each home screen widget shows the countries you choose for it. "
            + "Add a widget and pick its two countries, or edit a widget below.", 15, false, GREY));
        widgetBox = new LinearLayout(this); widgetBox.setOrientation(LinearLayout.VERTICAL);
        root.addView(widgetBox);
        Button addWidget = blackButton("＋ ADD NEW WIDGET");
        LinearLayout.LayoutParams addLp = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        addLp.setMargins(0, 20, 0, 8); addWidget.setLayoutParams(addLp);
        addWidget.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){ requestAddWidget(); }});
        root.addView(addWidget);
        root.addView(text("Or add it yourself:\n1  Press and hold an empty place\n2  Tap Widgets\n3  Find Currency Widget\n4  Press, hold and place it\n5  Choose the two countries\n6  Tap Add widget", 16, false, BLACK));
        TextView note = text("UPDATES EVERY HOUR · TAP WIDGET TO REFRESH\nBANK AND EXCHANGE HOUSE RATES WILL DIFFER A LITTLE.", 11, false, GREY);
        note.setLetterSpacing(0.12f); root.addView(note);

        setContentView(scroll);
        // store buttons for later updates
        pickButtons = new Button[]{fromBtn, toBtn}; favButton = fav;
        showAll(); convert(true); refreshRate(false);
    }
    private Button[] pickButtons; private Button favButton;

    @Override protected void onResume() {
        super.onResume();
        showWidgets();
    }
    private void showWidgets() {
        if (widgetBox == null) return;
        widgetBox.removeAllViews();
        AppWidgetManager mgr = AppWidgetManager.getInstance(this);
        int[] ids = mgr.getAppWidgetIds(new ComponentName(this, RateWidgetProvider.class));
        if (ids.length == 0) {
            widgetBox.addView(text("No widget on your home screen yet.", 14, false, GREY));
            return;
        }
        for (final int id : ids) {
            String wf = RateStore.widgetFromCode(this, id);
            String wt = RateStore.widgetToCode(this, id);
            LinearLayout row = new LinearLayout(this); row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL); row.setPadding(28, 18, 18, 18);
            row.setBackground(rounded(Color.WHITE, LINE, 36f));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            lp.setMargins(0, 6, 0, 6); row.setLayoutParams(lp);
            LinearLayout leftBox = new LinearLayout(this); leftBox.setOrientation(LinearLayout.VERTICAL);
            leftBox.addView(text("●  " + wf + " → " + wt, 16, true, BLACK));
            leftBox.addView(text(Currencies.byCode(wf).country + " to " + Currencies.byCode(wt).country, 11, false, GREY));
            leftBox.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
            Button edit = whiteButton("EDIT");
            edit.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){
                Intent i = new Intent(MainActivity.this, WidgetConfigActivity.class);
                i.putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id);
                i.putExtra("edit_existing", true);
                startActivity(i);
            }});
            row.addView(leftBox); row.addView(edit);
            widgetBox.addView(row);
        }
    }
    private void requestAddWidget() {
        AppWidgetManager mgr = AppWidgetManager.getInstance(this);
        boolean asked = false;
        if (mgr.isRequestPinAppWidgetSupported()) {
            asked = mgr.requestPinAppWidget(
                new ComponentName(this, RateWidgetProvider.class), null, null);
        }
        Toast.makeText(this, asked
            ? "Confirm on your home screen, then choose the countries"
            : "Press and hold home screen, tap Widgets, choose Currency Widget",
            Toast.LENGTH_LONG).show();
    }

    private void updateFavButton(Button fav) {
        fav.setText(RateStore.isFavourite(this, from, to) ? "★ FAVOURITE" : "☆ FAVOURITE");
    }
    private void showAll() {
        pairText.setText(from + " · " + to);
        oneLabel.setText(("1 " + Currencies.byCode(from).name).toUpperCase(Locale.ENGLISH));
        rateText.setText(RateStore.rateText(rate));
        toLabel.setText(to);
        hundredText.setText(rate > 0 ? "100 " + from + " = " + RateStore.money(rate * 100, 0) + " " + to : "RATE NOT LOADED YET");
        updatedText.setText(RateStore.updatedText(this).toUpperCase(Locale.ENGLISH));
        if (pickButtons != null) {
            pickButtons[0].setText(from + " ▾");
            pickButtons[1].setText(to + " ▾");
        }
        if (favButton != null) updateFavButton(favButton);
        showFavourites(); showPopular(); showWidgets();
    }
    private void showFavourites() {
        if (favRow == null) return;
        favRow.removeAllViews();
        List<String> favs = RateStore.favourites(this);
        if (favs.isEmpty()) { favRow.addView(text("No favourites yet. Tap favourite to save this pair.", 14, false, GREY)); return; }
        for (final String pair : favs) {
            String[] parts = pair.split(">");
            if (parts.length != 2) continue;
            double r = RateStore.pairRate(this, parts[0], parts[1]);
            Button b = whiteButton(parts[0] + " → " + parts[1] + (r > 0 ? "   " + RateStore.rateText(r) : ""));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            lp.setMargins(0, 6, 0, 6); b.setLayoutParams(lp);
            b.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){
                String[] p = pair.split(">"); from = p[0]; to = p[1]; onPairChanged(true);
            }});
            favRow.addView(b);
        }
    }
    private void showPopular() {
        if (popularBox == null) return;
        popularBox.removeAllViews();
        JSONObject rates = RateStore.loadRates(this, "BHD");
        for (final String code : RateStore.POPULAR) {
            double r = rates == null ? (code.equals("INR") ? RateStore.loadRate(this) : 0) : RateStore.rateFrom(rates, code);
            LinearLayout row = new LinearLayout(this); row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL); row.setPadding(8, 14, 8, 14);
            row.setBackground(rounded(Color.WHITE, LINE, 36f));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            lp.setMargins(0, 6, 0, 6); row.setLayoutParams(lp);
            TextView left = text("●  BHD → " + code, 15, true, BLACK);
            TextView mid = text(Currencies.byCode(code).country, 11, false, GREY);
            LinearLayout leftBox = new LinearLayout(this); leftBox.setOrientation(LinearLayout.VERTICAL);
            leftBox.addView(left); leftBox.addView(mid);
            leftBox.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
            TextView right = text(r > 0 ? RateStore.rateText(r) : "—", 17, true, BLACK);
            row.addView(leftBox); row.addView(right);
            row.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){
                from = "BHD"; to = code; onPairChanged(true);
            }});
            popularBox.addView(row);
        }
    }
    private void onPairChanged(boolean fetch) {
        RateStore.savePair(this, from, to);
        rate = RateStore.pairRate(this, from, to);
        showAll(); convert(true);
        RateWidgetProvider.updateAll(this);
        if (fetch) refreshRate(false);
    }
    private void pickCurrency(final boolean isFrom) {
        LinearLayout box = new LinearLayout(this); box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(36, 24, 36, 12);
        final EditText search = input("Search country, currency or code", "", false);
        box.addView(search);
        final ListView list = new ListView(this);
        list.setDividerHeight(1);
        box.addView(list, new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, 900));
        final List<Currencies.Currency> current = new ArrayList<Currencies.Currency>();
        final ArrayAdapter<String> adapter = new ArrayAdapter<String>(this, android.R.layout.simple_list_item_2, android.R.id.text1) {
            @Override public View getView(int pos, View convertView, ViewGroup parent) {
                View v = super.getView(pos, convertView, parent);
                TextView t1 = (TextView) v.findViewById(android.R.id.text1);
                TextView t2 = (TextView) v.findViewById(android.R.id.text2);
                Currencies.Currency c = current.get(pos);
                t1.setText(c.code + "  " + c.name);
                t1.setTypeface(Typeface.MONOSPACE, Typeface.BOLD); t1.setTextColor(BLACK); t1.setTextSize(16);
                t2.setText(c.country);
                t2.setTypeface(Typeface.MONOSPACE); t2.setTextColor(GREY); t2.setTextSize(12);
                return v;
            }
        };
        list.setAdapter(adapter);
        Runnable refill = new Runnable(){ public void run(){
            current.clear();
            current.addAll(Currencies.search(search.getText().toString()));
            adapter.clear();
            for (Currencies.Currency c : current) adapter.add(c.code);
            adapter.notifyDataSetChanged();
        }};
        refill.run();
        search.addTextChangedListener(new TextWatcher(){
            public void beforeTextChanged(CharSequence s,int a,int b,int c){}
            public void onTextChanged(CharSequence s,int a,int b,int c){}
            public void afterTextChanged(Editable s){ refill.run(); }
        });
        final AlertDialog dialog = new AlertDialog.Builder(this)
            .setTitle(isFrom ? "From currency" : "To currency")
            .setView(box)
            .setNegativeButton("Close", null)
            .create();
        list.setOnItemClickListener(new AdapterView.OnItemClickListener(){
            public void onItemClick(AdapterView<?> parent, View v, int pos, long id) {
                Currencies.Currency c = current.get(pos);
                if (isFrom) from = c.code; else to = c.code;
                dialog.dismiss();
                onPairChanged(true);
            }
        });
        dialog.show();
    }
    private double parse(EditText e) { try { return Double.parseDouble(e.getText().toString().replace(",","")); } catch(Exception ex){ return 0; } }
    private void convert(boolean fromSide) {
        if (fromInput == null || toInput == null) return;
        editing = true;
        int fromDec = Currencies.byCode(from).decimals;
        int toDec = Currencies.byCode(to).decimals;
        if (rate <= 0) {
            resultText.setText("Rate not loaded. Tap refresh rate.");
        } else if (fromSide) {
            double v = parse(fromInput);
            toInput.setText(RateStore.money(v * rate, toDec).replace(",", ""));
            resultText.setText(RateStore.money(v, fromDec) + " " + from + " = " + RateStore.money(v * rate, toDec) + " " + to);
        } else {
            double v = parse(toInput);
            fromInput.setText(RateStore.money(v / rate, fromDec).replace(",", ""));
            resultText.setText(RateStore.money(v, toDec) + " " + to + " = " + RateStore.money(v / rate, fromDec) + " " + from);
        }
        editing = false;
    }
    private void refreshRate(final boolean toast) {
        final String base = from;
        new Thread(new Runnable() { public void run() {
            try {
                JSONObject rates = RateStore.fetchRates(base);
                RateStore.saveRates(MainActivity.this, base, rates);
                if (!"BHD".equals(base)) {
                    try { RateStore.saveRates(MainActivity.this, "BHD", RateStore.fetchRates("BHD")); } catch (Exception ignored) {}
                }
                runOnUiThread(new Runnable(){ public void run(){
                    if (base.equals(from)) rate = RateStore.pairRate(MainActivity.this, from, to);
                    showAll(); convert(true); RateWidgetProvider.updateAll(MainActivity.this);
                    if (toast) Toast.makeText(MainActivity.this,
                        rate > 0 ? "Rate updated" : "Rate not available for this pair",
                        Toast.LENGTH_SHORT).show();
                }});
            } catch (final Exception e) {
                runOnUiThread(new Runnable(){ public void run(){
                    if (toast) Toast.makeText(MainActivity.this, "Offline. Showing saved rate", Toast.LENGTH_LONG).show();
                }});
            }
        }}).start();
    }
}
