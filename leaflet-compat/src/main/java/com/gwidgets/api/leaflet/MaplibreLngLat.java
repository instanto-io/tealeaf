package com.gwidgets.api.leaflet;

import elemental2.core.JsArray;
import jsinterop.annotations.JsMethod;
import jsinterop.annotations.JsProperty;
import jsinterop.annotations.JsType;

/** A MapLibre GL longitude/latitude pair. */
@JsType(isNative = true)
public interface MaplibreLngLat {

  /** Returns the longitude in degrees. */
  @JsProperty
  double getLng();

  /** Returns the latitude in degrees. */
  @JsProperty
  double getLat();

  /** Returns [longitude, latitude]. */
  @JsMethod
  JsArray<Double> toArray();
}
