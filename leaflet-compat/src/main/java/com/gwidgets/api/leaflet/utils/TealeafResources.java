package com.gwidgets.api.leaflet.utils;

import elemental2.dom.DomGlobal;
import elemental2.dom.HTMLLinkElement;
import elemental2.dom.HTMLScriptElement;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.function.Consumer;
import jsinterop.base.Js;

/**
 * Loads the bundled Leaflet runtime, and optionally the MapLibre GL runtime with its Leaflet
 * adapter, once per asset URL.
 */
public final class TealeafResources {
  /** Relative to the host page; servlet WebJar hosting and static copies use the same layout. */
  public static final String DEFAULT_BASE_URL = "webjars/leaflet/1.9.4/dist/";

  public static final String DEFAULT_MAPLIBRE_BASE_URL = "webjars/maplibre-gl/5.16.0/dist/";

  public static final String DEFAULT_MAPLIBRE_LEAFLET_BASE_URL =
      "webjars/maplibre-gl-leaflet/0.1.4/dist/";

  private static final double TIMEOUT_MILLIS = 20000;

  private static final java.util.Map<String, Load> LOADS = new HashMap<>();

  private TealeafResources() {}

  /** Calls {@code ready} once both JavaScript and CSS are loaded, or {@code error} on failure. */
  public static void whenReady(Runnable ready, Consumer<String> error) {
    whenReady(DEFAULT_BASE_URL, ready, error);
  }

  /** Uses an asset directory containing leaflet.js, leaflet.css and the images directory. */
  public static void whenReady(String baseUrl, Runnable ready, Consumer<String> error) {
    String base = directory(baseUrl);
    loadStyle(
        base + "leaflet.css", () -> loadScript(base + "leaflet.js", "L", ready, error), error);
  }

  /**
   * Calls {@code ready} once Leaflet, MapLibre GL and the Leaflet adapter are loaded, or {@code
   * error}. MapLibre GL and its adapter require Leaflet because the adapter reads the {@code L}
   * global when it starts.
   */
  public static void whenMaplibreReady(Runnable ready, Consumer<String> error) {
    whenMaplibreReady(
        DEFAULT_BASE_URL,
        DEFAULT_MAPLIBRE_BASE_URL,
        DEFAULT_MAPLIBRE_LEAFLET_BASE_URL,
        ready,
        error);
  }

  /** Uses asset directories containing Leaflet, MapLibre GL and the Leaflet adapter bundles. */
  public static void whenMaplibreReady(
      String leafletBaseUrl,
      String mapLibreBaseUrl,
      String mapLibreLeafletBaseUrl,
      Runnable ready,
      Consumer<String> error) {
    String mapLibre = directory(mapLibreBaseUrl);
    String adapter = directory(mapLibreLeafletBaseUrl);
    whenReady(
        leafletBaseUrl,
        () ->
            loadStyle(
                mapLibre + "maplibre-gl.css",
                () ->
                    loadScript(
                        mapLibre + "maplibre-gl.js",
                        "maplibregl",
                        () ->
                            loadScript(
                                adapter + "leaflet-maplibre-gl.js", "L.maplibreGL", ready, error),
                        error),
                error),
        error);
  }

  private static String directory(String baseUrl) {
    if (baseUrl == null || baseUrl.isEmpty()) {
      throw new IllegalArgumentException("An asset directory is required");
    }
    return baseUrl.endsWith("/") ? baseUrl : baseUrl + "/";
  }

  private static void loadScript(
      String url, String global, Runnable ready, Consumer<String> error) {
    load(url, true, global, ready, error);
  }

  private static void loadStyle(String url, Runnable ready, Consumer<String> error) {
    load(url, false, null, ready, error);
  }

  private static void load(
      String url, boolean script, String global, Runnable ready, Consumer<String> error) {
    if (ready == null || error == null) {
      throw new IllegalArgumentException("Both callbacks are required");
    }
    Load load = LOADS.get(url);
    if (load == null) {
      load = new Load(url, script, global);
      LOADS.put(url, load);
      load.callbacks.add(new Callback(ready, error));
      load.start();
    } else if (load.ready) {
      ready.run();
    } else if (load.failed) {
      error.accept(load.error);
    } else {
      load.callbacks.add(new Callback(ready, error));
    }
  }

  private static boolean hasGlobal(String path) {
    Object value = Js.global();
    for (String part : path.split("\\.")) {
      if (value == null) return false;
      value = Js.asPropertyMap(value).get(part);
    }
    return value != null;
  }

  private static final class Callback {
    final Runnable ready;
    final Consumer<String> error;

    Callback(Runnable ready, Consumer<String> error) {
      this.ready = ready;
      this.error = error;
    }
  }

  private static final class Load {
    final String url;
    final boolean script;
    final String global;
    final List<Callback> callbacks = new ArrayList<>();
    HTMLLinkElement style;
    HTMLScriptElement scriptElement;
    boolean ready;
    boolean failed;
    String error;
    double timeout;

    Load(String url, boolean script, String global) {
      this.url = url;
      this.script = script;
      this.global = global;
    }

    void start() {
      timeout = DomGlobal.setTimeout(ignored -> fail("Timed out loading " + url), TIMEOUT_MILLIS);
      if (script && global != null && hasGlobal(global)) {
        complete();
        return;
      }
      if (script) {
        scriptElement = (HTMLScriptElement) DomGlobal.document.createElement("script");
        scriptElement.src = url;
        scriptElement.addEventListener(
            "load",
            event -> {
              if (global != null && !hasGlobal(global))
                fail("Script did not define " + global + ": " + url);
              else complete();
            });
        scriptElement.addEventListener("error", event -> fail("Could not load " + url));
        DomGlobal.document.head.appendChild(scriptElement);
      } else {
        style = (HTMLLinkElement) DomGlobal.document.createElement("link");
        style.rel = "stylesheet";
        style.href = url;
        style.addEventListener("load", event -> complete());
        style.addEventListener("error", event -> fail("Could not load " + url));
        DomGlobal.document.head.appendChild(style);
      }
    }

    void complete() {
      if (failed || ready) return;
      ready = true;
      DomGlobal.clearTimeout(timeout);
      List<Callback> pending = new ArrayList<>(callbacks);
      callbacks.clear();
      for (Callback callback : pending) callback.ready.run();
    }

    void fail(String message) {
      if (failed || ready) return;
      failed = true;
      error = message;
      DomGlobal.clearTimeout(timeout);
      if (style != null) style.remove();
      if (scriptElement != null) scriptElement.remove();
      LOADS.remove(url);
      List<Callback> pending = new ArrayList<>(callbacks);
      callbacks.clear();
      for (Callback callback : pending) callback.error.accept(message);
    }
  }
}
