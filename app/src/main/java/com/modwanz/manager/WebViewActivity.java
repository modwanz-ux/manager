package com.modwanz.manager;

import android.app.Activity;
import android.os.Bundle;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.webkit.WebSettings;
import android.content.Intent;
import android.net.Uri;

public class WebViewActivity extends Activity {

	WebView web;

	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);

		web = new WebView(this);
		setContentView(web);

		WebSettings settings = web.getSettings();
		settings.setJavaScriptEnabled(true);
		settings.setDomStorageEnabled(true);

		web.setWebViewClient(new WebViewClient(){

			@Override
			public boolean shouldOverrideUrlLoading(WebView view, String url){

				if(url.startsWith("intent://")){
					try{
						Intent intent = Intent.parseUri(url, Intent.URI_INTENT_SCHEME);
						startActivity(intent);
					}catch(Exception e){}
					return true;
				}

				if(url.startsWith("http://") || url.startsWith("https://")){
					view.loadUrl(url);
					return false;
				}

				try{
					Intent i = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
					startActivity(i);
				}catch(Exception e){}

				return true;
			}
		});

		String url = getIntent().getStringExtra("url");
		web.loadUrl(url);
	}

	@Override
	public void onBackPressed(){
		if(web.canGoBack()){
			web.goBack();
		}else{
			super.onBackPressed();
		}
	}
}