#include "/lib/settings.glsl"
#include "/lib/world.glsl"
uniform sampler2D gtexture; uniform float alphaTestRef;
in vec2 uv; in vec4 tint; in vec3 pos; flat in vec3 lDir, lSun, lSky, lReg; flat in vec3 lMisc;
/* RENDERTARGETS: 0 */
layout(location = 0) out vec4 color;
void main() {
    Light l = Light(lDir, lSun, lSky, lReg, lMisc.x, lMisc.y, lMisc.z); vec4 t = tint;
#ifdef TEXTURED
    t *= texture(gtexture, uv);
#endif
    if (t.a < max(alphaTestRef, .002)) discard;
#if defined SKY
    if (renderStage == MC_RENDER_STAGE_SUNSET && l.domain < .5) discard; // o pôr do sol daqui já vem na cor do céu
    // Nos domínios o céu é desenhado pelo mod; no reino, a cor sai daqui. As camadas transparentes (nuvens de chuva, estrelas) passam direto
    if (l.domain < .5 && hasSkylight && t.a > .995 && renderStage != MC_RENDER_STAGE_STARS) { color = vec4(skyIn(normalize(pos), l), 1.); return; }
    color = vec4(lin(t.rgb) * (renderStage == MC_RENDER_STAGE_STARS ? 1.6 : 1.), t.a);
#elif defined ORBS
    float glow = l.domain > .5 ? 1. : 2.2 * lum(t.rgb); color = vec4(lin(t.rgb) * glow * mix(vec3(1), l.region, l.domain > .5 ? 0. : .3), t.a);
#elif defined CLOUDS
    vec3 c = mix(l.sky * 1.5 + l.sun * .1, l.sun * .5 + l.sky * .9, .5 + .5 * smoothstep(.6, 1., lum(tint.rgb))); float d = length(pos.xz); color = vec4(mix(c, skyIn(normalize(pos), l), smoothstep(90., 420., d)), t.a * .86 * (1. - smoothstep(300., 640., d)));
#else
    color = vec4(lin(t.rgb) * GLOW, t.a);
#endif
}
