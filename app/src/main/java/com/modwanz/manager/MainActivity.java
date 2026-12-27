package com.modwanz.manager;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.content.Intent;
import android.os.Bundle;
import android.widget.ListView;
import android.widget.LinearLayout;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.PopupMenu;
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

		setTheme(android.R.style.Theme_DeviceDefault_NoActionBar);

		super.onCreate(savedInstanceState);
		
		setContentView(R.layout.activity_main);
		setupReferenceLayoutUI();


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
			renderAppsAccordion();

				checkAppUpdatesForNotification();

			} catch (Exception e) {

				Log.e("JSON", e.toString());
			}
		}
	}

	@Override
	protected void onResume() {
		super.onResume();
		applyThemeColors();
		renderAppsAccordion();
	}

	private void setupReferenceLayoutUI() {
		ImageView btnOverflow = findViewById(R.id.btnOverflow);
		if (btnOverflow != null) {
			btnOverflow.setOnClickListener(new View.OnClickListener() {
				@Override
				public void onClick(View v) {
					PopupMenu popup = new PopupMenu(MainActivity.this, v);
					popup.getMenuInflater().inflate(R.menu.main_menu, popup.getMenu());
					popup.setOnMenuItemClickListener(new PopupMenu.OnMenuItemClickListener() {
						@Override
						public boolean onMenuItemClick(MenuItem item) {
							return onOptionsItemSelected(item);
						}
					});
					popup.show();
				}
			});
		}

		bindLink(R.id.cardSupport1, "https://modwanz.blogspot.com");
		bindLink(R.id.cardSupport2, "https://github.com/modwanz-ux/manager");
		bindLink(R.id.tileInstagram, "https://instagram.com/modwanz");
		bindLink(R.id.tileYoutube, "https://youtube.com/@modwanz");
		bindLink(R.id.tileGithub, "https://github.com/modwanz");
		bindLink(R.id.tileWeb, "https://modwanz.blogspot.com");
		bindLink(R.id.tileTelegram, "https://t.me/modwanz");
		bindLink(R.id.tileWhatsapp, "https://whatsapp.com/channel/0029VbCTXxT0VycBrYm8cN3m");
		bindLink(R.id.tileFacebook, "https://facebook.com/modwanz");

		View tileAbout = findViewById(R.id.tileAbout);
		if (tileAbout != null) {
			tileAbout.setOnClickListener(new View.OnClickListener() {
				@Override
				public void onClick(View v) {
					startActivity(new Intent(MainActivity.this, TentangActivity.class));
				}
			});
		}

		applyThemeColors();
	}

	private void bindLink(int viewId, final String url) {
		View v = findViewById(viewId);
		if (v != null) {
			v.setOnClickListener(new View.OnClickListener() {
				@Override
				public void onClick(View view) {
					try {
						startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
					} catch (Exception e) {
						Toast.makeText(MainActivity.this, "Tidak dapat membuka tautan", Toast.LENGTH_SHORT).show();
					}
				}
			});
		}
	}

	private void applyThemeColors() {
		ThemeHelper.applyStatusBar(this);
		int bg = ThemeHelper.getBgColor(this);
		int card = ThemeHelper.getCardColor(this);
		int primaryTxt = ThemeHelper.getPrimaryTextColor(this);
		int accent = ThemeHelper.getAccentColor(this);

		View root = findViewById(R.id.rootMain);
		if (root != null) root.setBackgroundColor(bg);

		TextView tvTitle = findViewById(R.id.tvAppBarTitle);
		if (tvTitle != null) tvTitle.setTextColor(primaryTxt);

		ImageView btnOverflow = findViewById(R.id.btnOverflow);
		if (btnOverflow != null) btnOverflow.setColorFilter(primaryTxt);

		int[] headers = new int[]{R.id.tvHeader, R.id.tvSupportHeader, R.id.tvSocialHeader};
		for (int id : headers) {
			TextView tv = findViewById(id);
			if (tv != null) tv.setTextColor(accent);
		}

		int[] tiles = new int[]{
			R.id.cardSupport1, R.id.cardSupport2,
			R.id.tileInstagram, R.id.tileYoutube, R.id.tileGithub, R.id.tileWeb,
			R.id.tileTelegram, R.id.tileWhatsapp, R.id.tileFacebook, R.id.tileAbout
		};
		for (int id : tiles) {
			View tile = findViewById(id);
			if (tile != null) tile.setBackground(ThemeHelper.createRoundedDrawable(card, 14f, this));
		}

		TextView s1 = findViewById(R.id.tvSupport1);
		TextView s2 = findViewById(R.id.tvSupport2);
		if (s1 != null) s1.setTextColor(primaryTxt);
		if (s2 != null) s2.setTextColor(primaryTxt);

		ImageView iv1 = findViewById(R.id.ivSupport1);
		ImageView iv2 = findViewById(R.id.ivSupport2);
		if (iv1 != null) iv1.setColorFilter(primaryTxt);
		if (iv2 != null) iv2.setColorFilter(primaryTxt);

		if (swipeRefresh != null) {
			swipeRefresh.setColorSchemeColors(accent);
		}
	}

	private void renderAppsAccordion() {
		LinearLayout container = findViewById(R.id.appsContainer);
		if (container == null || adapter == null) return;
		container.removeAllViews();
		for (int i = 0; i < adapter.getCount(); i++) {
			View itemView = adapter.getView(i, null, container);
			container.addView(itemView);
		}
	}

}
