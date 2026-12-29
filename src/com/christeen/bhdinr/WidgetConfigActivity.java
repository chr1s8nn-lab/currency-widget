package com.christeen.bhdinr;
import android.app.Activity;
import android.app.AlertDialog;
import android.appwidget.AppWidgetManager;
import android.content.Intent;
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
import java.util.ArrayList;
import java.util.List;

// Opens when the widget is added to the home screen, and from the app when
// editing a widget that is already placed. The user chooses which countries
// this widget shows. Nothing is forced: a new widget starts with no selection
// unless a pair was chosen before, and even then it stays editable and must
// be confirmed with the Add widget button.
public class WidgetConfigActivity extends Activity {
    private static final int BLACK = Color.rgb(10,10,10);
    private static final int GREY = Color.rgb(138,138,138);
    private static final int LINE = Color.rgb(227,227,227);
    private int widgetId = AppWidgetManager.INVALID_APPWIDGET_ID;
    private boolean editingExisting;
    private String from, to;
    private Button fromBtn, toBtn, confirmBtn;
    private TextView summary;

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
    private Button pill(String s, boolean black) {
        Button b = new Button(this); b.setText(s);
        b.setTypeface(Typeface.MONOSPACE, Typeface.BOLD); b.setLetterSpacing(0.08f);
        b.setTextColor(black ? Color.WHITE : BLACK);
        b.setBackground(rounded(black ? BLACK : Color.WHITE, black ? 0 : LINE, 999f));
        b.setPadding(24, 26, 24, 26); b.setStateListAnimator(null);
        return b;
    }
    private String describe(String code) {
        if (code == null) return "Tap to choose";
        Currencies.Currency c = Currencies.byCode(code);
        return c.code + "  " + c.country;
    }
    private void refreshButtons() {
        fromBtn.setText(describe(from) + "  ▾");
        toBtn.setText(describe(to) + "  ▾");
        boolean ready = from != null && to != null && !from.equals(to);
        confirmBtn.setEnabled(ready);
        confirmBtn.setAlpha(ready ? 1f : 0.35f);
        if (from != null && to != null && from.equals(to)) {
            summary.setText("Choose two different countries.");
        } else if (ready) {
            summary.setText("This widget will show 1 " + from + " in " + to
                + ", updated every hour.");
        } else {
            summary.setText("Choose both countries, then confirm.");
        }
    }

    @Override protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        setResult(RESULT_CANCELED);
        getWindow().setStatusBarColor(Color.WHITE);
        getWindow().setNavigationBarColor(Color.WHITE);
        getWindow().getDecorView().setSystemUiVisibility(
            View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
        Bundle extras = getIntent().getExtras();
        if (extras != null) {
            widgetId = extras.getInt(AppWidgetManager.EXTRA_APPWIDGET_ID,
                AppWidgetManager.INVALID_APPWIDGET_ID);
            editingExisting = extras.getBoolean("edit_existing", false);
        }
        if (widgetId == AppWidgetManager.INVALID_APPWIDGET_ID) { finish(); return; }
        if (RateStore.hasWidgetPair(this, widgetId)) {
            from = RateStore.widgetFromCode(this, widgetId);
            to = RateStore.widgetToCode(this, widgetId);
        } else if (RateStore.hasChosenPair(this)) {
            // Last pair the user chose, shown only as an editable starting
            // point. It is not saved to this widget until confirmed below.
            from = RateStore.fromCode(this);
            to = RateStore.toCode(this);
        }

        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(Color.rgb(250,250,250));
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(44, 52, 44, 56);
        scroll.addView(root);

        root.addView(text("● ○ ○", 11, false, BLACK));
        root.addView(label("CURRENCY WIDGET", GREY));
        TextView title = text("Choose widget\ncountries", 34, true, BLACK);
        title.setPadding(0, 10, 0, 10);
        root.addView(title);
        root.addView(text("Pick the two countries this widget should show. "
            + "Every widget can show a different pair.", 15, false, GREY));

        root.addView(label("○ FROM COUNTRY", BLACK));
        fromBtn = pill("", false);
        fromBtn.setGravity(Gravity.CENTER_VERTICAL);
        fromBtn.setOnClickListener(new View.OnClickListener(){
            public void onClick(View v){ pickCurrency(true); }});
        root.addView(fromBtn);

        Button swap = pill("⇄  SWAP", true);
        LinearLayout.LayoutParams swapLp = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        swapLp.setMargins(0, 20, 0, 20); swapLp.gravity = Gravity.CENTER_HORIZONTAL;
        swap.setLayoutParams(swapLp);
        swap.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){
            String t = from; from = to; to = t; refreshButtons();
        }});
        root.addView(swap);

        root.addView(label("○ TO COUNTRY", BLACK));
        toBtn = pill("", false);
        toBtn.setOnClickListener(new View.OnClickListener(){
            public void onClick(View v){ pickCurrency(false); }});
        root.addView(toBtn);

        summary = text("", 14, false, GREY);
        summary.setPadding(0, 28, 0, 12);
        root.addView(summary);

        confirmBtn = pill(editingExisting ? "SAVE WIDGET" : "ADD WIDGET", true);
        confirmBtn.setOnClickListener(new View.OnClickListener(){
            public void onClick(View v){ confirm(); }});
        root.addView(confirmBtn);

        Button cancel = pill("CANCEL", false);
        LinearLayout.LayoutParams cancelLp = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        cancelLp.setMargins(0, 18, 0, 0); cancel.setLayoutParams(cancelLp);
        cancel.setOnClickListener(new View.OnClickListener(){
            public void onClick(View v){ setResult(RESULT_CANCELED); finish(); }});
        root.addView(cancel);

        setContentView(scroll);
        refreshButtons();
    }

    private void confirm() {
        if (from == null || to == null || from.equals(to)) {
            Toast.makeText(this, "Choose two different countries", Toast.LENGTH_SHORT).show();
            return;
        }
        RateStore.saveWidgetPair(this, widgetId, from, to);
        AppWidgetManager mgr = AppWidgetManager.getInstance(this);
        RateWidgetProvider.updateWidget(this, mgr, widgetId);
        RateWidgetProvider.refreshAsync(this, new int[]{widgetId});
        Intent result = new Intent();
        result.putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId);
        setResult(RESULT_OK, result);
        Toast.makeText(this, "Widget showing " + from + " to " + to, Toast.LENGTH_SHORT).show();
        finish();
    }

    private void pickCurrency(final boolean isFrom) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(36, 24, 36, 12);
        final EditText search = new EditText(this);
        search.setHint("Search country, currency or code");
        search.setTextSize(17);
        search.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
        search.setTextColor(BLACK);
        search.setHintTextColor(Color.rgb(190,190,190));
        search.setPadding(36, 28, 36, 28);
        search.setBackground(rounded(Color.WHITE, LINE, 48f));
        box.addView(search);
        final ListView list = new ListView(this);
        list.setDividerHeight(1);
        box.addView(list, new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, 900));
        final List<Currencies.Currency> current = new ArrayList<Currencies.Currency>();
        final ArrayAdapter<String> adapter = new ArrayAdapter<String>(
                this, android.R.layout.simple_list_item_2, android.R.id.text1) {
            @Override public View getView(int pos, View convertView, ViewGroup parent) {
                View v = super.getView(pos, convertView, parent);
                TextView t1 = (TextView) v.findViewById(android.R.id.text1);
                TextView t2 = (TextView) v.findViewById(android.R.id.text2);
                Currencies.Currency c = current.get(pos);
                t1.setText(c.code + "  " + c.name);
                t1.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
                t1.setTextColor(BLACK); t1.setTextSize(16);
                t2.setText(c.country);
                t2.setTypeface(Typeface.MONOSPACE);
                t2.setTextColor(GREY); t2.setTextSize(12);
                return v;
            }
        };
        list.setAdapter(adapter);
        final Runnable refill = new Runnable(){ public void run(){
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
            .setTitle(isFrom ? "From country" : "To country")
            .setView(box)
            .setNegativeButton("Close", null)
            .create();
        list.setOnItemClickListener(new AdapterView.OnItemClickListener(){
            public void onItemClick(AdapterView<?> parent, View v, int pos, long id) {
                Currencies.Currency c = current.get(pos);
                if (isFrom) from = c.code; else to = c.code;
                dialog.dismiss();
                refreshButtons();
            }
        });
        dialog.show();
    }
}
