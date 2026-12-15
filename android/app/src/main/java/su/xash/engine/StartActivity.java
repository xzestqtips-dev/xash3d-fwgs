package su.xash.engine;

import android.app.Activity;
import android.content.Intent;
import android.content.res.AssetManager;
import android.os.Bundle;
import java.io.*;

public class StartActivity extends Activity {
  @Override protected void onCreate(Bundle b) {
    super.onCreate(b);
    new Thread(() -> {
      try {
        File[] dirs = getExternalMediaDirs();
        File base = (dirs != null && dirs.length > 0 && dirs[0] != null) ? dirs[0] : getExternalFilesDir(null);
        base.mkdirs();
        for (String g : new String[]{"valve", "cstrike"}) {
          File out = new File(base, g);
          if (!out.exists() && hasAsset(g)) copy(g, out);
        }
      } catch (IOException e) {
      }
      runOnUiThread(() -> {
        startActivity(new Intent(this, MainActivity.class));
        finish();
      });
    }).start();
  }

  private boolean hasAsset(String p) {
    try {
      String[] k = getAssets().list(p);
      return k != null && k.length > 0;
    } catch (IOException e) {
      return false;
    }
  }

  private void copy(String path, File out) throws IOException {
    AssetManager am = getAssets();
    String[] kids = am.list(path);
    if (kids != null && kids.length > 0) {
      out.mkdirs();
      for (String k : kids) copy(path + "/" + k, new File(out, k));
    } else {
      try (InputStream in = am.open(path);
           OutputStream o = new FileOutputStream(out)) {
        byte[] buf = new byte[1 << 16];
        int n;
        while ((n = in.read(buf)) > 0) o.write(buf, 0, n);
      }
    }
  }
}
