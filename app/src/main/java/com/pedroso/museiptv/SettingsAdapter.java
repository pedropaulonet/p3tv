package com.pedroso.museiptv;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import java.util.List;

/** Linhas das Configurações, com o mesmo destaque laranja ▶ do resto do app. */
public class SettingsAdapter extends BaseAdapter {

    public static class Row {
        public final String title;
        public final String subtitle;
        public boolean checked;

        public Row(String title, String subtitle, boolean checked) {
            this.title = title;
            this.subtitle = subtitle;
            this.checked = checked;
        }
    }

    private final Context context;
    private final List<Row> rows;
    private int focusedPos = -1;
    private boolean compact = false;

    public SettingsAdapter(Context context, List<Row> rows) {
        this.context = context;
        this.compact = context.getResources().getConfiguration().screenHeightDp < 500;
        this.rows = rows;
    }

    public void setFocusedPos(int pos) {
        if (focusedPos != pos) {
            focusedPos = pos;
            notifyDataSetChanged();
        }
    }

    @Override public int getCount() { return rows.size(); }
    @Override public Object getItem(int position) { return rows.get(position); }
    @Override public long getItemId(int position) { return position; }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        View view = convertView;
        if (view == null) {
            view = LayoutInflater.from(context).inflate(R.layout.item_setting, parent, false);
        }
        Row row = rows.get(position);
        boolean focused = position == focusedPos;
        TextView arrow = view.findViewById(R.id.setting_arrow);
        TextView title = view.findViewById(R.id.setting_title);
        TextView subtitle = view.findViewById(R.id.setting_subtitle);
        TextView check = view.findViewById(R.id.setting_check);

        view.setBackgroundResource(focused ? R.drawable.category_focused
                : row.checked ? R.drawable.category_selected : R.drawable.category_normal);
        arrow.setText(focused ? "▶" : "");
        title.setText(row.title);
        title.setTextColor(focused ? Color.WHITE
                : row.checked ? Color.rgb(178, 242, 235) : Color.rgb(220, 232, 245));
        title.setTextSize(focused ? (compact ? 17 : 24) : (compact ? 15 : 21));
        subtitle.setText(row.subtitle);
        subtitle.setVisibility(row.subtitle == null || row.subtitle.isEmpty()
                ? View.GONE : View.VISIBLE);
        subtitle.setTextColor(focused ? Color.rgb(255, 236, 230) : Color.rgb(140, 165, 190));
        check.setText(row.checked ? "✓" : "");
        return view;
    }
}
