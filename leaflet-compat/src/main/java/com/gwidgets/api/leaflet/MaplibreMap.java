package com.gwidgets.api.leaflet;

import elemental2.core.JsObject;
import elemental2.dom.HTMLCanvasElement;
import jsinterop.annotations.JsMethod;
import jsinterop.annotations.JsType;

/**
 * The MapLibre GL map exposed by a {@link MaplibreGL} layer.
 *
 * <p>The map is created and resized by the adapter. Removing the Leaflet layer calls {@code
 * remove()} on this map.
 */
@JsType(isNative = true)
public interface MaplibreMap {

  /** Returns the current style specification. */
  @JsMethod
  JsObject getStyle();

  /** Replaces the style with a style URL or a JSON style document. */
  @JsMethod
  MaplibreMap setStyle(String style);

  /** Replaces the style with a parsed style specification. */
  @JsMethod
  MaplibreMap setStyle(JsObject style);

  /** Returns the map center. */
  @JsMethod
  MaplibreLngLat getCenter();

  /** Returns the current zoom level. */
  @JsMethod
  double getZoom();

  /** Sets the zoom level. */
  @JsMethod
  MaplibreMap setZoom(double zoom);

  /** Returns the MapLibre drawing canvas. */
  @JsMethod
  HTMLCanvasElement getCanvas();

  /** Returns true once the style and its sources are ready to render. */
  @JsMethod
  boolean isStyleLoaded();

  /** Returns true when no source tiles or style data are pending. */
  @JsMethod
  boolean loaded();

  /** Releases the WebGL context and DOM listeners. */
  @JsMethod
  void remove();
}
