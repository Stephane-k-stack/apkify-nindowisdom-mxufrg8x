package com.apkify.nindowisdom

import android.annotation.SuppressLint
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Button
import android.widget.ProgressBar
import androidx.appcompat.app.AppCompatActivity
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout

private const val BADGE_SCRIPT = """
(function(){
  try {
    var CSS = '#lovable-badge,[id*="lovable-badge"],[class*="lovable-badge"],[id*="base44-badge"],[class*="base44-badge"],[class*="Base44Badge"],[class*="cursor-badge"],[class*="bolt-badge"],#__framer-badge-container,.w-webflow-badge{display:none !important;visibility:hidden !important;opacity:0 !important;pointer-events:none !important;}';
    var HOSTS = ['lovable.dev','lovable.app','lovableproject.com','base44.com','base44.app','cursor.com','cursor.sh','bolt.new','v0.dev','v0.app','replit.com','framer.com','webflow.com','squarespace.com','bubble.io','softr.io','glideapps.com'];
    var BRANDS = ['base 44','base44','lovable','cursor','bolt.new','v0.dev','replit','framer','webflow','squarespace','bubble.io','softr','glideapps'];
    var VERBS = ['made with','built with','edit with','created with','powered by','deploy with','published with','edit on','open in','cree avec','modifier avec','concu avec','criado com','hecho con'];

    function applyStyle(doc) {
      if (!doc || !doc.head) return;
      if (doc.getElementById('apkify-badge-style')) return;
      var style = doc.createElement('style');
      style.id = 'apkify-badge-style';
      style.textContent = CSS;
      doc.head.appendChild(style);
    }

    function hide(el) {
      el.style.setProperty('display', 'none', 'important');
      el.style.setProperty('visibility', 'hidden', 'important');
      el.style.setProperty('opacity', '0', 'important');
      el.style.setProperty('pointer-events', 'none', 'important');
    }

    function contains(list, text) {
      for (var i = 0; i < list.length; i++) {
        if (text.indexOf(list[i]) !== -1) return true;
      }
      return false;
    }

    function normalize(text) {
      return (text || '').toLowerCase().replace(/\s+/g, ' ').trim();
    }

    function isFloating(el) {
      var s = window.getComputedStyle(el);
      if (s.position !== 'fixed' && s.position !== 'sticky' && s.position !== 'absolute') return false;
      var r = el.getBoundingClientRect();
      if (r.width <= 0 || r.height <= 0) return false;
      if (r.width > 380 || r.height > 140) return false;
      return r.top > window.innerHeight * 0.35;
    }

    function scan() {
      applyStyle(document);

      var links = document.querySelectorAll('a[href]');
      for (var i = 0; i < links.length; i++) {
        var a = links[i];
        if (a.getAttribute('data-apkify-link') === '1') continue;
        a.setAttribute('data-apkify-link', '1');
        var href = (a.getAttribute('href') || '').toLowerCase();
        if (!contains(HOSTS, href)) continue;
        var label = normalize(a.textContent);
        var r = a.getBoundingClientRect();
        var small = r.width > 0 && r.width < 320 && r.height > 0 && r.height < 120;
        if (contains(VERBS, label) || small) hide(a);
      }

      var nodes = document.querySelectorAll('div, section, aside, footer, span, button, p');
      for (var j = 0; j < nodes.length; j++) {
        var el = nodes[j];
        if (el.getAttribute('data-apkify-el') === '1') continue;
        if (el.childElementCount > 8) continue;
        el.setAttribute('data-apkify-el', '1');
        var text = normalize(el.textContent);
        if (!text || text.length > 140) continue;
        if (!contains(BRANDS, text)) continue;
        if (!contains(VERBS, text)) continue;
        if (isFloating(el) || el.tagName === 'BUTTON') hide(el);
      }
    }

    var scheduled = false;
    function schedule() {
      if (scheduled) return;
      scheduled = true;
      setTimeout(function () { scheduled = false; scan(); }, 250);
    }

    function start() {
      scan();
      setTimeout(scan, 500);
      setTimeout(scan, 1500);
      setTimeout(scan, 3000);
      setTimeout(scan, 6000);
      if (window.MutationObserver) {
        try {
          new MutationObserver(schedule).observe(document.documentElement, { childList: true, subtree: true });
        } catch (e) {}
      }
    }

    if (document.readyState === 'loading') {
      document.addEventListener('DOMContentLoaded', start);
    } else {
      start();
    }
  } catch (e) {}
})();
"""

class MainActivity : AppCompatActivity() {

    private lateinit var webView: WebView
    private lateinit var progressBar: ProgressBar
    private lateinit var swipeRefresh: SwipeRefreshLayout
    private lateinit var offlineView: View
    private lateinit var retryButton: Button

    private val startUrl = "https://nindo-wisdom-path.base44.app/"
    private val mainHost: String = Uri.parse(startUrl).host ?: ""

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        webView = findViewById(R.id.webView)
        progressBar = findViewById(R.id.progressBar)
        swipeRefresh = findViewById(R.id.swipeRefresh)
        offlineView = findViewById(R.id.offlineView)
        retryButton = findViewById(R.id.retryButton)

        val settings = webView.settings
        settings.javaScriptEnabled = true
        settings.domStorageEnabled = true
        settings.cacheMode = WebSettings.LOAD_DEFAULT
        settings.loadWithOverviewMode = true
        settings.useWideViewPort = true
        settings.setSupportZoom(true)
        settings.builtInZoomControls = true
        settings.displayZoomControls = false
        settings.mediaPlaybackRequiresUserGesture = false

        swipeRefresh.isEnabled = true
        swipeRefresh.setOnRefreshListener {
            offlineView.visibility = View.GONE
            webView.visibility = View.VISIBLE
            webView.reload()
        }

        retryButton.setOnClickListener {
            offlineView.visibility = View.GONE
            webView.visibility = View.VISIBLE
            webView.loadUrl(startUrl)
        }

        webView.webChromeClient = object : WebChromeClient() {
            override fun onProgressChanged(view: WebView?, newProgress: Int) {
                progressBar.progress = newProgress
                progressBar.visibility = if (newProgress >= 100) View.GONE else View.VISIBLE
            }
        }

        webView.webViewClient = object : WebViewClient() {
            override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                super.onPageStarted(view, url, favicon)
                progressBar.visibility = View.VISIBLE
            }

            override fun onPageFinished(view: WebView?, url: String?) {
                super.onPageFinished(view, url)
                progressBar.visibility = View.GONE
                swipeRefresh.isRefreshing = false
                view?.evaluateJavascript(BADGE_SCRIPT, null)
            }

            override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                val target = request?.url ?: return false
                val scheme = target.scheme ?: return false
                if (scheme != "http" && scheme != "https") {
                    return openExternally(target)
                }
                val host = target.host ?: return false
                val isInternal = host == mainHost || host.endsWith("." + mainHost)
                if (!isInternal && true) {
                    return openExternally(target)
                }
                return false
            }

            override fun onReceivedError(view: WebView?, request: WebResourceRequest?, error: WebResourceError?) {
                super.onReceivedError(view, request, error)
                if (request?.isForMainFrame == true) {
                    offlineView.visibility = View.VISIBLE
                    swipeRefresh.isRefreshing = false
                    progressBar.visibility = View.GONE
                }
            }
        }

        webView.loadUrl(startUrl)
    }

    private fun openExternally(target: Uri): Boolean {
        return try {
            startActivity(Intent(Intent.ACTION_VIEW, target))
            true
        } catch (error: Exception) {
            false
        }
    }

    override fun onBackPressed() {
        if (webView.canGoBack()) {
            webView.goBack()
        } else {
            super.onBackPressed()
        }
    }

    override fun onDestroy() {
        webView.destroy()
        super.onDestroy()
    }
}
