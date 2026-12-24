#version 330 compatibility
#include "/lib/settings.glsl"
#include "/lib/world.glsl"
uniform sampler2D colortex0, colortex1, depthtex0; in vec2 uv;
/* RENDERTARGETS: 0 */
layout(location = 0) out vec4 color;
vec3 view(vec2 p, float d) { vec4 q = gbufferProjectionInverse * vec4(vec3(p, d) * 2. - 1., 1.); return q.xyz / q.w; }
float grain() { return fract(52.9829189 * fract(dot(gl_FragCoord.xy, vec2(.06711056, .00583715)))); }

void main() {
    vec3 c = texture(colortex0, uv).rgb; float d = texture(depthtex0, uv).r;
#ifdef REFLECTIONS
    vec4 m = texture(colortex1, uv);
    if (m.r > .6 && d < 1. && isEyeInWater == 0) { // reflexo do que está na tela, em poucos passos que crescem
        vec3 p = view(uv, d), n; n.xz = m.gb * 2. - 1.; n.y = sqrt(max(1. - dot(n.xz, n.xz), .01)); n = mat3(gbufferModelView) * n; vec3 r = reflect(normalize(p), n), q = p + r * .15; float st = .45 + length(p) * .02; q += r * st * grain();
        for (int i = 0; i < 16; i++) {
            q += r * st; st *= 1.38; vec4 s = gbufferProjection * vec4(q, 1.); if (s.w <= 0.) break; vec3 z = s.xyz / s.w * .5 + .5; if (any(lessThan(z.xy, vec2(0))) || any(greaterThan(z.xy, vec2(1)))) break;
            float e = texture(depthtex0, z.xy).r; if (e >= 1.) continue; float gap = view(z.xy, e).z - q.z;
            if (gap > 0. && gap < st * 1.6 + .5) { vec2 b = smoothstep(vec2(0), vec2(.12), z.xy) * smoothstep(vec2(0), vec2(.12), 1. - z.xy); c = mix(c, texture(colortex0, z.xy).rgb, m.a * b.x * b.y * .92); break; }
        }
    }
#endif
#ifdef SUN_RAYS
    if (hasSkylight && isEyeInWater < 2) { // raios de sol: borra para longe do sol só onde se vê o céu
        vec4 s = gbufferProjection * vec4(shadowLightPosition, 1.);
        if (s.w > 0.) { Light l = lightNow(); vec2 o = s.xy / s.w * .5 + .5; float near_ = smoothstep(1.1, .1, length((o - uv) * vec2(viewWidth / viewHeight, 1.))) * smoothstep(1.4, .9, length(o - .5) * 2.);
            if (near_ > .01) { vec2 k = (o - uv) / 10., q = uv + k * grain(); float r = 0.; for (int i = 0; i < 10; i++, q += k) r += step(.99999, texture(depthtex0, clamp(q, .001, .999)).r); c += l.sun * r * .1 * near_ * near_ * (l.day > .5 ? .055 + l.low * .09 : .06) * (1. - rainStrength * .8) * (l.domain > .5 ? 1.6 : 1.); } }
    }
#endif
    color = vec4(c, 1.);
}
