// Dados do mundo e do momento. O mod escreve quatro pontos em akujoState:
// 0 = cor do clã (força no alfa); 1 = cor da estação (força no alfa); 2 = nublado, névoa, fenômeno; 3 = domínio, tempestade, livre, assinatura.
uniform sampler2D akujoState;
uniform mat4 gbufferModelView, gbufferModelViewInverse, gbufferProjection, gbufferProjectionInverse;
uniform vec3 sunPosition, shadowLightPosition, skyColor, fogColor, cameraPosition;
uniform float rainStrength, frameTimeCounter, far, near, nightVision, blindness, darknessFactor, ambientLight, viewWidth, viewHeight, screenBrightness;
uniform int isEyeInWater, renderStage, heldBlockLightValue, heldBlockLightValue2;
uniform bool hasSkylight, hasCeiling;

vec3 lin(vec3 c) { return c * c * (c * .3 + .7); }
float lum(vec3 c) { return dot(c, vec3(.2126, .7152, .0722)); }
// Sem o mod (ou antes de ele escrever), a assinatura não confere e tudo fica neutro
bool akujo() { return abs(texelFetch(akujoState, ivec2(3, 0), 0).a - .5) < .02; }
vec4 spot(int i) { return akujo() ? texelFetch(akujoState, ivec2(i, 0), 0) : vec4(0); }

struct Light { vec3 dir, sun, sky, region; float domain, day, low; };

Light lightNow() {
    Light l; vec4 reg = spot(0), st = spot(3);
    vec3 s = normalize(mat3(gbufferModelViewInverse) * sunPosition); l.dir = normalize(mat3(gbufferModelViewInverse) * shadowLightPosition);
    l.domain = st.r; l.day = smoothstep(-.09, .16, s.y); l.low = 1. - smoothstep(.02, .42, s.y);
#ifdef REGION_LIGHT
    l.region = mix(vec3(1), lin(reg.rgb) * 2. + .18, reg.a);
#else
    l.region = vec3(1);
#endif
    vec3 noon = vec3(1., .9, .74) * 2.05, dusk = vec3(1., .44, .17) * 2.3, moon = vec3(.2, .29, .55) * .42 * NIGHT;
    l.sun = mix(moon, mix(noon, dusk, l.low), l.day) * smoothstep(.0, .1, abs(s.y)) * (1. - rainStrength * .82);
    vec3 blue = lin(skyColor); l.sky = mix(vec3(lum(blue)) * vec3(1.06, 1., .94), blue, .46) * .86 + mix(vec3(.016, .022, .048) * NIGHT, vec3(.07, .06, .06), l.day) + lin(fogColor) * .16;
    l.sun *= mix(vec3(1), l.region, .3); l.sky *= mix(vec3(1), l.region, .42);
    if (!hasSkylight) { l.sun = vec3(0); l.sky = lin(fogColor) * 1.1 + ambientLight * vec3(2.2, 1.5, 1.2) + vec3(.17, .12, .12); }
    if (l.domain > .5) { vec3 f = lin(fogColor); l.sun = mix(vec3(1.), l.region, .6) * mix(1.55, .8, st.g); l.sky = f * .62 + l.region * .1 + ambientLight * .34; }
    return l;
}

// Cor do céu numa direção; a névoa usa a mesma conta e por isso some no horizonte
vec3 skyIn(vec3 d, Light l) {
    if (!hasSkylight || l.domain > .5) return lin(fogColor);
    vec3 s = normalize(mat3(gbufferModelViewInverse) * sunPosition), zen = lin(skyColor) * 1.08 + mix(vec3(.007, .012, .034) * NIGHT, vec3(.004, .006, .01), l.day), hor = lin(fogColor);
    float e = max(d.y, 0.), mu = max(dot(d, s), 0.), clear = 1. - rainStrength;
    vec3 c = mix(hor, zen, 1. - exp(-e * 3.6));
    c += vec3(1., .38, .13) * l.low * l.day * clear * (pow(mu, 4.) * exp(-abs(d.y) * 4.5) * .95 + exp(-abs(d.y) * 9.) * .12);
    c += vec3(.02, .032, .075) * NIGHT * (1. - l.day) * clear * (exp(-e * 2.2) * .5 + pow(max(-dot(d, s), 0.), 24.) * 1.4); // luar no céu
    c += l.sun * clear * l.day * (pow(mu, 40.) * .07 + pow(mu, 500.) * .4);
    c += mix(vec3(1., .5, .2), vec3(1., .93, .78), 1. - l.low) * smoothstep(.99905, .9994, mu) * 7. * clear * l.day * smoothstep(-.02, .01, d.y); // disco do sol
    c = mix(c, vec3(lum(c)) * vec3(.94, .98, 1.08), rainStrength * .55);
    return c * mix(vec3(1), l.region, .3);
}

vec3 fogged(vec3 c, vec3 p, Light l) {
    float d = length(p); vec4 w = spot(2);
    if (isEyeInWater == 1) { float k = 1. - exp(-d * .055); return mix(c * exp(-d * vec3(.055, .022, .014)), lin(fogColor) * .8 + vec3(.0, .012, .03), k); }
    if (isEyeInWater > 1) return mix(c, lin(fogColor) * 1.6, 1. - exp(-d * .9));
    float edge = smoothstep(far * .62, far * .98, max(length(p.xz), abs(p.y) * .7)), air = 1. - exp(-pow(d / 330., 1.4) * FOG_FORCE * (1. + rainStrength * 2.6 + w.g * 5. + l.low * .5));
    if (hasCeiling) air = max(air, 1. - exp(-d * .02));
    vec3 f = skyIn(normalize(vec3(p.x, abs(p.y) * .35, p.z)), l);
    c = mix(c, f, max(air * (l.domain > .5 ? .35 : .8), edge));
    return mix(c, vec3(0), max(blindness, darknessFactor) * smoothstep(2., 7., d));
}
