package com.pedroso.museiptv;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;

/**
 * Configurações do p3TV, com o mesmo visual da tela principal:
 * idioma (português, inglês, espanhol), escolha da lista ativa
 * (só 1 por vez) e cadastro de listas próprias.
 */
public class SettingsActivity extends Activity {

    private ListView languageList;
    private ListView playlistList;
    private SettingsAdapter languageAdapter;
    private SettingsAdapter playlistAdapter;
    private final List<SettingsAdapter.Row> languageRows = new ArrayList<SettingsAdapter.Row>();
    private final List<SettingsAdapter.Row> playlistRows = new ArrayList<SettingsAdapter.Row>();
    private List<Playlists.Source> sources = new ArrayList<Playlists.Source>();
    private int selectedPlaylistPos = 0;
    private String lang;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);
        lang = I18n.lang(this);

        languageList = findViewById(R.id.language_list);
        playlistList = findViewById(R.id.playlist_list);

        languageAdapter = new SettingsAdapter(this, languageRows);
        languageList.setAdapter(languageAdapter);
        playlistAdapter = new SettingsAdapter(this, playlistRows);
        playlistList.setAdapter(playlistAdapter);

        languageList.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> p, View v, int pos, long id) {
                languageAdapter.setFocusedPos(languageList.hasFocus() ? pos : -1);
            }
            @Override public void onNothingSelected(AdapterView<?> p) {
                languageAdapter.setFocusedPos(-1);
            }
        });
        languageList.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override public void onFocusChange(View v, boolean hasFocus) {
                languageAdapter.setFocusedPos(hasFocus
                        ? Math.max(0, languageList.getSelectedItemPosition()) : -1);
            }
        });
        languageList.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override public void onItemClick(AdapterView<?> p, View v, int pos, long id) {
                getSharedPreferences(I18n.PREFS, MODE_PRIVATE).edit()
                        .putString(I18n.KEY_LANG, I18n.LANGS[pos]).apply();
                lang = I18n.LANGS[pos];
                refreshTexts();
                rebuildRows();
            }
        });

        playlistList.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> p, View v, int pos, long id) {
                selectedPlaylistPos = pos;
                playlistAdapter.setFocusedPos(playlistList.hasFocus() ? pos : -1);
            }
            @Override public void onNothingSelected(AdapterView<?> p) {
                playlistAdapter.setFocusedPos(-1);
            }
        });
        playlistList.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override public void onFocusChange(View v, boolean hasFocus) {
                playlistAdapter.setFocusedPos(hasFocus ? selectedPlaylistPos : -1);
                if (hasFocus) playlistList.setSelection(selectedPlaylistPos);
            }
        });
        playlistList.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override public void onItemClick(AdapterView<?> p, View v, int pos, long id) {
                selectedPlaylistPos = pos;
                Playlists.Source source = sources.get(pos);
                Playlists.setActive(SettingsActivity.this, source.id);
                Toast.makeText(SettingsActivity.this,
                        I18n.t(lang, "list_activated") + source.name(lang),
                        Toast.LENGTH_SHORT).show();
                rebuildRows();
            }
        });

        Button addButton = findViewById(R.id.add_playlist_button);
        addButton.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { showAddPlaylistDialog(); }
        });
        Button deleteButton = findViewById(R.id.delete_playlist_button);
        deleteButton.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { deleteSelected(); }
        });

        refreshTexts();
        rebuildRows();
        languageList.requestFocus();
    }

    private void refreshTexts() {
        ((TextView) findViewById(R.id.settings_title)).setText(I18n.t(lang, "settings"));
        ((TextView) findViewById(R.id.language_title)).setText(I18n.t(lang, "language"));
        ((TextView) findViewById(R.id.language_hint)).setText(I18n.t(lang, "language_hint"));
        ((TextView) findViewById(R.id.playlists_title)).setText(I18n.t(lang, "playlists"));
        ((TextView) findViewById(R.id.playlists_hint)).setText(I18n.t(lang, "playlists_hint"));
        ((TextView) findViewById(R.id.settings_footer)).setText(I18n.t(lang, "settings_footer"));
        ((Button) findViewById(R.id.add_playlist_button)).setText(I18n.t(lang, "add_playlist"));
        ((Button) findViewById(R.id.delete_playlist_button)).setText(I18n.t(lang, "delete_playlist"));
    }

    private void rebuildRows() {
        languageRows.clear();
        for (int i = 0; i < I18n.LANGS.length; i++) {
            languageRows.add(new SettingsAdapter.Row(
                    I18n.LANG_NAMES[i], "", I18n.LANGS[i].equals(lang)));
        }
        languageAdapter.notifyDataSetChanged();

        sources = Playlists.all(this);
        String activeId = Playlists.activeId(this);
        playlistRows.clear();
        for (int i = 0; i < sources.size(); i++) {
            Playlists.Source s = sources.get(i);
            boolean active = s.id.equals(activeId);
            if (active && selectedPlaylistPos >= sources.size()) selectedPlaylistPos = i;
            String subtitle = s.description(lang)
                    + (active ? "  •  " + I18n.t(lang, "active") : "");
            playlistRows.add(new SettingsAdapter.Row(s.name(lang), subtitle, active));
        }
        if (selectedPlaylistPos >= sources.size()) selectedPlaylistPos = 0;
        playlistAdapter.notifyDataSetChanged();
    }

    private void showAddPlaylistDialog() {
        LinearLayout form = new LinearLayout(this);
        form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(48, 24, 48, 8);
        final EditText nameInput = new EditText(this);
        nameInput.setHint(I18n.t(lang, "playlist_name"));
        nameInput.setSingleLine(true);
        final EditText urlInput = new EditText(this);
        urlInput.setHint(I18n.t(lang, "playlist_url"));
        urlInput.setSingleLine(true);
        form.addView(nameInput);
        form.addView(urlInput);

        new AlertDialog.Builder(this)
                .setTitle(I18n.t(lang, "add_playlist"))
                .setView(form)
                .setPositiveButton(I18n.t(lang, "save"), new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface dialog, int which) {
                        String url = urlInput.getText().toString().trim();
                        if (!url.startsWith("http://") && !url.startsWith("https://")) {
                            Toast.makeText(SettingsActivity.this,
                                    I18n.t(lang, "invalid_url"), Toast.LENGTH_LONG).show();
                            return;
                        }
                        String name = nameInput.getText().toString().trim();
                        if (name.isEmpty()) name = url;
                        Playlists.Source source = Playlists.addCustom(
                                SettingsActivity.this, name, url);
                        Toast.makeText(SettingsActivity.this,
                                I18n.t(lang, "list_added") + source.name(lang),
                                Toast.LENGTH_SHORT).show();
                        rebuildRows();
                        selectedPlaylistPos = sources.size() - 1;
                        playlistList.setSelection(selectedPlaylistPos);
                        playlistList.requestFocus();
                    }
                })
                .setNegativeButton(I18n.t(lang, "cancel"), null)
                .show();
    }

    private void deleteSelected() {
        if (selectedPlaylistPos < 0 || selectedPlaylistPos >= sources.size()) return;
        Playlists.Source source = sources.get(selectedPlaylistPos);
        if (source.builtin) {
            Toast.makeText(this, I18n.t(lang, "only_custom_delete"),
                    Toast.LENGTH_SHORT).show();
            return;
        }
        Playlists.deleteCustom(this, source);
        Toast.makeText(this, I18n.t(lang, "list_deleted") + source.name(lang),
                Toast.LENGTH_SHORT).show();
        selectedPlaylistPos = 0;
        rebuildRows();
        playlistList.requestFocus();
    }
}
