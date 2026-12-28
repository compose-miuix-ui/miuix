// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.material.agsl

import top.yukonga.miuix.kmp.material.GlassShape
import top.yukonga.miuix.kmp.material.internal.InternalGraphicsResourceApi
import top.yukonga.miuix.kmp.material.setGlassSilhouetteUniforms

/** AGSL fragments shared by the material shaders. */
object MaterialAgsl {
    private const val TILE_SCALE = 1.5286649465560913f
    private const val FIT_4 = -0.7391197269f
    private const val FIT_3 = 2.4034927648f
    private const val FIT_2 = -2.4907319173f
    private const val FIT_1 = 0.4768708960f
    private const val FIT_0 = 0.4747847594f
    private const val MIN_SUPERCIRCLE_RADIUS = 0.5f

    private const val SILHOUETTE_UNIFORMS = """uniform float2 in_size;         // component size
uniform float4 in_radii;        // topLeft, topRight, bottomRight, bottomLeft
uniform float in_smoothing;     // 0 = circular corner, 1 = continuous corner"""

    private const val ROUNDED_BOX_SDF = """float roundedBoxSdf(float2 p, float2 b, float r) {
    float2 d = p - b + r;
    return min(max(d.x, d.y), 0.0) + length(max(d, float2(0.0))) - r;
}"""

    private const val PICK_RADIUS = """float pickRadius(float2 local, float2 b) {
    float top = (local.x < b.x) ? in_radii.x : in_radii.y;
    float bottom = (local.x < b.x) ? in_radii.w : in_radii.z;
    return min((local.y < b.y) ? top : bottom, min(b.x, b.y));
}"""

    /**
     * Silhouette distance field for the original rounded box and continuous corner blend.
     *
     * Provides `roundedBoxSdf`, `supercircleSdf`, `pickRadius`, `sdfShape` and `silhouetteSdf`
     * (negative inside the shape).
     */
    val SilhouetteSdf: String = """
$SILHOUETTE_UNIFORMS

$ROUNDED_BOX_SDF

float supercircleSdf(float2 off, float tile) {
    float2 q = max(float2(0.0), (float2(tile) + off) / tile);
    float hi = max(q.x, q.y);
    float ratio = (hi == 0.0) ? 0.0 : clamp(min(q.x, q.y) / hi, 0.0, 1.0);
    float fit = (((($FIT_4 * ratio + $FIT_3) * ratio + $FIT_2) * ratio + $FIT_1) * ratio + $FIT_0);
    float len = length(q);
    float distBase = (len + 1.0) - 1.0 / (1.0 - ratio * ratio * clamp(len, 0.0, 1.0) * fit);
    return min(max(tile + off.x, tile + off.y), 0.0) + tile * (distBase - 1.0);
}

$PICK_RADIUS

float sdfShape(float2 p, float2 b, float r) {
    float box = roundedBoxSdf(p, b, r);
    float minHalf = min(b.x, b.y);
    if (in_smoothing <= 0.001 || r < $MIN_SUPERCIRCLE_RADIUS || (minHalf - r) <= 1.0) {
        return box;
    }
    float tile = min($TILE_SCALE * r, minHalf);
    return mix(box, supercircleSdf(p - b, tile), in_smoothing);
}

// Distance to the silhouette from a point in component space. Negative inside.
float silhouetteSdf(float2 local) {
    float2 b = in_size * 0.5;
    return sdfShape(abs(local - b), b, pickRadius(local, b));
}
"""

    /**
     * Provides `silhouetteSdf(float2 local)` for the corner profile underlying [GlassShape].
     * Coordinates are relative to the component's top-left. The field is negative inside, zero
     * on the contour, and positive outside. Distances for smoothed corners are approximate.
     *
     * Bind the uniforms with [setGlassSilhouetteUniforms]. Use this fragment instead of
     * [SilhouetteSdf], not alongside it: both define `silhouetteSdf`.
     */
    val GlassSilhouetteSdf: String = """
$SILHOUETTE_UNIFORMS
uniform float4 in_topLeft;
uniform float4 in_topRight;
uniform float4 in_bottomRight;
uniform float4 in_bottomLeft;

$ROUNDED_BOX_SDF

$PICK_RADIUS

float silhouetteSdf(float2 local) {
    float2 b = in_size * 0.5;
    if (in_smoothing == 0.0) return roundedBoxSdf(abs(local - b), b, pickRadius(local, b));
    bool left = local.x < b.x;
    bool top = local.y < b.y;
    float4 corner = top ? (left ? in_topLeft : in_topRight) : (left ? in_bottomLeft : in_bottomRight);
    float2 edgeDistance = min(local, in_size - local);
    float box = -min(edgeDistance.x, edgeDistance.y);
    if (edgeDistance.x >= corner.x || edgeDistance.y >= corner.y) return box;
    if (max(edgeDistance.x, edgeDistance.y) < 0.0) box = length(edgeDistance);
    if (corner.x <= 0.0) return box;
    // Take the square root of the implicit field before subtracting one. The contour is
    // unchanged, and for circular corners the gradient normalization is then exact.
    float2 q = 1.0 - max(edgeDistance, float2(0.0)) / corner.xy;
    float2 halfExcess = corner.zw * 0.5;
    float2 power = pow(max(q, float2(1e-10)), halfExcess);
    float2 slope = ((1.0 + halfExcess) * power) / corner.xy;
    // Extend each term linearly past its side, before taking the length. This preserves the
    // value and slope at the side and still recovers the circle beyond both sides at zero excess.
    float2 terms = q * power + max(-edgeDistance, float2(0.0)) * slope;
    float radial = length(terms);
    if (radial == 0.0) return box;
    float d = (radial - 1.0) / length((terms / radial) * slope);
    // The enclosing box bounds both interior depth at the tangent and exterior shadow reach.
    return max(d, box);
}
"""

    /**
     * Rim curvature and directional lighting along the silhouette field.
     *
     * Provides `luma`, `smooth5Map`, `edgeCurve`, `edgeCurveSlope`, `sdfGradient`, `liftToward`,
     * `dynamicAdd`, `lightFalloff` and `rimLighten`.
     */
    val RimLighting: String = """
const float3 kLumaWeights = float3(0.2126, 0.7152, 0.0722);

float luma(float3 color) {
    return dot(color, kLumaWeights);
}

float smooth5Map(float t) {
    t = clamp(mix(0.5, 1.0, t), 0.0, 1.0);
    t = t * t * t * (t * (t * 6.0 - 15.0) + 10.0);
    return (t - 0.5) * 2.0;
}

// Depth 0 at the silhouette, 1 once the surface is flat. `p` shapes how fast it gets there.
float edgeCurve(float x, float p) {
    if (x >= 0.85) return 1.0;
    float c = smooth5Map(sqrt(clamp(x, 0.0, 1.0)));
    return 1.0 - pow(1.0 - c, p);
}

// Slope of `edgeCurve` in `x`.
//
// The rim profile is differentiated in closed form. A one-pixel step would be a sixth of the band
// on the downscaled layer this pass runs on, and a step that coarse averages the turn away: the
// tilt it reports inside the band comes out several times the real one, and the rim reads as a dome
// rather than an edge.
float edgeCurveSlope(float x, float p) {
    if (x >= 0.85) return 0.0;
    float t = sqrt(clamp(x, 0.000001, 1.0));
    float u = 0.5 + 0.5 * t;
    float um = u - 1.0;
    float c = smooth5Map(t);
    // d(smooth5Map(sqrt x))/dx, the quintic's derivative carried through the square root.
    float slope = 15.0 * u * u * um * um / t;
    return p * pow(max(1.0 - c, 0.0), p - 1.0) * slope;
}

// Direction the distance field grows in: a unit vector pointing out of the shape. The unshaped
// field is locally a plane, so a half-pixel difference reads it exactly.
float2 sdfGradient(float2 local) {
    float dx = silhouetteSdf(local + float2(0.5, 0.0)) - silhouetteSdf(local - float2(0.5, 0.0));
    float dy = silhouetteSdf(local + float2(0.0, 0.5)) - silhouetteSdf(local - float2(0.0, 0.5));
    float2 gradient = float2(dx, dy);
    float length2d = length(gradient);
    return (length2d < 0.0001) ? float2(0.0) : gradient / length2d;
}

// Lifts a colour toward white without clipping: the gain is applied around a luminance-dependent
// pivot, so bright pixels move less than dark ones.
float3 liftToward(float3 color, float amount) {
    float v = luma(color);
    float w = smoothstep(0.0, 0.5, v);
    float k = mix(1.0 - v, v, w);
    float gain = 1.0 + smoothstep(0.0, 1.0, amount) * mix(0.75, 0.4, w);
    return (color + k) * gain - k;
}

float dynamicAdd(float3 color) {
    float toWhite = smoothstep(0.2, 1.0, distance(float3(1.0), color));
    return mix(0.8, mix(0.2, 1.0, toWhite), luma(color));
}

// acos is not worth its cost here; this is the usual sqrt-based polynomial fit.
float lightFalloff(float3 normal, float3 direction, float intensity, float angleRange) {
    float dp = dot(normal, direction);
    float d = clamp(dp, -1.0, 1.0);
    float u = 1.0 - d;
    float positive = sqrt(u) * (u * (u * 0.04587603 + 0.10884186) + 1.41502593);
    float angle = (d < 0.0) ? (3.14159265 - positive) : positive;
    return max(dp, 0.0) * max(intensity * (1.0 - angle / max(angleRange, 0.0001)), 0.0);
}

// How much light the rim carries where neither directional light reaches. Calibrated so the sides
// between the two lit arcs come out about a dozen levels above the surface.
const float kEdgeAmbient = 0.24;

// How much of the rim band the light rides, measured from the silhouette inward. The band itself
// is what bends the refraction ray; the highlight drawn on it is a hairline.
const float kRimBandFraction = 0.33;

// How far the two lights lift a surface of `color`, in `[0, 1]`. The second light points the
// opposite way in x and y, so one direction lights both sides of the shape.
float rimLighten(float3 normal, float4 lightDir, float2 amounts, float3 color) {
    float3 lit = float3(normal.x, -normal.y, normal.z);
    float primary = lightFalloff(lit, lightDir.xyz, amounts.x, lightDir.w);
    float opposite = lightFalloff(lit, lightDir.xyz * float3(-1.0, -1.0, 1.0), amounts.y, lightDir.w);
    // Two opposed lights alone leave two lit arcs and two dark ones. An ambient term proportional
    // to how far the rim has turned away from the viewer joins them up.
    float edgeFactor = clamp(length(lit.xy), 0.0, 1.0);
    float raw = clamp(primary + opposite + kEdgeAmbient * edgeFactor, 0.0, 1.0) * dynamicAdd(color);
    raw = pow(clamp(raw, 0.0, 1.0), 0.85);
    // A soft knee, tighter over a bright backdrop: full light lifts the rim about half way, never
    // to white. Without it the whole edge band clips and the hairline has nothing left to sit on.
    float knee = mix(1.0, 0.7, smoothstep(0.0, 0.5, luma(color)));
    return raw / (raw + knee);
}

// The steepest the bevel is allowed to get, as a rise over a run.
//
// The closed-form slope runs to the thousands at the silhouette, which stands the normal on end and
// hands both lights everything they can take. The cap keeps the highlight a hairline.
const float kMaxBevelSlope = 1.7;
"""

    /**
     * Achromatic triangular-PDF hash dither in premultiplied colour space.
     *
     * Provides `applyHashDither(half4 color, float2 xy, float coeff)`. Applies the same scalar
     * triangular offset in `[-coeff, +coeff]` across R/G/B so neutral surfaces never pick up
     * chromatic speckles.
     */
    @InternalGraphicsResourceApi
    val HashDither: String = """
half4 applyHashDither(half4 color, float2 xy, float coeff) {
    if (color.a > 0.001) {
        float3 p3 = fract(float3(xy.xyx) * float3(0.1031, 0.1030, 0.0973));
        p3 += dot(p3, p3.yxz + 33.33);
        float2 h = fract((p3.xx + p3.yz) * p3.zy);
        half d = half((h.x + h.y - 1.0) * coeff * float(color.a));
        color.rgb = clamp(color.rgb + d, half3(0.0), half3(color.a));
    }
    return color;
}
"""
}
