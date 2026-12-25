// Dados do mundo e do momento. O mod escreve seis pontos em akujoState:
// 0 = cor do clã (força no alfa); 1 = cor da estação (força no alfa); 2 = nublado, névoa, fenômeno; 3 = domínio, tempestade, livre, assinatura;
// 4 = cor do clima da região (força no alfa); 5 = chuva, neve, trovoada.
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

struct Light { vec3 dir, sun, sky, region, zen, hor; float domain, day, low; };

// Tudo o que vale para o quadro inteiro é calculado uma vez só (prepare.fsh) e guardado numa faixa de oito pontos
uniform sampler2D colortex4;
vec4 kept(int i) { return texelFetch(colortex4, ivec2(i, 0), 0); }
Light lightNow() {
    Light l; vec4 m = kept(3); l.sun = kept(0).rgb; l.sky = kept(1).rgb; l.region = kept(2).rgb; l.domain = m.r; l.day = m.g; l.low = m.b; l.zen = kept(4).rgb; l.hor = kept(5).rgb;
    l.dir = normalize(mat3(gbufferModelViewInverse) * shadowLightPosition); return l;
}

// Cor do céu numa direção, sem o disco do sol. A névoa usa a mesma conta e por isso some no horizonte
vec3 airIn(vec3 d, Light l) {
    if (l.domain > .5 || !hasSkylight) return l.hor;
    vec3 c = mix(l.hor, l.zen, 1. - exp(-max(d.y, 0.) * 3.2)); float dusk = l.low * l.day * (1. - rainStrength);
    if (dusk > .003) { float mu = max(dot(d, normalize(mat3(gbufferModelViewInverse) * sunPosition)), 0.), y = abs(d.y), e = exp(-y * 4.5); mu *= mu; c += vec3(1., .38, .13) * dusk * (mu * mu * e * .8 + e * e * .12); }
    return c;
}

// Sol quadrado, feito de degraus como um pixel do jogo, com um clarão curto em volta
vec3 sunIn(vec3 d, Light l) {
    if (!hasSkylight || l.domain > .5) return vec3(0);
    vec3 s = normalize(mat3(gbufferModelViewInverse) * sunPosition); float mu = dot(d, s); if (mu < .5 || l.day <= 0.) return vec3(0);
    vec3 a = normalize(cross(s, vec3(.001, 1., 0.))), b = cross(a, s); vec2 p = abs(vec2(dot(d, a), dot(d, b)) / mu); float m = max(p.x, p.y), k = floor(m / .0175);
    vec3 warm = mix(vec3(1., .9, .62), vec3(1., .5, .2), l.low), c = k < 5. ? mix(vec3(1., .97, .86), warm, k / 4.) * (k < 3. ? 2.1 : 1.5) : warm * .2 * max(0., 1. - (k - 4.) / 5.) * max(0., 1. - (k - 4.) / 5.);
    return (c + warm * pow(mu, 60.) * .1) * (1. - rainStrength) * l.day * smoothstep(-.015, .01, d.y);
}
vec3 skyIn(vec3 d, Light l) { return airIn(d, l) + sunIn(d, l); }

// Cor da névoa e quanto dela cobre o ponto, também por vértice
vec4 fogAt(vec3 p, Light l) {
    float d = length(p); if (isEyeInWater == 1) return vec4(lin(fogColor) * .6 + vec3(.0, .012, .03), 1. - exp(-d * .055)); if (isEyeInWater > 1) return vec4(lin(fogColor) * 1.4, 1. - exp(-d * .9));
    float edge = smoothstep(far * .62, far * .98, max(length(p.xz), abs(p.y) * .7)), q = d / 340., air = 1. - exp(-q * sqrt(q) * kept(6).r);
    if (hasCeiling) air = max(air, 1. - exp(-d * .02));
    return vec4(airIn(normalize(vec3(p.x, abs(p.y) * .35, p.z)), l), max(air * (l.domain > .5 ? .35 : .8), edge));
}
vec3 veil(vec3 c, vec3 p, vec4 f) {
    if (isEyeInWater == 1) c *= exp(-length(p) * vec3(.055, .022, .014));
    c = mix(c, f.rgb, f.a); float b = max(blindness, darknessFactor); return b > 0. ? mix(c, vec3(0), b * smoothstep(2., 7., length(p))) : c;
}
