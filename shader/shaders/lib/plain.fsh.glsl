#include "/lib/settings.glsl"
#include "/lib/world.glsl"
#ifdef SKY
#include "/lib/clouds.glsl"
#endif
uniform sampler2D gtexture; uniform float alphaTestRef; uniform float cloudHeight;
in vec2 uv; in vec4 tint; in vec3 pos; flat in vec3 lDir, lSun, lSky, lReg, lZen, lHor; flat in vec3 lMisc;
/* RENDERTARGETS: 0 */
layout(location = 0) out vec4 color;
void main() {
    Light l = Light(lDir, lSun, lSky, lReg, lZen, lHor, lMisc.x, lMisc.y, lMisc.z); vec4 t = tint;
#ifdef TEXTURED
#ifdef CLOUDS
    if (fwidth(uv.x) + fwidth(uv.y) > 0.) t *= texture(gtexture, uv); // o Sodium desenha as nuvens sem textura
#else
    t *= texture(gtexture, uv);
#endif
#endif
    if (t.a < max(alphaTestRef, .002)) discard;
#if defined SKY
    if (renderStage == MC_RENDER_STAGE_SUNSET && l.domain < .5) discard; // o pôr do sol daqui já vem na cor do céu
    // Nos domínios o céu é desenhado pelo mod; no reino, a cor sai daqui. As camadas transparentes (nuvens de chuva, estrelas) passam direto
    if (l.domain < .5 && hasSkylight && t.a > .995 && renderStage != MC_RENDER_STAGE_STARS) {
        vec3 d = normalize(pos), c = skyIn(d, l);
#ifdef BLOCK_CLOUDS
        vec4 k = clouds(d, l); c = mix(c, k.rgb, k.a);
#endif
        color = vec4(c, 1.); return;
    }
    if (l.domain < .5 && renderStage != MC_RENDER_STAGE_STARS && hasSkylight) discard; // o nublado do mod dá lugar às nuvens em blocos
    color = vec4(lin(t.rgb) * (renderStage == MC_RENDER_STAGE_STARS ? 1.6 : 1.), t.a);
#elif defined ORBS
    float glow = l.domain > .5 ? 1. : 1.5 * smoothstep(.05, .3, lum(t.rgb)); color = vec4(lin(t.rgb) * glow * mix(vec3(1), l.region, l.domain > .5 ? 0. : .3), t.a);
#elif defined CLOUDS
    // Nuvens em blocos: topo iluminado, barriga na sombra, e a cor do clima por cima
    float face = smoothstep(.62, 1., lum(tint.rgb) / max(max(tint.r, tint.g), max(tint.b, .001))) , h = clamp((pos.y + cameraPosition.y - cloudHeight) / 4., 0., 1.), d = length(pos.xz);
    vec3 e = normalize(pos), s = l.dir; float rim = pow(max(dot(e, s), 0.), 8.) * .35, bright = smoothstep(.55, 1., max(t.r, max(t.g, t.b)) / max(max(lin(skyColor).b, .25), .6));
    vec3 c = mix(l.sky * 1.15 + l.sun * .12, l.sky * .95 + l.sun * .62, clamp(h * .75 + bright * .25, 0., 1.)) + l.sun * rim * h; color = vec4(mix(c, airIn(e, l), smoothstep(200., 900., d) * .8), .9 * (1. - smoothstep(500., 1000., d)) * step(.01, t.a));
#else
    color = vec4(lin(t.rgb) * GLOW, t.a);
#endif
}
