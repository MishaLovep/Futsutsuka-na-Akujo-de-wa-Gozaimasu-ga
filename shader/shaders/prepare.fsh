#version 330 compatibility
#include "/lib/settings.glsl"
#include "/lib/world.glsl"
/* RENDERTARGETS: 4 */
layout(location = 0) out vec4 color;

// Uma conta por quadro: luz do sol e do céu, cor da região, da estação e do clima, e a névoa
Light lightCalc() {
    Light l; vec4 reg = spot(0), sea = spot(1), st = spot(3), cl = spot(4);
    vec3 s = normalize(mat3(gbufferModelViewInverse) * sunPosition); l.dir = normalize(mat3(gbufferModelViewInverse) * shadowLightPosition);
    l.domain = st.r; l.day = smoothstep(-.09, .16, s.y); l.low = 1. - smoothstep(.02, .42, s.y);
#ifdef REGION_LIGHT
    l.region = mix(vec3(1), lin(reg.rgb) * 1.5 + .3, reg.a);
#else
    l.region = vec3(1);
#endif
    vec3 season = vec3(1), climate = vec3(1);
#ifdef SEASON_GRADE
    season = mix(vec3(1), lin(sea.rgb) * 1.08 / max(lum(lin(sea.rgb)), .2), sea.a * .75); climate = mix(vec3(1), lin(cl.rgb) / max(lum(lin(cl.rgb)), .12), cl.a * .7);
#endif
    vec3 noon = vec3(1., .92, .79) * 1.0, dusk = vec3(1., .5, .24) * 1.2, moon = vec3(.2, .29, .55) * .4 * NIGHT;
    l.sun = mix(moon, mix(noon, dusk, l.low), l.day) * smoothstep(.0, .1, abs(s.y)) * (1. - rainStrength * .86) * mix(vec3(1), season, l.day);
    vec3 blue = lin(skyColor); l.sky = mix(vec3(lum(blue)) * vec3(1.04, 1., .96), blue, .42) * .5 + mix(vec3(.015, .021, .046) * NIGHT, vec3(.055, .05, .05), l.day) + lin(fogColor) * .1;
    l.sun *= mix(vec3(1), l.region, .3); l.sky *= mix(vec3(1), l.region, .35) * climate;
    l.sky += rainStrength * l.day * .16 * (1. - spot(5).b * .45) * climate;
    if (!hasSkylight) { l.sun = vec3(0); l.sky = lin(fogColor) * .9 + ambientLight * vec3(2.3, 1.6, 1.3) + vec3(.2, .145, .14); }
    if (l.domain > .5) { vec3 f = lin(fogColor); l.sun = mix(vec3(1.), l.region, .6) * mix(1.05, .55, st.g); l.sky = f * .5 + l.region * .08 + ambientLight * .26; }
    if (l.domain > .5 || !hasSkylight) l.zen = l.hor = lin(fogColor);
    else {
        vec3 zen = lin(skyColor) * vec3(.62, .78, .96) + mix(vec3(.007, .012, .034) * NIGHT, vec3(.004, .006, .01), l.day), hor = lin(fogColor) * .84, glow = vec3(.01, .016, .0375) * NIGHT * (1. - l.day) * (1. - rainStrength);
        vec4 wx = spot(5); vec3 shut = mix(vec3(.011, .014, .022) * NIGHT, vec3(.125, .135, .15), l.day) * (1. - wx.b * .5); // a chuva fecha o céu sem virar noite
        zen = mix(zen + glow * .12, shut, rainStrength * .85); hor = mix(hor + glow, shut * 1.35, rainStrength * .85);
#ifdef SEASON_GRADE
        vec3 ct = lin(cl.rgb) / max(lum(lin(cl.rgb)), .12), se = mix(vec3(1), lin(sea.rgb) / max(lum(lin(sea.rgb)), .2), sea.a * .4); float wet = max(wx.r, wx.g);
        zen = mix(zen * mix(vec3(1), ct, cl.a * .8), ct * lum(zen) * 1.1, cl.a * .62 * wet) * mix(vec3(1), se, .15); hor = mix(hor * mix(vec3(1), ct, cl.a * .8), ct * lum(hor) * 1.1, cl.a * .62 * wet) * se;
#endif
        l.zen = zen * mix(vec3(1), l.region, .22); l.hor = hor * mix(vec3(1), l.region, .22);
    }
    return l;
}


void main() {
    Light l = lightCalc(); int i = int(gl_FragCoord.x); vec4 w = spot(2), k = spot(5);
    color = i == 0 ? vec4(l.sun, 1.) : i == 1 ? vec4(l.sky, 1.) : i == 2 ? vec4(l.region, 1.) : i == 3 ? vec4(l.domain, l.day, l.low, 1.) : i == 4 ? vec4(l.zen, 1.) : i == 5 ? vec4(l.hor, 1.) : vec4(FOG_FORCE * (1. + rainStrength * 2.2 + k.g * 3. + k.b * 2. + w.g * 5. + l.low * .5));
}
