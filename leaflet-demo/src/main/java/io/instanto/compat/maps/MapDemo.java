package io.instanto.compat.maps;

import com.gwidgets.api.leaflet.FeatureGroup;
import com.gwidgets.api.leaflet.L;
import com.gwidgets.api.leaflet.LatLng;
import com.gwidgets.api.leaflet.Layer;
import com.gwidgets.api.leaflet.Map;
import com.gwidgets.api.leaflet.MaplibreGL;
import com.gwidgets.api.leaflet.Marker;
import com.gwidgets.api.leaflet.Popup;
import com.gwidgets.api.leaflet.TileLayer;
import com.gwidgets.api.leaflet.events.Event;
import com.gwidgets.api.leaflet.events.EventCallback;
import com.gwidgets.api.leaflet.events.MouseEvent;
import com.gwidgets.api.leaflet.options.*;
import com.gwidgets.api.leaflet.utils.TealeafResources;
import elemental2.dom.DomGlobal;

/** A map built entirely through the adapted Java Leaflet API. */
public final class MapDemo {
  private static final String CLICK_EVENT = "click";
  private static final String OVERLAY_CONTROL = "overlay";
  private static final String TILES_CONTROL = "tiles";
  private static final String GL_CONTROL = "gl";
  private static final String LISTEN_CONTROL = "listen";
  private static final String ARIA_PRESSED = "aria-pressed";

  private static Map map;
  private static FeatureGroup overlay;
  private static TileLayer tiles;
  private static MaplibreGL gl;
  private static boolean glLoading;
  private static int mapGeneration;
  private static int scene;
  private static Marker marker;
  private static EventCallback<MouseEvent> clickHandler;
  private static boolean listening;
  private static int clicks;
  private static int moves;
  private static int unloads;

  public static void main(String[] args) {
    if (DomGlobal.location.search.contains("verify-loader-error")) {
      TealeafResources.whenReady(
          "missing-leaflet/",
          () -> status("Unexpected load"),
          error -> DomGlobal.document.body.setAttribute("data-loader-error", error));
      return;
    }
    if (DomGlobal.location.search.contains("verify-api")) {
      TealeafResources.whenReady(
          () -> DomGlobal.document.body.setAttribute("data-loader-concurrent", "ready"),
          MapDemo::loadFailed);
    }
    TealeafResources.whenReady(MapDemo::start, MapDemo::loadFailed);
  }

  private static void loadFailed(String error) {
    status(error);
    DomGlobal.document.body.setAttribute("data-loader-error", error);
  }

  private static void start() {
    TealeafResources.whenReady(
        () -> DomGlobal.document.body.setAttribute("data-loader-repeated", "ready"),
        MapDemo::loadFailed);
    if (DomGlobal.location.search.contains("verify-api")) ApiContractChecks.run();
    create();
    bindSceneButtons();
    bindLayerButtons();
    bindMarkerButtons();
    bindNavigationButtons();
  }

  private static void bindSceneButtons() {
    for (int i = 0; i < ShowcaseScenes.TITLES.length; i++) {
      final int selected = i;
      DomGlobal.document
          .getElementById("scene-" + i)
          .addEventListener(
              CLICK_EVENT,
              event -> {
                scene = selected;
                if (map == null) create();
                else showScene();
              });
    }
  }

  private static void bindLayerButtons() {
    DomGlobal.document
        .getElementById("fit")
        .addEventListener(
            CLICK_EVENT,
            event -> {
              if (map != null) fit();
            });
    DomGlobal.document
        .getElementById(OVERLAY_CONTROL)
        .addEventListener(
            CLICK_EVENT,
            event -> {
              if (map == null) return;
              if (map.hasLayer(overlay)) map.removeLayer(overlay);
              else overlay.addTo(map);
              layerButtons();
            });
    DomGlobal.document
        .getElementById(TILES_CONTROL)
        .addEventListener(
            CLICK_EVENT,
            event -> {
              if (map == null) return;
              if (map.hasLayer(tiles)) map.removeLayer(tiles);
              else tiles.addTo(map);
              layerButtons();
            });
    DomGlobal.document
        .getElementById(GL_CONTROL)
        .addEventListener(CLICK_EVENT, event -> toggleMaplibre());
  }

  private static void bindMarkerButtons() {
    DomGlobal.document
        .getElementById("move")
        .addEventListener(
            CLICK_EVENT,
            event -> {
              if (map == null || marker == null) return;
              if (!map.hasLayer(overlay)) overlay.addTo(map);
              layerButtons();
              moves++;
              marker.setLatLng(L.latLng(51.505 + (moves % 3) * 0.003, -0.09));
              marker.openPopup();
              status("Marker moved · " + moves);
            });
    DomGlobal.document
        .getElementById(LISTEN_CONTROL)
        .addEventListener(
            CLICK_EVENT,
            event -> {
              if (map == null) return;
              if (listening) map.off(CLICK_EVENT, clickHandler);
              else map.on(CLICK_EVENT, clickHandler);
              listening = !listening;
              DomGlobal.document.getElementById(LISTEN_CONTROL).textContent =
                  listening ? "Pause clicks" : "Resume clicks";
            });
    DomGlobal.document
        .getElementById("swap")
        .addEventListener(CLICK_EVENT, event -> ShowcaseScenes.swapIcon());
  }

  private static void bindNavigationButtons() {
    DomGlobal.document
        .getElementById("fly")
        .addEventListener(
            CLICK_EVENT,
            event -> {
              if (map == null) return;
              map.flyTo(
                  L.latLng(51.505, -0.09), 15, new ZoomPanOptions.Builder().duration(0.7).build());
              status("Flying to the river");
            });
    DomGlobal.document
        .getElementById("fly-bounds")
        .addEventListener(
            CLICK_EVENT,
            event -> {
              if (map == null) return;
              map.flyToBounds(
                  overlay.getBounds(),
                  new FitBoundsOptions.Builder()
                      .padding(L.point(32, 32, false))
                      .maxZoom(15.0)
                      .duration(0.7)
                      .build());
              status("Flying to all features");
            });
    DomGlobal.document
        .getElementById("stop")
        .addEventListener(
            CLICK_EVENT,
            event -> {
              if (map != null) {
                map.stop();
                status("Animation stopped");
              }
            });
    DomGlobal.document
        .getElementById("note")
        .addEventListener(
            CLICK_EVENT,
            event -> {
              if (map == null) return;
              Popup note =
                  L.popup(
                      L.latLng(51.505, -0.09),
                      new PopupOptions.Builder()
                          .content("Created with a position + content option")
                          .build());
              note.openOn(map);
              map.panInside(
                  note.getLatLng(),
                  new PanInsideOptions.Builder().padding(L.point(80, 80, false)).build());
            });
    DomGlobal.document.getElementById("destroy").addEventListener(CLICK_EVENT, event -> destroy());
    DomGlobal.document
        .getElementById("recreate")
        .addEventListener(
            CLICK_EVENT,
            event -> {
              destroy();
              create();
            });
  }

  private static void create() {
    mapGeneration++;
    MapOptions options =
        new MapOptions.Builder(L.latLng(51.505, -0.09), 13.0, 2.0)
            .maxZoom(19.0)
            .keyboard(true)
            .tapHold(true)
            .zoomAnimation(false)
            .fadeAnimation(false)
            .build();
    map = L.map("map", options);
    map.createPane("customShadows");
    tiles =
        L.tileLayer(
            "https://tile.openstreetmap.org/{z}/{x}/{y}.png",
            new TileLayerOptions.Builder()
                .maxZoom(19)
                .referrerPolicy("strict-origin-when-cross-origin")
                .attribution(
                    "&copy; <a href=\"https://www.openstreetmap.org/copyright\">OpenStreetMap</a> contributors")
                .build());
    tiles.addTo(map);
    showScene();
    L.control.scale(new ControlScaleOptions.Builder().imperial(false).build()).addTo(map);
    clickHandler =
        event -> {
          clicks++;
          LatLng point = event.getLatlng();
          DomGlobal.document.getElementById("clicks").textContent = "Map clicks: " + clicks;
          DomGlobal.document.getElementById("position").textContent =
              "Last click: " + point.lat + ", " + point.lng;
        };
    map.on(CLICK_EVENT, clickHandler);
    map.on("zoomend", (EventCallback<Event>) event -> zoom());
    map.once(
        "unload",
        (EventCallback<Event>)
            event -> {
              unloads++;
              DomGlobal.document.getElementById("unloads").textContent =
                  "Maps released: " + unloads;
            });
    listening = true;
    DomGlobal.document.getElementById(LISTEN_CONTROL).textContent = "Pause clicks";
    zoom();
    setControlsEnabled(true);
    updateGlButton();
    status("Ready");
  }

  private static void destroy() {
    mapGeneration++;
    if (map != null) {
      ShowcaseScenes.release();
      map.off(CLICK_EVENT, clickHandler);
      map.remove();
      map.off();
      map = null;
      marker = null;
      overlay = null;
      tiles = null;
      gl = null;
      clickHandler = null;
    }
    setControlsEnabled(false);
    updateGlButton();
    status("Destroyed");
  }

  private static void showScene() {
    map.stop();
    if (overlay != null) map.removeLayer(overlay);
    ShowcaseScenes.release();
    marker = null;
    if (scene == 0) {
      marker =
          L.marker(
              L.latLng(51.505, -0.09),
              new MarkerOptions.Builder().title("London stop").alt("London stop").build());
      marker.bindPopup("A Java marker on a Leaflet map", new PopupOptions.Builder().build());
      overlay =
          L.featureGroup(
              new Layer[] {
                marker,
                L.polyline(
                    new LatLng[][] {
                      {L.latLng(51.50, -0.115), L.latLng(51.505, -0.09), L.latLng(51.512, -0.075)}
                    },
                    new PolylineOptions.Builder().color("#24785a").weight(4.0).build())
              });
    } else if (scene == 1) overlay = ShowcaseScenes.route();
    else if (scene == 2) overlay = ShowcaseScenes.areas();
    else if (scene == 3) overlay = ShowcaseScenes.geoJson();
    else if (scene == 4) overlay = ShowcaseScenes.customMarkers();
    else overlay = ShowcaseScenes.media();
    overlay.addTo(map);
    if (scene == 0) map.setView(L.latLng(51.505, -0.09), 13, new ZoomPanOptions.Builder().build());
    else fit();
    for (int i = 0; i < ShowcaseScenes.TITLES.length; i++) {
      DomGlobal.document
          .getElementById("scene-" + i)
          .setAttribute(ARIA_PRESSED, String.valueOf(scene == i));
    }
    DomGlobal.document.getElementById("scene-title").textContent = ShowcaseScenes.TITLES[scene];
    DomGlobal.document.getElementById("scene-description").textContent =
        ShowcaseScenes.DESCRIPTIONS[scene];
    DomGlobal.document.getElementById("scene-details").textContent = ShowcaseScenes.DETAILS[scene];
    DomGlobal.document.getElementById("code").textContent = ShowcaseScenes.CODE[scene];
    setControlsEnabled(true);
    layerButtons();
    status("Ready");
  }

  private static void fit() {
    map.fitBounds(
        overlay.getBounds(),
        new FitBoundsOptions.Builder()
            .padding(L.point(32, 32, false))
            .maxZoom(15.0)
            .animate(false)
            .build());
  }

  private static void layerButtons() {
    boolean visible = map.hasLayer(overlay);
    DomGlobal.document.getElementById(OVERLAY_CONTROL).textContent =
        visible ? "Hide features" : "Show features";
    DomGlobal.document
        .getElementById(OVERLAY_CONTROL)
        .setAttribute(ARIA_PRESSED, String.valueOf(visible));
    boolean basemap = map.hasLayer(tiles);
    DomGlobal.document.getElementById(TILES_CONTROL).textContent =
        basemap ? "Hide basemap" : "Show basemap";
    DomGlobal.document
        .getElementById(TILES_CONTROL)
        .setAttribute(ARIA_PRESSED, String.valueOf(basemap));
    updateGlButton();
  }

  private static void toggleMaplibre() {
    if (map == null) return;
    if (gl != null) {
      if (map.hasLayer(gl)) map.removeLayer(gl);
      else gl.addTo(map);
      updateGlButton();
      status(map.hasLayer(gl) ? "MapLibre GL layer added" : "MapLibre GL layer removed");
      return;
    }
    if (glLoading) {
      status("Loading MapLibre GL…");
      return;
    }
    glLoading = true;
    int generation = mapGeneration;
    status("Loading MapLibre GL…");
    TealeafResources.whenMaplibreReady(
        () -> {
          glLoading = false;
          if (map == null || generation != mapGeneration) return;
          gl =
              L.maplibreGL(
                  new MaplibreGLOptions.Builder()
                      .style("styles/gl-osm.json")
                      .attributionControl(true)
                      .interactive(false)
                      .padding(0.1)
                      .build());
          gl.addTo(map);
          updateGlButton();
          status("MapLibre GL layer added");
        },
        error -> {
          glLoading = false;
          if (generation == mapGeneration) loadFailed(error);
        });
  }

  private static void updateGlButton() {
    var button = DomGlobal.document.getElementById(GL_CONTROL);
    if (button == null) return;
    boolean visible = gl != null && map != null && map.hasLayer(gl);
    button.textContent = visible ? "Hide GL layer" : "Show GL layer";
    button.setAttribute(ARIA_PRESSED, String.valueOf(visible));
  }

  private static void setControlsEnabled(boolean enabled) {
    for (String id :
        new String[] {
          "move",
          LISTEN_CONTROL,
          "fit",
          OVERLAY_CONTROL,
          TILES_CONTROL,
          GL_CONTROL,
          "swap",
          "fly",
          "fly-bounds",
          "stop",
          "note"
        }) {
      var button = DomGlobal.document.getElementById(id);
      if (enabled && (!id.equals("move") || marker != null) && (!id.equals("swap") || scene == 4))
        button.removeAttribute("disabled");
      else button.setAttribute("disabled", "");
    }
  }

  private static void zoom() {
    DomGlobal.document.getElementById("zoom").textContent = "Zoom: " + map.getZoom();
  }

  private static void status(String text) {
    DomGlobal.document.getElementById("status").textContent = text;
  }
}
