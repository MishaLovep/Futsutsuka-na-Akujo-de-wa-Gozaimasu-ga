#version 330 compatibility
#include "/lib/settings.glsl"
#include "/lib/world.glsl"
#include "/lib/wind.glsl"
float warp(vec2 p) { return length(p) * .88 + .12; }
in vec4 mc_Entity; in vec2 mc_midTexCoord; uniform mat4 shadowModelView, shadowModelViewInverse, shadowProjection;
out vec2 uv; flat out int mat_;
void main() {
    uv = (gl_TextureMatrix[0] * gl_MultiTexCoord0).xy; mat_ = int(mc_Entity.x + .5); vec3 p = (shadowModelViewInverse * (gl_ModelViewMatrix * gl_Vertex)).xyz;
#ifdef WAVING
    vec3 w = p + cameraPosition; float o = clamp((gl_TextureMatrix[1] * gl_MultiTexCoord1).y, 0., 1.); o *= o; if (mat_ == 20 && gl_MultiTexCoord0.y < mc_midTexCoord.y) p += sway(w, 1.6 * o, frameTimeCounter); if (mat_ == 21) p += sway(w, .55 * o, frameTimeCounter);
#endif
    gl_Position = shadowProjection * (shadowModelView * vec4(p, 1.)); gl_Position.xy /= warp(gl_Position.xy); gl_Position.z *= .25; if (mat_ == 10 || mat_ == 11) gl_Position = vec4(-9.);
}
