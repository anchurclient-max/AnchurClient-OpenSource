#version 330

// Anchur Client: Minecraft's glowing-outline pass, extended for Anchur ESP and Item Glow.
// Shapes painted with a Anchur colour carry a marker in their low colour bits:
//   red & 3 == 2, green & 3 == 1, blue & 3 == style (1 filled, 2 fade from the edges, 3 glow);
//   blue & 3 == 0 means an extra style 4 + ((red >> 2) & 3) * 4 + ((green >> 2) & 3):
//   4 snow, 5 fire, 6 pulse, 7 sparkle, 8 rainbow wave, 9 hologram, 10 electric, 11 double outline, 12 galaxy, 13 aura.
// Anything else (spectral arrows, the glowing effect, teams, the ESP "Outline" style) keeps the vanilla outline.

uniform sampler2D InSampler;

layout(std140) uniform SamplerInfo {
    vec2 OutSize;
    vec2 InSize;
};

// x = seconds (written every frame by Anchur Client, see ItemGlow)
layout(std140) uniform AnchurGlow {
    vec4 AnchurTime;
};

in vec2 texCoord;

out vec4 fragColor;

int viceStyle(vec4 c) {
    if (c.a < 0.5) return -1;
    ivec3 v = ivec3(round(c.rgb * 255.0));
    if ((v.r & 3) != 2 || (v.g & 3) != 1) return 0;
    int b = v.b & 3;
    if (b != 0) return b;
    int s = 4 + ((v.r >> 2) & 3) * 4 + ((v.g >> 2) & 3);
    return s <= 13 ? s : 3;
}

// The two box-blur passes that follow this one each add up ~2.5x the alpha (they sum samples without dividing
// alpha), so see-through values are pre-divided by 2.5 * 2.5 to come out at the intended strength.
const float K = 1.0 / 6.25;

const vec2 DIRS[8] = vec2[8](vec2(1.0, 0.0), vec2(0.7071, 0.7071), vec2(0.0, 1.0), vec2(-0.7071, 0.7071),
                             vec2(-1.0, 0.0), vec2(-0.7071, -0.7071), vec2(0.0, -1.0), vec2(0.7071, -0.7071));
// outside search rings (pixels): fine near the shape, coarser further out
const float RINGS[9] = float[9](1.0, 2.0, 3.0, 4.0, 5.0, 6.0, 8.0, 10.0, 12.0);

float hash21(vec2 p) {
    vec3 p3 = fract(vec3(p.xyx) * 0.1031);
    p3 += dot(p3, p3.yzx + 33.33);
    return fract((p3.x + p3.y) * p3.z);
}

float noise(vec2 p) {
    vec2 i = floor(p), f = fract(p);
    f = f * f * (3.0 - 2.0 * f);
    return mix(mix(hash21(i), hash21(i + vec2(1.0, 0.0)), f.x), mix(hash21(i + vec2(0.0, 1.0)), hash21(i + vec2(1.0, 1.0)), f.x), f.y);
}

vec3 hue(float h) {
    vec3 k = clamp(abs(fract(h + vec3(0.0, 2.0 / 3.0, 1.0 / 3.0)) * 6.0 - 3.0) - 1.0, 0.0, 1.0);
    return k * 0.85 + 0.15;
}

// little points in a grid of cells (snow flakes, sparkles, stars); move = how the grid drifts
float dots(vec2 p, float cell, float chance, vec2 move, float seed) {
    vec2 q = (p + move) / cell;
    vec2 id = floor(q);
    float h = hash21(id + seed);
    if (h < 1.0 - chance) return 0.0;
    vec2 o = (vec2(hash21(id + seed + 3.1), hash21(id + seed + 7.7)) - 0.5) * 0.55;
    float d = length(fract(q) - 0.5 - o) * cell;
    return 1.0 - smoothstep(0.5, 1.5, d);
}

float snow(vec2 p, float t) {
    float a = dots(p, 9.0, 0.30, vec2(sin(t * 0.8) * 5.0, t * 22.0), 1.0);
    a = max(a, dots(p, 13.0, 0.25, vec2(sin(t * 0.6 + 2.0) * 7.0, t * 14.0), 9.0) * 0.8);
    return a;
}

float sparkle(vec2 p, float t, float cell) {
    vec2 id = floor(p / cell);
    float tw = 0.5 + 0.5 * sin(t * 5.0 + hash21(id) * 40.0);
    return dots(p, cell, 0.28, vec2(0.0), 4.0) * tw * tw;
}

void main() {
    vec2 oneTexel = 1.0 / InSize;
    vec2 px = texCoord * InSize;
    float t = AnchurTime.x;
    vec4 center = texture(InSampler, texCoord);
    int style = viceStyle(center);

    if (style >= 1) {
        // inside a Anchur shape: how far is the shape's edge (up to 6 pixels)?
        float d = 7.0;
        for (int r = 1; r <= 6; r++) {
            for (int k = 0; k < 8; k++) {
                if (texture(InSampler, texCoord + DIRS[k] * oneTexel * float(r)).a < 0.5) d = min(d, float(r));
            }
            if (d < 7.0) break;
        }
        bool edge = d <= 1.0;
        vec3 col = center.rgb;
        float a;
        if (style == 1) a = edge ? 1.0 : 0.42 * K;                                                     // filled
        else if (style == 2) a = edge ? 1.0 : mix(0.9, 0.05, clamp((d - 1.0) / 5.0, 0.0, 1.0)) * K; // fade
        else if (style == 3) a = edge ? 0.9 * K : 0.28 * K;                                           // glow
        else if (style == 4) {                                                                        // snow
            float f = snow(px, t);
            col = mix(col, vec3(1.0), 0.35 + 0.65 * f);
            a = max(edge ? 0.8 * K : 0.25 * K, f * 0.9);
        } else if (style == 5) {                                                                      // fire
            float n = noise(vec2(px.x * 0.18, px.y * 0.12 - t * 4.0));
            col = mix(col, mix(vec3(1.0, 0.35, 0.05), vec3(1.0, 0.85, 0.3), n), 0.6);
            a = (edge ? 1.0 : 0.3 + 0.25 * n) * K;
        } else if (style == 6) {                                                                      // pulse
            float s = 0.5 + 0.5 * sin(t * 4.0);
            a = edge ? mix(0.35, 1.0, s) : (0.12 + 0.35 * s) * K;
        } else if (style == 7) {                                                                      // sparkle
            float s = sparkle(px, t, 7.0);
            col = mix(col, vec3(1.0), s * 0.7);
            a = max(edge ? 0.8 * K : 0.2 * K, s);
        } else if (style == 8) {                                                                      // rainbow wave
            col = hue(px.x / 240.0 + px.y / 360.0 - t * 0.35);
            a = edge ? 1.0 : 0.3 * K;
        } else if (style == 9) {                                                                      // hologram
            float line = step(mod(px.y + t * 25.0, 11.0), 4.0);
            float flick = 0.85 + 0.15 * step(0.5, hash21(vec2(floor(t * 12.0), 3.0)));
            col = mix(col, vec3(0.6, 1.0, 1.0), 0.25);
            a = (edge ? 1.0 : (0.12 * K + line * 0.45 * K)) * flick;
        } else if (style == 10) {                                                                     // electric
            float z = step(0.45, noise(px * 0.22 + vec2(t * 9.0, -t * 7.0)));
            col = mix(col, vec3(0.85, 0.95, 1.0), 0.4 * z);
            a = edge ? mix(0.25, 1.0, z) : 0.1 * K;
        } else if (style == 11) {                                                                     // double outline
            a = edge ? 1.0 : 0.06 * K;
        } else if (style == 12) {                                                                     // galaxy
            float s = max(sparkle(px, t * 0.6, 5.0), dots(px, 11.0, 0.2, vec2(t * 2.0, 0.0), 20.0) * 0.6);
            vec3 deep = mix(vec3(0.12, 0.02, 0.25), col * 0.5, 0.4) + vec3(0.1, 0.0, 0.2) * noise(px * 0.04 + t * 0.2);
            col = mix(deep, vec3(1.0), s);
            a = edge ? 1.0 : max(0.7 * K, s);
        } else {                                                                                      // aura
            float s = 0.75 + 0.25 * sin(t * 2.0);
            a = (edge ? 0.7 : 0.22) * K * s;
        }
        fragColor = vec4(col, a);
        return;
    }

    if (center.a < 0.5) {
        // just outside a Anchur shape: find the nearest Anchur pixel (up to 12 pixels away)
        float best = 99.0;
        vec3 col = vec3(0.0);
        int bs = 0;
        for (int i = 0; i < 9; i++) {
            float r = RINGS[i];
            for (int k = 0; k < 8; k++) {
                vec4 c = texture(InSampler, texCoord + DIRS[k] * oneTexel * r);
                int s = viceStyle(c);
                if (s >= 3) { best = r; col = c.rgb; bs = s; }
            }
            if (best < 99.0) break;
        }

        // fire: flames rise from any fire shape below this pixel
        float flame = 0.0;
        vec3 fcol = vec3(0.0);
        for (int i = 1; i <= 8; i++) {
            vec4 c = texture(InSampler, texCoord - vec2(0.0, oneTexel.y * float(i) * 2.5));
            if (viceStyle(c) == 5) {
                float dy = float(i) * 2.5;
                float n = noise(vec2(px.x * 0.16, px.y * 0.09 - t * 5.0));
                flame = clamp((1.0 - dy / 20.0) * (0.35 + n) - 0.15, 0.0, 1.0);
                fcol = mix(mix(c.rgb, vec3(1.0, 0.4, 0.05), 0.55), vec3(1.0, 0.9, 0.35), n * (1.0 - dy / 20.0));
                break;
            }
        }

        vec3 outCol = col;
        float a = 0.0;
        if (bs == 3 && best <= 7.0) a = pow(1.0 - (best - 1.0) / 7.0, 1.7) * 0.85 * K;          // glow halo
        else if (bs == 4) {                                                                         // snow
            float f = snow(px, t) * (1.0 - smoothstep(6.0, 12.0, best));
            outCol = mix(col, vec3(1.0), 0.5 + 0.5 * f);
            a = max(best <= 6.0 ? pow(1.0 - (best - 1.0) / 6.0, 1.7) * 0.6 * K : 0.0, f * 0.85);
        } else if (bs == 5 && best <= 4.0) a = (1.0 - (best - 1.0) / 4.0) * 0.6 * K;               // fire rim
        else if (bs == 6) {                                                                         // pulse
            float reach = 3.0 + 5.0 * (0.5 + 0.5 * sin(t * 4.0));
            if (best <= reach) a = pow(1.0 - (best - 1.0) / reach, 1.5) * 0.85 * K;
        } else if (bs == 7) {                                                                       // sparkle
            float s = sparkle(px, t, 7.0) * (1.0 - smoothstep(5.0, 11.0, best));
            outCol = mix(col, vec3(1.0), s * 0.7);
            a = max(best <= 5.0 ? pow(1.0 - (best - 1.0) / 5.0, 1.7) * 0.5 * K : 0.0, s);
        } else if (bs == 8 && best <= 7.0) {                                                        // rainbow wave
            outCol = hue(px.x / 240.0 + px.y / 360.0 - t * 0.35);
            a = pow(1.0 - (best - 1.0) / 7.0, 1.7) * 0.85 * K;
        } else if (bs == 9 && best <= 3.0) a = (1.0 - (best - 1.0) / 3.0) * 0.4 * K;               // hologram
        else if (bs == 10 && best <= 6.0) {                                                         // electric arcs
            float z = step(0.62, noise(px * 0.3 + vec2(-t * 11.0, t * 8.0)));
            outCol = mix(col, vec3(0.85, 0.95, 1.0), 0.5);
            a = z * (1.0 - (best - 1.0) / 6.0);
        } else if (bs == 11 && best >= 4.0 && best <= 5.0) a = 1.0;                                // second ring
        else if (bs == 12 && best <= 6.0) {                                                         // galaxy halo
            outCol = mix(col, vec3(0.5, 0.2, 1.0), 0.5);
            a = pow(1.0 - (best - 1.0) / 6.0, 1.7) * 0.6 * K;
        } else if (bs == 13) {                                                                      // aura
            float s = 0.75 + 0.25 * sin(t * 2.0);
            a = pow(1.0 - (best - 1.0) / 12.0, 1.3) * 0.95 * K * s;
        }

        float fa = flame * 0.75 * K;
        if (fa > a) {
            outCol = fcol;
            a = fa;
        }
        if (a > 0.0) {
            fragColor = vec4(outCol, a);
            return;
        }
    }

    // vanilla outline (Sobel edge)
    vec4 left = texture(InSampler, texCoord - vec2(oneTexel.x, 0.0));
    vec4 right = texture(InSampler, texCoord + vec2(oneTexel.x, 0.0));
    vec4 up = texture(InSampler, texCoord - vec2(0.0, oneTexel.y));
    vec4 down = texture(InSampler, texCoord + vec2(0.0, oneTexel.y));
    float leftDiff  = abs(center.a - left.a);
    float rightDiff = abs(center.a - right.a);
    float upDiff    = abs(center.a - up.a);
    float downDiff  = abs(center.a - down.a);
    float total = clamp(leftDiff + rightDiff + upDiff + downDiff, 0.0, 1.0);
    vec3 outColor = center.rgb * center.a + left.rgb * left.a + right.rgb * right.a + up.rgb * up.a + down.rgb * down.a;
    fragColor = vec4(outColor * 0.2, total);
}
