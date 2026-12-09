package com.gwidgets.api.leaflet.options;

import static jsinterop.annotations.JsPackage.GLOBAL;

import com.gwidgets.api.leaflet.LatLng;
import elemental2.core.Global;
import elemental2.core.JsArray;
import elemental2.core.JsObject;
import jsinterop.annotations.JsOverlay;
import jsinterop.annotations.JsProperty;
import jsinterop.annotations.JsType;
import jsinterop.base.Js;

/**
 * Options for {@code L.maplibreGL(...)}.
 *
 * <p>The adapter passes these to a MapLibre GL map and adds Leaflet-specific {@code padding},
 * {@code interactive} and {@code pane} settings. Common MapLibre options are typed here; use {@link
 * #property(String, Object)} after {@link Builder#build()} for anything not covered.
 */
@JsType(isNative = true, namespace = GLOBAL, name = "Object")
public class MaplibreGLOptions {
  @JsProperty private String style;

  @JsProperty private String accessToken;

  @JsProperty private JsArray<Double> center;

  @JsProperty private double zoom;

  @JsProperty private double minZoom;

  @JsProperty private double maxZoom;

  @JsProperty private double bearing;

  @JsProperty private double pitch;

  @JsProperty private boolean antialias;

  @JsProperty private boolean renderWorldCopies;

  @JsProperty private boolean attributionControl;

  @JsProperty private boolean interactive;

  @JsProperty private double padding;

  @JsProperty private String pane;

  @JsProperty private String localIdeographFontFamily;

  private MaplibreGLOptions() {}

  @JsOverlay
  public final String getStyle() {
    return this.style;
  }

  @JsOverlay
  public final String getAccessToken() {
    return this.accessToken;
  }

  @JsOverlay
  public final JsArray<Double> getCenter() {
    return this.center;
  }

  @JsOverlay
  public final double getZoom() {
    return this.zoom;
  }

  @JsOverlay
  public final double getMinZoom() {
    return this.minZoom;
  }

  @JsOverlay
  public final double getMaxZoom() {
    return this.maxZoom;
  }

  @JsOverlay
  public final double getBearing() {
    return this.bearing;
  }

  @JsOverlay
  public final double getPitch() {
    return this.pitch;
  }

  @JsOverlay
  public final boolean getAntialias() {
    return this.antialias;
  }

  @JsOverlay
  public final boolean getRenderWorldCopies() {
    return this.renderWorldCopies;
  }

  @JsOverlay
  public final boolean getAttributionControl() {
    return this.attributionControl;
  }

  @JsOverlay
  public final boolean getInteractive() {
    return this.interactive;
  }

  @JsOverlay
  public final double getPadding() {
    return this.padding;
  }

  @JsOverlay
  public final String getPane() {
    return this.pane;
  }

  @JsOverlay
  public final String getLocalIdeographFontFamily() {
    return this.localIdeographFontFamily;
  }

  /** Sets an additional MapLibre option not covered by this builder. */
  @JsOverlay
  public final MaplibreGLOptions property(String name, Object value) {
    Js.asPropertyMap(this).set(name, value);
    return this;
  }

  /** Builds MaplibreGLOptions instances. */
  public static class Builder {
    private String style;
    private String accessToken;
    private JsArray<Double> center;
    private Double zoom;
    private Double minZoom;
    private Double maxZoom;
    private Double bearing;
    private Double pitch;
    private Boolean antialias;
    private Boolean renderWorldCopies;
    private Boolean attributionControl;
    private Boolean interactive;
    private Double padding;
    private String pane;
    private String localIdeographFontFamily;

    public Builder() {}

    /** Sets a style URL or a JSON style document. */
    public Builder style(String style) {
      this.style = style;
      return this;
    }

    /** Sets a parsed MapLibre style specification; it is serialized to a JSON string. */
    public Builder style(JsObject style) {
      this.style = style == null ? null : Global.JSON.stringify(style);
      return this;
    }

    /** Sets a Mapbox/MapLibre access token for styles and sources that require one. */
    public Builder accessToken(String accessToken) {
      this.accessToken = accessToken;
      return this;
    }

    /** Sets the initial center. MapLibre uses [longitude, latitude] order. */
    public Builder center(LatLng center) {
      this.center = center == null ? null : JsArray.of(center.lng, center.lat);
      return this;
    }

    /** Sets the initial center from longitude and latitude. */
    public Builder center(double longitude, double latitude) {
      this.center = JsArray.of(longitude, latitude);
      return this;
    }

    public Builder zoom(Double zoom) {
      this.zoom = zoom;
      return this;
    }

    public Builder minZoom(Double minZoom) {
      this.minZoom = minZoom;
      return this;
    }

    public Builder maxZoom(Double maxZoom) {
      this.maxZoom = maxZoom;
      return this;
    }

    public Builder bearing(Double bearing) {
      this.bearing = bearing;
      return this;
    }

    public Builder pitch(Double pitch) {
      this.pitch = pitch;
      return this;
    }

    public Builder antialias(Boolean antialias) {
      this.antialias = antialias;
      return this;
    }

    public Builder renderWorldCopies(Boolean renderWorldCopies) {
      this.renderWorldCopies = renderWorldCopies;
      return this;
    }

    public Builder attributionControl(Boolean attributionControl) {
      this.attributionControl = attributionControl;
      return this;
    }

    /** Register mouse and keyboard events on the MapLibre layer. */
    public Builder interactive(Boolean interactive) {
      this.interactive = interactive;
      return this;
    }

    /** Relative padding used to avoid flicker at the edges of the Leaflet map. */
    public Builder padding(Double padding) {
      this.padding = padding;
      return this;
    }

    /** Leaflet pane that hosts the MapLibre canvas. */
    public Builder pane(String pane) {
      this.pane = pane;
      return this;
    }

    public Builder localIdeographFontFamily(String localIdeographFontFamily) {
      this.localIdeographFontFamily = localIdeographFontFamily;
      return this;
    }

    /** Builds the options instance. */
    public MaplibreGLOptions build() {
      MaplibreGLOptions options = new MaplibreGLOptions();
      if (this.style != null) options.style = this.style;
      if (this.accessToken != null) options.accessToken = this.accessToken;
      if (this.center != null) options.center = this.center;
      if (this.zoom != null) options.zoom = this.zoom;
      if (this.minZoom != null) options.minZoom = this.minZoom;
      if (this.maxZoom != null) options.maxZoom = this.maxZoom;
      if (this.bearing != null) options.bearing = this.bearing;
      if (this.pitch != null) options.pitch = this.pitch;
      if (this.antialias != null) options.antialias = this.antialias;
      if (this.renderWorldCopies != null) options.renderWorldCopies = this.renderWorldCopies;
      if (this.attributionControl != null) options.attributionControl = this.attributionControl;
      if (this.interactive != null) options.interactive = this.interactive;
      if (this.padding != null) options.padding = this.padding;
      if (this.pane != null) options.pane = this.pane;
      if (this.localIdeographFontFamily != null)
        options.localIdeographFontFamily = this.localIdeographFontFamily;
      return options;
    }
  }
}
