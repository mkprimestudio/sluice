package app.sluice;

import android.app.Activity;
import android.app.DownloadManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.MimeTypeMap;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Sluice — a download queue on top of Android's own download manager.
 *
 * Paste a link, Sluice queues it, shows the progress and opens the file when it
 * lands. It talks to the address you paste and nothing else: no analytics, no
 * third-party libraries, no accounts.
 */
public class MainActivity extends Activity {

    static final class Row {
        final long id;
        final String title;
        final long done;
        final long total;
        final int status;
        final String reason;

        Row(long id, String title, long done, long total, int status, String reason) {
            this.id = id;
            this.title = title;
            this.done = done;
            this.total = total;
            this.status = status;
            this.reason = reason;
        }
    }

    private static final String PREFS = "sluice";
    private static final String KEY_IDS = "ids";

    private EditText urlField;
    private TextView statusView;
    private LinearLayout listView;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable tick = new Runnable() {
        @Override public void run() {
            refresh();
            handler.postDelayed(this, 1000);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(buildUi());
    }

    @Override
    protected void onResume() {
        super.onResume();
        handler.post(tick);
    }

    @Override
    protected void onPause() {
        super.onPause();
        handler.removeCallbacks(tick);
    }

    private int dp(float value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    private View buildUi() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(0xFFFBFAF7);
        root.setPadding(dp(16), dp(18), dp(16), dp(14));

        TextView title = new TextView(this);
        title.setText("Sluice");
        title.setTextSize(26);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setTextColor(0xFF16202A);
        root.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("Paste a link. The system download manager fetches it; Sluice shows the queue.");
        subtitle.setTextSize(13);
        subtitle.setTextColor(0xFF6B6F76);
        root.addView(subtitle);

        urlField = new EditText(this);
        urlField.setHint("https://example.com/file.zip");
        urlField.setTextSize(14);
        urlField.setSingleLine(true);
        LinearLayout.LayoutParams fieldParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        fieldParams.topMargin = dp(12);
        root.addView(urlField, fieldParams);

        Button add = new Button(this);
        add.setText("Add to queue");
        add.setAllCaps(false);
        add.setTextSize(14);
        add.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { enqueue(); }
        });
        root.addView(add, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        statusView = new TextView(this);
        statusView.setTextSize(12);
        statusView.setTextColor(0xFF6B6F76);
        statusView.setPadding(0, dp(8), 0, dp(8));
        root.addView(statusView);

        listView = new LinearLayout(this);
        listView.setOrientation(LinearLayout.VERTICAL);
        root.addView(listView);

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(0xFFFBFAF7);
        scroll.addView(root, new ScrollView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return scroll;
    }

    private SharedPreferences prefs() {
        return getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    private List<Long> ids() {
        Set<Long> ids = new LinkedHashSet<>();
        for (String raw : prefs().getString(KEY_IDS, "").split(",")) {
            if (raw.trim().isEmpty()) continue;
            try { ids.add(Long.parseLong(raw.trim())); } catch (NumberFormatException ignored) { }
        }
        return new ArrayList<>(ids);
    }

    private void saveIds(List<Long> ids) {
        StringBuilder builder = new StringBuilder();
        for (long id : ids) {
            if (builder.length() > 0) builder.append(',');
            builder.append(id);
        }
        prefs().edit().putString(KEY_IDS, builder.toString()).apply();
    }

    private void enqueue() {
        String typed = urlField.getText() == null ? "" : urlField.getText().toString();
        String url = Links.clean(typed);
        if (url == null) {
            statusView.setText("That does not look like a web address. Paste the full link.");
            return;
        }
        String name = Links.fileName(url);
        try {
            DownloadManager.Request request = new DownloadManager.Request(Uri.parse(url));
            request.setTitle(name);
            request.setDescription(url);
            request.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);
            request.setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, name);
            DownloadManager manager = (DownloadManager) getSystemService(DOWNLOAD_SERVICE);
            long id = manager.enqueue(request);
            List<Long> ids = ids();
            ids.add(id);
            saveIds(ids);
            urlField.setText("");
            statusView.setText("Queued " + name + ".");
            refresh();
        } catch (Exception e) {
            statusView.setText("Could not queue that link: " + e.getClass().getSimpleName());
        }
    }

    private void refresh() {
        List<Long> ids = ids();
        if (ids.isEmpty()) {
            renderRows(new ArrayList<Row>());
            return;
        }
        List<Row> rows = new ArrayList<>();
        DownloadManager manager = (DownloadManager) getSystemService(DOWNLOAD_SERVICE);
        long[] filter = new long[ids.size()];
        for (int i = 0; i < ids.size(); i++) filter[i] = ids.get(i);
        Cursor cursor = manager.query(new DownloadManager.Query().setFilterById(filter));
        if (cursor != null) {
            try {
                while (cursor.moveToNext()) {
                    long id = cursor.getLong(cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_ID));
                    String title = cursor.getString(cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_TITLE));
                    long done = cursor.getLong(cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_BYTES_DOWNLOADED_SO_FAR));
                    long total = cursor.getLong(cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_TOTAL_SIZE_BYTES));
                    int status = cursor.getInt(cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_STATUS));
                    int reasonIndex = cursor.getColumnIndex(DownloadManager.COLUMN_REASON);
                    String reason = reasonIndex >= 0 && status == DownloadManager.STATUS_FAILED
                            ? "reason " + cursor.getInt(reasonIndex) : null;
                    rows.add(new Row(id, title == null ? "download" : title, done, total, status, reason));
                }
            } finally {
                cursor.close();
            }
        }
        renderRows(rows);
    }

    /** Package-private so the Robolectric test can render real rows without a download manager. */
    void renderRows(List<Row> rows) {
        listView.removeAllViews();
        if (rows.isEmpty()) {
            TextView empty = new TextView(this);
            empty.setText("Nothing in the queue yet.");
            empty.setTextSize(13);
            empty.setTextColor(0xFF8A8F96);
            empty.setPadding(0, dp(12), 0, 0);
            listView.addView(empty);
            return;
        }
        for (final Row row : rows) {
            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setBackgroundColor(0xFFFFFFFF);
            card.setPadding(dp(12), dp(10), dp(12), dp(10));
            LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            cardParams.bottomMargin = dp(8);
            listView.addView(card, cardParams);

            TextView name = new TextView(this);
            name.setText(row.title);
            name.setTextSize(14);
            name.setTextColor(0xFF16202A);
            card.addView(name);

            TextView meta = new TextView(this);
            String progress = Links.percent(row.done, row.total) + "  \u00b7  "
                    + Links.humanBytes(row.done) + " of " + Links.humanBytes(row.total)
                    + "  \u00b7  " + Links.stateName(row.status);
            if (row.reason != null) progress += "  \u00b7  " + row.reason;
            meta.setText(progress);
            meta.setTextSize(12);
            meta.setTextColor(0xFF6B6F76);
            card.addView(meta);

            LinearLayout actions = new LinearLayout(this);
            actions.setOrientation(LinearLayout.HORIZONTAL);
            actions.setPadding(0, dp(6), 0, 0);
            card.addView(actions);

            if (row.status == DownloadManager.STATUS_SUCCESSFUL) {
                actions.addView(small("Open", new View.OnClickListener() {
                    @Override public void onClick(View v) { open(row.id); }
                }));
            }
            actions.addView(small("Remove", new View.OnClickListener() {
                @Override public void onClick(View v) { remove(row.id); }
            }));
        }
    }

    private Button small(String caption, View.OnClickListener listener) {
        Button button = new Button(this);
        button.setText(caption);
        button.setAllCaps(false);
        button.setTextSize(12);
        button.setOnClickListener(listener);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.rightMargin = dp(8);
        button.setLayoutParams(params);
        return button;
    }

    private void open(long id) {
        DownloadManager manager = (DownloadManager) getSystemService(DOWNLOAD_SERVICE);
        Uri uri = manager.getUriForDownloadedFile(id);
        if (uri == null) {
            statusView.setText("That file is no longer on this phone.");
            return;
        }
        String mime = manager.getMimeTypeForDownloadedFile(id);
        Intent intent = new Intent(Intent.ACTION_VIEW);
        intent.setDataAndType(uri, mime != null ? mime : MimeTypeMap.getSingleton()
                .getMimeTypeFromExtension(MimeTypeMap.getFileExtensionFromUrl(uri.toString())));
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        try {
            startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(this, "No app can open that file", Toast.LENGTH_SHORT).show();
        }
    }

    private void remove(long id) {
        DownloadManager manager = (DownloadManager) getSystemService(DOWNLOAD_SERVICE);
        manager.remove(id);
        List<Long> ids = ids();
        ids.remove(id);
        saveIds(ids);
        refresh();
    }
}
