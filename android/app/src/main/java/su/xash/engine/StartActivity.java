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
        File base = getExternalFilesDir(null);
        File done = new File(base, ".assets_ok");
        if (!done.exists()) {
          copy("valve", new File(base, "valve"));
          copy("cstrike", new File(base, "cstrike"));
          done.createNewFile();
        }
      } catch (IOException e) { throw new RuntimeException(e); }
      runOnUiThread(() -> {
        Intent i = new Intent(this, XashActivity.class);
        i.putExtra("argv", "-game cstrike +sv_lan 1 +maxplayers 8 +map de_dust2");
        i.putExtra("gamedir", "cstrike");
        i.putExtra("basedir", getExternalFilesDir(null).getAbsolutePath());
        i.putExtra("usevolume", true);
        startActivity(i);
        finish();
      });
    }).start();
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
        byte[] buf = new byte[1 << 16]; int n;
        while ((n = in.read(buf)) > 0) o.write(buf, 0, n);
      }
    }
  }
}
