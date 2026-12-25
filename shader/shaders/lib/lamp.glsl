// Luz do ambiente e das tochas. Sem sombras, ela é calculada nos cantos dos blocos, o que alivia muito a placa de vídeo.
#if !defined SHADOWS && !defined WATER && !defined WEATHER
#define CORNER_LIGHT
#endif
vec3 torchAt(vec2 m, vec3 p) { float b = max(m.x, max(float(max(heldBlockLightValue, heldBlockLightValue2)) / 15. - length(p) / 13., 0.)); return vec3(1., .54, .23) * (b * b * b * 1.55 + b * .06); }
vec3 ambientAt(vec2 m, vec3 n, vec3 sky) { float k = hasSkylight ? m.y * m.y : 1.; return sky * k * mix(.62, 1.08, n.y * .5 + .5) * (1. - .1 * abs(n.x)) + vec3(.012, .013, .018) * (1. + nightVision * 18. + screenBrightness) + ambientLight * .06; }
