#define PI 3.141593

precision mediump float;
uniform sampler2D sTexture;
varying vec2 vTextureCoord;
uniform float uTileOpacity;
uniform float uTileExpansionFactorPow;
uniform float uTileExpansionTexCoordEnd;
uniform float uTileExpansionIntervalBegin;
uniform float uTileExpansionStartOffset;
uniform float uTileExpansionFadeAwayBegin;

void main() {

  vec2 texChoord = vTextureCoord;

  texChoord.y = (texChoord.y < uTileExpansionIntervalBegin) ? (texChoord.y - uTileExpansionStartOffset) : texChoord.y;

  //
  // Make a version of the pixel with blur. This is a way to add anti aliasing,
  // on the frames that are rotated so that they are not aligned purely
  // vertically or horizontally.
  //
  vec4 glBlurredColor;
  // Sample this pixel color
  vec4 col1 = texture2D(sTexture, texChoord);

  // dist specifies the distance from the current pixel from which to sample the
  // pixels to create the blur.
  // Sample all the surrounding pixels with a distance "dist" from the original pixel
  // to make a blurred pixel.
  float dist = 0.001;
  vec2 tex2;
  tex2.x = texChoord.x + dist;
  tex2.y = texChoord.y - dist;
  vec4 col2 = texture2D(sTexture, tex2);

  vec2 tex3;
  tex3.x = texChoord.x - dist;
  tex3.y = texChoord.y - dist;
  vec4 col3 = texture2D(sTexture, tex3);

  vec2 tex4;
  tex4.x = texChoord.x + dist;
  tex4.y = texChoord.y + dist;
  vec4 col4 = texture2D(sTexture, tex4);

  vec2 tex5;
  tex5.x = texChoord.x - dist;
  tex5.y = texChoord.y + dist;
  vec4 col5 = texture2D(sTexture, tex5);

  vec2 tex6;
  tex6.x = texChoord.x;
  tex6.y = texChoord.y + dist;
  vec4 col6 = texture2D(sTexture, tex6);

  vec2 tex7;
  tex7.x = texChoord.x;
  tex7.y = texChoord.y - dist;
  vec4 col7 = texture2D(sTexture, tex7);

  vec2 tex8;
  tex8.x = texChoord.x + dist;
  tex8.y = texChoord.y;
  vec4 col8 = texture2D(sTexture, tex8);

  vec2 tex9;
  tex9.x = texChoord.x - dist;
  tex9.y = texChoord.y;
  vec4 col9 = texture2D(sTexture, tex9);

  // Sum the different sampled pixels to make the resulting blur pixel.
  // Weigh the current pixel to 10 % of the end value and the medium of
  // the surrounding pixels to 90%
  glBlurredColor = col1 * 0.1 + ((col2 + col3 + col4 + col5 + col6 + col7 + col8 + col9) * 0.125 * 0.9);

  // Compensate for the fact that the blur makes the pixel a bit darker than the original
  gl_FragColor = glBlurredColor * 1.18;

  // Fade in the new expanded text as we approach the preview bump on the curve
  float mixFactor = uTileExpansionFactorPow;
  gl_FragColor.a = (texChoord.y > uTileExpansionFadeAwayBegin && texChoord.y < uTileExpansionTexCoordEnd) ? (mixFactor * gl_FragColor.a): gl_FragColor.a;

  // By discarding transparent pixels, the transparent content planes will not block pixels in the Z-buffer
  // when it shouldn't
  if (gl_FragColor.a < 0.02) {
    discard;
  }

  gl_FragColor.a = min(uTileOpacity, gl_FragColor.a);
}
