#define PI 3.141593
#define HIGHLIGHT_TIMEOUT 1000.0 // 1500 ms for highlight effect
precision lowp float;
varying vec2 vTextureCoord;
uniform vec3 uTileHighlighted;
uniform float uTileOpacity;
uniform float uTileExpansionFactor;

varying vec4 vPosition;
varying vec4 vNormal;
varying mat4 vMVPMatrix;

varying vec4 vSpecular;

uniform sampler2D sTexture;

void main() {
    // The frame color/alpha mask
    vec4 glRealColor = texture2D(sTexture, vTextureCoord);

    //
    // Make a version of the pixel with blur. This is a way to add anti aliasing,
    // on the frames that are rotated so that they are not aligned purely
    // vertically or horizontally.
    //
    vec4 glBlurredColor;

    // dist specifies the distance from the current pixel from which to sample the
    // pixels to create the blur.
    // Sample all the surrounding pixels with a distance "dist" from the original pixel
    // to make a blurred pixel.
    float dist = 0.002;
    vec2 tex1;
    tex1.x = vTextureCoord.x + dist;
    tex1.y = vTextureCoord.y - dist;
    vec4 col1 = texture2D(sTexture, tex1);

    vec2 tex2;
    tex2.x = vTextureCoord.x - dist;
    tex2.y = vTextureCoord.y - dist;
    vec4 col2 = texture2D(sTexture, tex2);

    vec2 tex3;
    tex3.x = vTextureCoord.x + dist;
    tex3.y = vTextureCoord.y + dist;
    vec4 col3 = texture2D(sTexture, tex3);

    vec2 tex4;
    tex4.x = vTextureCoord.x - dist;
    tex4.y = vTextureCoord.y + dist;
    vec4 col4 = texture2D(sTexture, tex4);

    vec2 tex5;
    tex5.x = vTextureCoord.x;
    tex5.y = vTextureCoord.y + dist;
    vec4 col5 = texture2D(sTexture, tex5);

    vec2 tex6;
    tex6.x = vTextureCoord.x;
    tex6.y = vTextureCoord.y - dist;
    vec4 col6 = texture2D(sTexture, tex6);

    vec2 tex7;
    tex7.x = vTextureCoord.x + dist;
    tex7.y = vTextureCoord.y;
    vec4 col7 = texture2D(sTexture, tex7);

    vec2 tex8;
    tex8.x = vTextureCoord.x - dist;
    tex8.y = vTextureCoord.y;
    vec4 col8 = texture2D(sTexture, tex8);

    // Sum the different sampled pixels to make the resulting blur pixel
    // Weigh the surrounding pixels to 1/8 each.
    glBlurredColor = (col1 + col2 + col3 + col4 + col5 + col6 + col7 + col8) * 0.125;

    // Compensate for the fact that the blur makes the pixel a bit darker than the original
    glBlurredColor = glBlurredColor * 1.18;

    //
    // Weigh in the blurred version of the pixel with the non blurred version.
    // uTileExpansionFactor is used here, a tile that is in preview position
    // will not get any blur since it's angled directly towards the camera
    // and therefore doesn't suffer from aliasing effects. It will also look
    // better since the blur that is used for the non preview tiles destroys
    // a bit of the original graphical look.
    //
    vec4 glColor = glBlurredColor * (1.0 - uTileExpansionFactor) + glRealColor * uTileExpansionFactor;

    //
    // Weigh in the tile opacity
    //
    glColor.a = glColor.a * uTileOpacity;

    //
    // Highlight color
    //
    glColor.rgb = glColor.rgb * uTileHighlighted.rgb;

    //
    // Set the result
    //
    gl_FragColor = glColor;
}
