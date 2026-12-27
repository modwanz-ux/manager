package com.modwanz.manager;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.content.Intent;
import android.os.Bundle;
import android.widget.ListView;
import android.os.AsyncTask;
import android.util.Log;
import android.widget.Toast;
import android.content.pm.PackageManager;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;

import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;
import androidx.core.content.FileProvider;

import android.graphics.Color;
import android.widget.AbsListView;
import android.view.View;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;

import java.io.File;
import java.io.FileOutputStream;
import android.net.Uri;
import android.app.ProgressDialog;

/* TAMBAHAN IMPORT UNTUK IZIN NOTIFIKASI */
import android.Manifest;
import android.os.Build;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

public class MainActivity extends Activity {

	ListView listView;
	AppAdapter adapter;
	ArrayList<AppModel> list = new ArrayList<>();

	SwipeRefreshLayout swipeRefresh;

	private static final String PREF_NAME = "modwanz_pref";
	private static final String KEY_FIRST = "first_open";

	String JSON_URL = "https://raw.githubusercontent.com/modwanz/modwanzmanager/refs/heads/main/crew.json";
	String UPDATE_JSON = "https://raw.githubusercontent.com/modwanz/modwanzmanager/refs/heads/main/update.json";

	@Override
	protected void onCreate(Bundle savedInstanceState) {

		setTheme(android.R.style.Theme_DeviceDefault);

		super.onCreate(savedInstanceState);
		setContentView(R.layout.activity_main);

		/* TAMBAHAN: MINTA IZIN NOTIFIKASI */
		requestNotificationPermission();

		listView = (ListView) findViewById(R.id.listApps);

		listView.setVerticalScrollBarEnabled(false);
		listView.setHorizontalScrollBarEnabled(false);
		listView.setOverScrollMode(ListView.OVER_SCROLL_NEVER);
		listView.setDivider(null);
		listView.setDividerHeight(0);
		listView.setFastScrollEnabled(false);
		listView.setScrollingCacheEnabled(false);

		swipeRefresh = (SwipeRefreshLayout) findViewById(R.id.swipeRefresh);

		swipeRefresh.setOnChildScrollUpCallback(new SwipeRefreshLayout.OnChildScrollUpCallback() {
			@Override
			public boolean canChildScrollUp(SwipeRefreshLayout parent, View child) {

				if (listView == null) return false;

				if (listView.getFirstVisiblePosition() > 0) return true;

				View firstChild = listView.getChildAt(0);

				if (firstChild == null) return false;

				return firstChild.getTop() < 0;
			}
		});

		listView.setOnScrollListener(new AbsListView.OnScrollListener() {

			@Override
			public void onScrollStateChanged(AbsListView view, int scrollState) {}

			@Override
			public void onScroll(AbsListView view, int firstVisibleItem,
								 int visibleItemCount, int totalItemCount) {

				boolean enable = false;

				if (listView != null && listView.getChildCount() > 0) {

					boolean firstItemVisible = firstVisibleItem == 0;
					boolean topOfFirstItemVisible = listView.getChildAt(0).getTop() == 0;

					enable = firstItemVisible && topOfFirstItemVisible;
				}

				swipeRefresh.setEnabled(enable);
			}
		});

		adapter = new AppAdapter(this, list);
		listView.setAdapter(adapter);

		showWelcomeDialog();

		swipeRefresh.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
			@Override
			public void onRefresh() {
				new LoadJSON().execute(JSON_URL);
			}
		});

		swipeRefresh.setColorSchemeResources(
			android.R.color.holo_blue_bright,
			android.R.color.holo_blue_light,
			android.R.color.holo_blue_dark
		);

		swipeRefresh.setProgressBackgroundColorSchemeColor(Color.TRANSPARENT);

		new LoadJSON().execute(JSON_URL);

		String openApp = getIntent().getStringExtra("open_app");

		if (openApp != null && adapter != null) {

			for (int i = 0; i < list.size(); i++) {

				if (list.get(i).name.equalsIgnoreCase(openApp)) {

					listView.smoothScrollToPosition(i);
					break;
				}
			}
		}
	}

	/* TAMBAHAN METHOD IZIN NOTIFIKASI */
	private void requestNotificationPermission() {

		if (Build.VERSION.SDK_INT >= 33) {

			if (ContextCompat.checkSelfPermission(
				this,
				Manifest.permission.POST_NOTIFICATIONS
			) != PackageManager.PERMISSION_GRANTED) {

				ActivityCompat.requestPermissions(
					this,
					new String[]{Manifest.permission.POST_NOTIFICATIONS},
					1001
				);
			}
		}
	}

	private void showWelcomeDialog() {

		SharedPreferences prefs = getSharedPreferences(PREF_NAME, MODE_PRIVATE);
		boolean first = prefs.getBoolean(KEY_FIRST, true);

		if (first) {

			new AlertDialog.Builder(this)
				.setTitle("Selamat datang")
				.setMessage("Pastikan Anda mengunduh aplikasi ini dari modwanz.blogspot.com, server Discord Modwanz, atau Modwanz GitHub.")
				.setPositiveButton("TUTUP", new android.content.DialogInterface.OnClickListener() {
					@Override
					public void onClick(android.content.DialogInterface dialog, int which) {
						dialog.dismiss();
					}
				})
				.setCancelable(false)
				.show();

			prefs.edit().putBoolean(KEY_FIRST, false).apply();
		}
	}

	@Override
	public boolean onCreateOptionsMenu(Menu menu) {
		MenuInflater inflater = getMenuInflater();
		inflater.inflate(R.menu.main_menu, menu);
		return true;
	}

	@Override
	public boolean onOptionsItemSelected(MenuItem item) {

		switch (item.getItemId()) {

			case R.id.menu_settings:
				Intent s = new Intent(MainActivity.this, SettingsActivity.class);
				startActivity(s);
				return true;

			case R.id.menu_update:

				Toast.makeText(this, "Memeriksa pembaruan...", Toast.LENGTH_SHORT).show();

				new CheckManagerUpdate().execute(UPDATE_JSON);

				if (swipeRefresh != null) {
					swipeRefresh.setRefreshing(true);
				}

				new LoadJSON().execute(JSON_URL);

				return true;

			case R.id.menu_about:
				Intent i = new Intent(MainActivity.this, TentangActivity.class);
				startActivity(i);
				return true;

			case R.id.menu_logs:

				Toast.makeText(this, "Menampilkan logs...", Toast.LENGTH_SHORT).show();
				Intent logsIntent = new Intent(MainActivity.this, LogsActivity.class);
				startActivity(logsIntent);

				return true;

			default:
				return super.onOptionsItemSelected(item);
		}
	}

	private String getInstalledVersion(String pkg) {

		try {
			return getPackageManager().getPackageInfo(pkg,0).versionName;
		} catch (Exception e) {
			return null;
		}
	}

	private void checkAppUpdatesForNotification() {

		for (AppModel m : list) {

			String installed = getInstalledVersion(m.packageName);

			UpdateNotifier.check(this, m, installed);
		}
	}

	/* SELURUH KODE ASLI DI BAWAH TETAP SAMA */

	class DownloadAPK extends AsyncTask<String, Integer, File> {

		ProgressDialog dialog;

		protected void onPreExecute() {

			dialog = new ProgressDialog(MainActivity.this);
			dialog.setTitle("Mengunduh Update");
			dialog.setMessage("Sedang mendownload...");
			dialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
			dialog.setMax(100);
			dialog.setCancelable(false);
			dialog.show();
		}

		protected File doInBackground(String... urls) {

			try {

				URL url = new URL(urls[0]);
				HttpURLConnection c = (HttpURLConnection) url.openConnection();
				c.connect();

				int length = c.getContentLength();
				if (length <= 0) length = 1;

				InputStream is = c.getInputStream();

				File file = new File(getExternalFilesDir(null), "update.apk");
				FileOutputStream fos = new FileOutputStream(file);

				byte[] buffer = new byte[4096];
				int len;
				long total = 0;

				while ((len = is.read(buffer)) != -1) {

					total += len;

					int progress = (int) ((total * 100) / length);
					publishProgress(progress);

					fos.write(buffer, 0, len);
				}

				fos.close();
				is.close();

				return file;

			} catch (Exception e) {

				e.printStackTrace();
				return null;
			}
		}

		protected void onProgressUpdate(Integer... values) {
			dialog.setProgress(values[0]);
		}

		protected void onPostExecute(File file) {

			dialog.dismiss();

			if (file != null && file.exists()) {

				installAPK(file);

			} else {

				Toast.makeText(MainActivity.this, "Download gagal", Toast.LENGTH_LONG).show();
			}
		}
	}

	private void installAPK(File file) {

		try {

			Uri uri = FileProvider.getUriForFile(
				this,
				getPackageName() + ".provider",
				file
			);

			Intent intent = new Intent(Intent.ACTION_VIEW);
			intent.setDataAndType(uri, "application/vnd.android.package-archive");
			intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
			intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);

			startActivity(intent);

		} catch (Exception e) {

			Toast.makeText(this, "Tidak dapat membuka installer APK", Toast.LENGTH_LONG).show();
			e.printStackTrace();
		}
	}

	class CheckManagerUpdate extends AsyncTask<String, Void, String> {
		protected String doInBackground(String... urls) {
			try {
				URL url = new URL(urls[0]);
				HttpURLConnection c = (HttpURLConnection) url.openConnection();
				c.connect();
				InputStream is = c.getInputStream();
				StringBuilder sb = new StringBuilder();
				int b;
				while ((b = is.read()) != -1) sb.append((char) b);
				is.close();
				return sb.toString();
			} catch (Exception e) {
				return null;
			}
		}

		protected void onPostExecute(String json) {

			if (json == null) return;

			try {

				JSONObject o = new JSONObject(json);

				boolean enableUpdate = o.getBoolean("enableUpdate");
				String title = o.getString("title");
				int serverVersion = o.getInt("versionCode");
				String changelog = o.getString("changelog");
				final String apk = o.getString("download");

				int currentVersion =
					getPackageManager().getPackageInfo(getPackageName(), 0).versionCode;

				if (enableUpdate && serverVersion != currentVersion) {

					new AlertDialog.Builder(MainActivity.this)
						.setTitle(title)
						.setMessage(changelog)
						.setPositiveButton("Update", new android.content.DialogInterface.OnClickListener() {
							public void onClick(android.content.DialogInterface d, int w) {

								new DownloadAPK().execute(apk);

							}
						})
						.setNegativeButton("Close", null)
						.show();

				} else {

					new AlertDialog.Builder(MainActivity.this)
						.setTitle("Modwanz Manager")
						.setMessage("Anda telah menggunakan versi terbaru aplikasi.")
						.setPositiveButton("OK", null)
						.show();
				}

			} catch (Exception e) {

				e.printStackTrace();
			}
		}
	}

	class LoadJSON extends AsyncTask<String, Void, String> {

		protected String doInBackground(String... urls) {

			try {

				URL url = new URL(urls[0]);
				HttpURLConnection c = (HttpURLConnection) url.openConnection();
				c.connect();

				InputStream is = c.getInputStream();

				StringBuilder sb = new StringBuilder();

				int b;
				while ((b = is.read()) != -1) {
					sb.append((char) b);
				}

				is.close();

				return sb.toString();

			} catch (Exception e) {

				return null;
			}
		}

		protected void onPostExecute(String json) {

			if (swipeRefresh != null) {
				swipeRefresh.setRefreshing(false);
			}

            if (json == null) {
                Toast.makeText(MainActivity.this, "Gagal memuat JSON!", Toast.LENGTH_LONG).show();
                return;
            }

			try {

				JSONObject root = new JSONObject(json);

                if (!root.has("apps")) {
                    Toast.makeText(MainActivity.this, "JSON tidak mengandung 'apps'", Toast.LENGTH_LONG).show();
                    return;
                }

				JSONArray arr = root.getJSONArray("apps");

				list.clear();

				for (int i = 0; i < arr.length(); i++) {

					JSONObject o = arr.getJSONObject(i);

					AppModel m = new AppModel(
						o.getString("name"),
						o.getString("description"),
						o.getString("latest"),
						"",
						o.getString("icon"),
						o.getString("apk"),
						o.getString("packageName"),
						o.getString("infoKey")
					);

					list.add(m);
				}

				adapter.notifyDataSetChanged();

				checkAppUpdatesForNotification();

			} catch (Exception e) {

				Log.e("JSON", e.toString());
			}
		}
	}
}