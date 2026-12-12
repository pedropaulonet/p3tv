package com.pedroso.museiptv;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.AsyncTask;
import android.util.LruCache;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import java.io.InputStream;
import java.lang.ref.WeakReference;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.List;
import java.util.Set;

/** Lista de canais com logotipo (carregado em segundo plano) e estrela de favorito. */
public class ChannelAdapter extends BaseAdapter {

    private final Context context;
    private final List<Channel> channels;
    private Set<String> favorites;
    private final LayoutInflater inflater;
    private int focusedPos = -1; // canal onde o controle está (destaque laranja)

    // Cache pequeno de logotipos em memória (Fire Stick antigo tem pouca RAM).
    private static final LruCache<String, Bitmap> logoCache =
            new LruCache<String, Bitmap>(64);

    private String lang = "pt";
    private boolean compact = false;

    public void setLang(String lang) { this.lang = lang; }

    public ChannelAdapter(Context context, List<Channel> channels, Set<String> favorites) {
        this.context = context;
        this.compact = context.getResources().getConfiguration().screenHeightDp < 500;
        this.channels = channels;
        this.favorites = favorites;
        this.inflater = LayoutInflater.from(context);
    }

    public void setFavorites(Set<String> favorites) {
        this.favorites = favorites;
    }

    public void setFocusedPos(int pos) {
        focusedPos = pos;
        notifyDataSetChanged();
    }

    @Override public int getCount() { return channels.size(); }
    @Override public Object getItem(int position) { return channels.get(position); }
    @Override public long getItemId(int position) { return position; }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder holder;
        if (convertView == null) {
            convertView = inflater.inflate(R.layout.item_channel, parent, false);
            holder = new ViewHolder();
            holder.logo = convertView.findViewById(R.id.channel_logo);
            holder.letter = convertView.findViewById(R.id.channel_letter);
            holder.name = convertView.findViewById(R.id.channel_name);
            holder.group = convertView.findViewById(R.id.channel_group);
            holder.star = convertView.findViewById(R.id.channel_star);
            holder.play = convertView.findViewById(R.id.channel_play);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        Channel ch = channels.get(position);
        holder.name.setText(ch.name);
        holder.group.setText(CountryNames.flag(ch.group) + "  " + CountryNames.label(ch.group, lang));

        boolean focused = position == focusedPos;
        convertView.setBackgroundResource(focused
                ? R.drawable.channel_focused : R.drawable.channel_normal);
        holder.play.setVisibility(focused ? View.VISIBLE : View.INVISIBLE);
        holder.name.setTextColor(focused ? Color.WHITE : Color.rgb(235, 244, 252));
        holder.name.setTypeface(focused ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
        holder.name.setTextSize(focused ? (compact ? 18 : 25) : (compact ? 15 : 21));
        holder.group.setTextColor(focused ? Color.rgb(255, 230, 220) : Color.rgb(140, 165, 190));
        holder.star.setVisibility(favorites != null && favorites.contains(ch.id)
                ? View.VISIBLE : View.GONE);

        // Logotipo: usa o cache, senão baixa em segundo plano.
        holder.logo.setTag(ch.logoUrl);
        holder.logo.setImageBitmap(null);
        if (ch.logoUrl == null || ch.logoUrl.isEmpty()) {
            showLetter(holder, ch);
        } else {
            Bitmap cached = logoCache.get(ch.logoUrl);
            if (cached != null) {
                holder.logo.setImageBitmap(cached);
                holder.logo.setVisibility(View.VISIBLE);
                holder.letter.setVisibility(View.GONE);
            } else {
                showLetter(holder, ch);
                new LogoTask(holder.logo, ch.logoUrl).execute();
            }
        }
        return convertView;
    }

    private void showLetter(ViewHolder holder, Channel ch) {
        holder.logo.setVisibility(View.GONE);
        holder.letter.setVisibility(View.VISIBLE);
        String name = ch.name.trim();
        holder.letter.setText(name.isEmpty() ? "?" : name.substring(0, 1).toUpperCase());
    }

    private static class ViewHolder {
        ImageView logo;
        TextView letter;
        TextView name;
        TextView group;
        TextView star;
        TextView play;
    }

    private static class LogoTask extends AsyncTask<Void, Void, Bitmap> {
        private final WeakReference<ImageView> imageRef;
        private final String url;

        LogoTask(ImageView image, String url) {
            this.imageRef = new WeakReference<ImageView>(image);
            this.url = url;
        }

        @Override
        protected Bitmap doInBackground(Void... params) {
            HttpURLConnection conn = null;
            try {
                URL u = new URL(url);
                conn = (HttpURLConnection) u.openConnection();
                conn.setConnectTimeout(8000);
                conn.setReadTimeout(8000);
                conn.connect();
                if (conn.getResponseCode() != 200) return null;
                InputStream in = conn.getInputStream();
                Bitmap bmp = BitmapFactory.decodeStream(in);
                in.close();
                if (bmp != null) {
                    logoCache.put(url, bmp);
                }
                return bmp;
            } catch (Exception e) {
                return null;
            } finally {
                if (conn != null) conn.disconnect();
            }
        }

        @Override
        protected void onPostExecute(Bitmap bmp) {
            ImageView image = imageRef.get();
            if (image == null || bmp == null) return;
            // Só aplica se a linha ainda é do mesmo canal (evita logo trocado ao rolar).
            if (!url.equals(image.getTag())) return;
            image.setImageBitmap(bmp);
            image.setVisibility(View.VISIBLE);
            View parent = (View) image.getParent();
            TextView letter = parent.findViewById(R.id.channel_letter);
            if (letter != null) letter.setVisibility(View.GONE);
        }
    }
}
