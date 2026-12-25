#version 330 compatibility
#include "/lib/settings.glsl"
#include "/lib/world.glsl"
const bool colortex0MipmapEnabled = true;
uniform sampler2D colortex0, depthtex0; in vec2 uv;
layout(location = 0) out vec4 color;
vec3 blur(float lod) { vec2 p = exp2(lod) / vec2(viewWidth, viewHeight) * .75; return (textureLod(colortex0, uv + p, lod).rgb + textureLod(colortex0, uv - p, lod).rgb + textureLod(colortex0, uv + vec2(p.x, -p.y), lod).rgb + textureLod(colortex0, uv + vec2(-p.x, p.y), lod).rgb) * .25; }
vec3 film(vec3 x) { return clamp(x * (2.51 * x + .03) / (x * (2.43 * x + .59) + .14), 0., 1.); }

void main() {
    vec2 q = uv; if (isEyeInWater == 1) q += vec2(sin(uv.y * 22. + frameTimeCounter * 2.), cos(uv.x * 18. + frameTimeCounter * 1.7)) * .0016;
    vec3 c = textureLod(colortex0, q, 0.).rgb;
    if (hasCeiling && texture(depthtex0, q).r >= 1.) c = lin(fogColor); // fundo do Nether
#ifdef BLOOM
    vec3 b = blur(2.5) * .55 + blur(5.) * .45; c += (b * .03 + max(b - .7, 0.) * .3) * BLOOM_FORCE;
#endif
    c = film(c * .92 * BRIGHTNESS); vec3 r = sqrt(c); c = mix(r, sqrt(r), .11); // quase o mesmo que elevar a 1/2,2, e bem mais barato
    c = mix(c, c * c * (3. - 2. * c), .16); // contraste
    float g = lum(c); c = mix(vec3(g), c, SATURATION);
    vec2 v = uv - .5; c *= 1. - dot(v, v) * .32; c += (fract(52.9829189 * fract(dot(gl_FragCoord.xy, vec2(.06711056, .00583715)))) - .5) / 255.;
    color = vec4(c, 1.);
}
