#include "/lib/settings.glsl"
#include "/lib/world.glsl"
out vec2 uv; out vec4 tint; out vec3 pos; flat out vec3 lDir, lSun, lSky, lReg, lZen, lHor; flat out vec3 lMisc;
void main() { uv = (gl_TextureMatrix[0] * gl_MultiTexCoord0).xy; tint = gl_Color; pos = (gbufferModelViewInverse * (gl_ModelViewMatrix * gl_Vertex)).xyz; gl_Position = ftransform(); Light l = lightNow(); lDir = l.dir; lSun = l.sun; lSky = l.sky; lReg = l.region; lZen = l.zen; lHor = l.hor; lMisc = vec3(l.domain, l.day, l.low); }
