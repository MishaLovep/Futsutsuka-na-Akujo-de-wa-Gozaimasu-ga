#include "/lib/settings.glsl"
#include "/lib/world.glsl"
#include "/lib/wind.glsl"
in vec4 mc_Entity; in vec2 mc_midTexCoord;
out vec2 uv, lm; out vec4 tint; out vec3 pos, nrm; out vec4 mist; flat out int mat_; flat out vec3 lDir, lSun, lSky, lReg, lZen, lHor; flat out vec3 lMisc;

void main() {
    uv = (gl_TextureMatrix[0] * gl_MultiTexCoord0).xy; lm = clamp((gl_TextureMatrix[1] * gl_MultiTexCoord1).xy * 1.0667 - .0333, 0., 1.); tint = gl_Color;
    vec4 v = gl_ModelViewMatrix * gl_Vertex; pos = (gbufferModelViewInverse * v).xyz; nrm = dot(gl_Normal, gl_Normal) < .01 ? vec3(0, 1, 0) : normalize(mat3(gbufferModelViewInverse) * (gl_NormalMatrix * gl_Normal)); mat_ = 0;
#ifdef BLOCKS
    mat_ = int(mc_Entity.x + .5); vec3 w = pos + cameraPosition; float t = frameTimeCounter;
#ifdef WAVING
    bool top = gl_MultiTexCoord0.y < mc_midTexCoord.y; float open_ = lm.y * lm.y;
    if (mat_ == 20 && top) pos += sway(w, 1.6 * open_, t);
    if (mat_ == 21) pos += sway(w, .55 * open_, t);
    if (mat_ == 10 && isEyeInWater == 0) pos.y += (swell(w.xz, t) - .6) * .035 * WAVE_FORCE * step(.3, fract(w.y + .001));
#endif
    if (mat_ == 20 || mat_ == 22) nrm = vec3(0, 1, 0);
#endif
    gl_Position = gl_ProjectionMatrix * (gbufferModelView * vec4(pos, 1.));
#ifndef BLOCKS
    gl_Position = ftransform();
#endif
    Light l = lightNow(); lDir = l.dir; lSun = l.sun; lSky = l.sky; lReg = l.region; lZen = l.zen; lHor = l.hor; lMisc = vec3(l.domain, l.day, l.low); mist = fogAt(pos, l);
}
