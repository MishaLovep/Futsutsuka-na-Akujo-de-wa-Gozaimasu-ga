#ifdef SHADOWS
uniform sampler2DShadow shadowtex1;
uniform mat4 shadowModelView, shadowProjection;
#endif
float warp(vec2 p) { return length(p) * .88 + .12; }
#ifdef SHADOWS
float sunlit(vec3 p, vec3 n, float ndl, float skylight) {
    float edge = smoothstep(shadowDistance * .75, shadowDistance * .96, length(p)), far_ = smoothstep(.8, .98, skylight);
    if (edge >= 1. || ndl <= 0.) return ndl <= 0. ? 0. : far_;
    vec3 q = p + n * (.05 + length(p) * .0045) ; vec3 s = (shadowProjection * (shadowModelView * vec4(q, 1.))).xyz; float w = warp(s.xy);
    s.xy /= w; s.z *= .25; s = s * .5 + .5; s.z -= .00022 * w * (2.2 - ndl) * (2048. / float(shadowMapResolution));
    float r = 0.;
#ifdef SOFT_SHADOWS
    float a = fract(52.9829189 * fract(dot(gl_FragCoord.xy, vec2(.06711056, .00583715)))) * 6.2832, k = 1.35 / float(shadowMapResolution); vec2 o = vec2(cos(a), sin(a)) * k;
    r = (texture(shadowtex1, vec3(s.xy + o, s.z)) + texture(shadowtex1, vec3(s.xy - o, s.z)) + texture(shadowtex1, vec3(s.xy + vec2(-o.y, o.x) * .6, s.z)) + texture(shadowtex1, vec3(s.xy - vec2(-o.y, o.x) * .6, s.z))) * .25;
#else
    r = texture(shadowtex1, s);
#endif
    return mix(r, far_, edge);
}
#else
float sunlit(vec3 p, vec3 n, float ndl, float skylight) { return smoothstep(.82, .97, skylight); }
#endif
