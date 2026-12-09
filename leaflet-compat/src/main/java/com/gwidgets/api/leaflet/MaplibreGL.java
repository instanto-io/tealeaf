package com.gwidgets.api.leaflet;

import elemental2.dom.HTMLCanvasElement;
import elemental2.dom.HTMLElement;
import jsinterop.annotations.JsMethod;
import jsinterop.annotations.JsType;

/**
 * A MapLibre GL layer in a Leaflet-compatible wrapper.
 *
 * <p>Create it with {@code L.maplibreGL(...)} after loading the adapter through {@code
 * TealeafResources.whenMaplibreReady(...)}. The layer is a regular Leaflet layer: add it with
 * {@code addTo(map)} or {@code map.addLayer(...)}.
 */
@JsType(isNative = true)
public interface MaplibreGL extends Layer, Evented {

  /** Returns the underlying MapLibre GL map, or null after the layer has been removed. */
  @JsMethod
  MaplibreMap getMaplibreMap();

  /** Returns the MapLibre GL drawing canvas. */
  @JsMethod
  HTMLCanvasElement getCanvas();

  /** Returns the layer size in pixels, including padding. */
  @JsMethod
  Point getSize();

  /** Returns the layer bounds including padding. */
  @JsMethod
  LatLngBounds getBounds();

  /** Returns the adapter's container element. */
  @JsMethod
  HTMLElement getContainer();

  /** Returns the pane name used by the adapter, defaulting to tilePane. */
  @JsMethod
  String getPaneName();
}
