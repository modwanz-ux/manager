package com.modwanz.manager;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.ListView;
import android.widget.LinearLayout;
import android.widget.ImageView;
import android.widget.ScrollView;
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

import android.view.ContextThemeWrapper;
import android.content.ContentValues;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.media.MediaScannerConnection;
import android.os.Environment;
import android.provider.MediaStore;
import java.io.OutputStream;
import android.view.View;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;

import java.io.File;
import java.io.FileOutputStream;
import android.net.Uri;
import android.app.ProgressDialog;

import android.Manifest;
import android.os.Build;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

public class MainActivity extends Activity {

	ListView listView;
	ScrollView mainScroll;
	AppAdapter adapter;
	ArrayList<AppModel> list = new ArrayList<>();

	SwipeRefreshLayout swipeRefresh;
	private BroadcastReceiver packageReceiver;
	private boolean isPackageReceiverRegistered = false;

	private static final String PREF_NAME = "modwanz_pref";
	private static final String KEY_FIRST = "first_open";

	String JSON_URL = "https://raw.githubusercontent.com/modwanz-ux/manager/refs/heads/main/crew.json";
	String UPDATE_JSON = "https://raw.githubusercontent.com/modwanz-ux/manager/refs/heads/main/update.json";

	@Override
	protected void onCreate(Bundle savedInstanceState) {
		setTheme(android.R.style.Theme_DeviceDefault_NoActionBar);
		super.onCreate(savedInstanceState);

		setContentView(R.layout.activity_main);

		listView = (ListView) findViewById(R.id.listApps);
		mainScroll = (ScrollView) findViewById(R.id.mainScroll);
		swipeRefresh = (SwipeRefreshLayout) findViewById(R.id.swipeRefresh);

		setupReferenceLayoutUI();
		UpdateNotifier.ensureChannel(this);
		requestNotificationPermission();

		if (swipeRefresh != null) {
			swipeRefresh.setOnChildScrollUpCallback(new SwipeRefreshLayout.OnChildScrollUpCallback() {
				@Override
				public boolean canChildScrollUp(SwipeRefreshLayout parent, View child) {
					return mainScroll != null && mainScroll.getScrollY() > 0;
				}
			});

			swipeRefresh.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
				@Override
				public void onRefresh() {
					refreshInstalledStatesSmooth(null, true);
					new LoadJSON().executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR, JSON_URL);
				}
			});
		}

		adapter = new AppAdapter(this, list);
		if (listView != null) {
			listView.setAdapter(adapter);
		}

		registerPackageChangeReceiver();
		showWelcomeDialog();

		new LoadJSON().executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR, JSON_URL);
		new CheckManagerUpdate(true).executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR, UPDATE_JSON);
	}

	private void registerPackageChangeReceiver() {
		if (isPackageReceiverRegistered) return;
		packageReceiver = new BroadcastReceiver() {
			@Override
			public void onReceive(Context context, Intent intent) {
				if (intent == null) return;
				final String changedPkg = (intent.getData() != null)
						? intent.getData().getSchemeSpecificPart()
						: null;
				runOnUiThread(new Runnable() {
					@Override
					public void run() {
						refreshInstalledStatesSmooth(changedPkg, true);
					}
				});
			}
		};

		IntentFilter filter = new IntentFilter();
		filter.addAction(Intent.ACTION_PACKAGE_REMOVED);
		filter.addAction(Intent.ACTION_PACKAGE_ADDED);
		filter.addAction(Intent.ACTION_PACKAGE_REPLACED);
		filter.addAction(Intent.ACTION_PACKAGE_CHANGED);
		filter.addDataScheme("package");

		registerReceiver(packageReceiver, filter);
		isPackageReceiverRegistered = true;
	}

	@Override
	protected void onDestroy() {
		if (isPackageReceiverRegistered && packageReceiver != null) {
			try {
				unregisterReceiver(packageReceiver);
			} catch (Exception ignored) {}
			isPackageReceiverRegistered = false;
		}
		super.onDestroy();
	}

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
			new AlertDialog.Builder(this, ThemeHelper.getDialogTheme(this))
				.setTitle(LangHelper.t(this, "Selamat datang", "Welcome"))
				.setMessage(LangHelper.t(this,
					"Pastikan Anda mengunduh aplikasi ini dari modwanz.blogspot.com, server Discord Modwanz, atau Modwanz GitHub.",
					"Make sure you download this app from modwanz.blogspot.com, the Modwanz Discord server, or Modwanz GitHub."))
				.setPositiveButton(LangHelper.t(this, "TUTUP", "CLOSE"), new android.content.DialogInterface.OnClickListener() {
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
		localizeMenu(menu);
		return true;
	}

	private void localizeMenu(Menu menu) {
		if (menu == null) return;
		MenuItem miSettings = menu.findItem(R.id.menu_settings);
		MenuItem miUpdate = menu.findItem(R.id.menu_update);
		MenuItem miAbout = menu.findItem(R.id.menu_about);
		MenuItem miLogs = menu.findItem(R.id.menu_logs);
		if (miSettings != null) miSettings.setTitle(LangHelper.t(this, "Pengaturan", "Settings"));
		if (miUpdate != null) miUpdate.setTitle(LangHelper.t(this, "Perbarui Manager", "Update Manager"));
		if (miAbout != null) miAbout.setTitle(LangHelper.t(this, "Tentang", "About"));
		if (miLogs != null) miLogs.setTitle(LangHelper.t(this, "Logs", "Logs"));
	}

	@Override
	public boolean onOptionsItemSelected(MenuItem item) {
		switch (item.getItemId()) {
			case R.id.menu_settings:
				Intent s = new Intent(MainActivity.this, SettingsActivity.class);
				startActivity(s);
				return true;

			case R.id.menu_update:
				Toast.makeText(this, LangHelper.t(this, "Memeriksa pembaruan...", "Checking for updates..."), Toast.LENGTH_SHORT).show();
				new CheckManagerUpdate().executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR, UPDATE_JSON);
				if (swipeRefresh != null) {
					swipeRefresh.setRefreshing(true);
				}
				new LoadJSON().executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR, JSON_URL);
				return true;

			case R.id.menu_about:
				Intent i = new Intent(MainActivity.this, TentangActivity.class);
				startActivity(i);
				return true;

			case R.id.menu_logs:
				Toast.makeText(this, LangHelper.t(this, "Menampilkan logs...", "Opening logs..."), Toast.LENGTH_SHORT).show();
				Intent logsIntent = new Intent(MainActivity.this, LogsActivity.class);
				startActivity(logsIntent);
				return true;

			default:
				return super.onOptionsItemSelected(item);
		}
	}

	private String getInstalledVersion(String pkg) {
		try {
			return getPackageManager().getPackageInfo(pkg, 0).versionName;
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

	class DownloadAPK extends AsyncTask<String, Integer, File> {
		ProgressDialog dialog;

		protected void onPreExecute() {
			dialog = new ProgressDialog(MainActivity.this);
			dialog.setTitle(LangHelper.t(MainActivity.this, "Mengunduh Update", "Downloading Update"));
			dialog.setMessage(LangHelper.t(MainActivity.this, "Sedang mendownload...", "Downloading..."));
			dialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
			dialog.setMax(100);
			dialog.setCancelable(false);
			dialog.show();
		}

		protected File doInBackground(String... urls) {
			HttpURLConnection c = null;
			InputStream is = null;
			FileOutputStream fos = null;
			try {
				URL url = new URL(urls[0]);
				c = (HttpURLConnection) url.openConnection();
				c.setConnectTimeout(10000);
				c.setReadTimeout(15000);
				c.connect();

				int length = c.getContentLength();
				if (length <= 0) length = 1;

				is = c.getInputStream();
				File file = new File(getExternalFilesDir(null), "update.apk");
				fos = new FileOutputStream(file);

				byte[] buffer = new byte[8192];
				int len;
				long total = 0;
				int lastProgress = -1;

				while ((len = is.read(buffer)) != -1) {
					total += len;
					fos.write(buffer, 0, len);
					int progress = (int) ((total * 100) / length);
					if (progress != lastProgress) {
						lastProgress = progress;
						publishProgress(progress);
					}
				}
				fos.flush();
				return file;
			} catch (Exception e) {
				e.printStackTrace();
				return null;
			} finally {
				try { if (fos != null) fos.close(); } catch (Exception ignored) {}
				try { if (is != null) is.close(); } catch (Exception ignored) {}
				try { if (c != null) c.disconnect(); } catch (Exception ignored) {}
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
				Toast.makeText(MainActivity.this, LangHelper.t(MainActivity.this, "Download gagal", "Download failed"), Toast.LENGTH_LONG).show();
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
			Toast.makeText(this, LangHelper.t(this, "Tidak dapat membuka installer APK", "Unable to open APK installer"), Toast.LENGTH_LONG).show();
			e.printStackTrace();
		}
	}

	class CheckManagerUpdate extends AsyncTask<String, Void, String> {
		boolean silent = false;
		CheckManagerUpdate() {}
		CheckManagerUpdate(boolean silent) { this.silent = silent; }
		protected String doInBackground(String... urls) {
			HttpURLConnection c = null;
			BufferedReader br = null;
			try {
				String sep = urls[0].contains("?") ? "&" : "?";
				URL url = new URL(urls[0] + sep + "t=" + System.currentTimeMillis());
				c = (HttpURLConnection) url.openConnection();
				c.setUseCaches(false);
				c.setRequestProperty("Cache-Control", "no-cache");
				c.setConnectTimeout(8000);
				c.setReadTimeout(8000);
				br = new BufferedReader(new InputStreamReader(c.getInputStream(), "UTF-8"));
				StringBuilder sb = new StringBuilder();
				String line;
				while ((line = br.readLine()) != null) sb.append(line);
				return sb.toString();
			} catch (Exception e) {
				return null;
			} finally {
				try { if (br != null) br.close(); } catch (Exception ignored) {}
				try { if (c != null) c.disconnect(); } catch (Exception ignored) {}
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

				if (enableUpdate && serverVersion > currentVersion) {
					new AlertDialog.Builder(MainActivity.this, ThemeHelper.getDialogTheme(MainActivity.this))
						.setTitle(title)
						.setMessage(changelog)
						.setPositiveButton("Update", new android.content.DialogInterface.OnClickListener() {
							public void onClick(android.content.DialogInterface d, int w) {
								new DownloadAPK().executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR, apk);
							}
						})
						.setNegativeButton(LangHelper.t(MainActivity.this, "Tutup", "Close"), null)
						.show();
				} else if (!silent) {
					new AlertDialog.Builder(MainActivity.this, ThemeHelper.getDialogTheme(MainActivity.this))
						.setTitle("Modwanz Manager")
						.setMessage(LangHelper.t(MainActivity.this, "Anda telah menggunakan versi terbaru aplikasi.", "You are already using the latest version."))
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
			HttpURLConnection c = null;
			BufferedReader br = null;
			try {
				String sep = urls[0].contains("?") ? "&" : "?";
				URL url = new URL(urls[0] + sep + "t=" + System.currentTimeMillis());
				c = (HttpURLConnection) url.openConnection();
				c.setUseCaches(false);
				c.setRequestProperty("Cache-Control", "no-cache");
				c.setConnectTimeout(8000);
				c.setReadTimeout(8000);
				br = new BufferedReader(new InputStreamReader(c.getInputStream(), "UTF-8"));
				StringBuilder sb = new StringBuilder();
				String line;
				while ((line = br.readLine()) != null) {
					sb.append(line);
				}
				return sb.toString();
			} catch (Exception e) {
				return null;
			} finally {
				try { if (br != null) br.close(); } catch (Exception ignored) {}
				try { if (c != null) c.disconnect(); } catch (Exception ignored) {}
			}
		}

		protected void onPostExecute(String json) {
			if (swipeRefresh != null) {
				swipeRefresh.setRefreshing(false);
			}

			if (json == null) {
				Toast.makeText(MainActivity.this, LangHelper.t(MainActivity.this, "Gagal memuat data!", "Failed to load data!"), Toast.LENGTH_SHORT).show();
				return;
			}

			try {
				JSONObject root = new JSONObject(json);
				if (!root.has("apps")) {
					Toast.makeText(MainActivity.this, LangHelper.t(MainActivity.this, "JSON tidak mengandung 'apps'", "JSON does not contain 'apps'"), Toast.LENGTH_SHORT).show();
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
		LinearLayout container = findViewById(R.id.appsContainer);
		if (container != null && adapter != null && container.getChildCount() == list.size() && !list.isEmpty()) {
			for (int i = 0; i < container.getChildCount(); i++) {
				View child = container.getChildAt(i);
				adapter.applyThemeToCard(child);
				adapter.updateCardStateSmooth(child, list.get(i), true);
			}
		} else {
			renderAppsAccordion();
		}
		UpdateNotifier.syncValoraNotification(this, false);
	}

	@Override
	protected void onStop() {
		super.onStop();
		UpdateNotifier.syncValoraNotification(this, false);
	}

	private void refreshInstalledStatesSmooth(String changedPkg, boolean animate) {
		LinearLayout container = findViewById(R.id.appsContainer);
		if (container == null || adapter == null || list.isEmpty()) return;

		int count = Math.min(container.getChildCount(), list.size());
		for (int i = 0; i < count; i++) {
			AppModel m = list.get(i);
			if (changedPkg == null || (m.packageName != null && m.packageName.equals(changedPkg))) {
				adapter.updateCardStateSmooth(container.getChildAt(i), m, animate);
			}
		}
		checkAppUpdatesForNotification();
	}

	private void setupReferenceLayoutUI() {
		ImageView btnOverflow = findViewById(R.id.btnOverflow);
		if (btnOverflow != null) {
			btnOverflow.setOnClickListener(new View.OnClickListener() {
				@Override
				public void onClick(View v) {
					Context wrapper = new ContextThemeWrapper(MainActivity.this, ThemeHelper.getPopupTheme(MainActivity.this));
					PopupMenu popup = new PopupMenu(wrapper, v);
					popup.getMenuInflater().inflate(R.menu.main_menu, popup.getMenu());
					localizeMenu(popup.getMenu());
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

		View cardDana = findViewById(R.id.cardDana);
		if (cardDana != null) {
			cardDana.setOnClickListener(new View.OnClickListener() {
				@Override
				public void onClick(View v) {
					showSupportQrDialog(false);
				}
			});
		}
		View cardPaypal = findViewById(R.id.cardPaypal);
		if (cardPaypal != null) {
			cardPaypal.setOnClickListener(new View.OnClickListener() {
				@Override
				public void onClick(View v) {
					showSupportQrDialog(true);
				}
			});
		}
		bindLink(R.id.tileInstagram, "https://instagram.com/modwanz");
		bindLink(R.id.tileTelegram, "https://t.me/modwanz");
		bindLink(R.id.tileWhatsapp, "https://whatsapp.com/channel/0029VbCTXxT0VycBrYm8cN3m");
		bindLink(R.id.tileFacebook, "https://facebook.com/modwanz");

		applyThemeColors();
	}

	private void bindLink(int viewId, final String url) {
		View v = findViewById(viewId);
		if (v != null) {
			v.setOnClickListener(new View.OnClickListener() {
				@Override
				public void onClick(View view) {
					LinkHelper.openUrl(MainActivity.this, url);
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

		TextView tvHeader = findViewById(R.id.tvHeader);
		TextView tvSupportHeader = findViewById(R.id.tvSupportHeader);
		TextView tvSocialHeader = findViewById(R.id.tvSocialHeader);
		if (tvHeader != null) {
			tvHeader.setText(LangHelper.t(this, "APLIKASI", "APPS"));
			tvHeader.setTextColor(accent);
		}
		if (tvSupportHeader != null) {
			tvSupportHeader.setText(LangHelper.t(this, "DUKUNG PENGEMBANG", "SUPPORT DEVELOPER"));
			tvSupportHeader.setTextColor(accent);
		}
		if (tvSocialHeader != null) {
			tvSocialHeader.setText(LangHelper.t(this, "MEDIA SOSIAL", "SOCIAL MEDIA"));
			tvSocialHeader.setTextColor(accent);
		}

		int[] tiles = new int[]{
			R.id.tileInstagram, R.id.tileTelegram, R.id.tileWhatsapp, R.id.tileFacebook,
			R.id.cardDana, R.id.cardPaypal
		};
		for (int id : tiles) {
			View tile = findViewById(id);
			if (tile != null) ThemeHelper.applyCardSurface(tile, this);
		}

		int tileIconColor = ThemeHelper.useAccentTileIcons(this) ? accent : primaryTxt;
		int[] iconIds = new int[]{
			R.id.ivInstagram, R.id.ivTelegram, R.id.ivWhatsapp, R.id.ivFacebook,
			R.id.ivDana, R.id.ivPaypal
		};
		for (int id : iconIds) {
			ImageView iv = findViewById(id);
			if (iv != null) iv.setColorFilter(tileIconColor);
		}



		if (swipeRefresh != null) {
			swipeRefresh.setColorSchemeColors(accent);
			swipeRefresh.setProgressBackgroundColorSchemeColor(card);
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

	private void showSupportQrDialog(final boolean isPaypal) {
		View view = getLayoutInflater().inflate(R.layout.dialog_traktir_kopi, null);

		boolean lightMode = ThemeHelper.isLightMode(this);
		int primaryTxt = ThemeHelper.getPrimaryTextColor(this);
		int secondaryTxt = ThemeHelper.getSecondaryTextColor(this);
		float d = getResources().getDisplayMetrics().density;

		final int qrResId = isPaypal ? R.drawable.qr_paypal : R.drawable.qris_dana;
		final String filePrefix = isPaypal ? "QR_PAYPAL_MODWANZ" : "QRIS_DANA_MODWANZ";

		View rootDlg = view.findViewById(R.id.rootQrisDialog);
		if (rootDlg != null) {
			rootDlg.setBackground(ThemeHelper.createDialogDrawable(this));
		}

		View cardFrame = view.findViewById(R.id.cardQrisFrame);
		if (cardFrame != null) {
			cardFrame.setBackground(ThemeHelper.createRoundedDrawable(Color.WHITE, 16f, this));
		}

		ImageView ivQr = view.findViewById(R.id.ivQrisImage);
		if (ivQr != null) {
			ivQr.setImageResource(qrResId);
		}

		TextView tvTitle = view.findViewById(R.id.tvQrisTitle);
		TextView tvMerchantLabel = view.findViewById(R.id.tvMerchantLabel);
		TextView tvMerchantName = view.findViewById(R.id.tvMerchantName);
		TextView tvDesc = view.findViewById(R.id.tvQrisDesc);
		TextView btnSave = view.findViewById(R.id.btnSaveQris);
		TextView btnShare = view.findViewById(R.id.btnShareQris);
		TextView tvFooter = view.findViewById(R.id.tvQrisFooter);

		if (tvTitle != null) {
			tvTitle.setText(isPaypal
				? LangHelper.t(this, "Dukung via PayPal", "Support via PayPal")
				: LangHelper.t(this, "Dukung via DANA", "Support via DANA"));
			tvTitle.setTextColor(primaryTxt);
		}
		if (tvMerchantLabel != null) {
			tvMerchantLabel.setText(isPaypal
				? LangHelper.t(this, "Akun PayPal", "PayPal account")
				: LangHelper.t(this, "Nama merchant", "Merchant name"));
			tvMerchantLabel.setTextColor(secondaryTxt);
		}
		if (tvMerchantName != null) {
			tvMerchantName.setText(isPaypal ? "Ridwan Zaelani" : "MODWANZ");
			tvMerchantName.setTextColor(primaryTxt);
		}
		if (tvDesc != null) {
			tvDesc.setText(isPaypal
				? LangHelper.t(this,
					"Pindai dengan aplikasi PayPal. Nominal bebas.",
					"Scan with the PayPal app. Any amount.")
				: LangHelper.t(this,
					"Pindai dengan DANA, e-wallet, atau m-banking. Nominal bebas.",
					"Scan with DANA, e-wallet, or m-banking. Any amount."));
			tvDesc.setTextColor(secondaryTxt);
		}
		if (tvFooter != null) {
			tvFooter.setText(LangHelper.t(this,
				"Sukarela, semua fitur tetap gratis.",
				"Voluntary, all features remain free."));
			tvFooter.setTextColor(secondaryTxt);
		}

		if (btnSave != null) {
			btnSave.setText(isPaypal
				? LangHelper.t(this, "Simpan QR", "Save QR")
				: LangHelper.t(this, "Simpan QRIS", "Save QRIS"));
			btnSave.setTextColor(primaryTxt);
			GradientDrawable outline = new GradientDrawable();
			outline.setColor(Color.TRANSPARENT);
			outline.setCornerRadius(22f * d);
			outline.setStroke((int) Math.max(1, 1.2f * d), ThemeHelper.getDividerColor(this));
			btnSave.setBackground(outline);
			btnSave.setOnClickListener(new View.OnClickListener() {
				@Override
				public void onClick(View v) {
					saveQrToGallery(qrResId, filePrefix);
				}
			});
		}

		if (btnShare != null) {
			btnShare.setText(LangHelper.t(this, "Bagikan", "Share"));
			int solidBg = lightMode ? Color.parseColor("#181818") : Color.parseColor("#FFFFFF");
			int solidTxt = lightMode ? Color.parseColor("#FFFFFF") : Color.parseColor("#141414");
			btnShare.setTextColor(solidTxt);
			btnShare.setBackground(ThemeHelper.createRoundedDrawable(solidBg, 22f, this));
			btnShare.setOnClickListener(new View.OnClickListener() {
				@Override
				public void onClick(View v) {
					shareQrImage(qrResId, filePrefix, isPaypal);
				}
			});
		}

		AlertDialog dialog = new AlertDialog.Builder(this)
			.setView(view)
			.setCancelable(true)
			.create();
		dialog.show();
		if (dialog.getWindow() != null) {
			dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
			int width = (int) (328 * d);
			dialog.getWindow().setLayout(width, android.view.ViewGroup.LayoutParams.WRAP_CONTENT);
		}
	}

	private void saveQrToGallery(int resId, String filePrefix) {
		try {
			Bitmap bmp = BitmapFactory.decodeResource(getResources(), resId);
			if (bmp == null) {
				Toast.makeText(this, LangHelper.t(this, "Gagal memuat gambar QR", "Failed to load QR image"), Toast.LENGTH_SHORT).show();
				return;
			}
			String fileName = filePrefix + "_" + System.currentTimeMillis() + ".png";

			if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
				ContentValues values = new ContentValues();
				values.put(MediaStore.Images.Media.DISPLAY_NAME, fileName);
				values.put(MediaStore.Images.Media.MIME_TYPE, "image/png");
				values.put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/Modwanz");
				Uri uri = getContentResolver().insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values);
				if (uri != null) {
					OutputStream os = getContentResolver().openOutputStream(uri);
					if (os != null) {
						bmp.compress(Bitmap.CompressFormat.PNG, 100, os);
						os.flush();
						os.close();
					}
				}
			} else {
				File dir = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES), "Modwanz");
				if (!dir.exists()) dir.mkdirs();
				File outFile = new File(dir, fileName);
				FileOutputStream fos = new FileOutputStream(outFile);
				bmp.compress(Bitmap.CompressFormat.PNG, 100, fos);
				fos.flush();
				fos.close();
				MediaScannerConnection.scanFile(this, new String[]{outFile.getAbsolutePath()}, new String[]{"image/png"}, null);
			}

			Toast.makeText(this,
				LangHelper.t(this, "QR berhasil disimpan ke Galeri", "QR saved to Gallery"),
				Toast.LENGTH_SHORT).show();
		} catch (Exception e) {
			Toast.makeText(this,
				LangHelper.t(this, "Gagal menyimpan QR", "Failed to save QR"),
				Toast.LENGTH_SHORT).show();
		}
	}

	private void shareQrImage(int resId, String filePrefix, boolean isPaypal) {
		try {
			Bitmap bmp = BitmapFactory.decodeResource(getResources(), resId);
			if (bmp == null) return;

			File outFile = new File(getExternalFilesDir(null), filePrefix + ".png");
			FileOutputStream fos = new FileOutputStream(outFile);
			bmp.compress(Bitmap.CompressFormat.PNG, 100, fos);
			fos.flush();
			fos.close();

			Uri uri = FileProvider.getUriForFile(this, getPackageName() + ".provider", outFile);
			Intent share = new Intent(Intent.ACTION_SEND);
			share.setType("image/png");
			share.putExtra(Intent.EXTRA_STREAM, uri);
			share.putExtra(Intent.EXTRA_TEXT, isPaypal
				? LangHelper.t(this, "Dukung Modwanz via PayPal (Ridwan Zaelani)", "Support Modwanz via PayPal (Ridwan Zaelani)")
				: LangHelper.t(this, "Dukung Modwanz via DANA / QRIS (MODWANZ)", "Support Modwanz via DANA / QRIS (MODWANZ)"));
			share.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
			startActivity(Intent.createChooser(share, LangHelper.t(this, "Bagikan QR", "Share QR")));
		} catch (Exception e) {
			Toast.makeText(this,
				LangHelper.t(this, "Gagal membagikan QR", "Failed to share QR"),
				Toast.LENGTH_SHORT).show();
		}
	}
}
