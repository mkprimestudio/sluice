package app.sluice;

import android.app.DownloadManager;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.view.View;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;
import org.robolectric.android.controller.ActivityController;

import java.io.FileOutputStream;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33, manifest = Config.NONE, qualifiers = "w360dp-h640dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class ScreenshotTest {

    private MainActivity start() {
        ActivityController<MainActivity> controller = Robolectric.buildActivity(MainActivity.class);
        MainActivity activity = controller.get();
        activity.setTheme(android.R.style.Theme_Material_Light_NoActionBar);
        controller.setup();
        return activity;
    }

    private Bitmap render(MainActivity activity, int width, int height, String path) throws Exception {
        View root = activity.getWindow().getDecorView();
        root.measure(View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(height, View.MeasureSpec.EXACTLY));
        root.layout(0, 0, width, height);
        Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        root.draw(canvas);
        FileOutputStream out = new FileOutputStream(path);
        bitmap.compress(Bitmap.CompressFormat.PNG, 100, out);
        out.close();
        return bitmap;
    }

    @Test
    public void emptyQueueRenders() throws Exception {
        MainActivity activity = start();
        assertNotNull(activity);
        Bitmap bitmap = render(activity, 1080, 1920, "/tmp/sluice-empty.png");
        assertEquals(1080, bitmap.getWidth());
        System.out.println("EMPTY_SCREENSHOT_WRITTEN");
    }

    @Test
    public void queueRenders() throws Exception {
        MainActivity activity = start();
        List<MainActivity.Row> rows = new ArrayList<>();
        rows.add(new MainActivity.Row(1, "spring-catalogue-2026.pdf",
                3_400_000, 7_500_000, DownloadManager.STATUS_RUNNING, null));
        rows.add(new MainActivity.Row(2, "site-backup.zip",
                48_000_000, 48_000_000, DownloadManager.STATUS_SUCCESSFUL, null));
        rows.add(new MainActivity.Row(3, "invoice-scan.jpg",
                0, 0, DownloadManager.STATUS_FAILED, "reason 1006"));
        activity.renderRows(rows);
        Bitmap bitmap = render(activity, 1080, 1920, "/tmp/sluice-queue.png");
        assertEquals(1080, bitmap.getWidth());
        System.out.println("QUEUE_SCREENSHOT_WRITTEN");
    }
}
