// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.material.internal

@InternalGraphicsResourceApi
const val SQUIRCLE_CORNER_DISTANCE = """
float squircleCornerDistance(float2 edgeDistance, float4 corner) {
    float2 q = 1.0 - edgeDistance / corner.xy;
    float2 excess = corner.zw;
    float2 power = pow(max(q, float2(1e-10)), excess);
    float field = dot(q * q, power) - 1.0;
    float2 gradient = ((2.0 + excess) * q * power) / max(corner.xy, float2(0.000001));
    return field / max(length(gradient), 0.000001);
}
"""
