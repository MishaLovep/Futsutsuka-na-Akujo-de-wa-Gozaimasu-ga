// Nuvens em blocos, como as do jogo, desenhadas direto no céu: o raio anda de célula em célula até achar uma nuvem.
// O nublado vem da chuva, e a cor, do clima da região.
uniform sampler2D noisetex;
// O mapa vem pronto em tex/nuvens.png: cada ponto é uma célula, e o valor diz com quanto nublado ela aparece
bool puff(vec2 c, float cover) { return texelFetch(noisetex, ivec2(c) & 255, 0).r < cover; }

vec4 clouds(vec3 d, Light l) {
    if (!hasSkylight || l.domain > .5 || abs(d.y) < .03) return vec4(0);
    float a = (194. - cameraPosition.y) / d.y, b = (199.5 - cameraPosition.y) / d.y, t0 = max(min(a, b), 0.), t1 = max(a, b); if (t1 <= 0. || t0 > 1100.) return vec4(0);
    const float size = 13.; vec2 v = d.xz / size; v += vec2(lessThan(abs(v), vec2(1e-5))) * 1e-5; vec2 p = (cameraPosition.xz + vec2(frameTimeCounter * .9, 0.)) / size + v * t0, c = floor(p), s = sign(v), dt = abs(1. / v), tm = (c + max(s, 0.) - p) / v;
    float rain = rainStrength, thr = mix(.2, .8, rain), t = t0; int face = 0; bool hit = false;
    for (int i = 0; i < CLOUD_STEPS; i++) {
        if (puff(c, thr)) { hit = true; break; }
        if (tm.x < tm.y) { t = t0 + tm.x; tm.x += dt.x; c.x += s.x; face = 1; } else { t = t0 + tm.y; tm.y += dt.y; c.y += s.y; face = 2; }
        if (t > t1) break;
    }
    if (!hit || t > t1) return vec4(0);
    vec3 q = d * t; vec2 f = fract((cameraPosition.xz + q.xz + vec2(frameTimeCounter * .9, 0.)) / size) * 2. - 1., g = sign(f); float h = clamp((q.y + cameraPosition.y - 194.) / 5.5, 0., 1.), lit;
    if (face == 0) { // barriga ou topo, com a beirada mais clara onde a nuvem acaba
        float rim = max(puff(c + vec2(g.x, 0.), thr) ? 0. : smoothstep(.55, 1., abs(f.x)), puff(c + vec2(0., g.y), thr) ? 0. : smoothstep(.55, 1., abs(f.y))); lit = d.y > 0. ? .12 + rim * .42 : 1.;
    } else { vec3 n = face == 1 ? vec3(-s.x, 0., 0.) : vec3(0., 0., -s.y); lit = .4 + .3 * h + .3 * max(dot(n, l.dir), 0.); }
    vec3 k = l.sky * mix(1.25, 1.7, lit) + l.sun * mix(.08, .62, lit) + l.sun * pow(max(dot(d, l.dir), 0.), 10.) * .3; k = mix(k, k * .55, rain) * (1. - spot(5).b * .3);
#ifdef SEASON_GRADE
    vec4 cl = spot(4); k = mix(k, lin(cl.rgb) / max(lum(lin(cl.rgb)), .12) * lum(k), cl.a * mix(.35, .7, rain));
#endif
    return vec4(mix(k, airIn(d, l), smoothstep(250., 1000., t) * .75), mix(.86, .95, rain) * (1. - smoothstep(550., 1100., t)) * smoothstep(.03, .09, abs(d.y)));
}
