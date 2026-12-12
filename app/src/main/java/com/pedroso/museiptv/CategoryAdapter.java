package com.pedroso.museiptv;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import java.util.List;
import java.util.Map;

/**
 * Lista de países feita para o controle do Fire TV:
 * a linha onde o controle está fica ENORME e laranja, com seta ▶,
 * e o país escolhido fica marcado em verde-azulado com ✓.
 * (Na v1 o destaque dependia do seletor da lista, que não aparecia na TV.)
 */
public class CategoryAdapter extends BaseAdapter {

    private final LayoutInflater inflater;
    private final List<String> categories;
    private Map<String, Integer> counts;
    private int focusedPos = -1;   // onde o controle está agora
    private int selectedPos = -1;  // país escolhido (canais exibidos)

    private String lang = "pt";
    private boolean compact = false;

    public void setLang(String lang) { this.lang = lang; }

    public CategoryAdapter(Context context, List<String> categories) {
        this.inflater = LayoutInflater.from(context);
        this.categories = categories;
        this.compact = context.getResources().getConfiguration().screenHeightDp < 500;
    }

    public void setCounts(Map<String, Integer> counts) { this.counts = counts; }
    public void setFocusedPos(int pos) { focusedPos = pos; notifyDataSetChanged(); }
    public void setSelectedPos(int pos) { selectedPos = pos; notifyDataSetChanged(); }

    @Override public int getCount() { return categories.size(); }
    @Override public Object getItem(int position) { return categories.get(position); }
    @Override public long getItemId(int position) { return position; }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder h;
        if (convertView == null) {
            convertView = inflater.inflate(R.layout.item_category, parent, false);
            h = new ViewHolder();
            h.arrow = convertView.findViewById(R.id.category_arrow);
            h.flag = convertView.findViewById(R.id.category_flag);
            h.name = convertView.findViewById(R.id.category_name);
            h.count = convertView.findViewById(R.id.category_count);
            convertView.setTag(h);
        } else {
            h = (ViewHolder) convertView.getTag();
        }

        String group = categories.get(position);
        boolean focused = position == focusedPos;
        boolean selected = position == selectedPos;

        h.flag.setText(CountryNames.flag(group));
        h.flag.setTextColor(focused ? Color.WHITE : Color.rgb(255, 209, 102));
        h.name.setText(CountryNames.label(group, lang));
        Integer n = counts != null ? counts.get(group) : null;
        h.count.setText(n != null ? String.valueOf(n) : "");

        if (focused) {
            convertView.setBackgroundResource(R.drawable.category_focused);
            h.arrow.setText("▶");
            h.arrow.setTextColor(Color.WHITE);
            h.name.setTextColor(Color.WHITE);
            h.name.setTypeface(Typeface.DEFAULT_BOLD);
            h.name.setTextSize(compact ? 18 : 26);
            h.count.setTextColor(Color.WHITE);
        } else if (selected) {
            convertView.setBackgroundResource(R.drawable.category_selected);
            h.arrow.setText("✓");
            h.arrow.setTextColor(Color.rgb(0, 230, 200));
            h.name.setTextColor(Color.rgb(178, 242, 235));
            h.name.setTypeface(Typeface.DEFAULT_BOLD);
            h.name.setTextSize(compact ? 16 : 22);
            h.count.setTextColor(Color.rgb(178, 242, 235));
        } else {
            convertView.setBackgroundResource(R.drawable.category_normal);
            h.arrow.setText("");
            h.name.setTextColor(Color.rgb(220, 232, 245));
            h.name.setTypeface(Typeface.DEFAULT);
            h.name.setTextSize(compact ? 15 : 21);
            h.count.setTextColor(Color.rgb(140, 165, 190));
        }
        return convertView;
    }

    private static class ViewHolder {
        TextView arrow;
        TextView flag;
        TextView name;
        TextView count;
    }
}
