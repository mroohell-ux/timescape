precision mediump float;
uniform sampler2D sTexture;
uniform float uTileOpacity;
varying vec2 vTextureCoord;

void main() {

  gl_FragColor = texture2D(sTexture, vTextureCoord);
  gl_FragColor.a = gl_FragColor.a * uTileOpacity;

}
