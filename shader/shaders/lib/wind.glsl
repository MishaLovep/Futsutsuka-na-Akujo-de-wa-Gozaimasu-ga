// Vento nas plantas e ondas na água, com senos baratos. O mesmo deslocamento vale para a sombra.
vec3 sway(vec3 p, float amount, float t) {
    float g = .6 + .4 * sin(p.x * .11 + p.z * .07 + t * .7) + rainStrength * .9;
    return vec3(sin(p.x * .9 + p.y * .6 + t * 1.9) + .5 * sin(p.z * 1.7 + t * 3.1), .25 * sin(p.x + p.z + t * 2.3), sin(p.z * .8 + p.y * .5 + t * 1.6) + .5 * sin(p.x * 1.9 + t * 2.7)) * .038 * amount * g * WAVE_FORCE;
}
float swell(vec2 p, float t) { return sin(p.x * .55 + t * 1.1) * .5 + sin(p.y * .72 - t * 1.35) * .4 + sin((p.x + p.y) * 1.25 + t * 1.9) * .22; }
vec3 ripple(vec2 p, float t, float k) {
    vec2 g = vec2(cos(p.x * .55 + t * 1.1) * .275 + cos((p.x + p.y) * 1.25 + t * 1.9) * .275, -cos(p.y * .72 - t * 1.35) * -.288 + cos((p.x + p.y) * 1.25 + t * 1.9) * .275);
    g += vec2(cos(p.x * 3.1 - p.y * 1.7 + t * 2.6), cos(p.y * 3.7 + p.x * 1.3 - t * 2.2)) * .34 + vec2(sin(p.x * 6.7 + p.y * 4.1 + t * 3.7), sin(p.y * 7.3 - p.x * 3.9 + t * 3.3)) * .2;
    return normalize(vec3(-g.x * k, 1., -g.y * k));
}
