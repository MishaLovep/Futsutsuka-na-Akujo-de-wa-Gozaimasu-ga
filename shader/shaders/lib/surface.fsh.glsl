#include "/lib/settings.glsl"
#include "/lib/world.glsl"
#include "/lib/wind.glsl"
#include "/lib/shadow.glsl"
uniform sampler2D gtexture; uniform vec4 entityColor; uniform float alphaTestRef;
in vec2 uv, lm; in vec4 tint; in vec3 pos, nrm; flat in int mat_; flat in vec3 lDir, lSun, lSky, lReg; flat in vec3 lMisc;
/* RENDERTARGETS: 0,1 */
layout(location = 0) out vec4 color; layout(location = 1) out vec4 mask;

void main() {
    vec4 t = texture(gtexture, uv) * tint; Light l = Light(lDir, lSun, lSky, lReg, lMisc.x, lMisc.y, lMisc.z);
#ifdef MOB
    t.rgb = mix(t.rgb, entityColor.rgb, entityColor.a);
#endif
    if (t.a < alphaTestRef) discard;
    vec3 a = lin(t.rgb); a = mix(a, vec3(lum(a)), smoothstep(.5, 1.1, (a.g - max(a.r, a.b)) * 3.) * .22); // o verde do gramado não fica neon
    vec3 n = gl_FrontFacing ? normalize(nrm) : -normalize(nrm); mask = vec4(0);
    if (mat_ == 20 || mat_ == 22) n = vec3(0, 1, 0);

    // Tochas e lanternas: quentes e com queda forte
    float hand = max(float(max(heldBlockLightValue, heldBlockLightValue2)) / 15. - length(pos) / 13., 0.), blockL = max(lm.x, hand); vec3 torch = vec3(1., .54, .23) * (pow(blockL, 3.2) * 2.6 + blockL * .1);
    float sk = hasSkylight ? lm.y * lm.y : 1., up = n.y * .5 + .5; vec3 amb = l.sky * sk * mix(.62, 1.08, up) * (1. - .1 * abs(n.x)) + vec3(.012, .013, .018) * (1. + nightVision * 26. + screenBrightness) + ambientLight * .06;
    bool leaf = mat_ == 20 || mat_ == 21 || mat_ == 22; float ndl = dot(n, l.dir); if (leaf) ndl = ndl * .55 + .45; ndl = clamp(ndl, 0., 1.);
    vec3 sun = vec3(0); if (lum(l.sun) > .001 && lm.y > .02 && ndl > 0.) { sun = l.sun * ndl * sunlit(pos, leaf ? vec3(0) : n, ndl, lm.y); if (leaf) sun *= 1. + pow(max(dot(normalize(pos), l.dir), 0.), 6.) * 1.3; }
    vec3 c = a * (amb + sun + torch);
    if (mat_ == 30) c += a * a * 3.4 + a * .55; // lanternas, lava e afins brilham por conta própria

#ifdef WATER
    if (mat_ == 10 || mat_ == 11) {
        bool mirror = mat_ == 11; vec3 w = pos + cameraPosition, eye = normalize(pos); vec3 wn = n.y > .5 ? ripple(w.xz, frameTimeCounter, mirror ? .012 : .085) : n; if (isEyeInWater == 1) wn = -wn;
        float f = .02 + .98 * pow(1. - clamp(abs(dot(eye, wn)), 0., 1.), 5.); vec3 r = reflect(eye, wn); r.y = abs(r.y); vec3 s = skyIn(r, l) * mix(.25, 1., sk);
        if (mirror) { float glint = pow(max(dot(ripple(w.xz * 1.7, frameTimeCounter, .3), normalize(vec3(.3, 1., .2))), 0.), 90.); color = vec4(mix(lin(vec3(.55, .74, .95)), lin(fogColor), .5) * .8 + glint * .22, .16 + f * .16 + glint * .08); color.rgb = fogged(color.rgb, pos, l); return; }
        vec3 deep = mix(a * .5, vec3(.012, .085, .13) * mix(vec3(1), l.region, .5), .72) * (amb + sun * .35 + torch * .5) * 1.7; c = mix(deep, s, f);
        c += l.sun * pow(max(dot(r, l.dir), 0.), 420.) * 5. * sk * (1. - rainStrength); t.a = mix(.62, 1., f); if (n.y > .5 && isEyeInWater == 0) mask = vec4(1., wn.xz * .5 + .5, f);
    }
#endif
    c = fogged(c, pos, l); color = vec4(c, t.a);
}
