/*
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 *
 * Liquid Glass AGSL shader ported from bilalgursen/liquid-glass (MIT License):
 *   Copyright (c) 2026 Bilal Abdullah Gürşen (https://github.com/bilalgursen/liquid-glass)
 *   Includes frosted/squircle material math from unzoid/liquid-glass:
 *   Copyright (c) 2026 Glass HQ, unzoid, ktiays (MIT License)
 */

package com.metrolist.shared.ui.components

import android.graphics.RenderEffect
import android.graphics.RuntimeShader
import android.graphics.Shader
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.node.GlobalPositionAwareModifierNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.node.invalidateDraw
import androidx.compose.ui.node.requireGraphicsContext
import androidx.compose.ui.platform.InspectorInfo
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * AGSL implementation of the frosted/hybrid/clear liquid glass face from
 * bilalgursen/liquid-glass (`engine.ts` + `glass-surface.tsx`).
 */
private const val LIQUID_GLASS_AGSL = """
uniform shader content;
uniform float2 resolution;
uniform float2 halfSize;
uniform float cornerRadius;
uniform float density;
uniform float dark;
uniform float intensity;
uniform float4 tint;
uniform float2 lightDir;
uniform float pressGlow;
uniform float2 pressCenter;
uniform float bendScale;

float2 squircleTurn(float s, float psi) {
    float from = 1.5707963 - 0.7853982 * s;
    if (s < 0.001 || psi <= from) return float2(1.0, 0.0);
    float span = 1.5707963 + atan(s) - from;
    float root = sqrt(1.0 + s * s);
    float m1 = s * root * span;
    float k1 = s * s * (-0.76417 + s * (0.00658 + s * (1.63745 - 0.77474 * s)));
    float k2 = s * s * (0.29963 + s * (-0.15395 + s * (0.60184 + 0.57503 * s)));
    float u = clamp((psi - from) / span, 0.0, 1.0);
    float v = 1.0 - u;
    float bump = u * u * v * v;
    float bumps = 2.0 * u * v * v - 2.0 * u * u * v;
    float at = 1.0 + u * u * ((3.0 - 2.0 * u) * (root - 1.0) + (u - 1.0) * m1) + k1 * bump + k2 * bump * u;
    float slope = u * (6.0 * v * (root - 1.0) + (3.0 * u - 2.0) * m1) + k1 * bumps + k2 * (bumps * u + bump);
    return float2(at, slope / span);
}

float squircle(float2 p, float2 b, float r) {
    float cr = min(r, min(b.x, b.y));
    float2 q = abs(p) - b + cr;
    float edge = max(q.x, q.y) - cr;
    if (cr < 0.001) return edge;
    float2 s = clamp(b / cr - 1.0, 0.0, 0.8125);
    float span = length(q);
    if (span < 0.0001 || q.y < -s.y * q.x || q.x < -s.x * q.y) return edge;
    float phi = atan(q.y, q.x);
    bool top = phi > 0.7853982;
    float2 turn = squircleTurn(top ? s.x : s.y, top ? phi : 1.5707963 - phi);
    float slope = turn.y / max(turn.x, 0.0001);
    return max((span - cr * turn.x) / sqrt(1.0 + slope * slope), edge);
}

float tabProfile(float within, float band) {
    float t = clamp(within / max(band, 0.0001), 0.0, 1.0);
    return 1.0 - sqrt(max(t * (2.0 - t), 0.0));
}

float faceCover(float d, float px) {
    return 1.0 - smoothstep(-0.8 * px, 0.8 * px, d);
}

float faceLine(float d, float width, float px) {
    float line = 7.0 * (faceCover(d - width * 0.173, px) + faceCover(d - width * 0.827, px))
               + 16.0 * faceCover(d - width * 0.5, px);
    return max(line / 30.0 - faceCover(d, px), 0.0);
}

float faceLuma(float3 c) {
    return dot(c, float3(0.2126, 0.7152, 0.0722));
}

float3 sampleClamped(float2 p) {
    return float3(content.eval(clamp(p, float2(0.5), resolution - float2(0.5))).rgb);
}

half4 main(float2 fragCoord) {
    float dpr = max(density, 0.5);
    float px = 1.0 / dpr;
    float2 bDp = max(halfSize / dpr, float2(1.0));
    float2 pDp = (fragCoord - halfSize) / dpr;
    float rDp = min(cornerRadius / dpr, min(bDp.x, bDp.y));

    float distDp = squircle(pDp, bDp, rDp);
    float cover = faceCover(distDp, px);
    if (cover <= 0.001) {
        return half4(0.0);
    }

    float e = 0.5;
    float2 grad = float2(
        squircle(pDp + float2(e, 0.0), bDp, rDp) - squircle(pDp - float2(e, 0.0), bDp, rDp),
        squircle(pDp + float2(0.0, e), bDp, rDp) - squircle(pDp - float2(0.0, e), bDp, rDp)
    );
    float2 n = grad / max(length(grad), 0.0001);

    float within = max(-distDp, 0.0);
    float halfMin = min(bDp.x, bDp.y);
    float shorter = max(halfMin * 2.0, 1.0);

    // Bezel refraction depth & pull (blend clear 0.36/1.3 -> frosted 0.25/1.0)
    float bezel = min(20.0, shorter * mix(0.36, 0.25, intensity));
    float pullMax = min(mix(1.3, 1.0, intensity), 120.0 / shorter) * halfMin * bendScale;
    float pull = pullMax * tabProfile(within, max(bezel, 1.0));
    float2 refractedPx = fragCoord - n * (pull * dpr);

    // Chromatic RGB split along the curved bezel rim
    float splitAmount = mix(0.26, 0.11, intensity);
    float parted = splitAmount * (pull / max(pullMax, 0.001));
    float3 frost;
    if (parted > 0.002) {
        float2 redPx = fragCoord - n * (pull * (1.0 - parted) * dpr);
        float2 bluePx = fragCoord - n * (pull * (1.0 + parted) * dpr);
        frost = float3(
            sampleClamped(redPx).r,
            sampleClamped(refractedPx).g,
            sampleClamped(bluePx).b
        );
    } else {
        frost = sampleClamped(refractedPx);
    }

    // Tone curve & saturation dampening from glass-surface.tsx (FROSTED / HYBRID)
    float more = intensity - 0.5;
    float luma = faceLuma(frost);
    float most = max(max(frost.r, frost.g), frost.b);
    float chroma = most - min(min(frost.r, frost.g), frost.b);
    float lift;
    float gain;
    float curve;
    float baseSat;
    if (dark > 0.5) {
        float range = 1.0 - 0.3 * more;
        lift = 30.0 / 255.0;
        gain = 0.62 * range;
        curve = 0.34 * range;
        baseSat = 1.3 * (1.0 - 0.4 * more);
    } else {
        float range = 1.0 - 0.5 * more;
        lift = clamp((128.0 / 255.0) * (1.0 + 0.5 * more), 0.0, 1.0);
        gain = 0.55 * range;
        curve = 0.06 * range;
        baseSat = 1.2 * (1.0 - 0.4 * more);
    }
    float sat = baseSat * (1.0 - 0.38 * smoothstep(0.12, 0.72, chroma));
    float3 toned = clamp(float3(lift + luma * (gain - curve * luma)) + (frost - luma) * sat, 0.0, 1.0);
    float toneMix = smoothstep(0.0, 0.35, intensity);
    float3 seen = mix(frost, toned, toneMix);

    // Optional coloured glass tint (preserves background luminosity)
    if (tint.a > 0.001) {
        float tintLuma = faceLuma(seen);
        seen = mix(seen, clamp(tint.rgb * (0.75 + 0.5 * tintLuma), 0.0, 1.0), tint.a);
    }

    // Directional rim light, bevel shade, and specular sheen (faceFinish)
    float2 from = lightDir / max(length(lightDir), 0.0001);
    float facing = dot(n, from);
    float flank = 1.0 - abs(facing);
    if (within < 18.0) {
        float bump = within < 7.0 ? smoothstep(0.0, 7.0, within) : 1.0 - smoothstep(7.0, 18.0, within);
        seen *= 1.0 - 0.019 * (max(facing, 0.0) * bump + flank * (1.0 - smoothstep(5.0, 17.0, within)));
        float shineBase = dark > 0.5 ? 0.275 * 1.5 : 0.198 * 1.5;
        float sheenBase = dark > 0.5 ? 0.0825 : 0.099;
        float directional = abs(facing * facing * facing) * (facing > 0.0 ? 2.8 : 0.6);
        seen += (1.0 - seen) * sheenBase * directional * max(1.0 - within / 6.0, 0.0);
        float rimLine = faceLine(-distDp, 1.02, px) / max(cover, 0.0001);
        seen = min(seen + shineBase * directional * rimLine, float3(1.0));
    }

    // Subtle warm caustic near the bottom inner edge (engine.ts)
    float causticBand = smoothstep(0.0, 1.0, 1.0 - within / min(14.0, halfMin));
    seen += float3(1.0, 0.92, 0.86) * causticBand * clamp(n.y, 0.0, 1.0) * 0.065;

    // Dark hairline just inside the rim for crisp glass separation on light/dark pages
    float hairAlpha = dark > 0.5 ? 0.46 : 0.38;
    float hairCap = dark > 0.5 ? 0.0 : 0.3;
    float hair = faceLine(-distDp - 0.2, 0.85, px) *
        min(hairAlpha * mix(hairCap, 1.0, 1.0 - abs(n.y)) / max(faceLuma(seen), 0.35), 0.34);
    seen *= (1.0 - hair);

    // Interactive press glow (GLOW + LIGHT)
    if (pressGlow > 0.001) {
        float2 pc = (fragCoord - pressCenter) / dpr;
        float spread = max(shorter * 1.1, 48.0);
        float falloff = max(1.0 - length(pc) / spread, 0.0);
        float glow = pressGlow * falloff * falloff;
        float gLuma = max(faceLuma(seen), 0.0001);
        seen *= pow(gLuma, 1.0 / (1.0 + glow * 0.45)) / gLuma;
        seen = mix(seen, float3(1.0), min(glow * 0.14, 0.22));
    }

    return half4(clamp(seen, 0.0, 1.0) * cover, cover);
}
"""

@Stable
actual class LiquidGlassBackdrop {
    actual val isSupported: Boolean
        get() = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

    internal var layer: GraphicsLayer? = null
    internal var positionInWindow: Offset = Offset.Zero
    internal var hasContent: Boolean = false
    private val observers = LinkedHashSet<() -> Unit>()

    internal fun register(observer: () -> Unit) {
        observers.add(observer)
    }

    internal fun unregister(observer: () -> Unit) {
        observers.remove(observer)
    }

    internal fun notifyUpdated() {
        if (observers.isEmpty()) return
        for (observer in observers.toList()) {
            observer()
        }
    }
}

actual fun Modifier.liquidGlassBackdropSource(
    backdrop: LiquidGlassBackdrop?,
    enabled: Boolean,
): Modifier {
    if (!enabled || backdrop == null || Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return this
    return this.then(LiquidGlassSourceElement(backdrop))
}

private data class LiquidGlassSourceElement(
    val backdrop: LiquidGlassBackdrop,
) : ModifierNodeElement<LiquidGlassSourceNode>() {
    override fun create(): LiquidGlassSourceNode = LiquidGlassSourceNode(backdrop)

    override fun update(node: LiquidGlassSourceNode) {
        node.updateBackdrop(backdrop)
    }

    override fun InspectorInfo.inspectableProperties() {
        name = "liquidGlassBackdropSource"
    }
}

private class LiquidGlassSourceNode(
    private var backdrop: LiquidGlassBackdrop,
) : Modifier.Node(),
    DrawModifierNode,
    GlobalPositionAwareModifierNode {
    private var ownedLayer: GraphicsLayer? = null

    fun updateBackdrop(next: LiquidGlassBackdrop) {
        if (backdrop !== next) {
            if (backdrop.layer === ownedLayer) {
                backdrop.layer = null
                backdrop.hasContent = false
            }
            backdrop = next
            backdrop.layer = ownedLayer
            invalidateDraw()
        }
    }

    override fun onGloballyPositioned(coordinates: LayoutCoordinates) {
        backdrop.positionInWindow = coordinates.positionInWindow()
    }

    override fun ContentDrawScope.draw() {
        val graphicsContext = requireGraphicsContext()
        val layer = ownedLayer ?: graphicsContext.createGraphicsLayer().also { ownedLayer = it }
        backdrop.layer = layer
        layer.record {
            this@draw.drawContent()
        }
        backdrop.hasContent = true
        drawLayer(layer)
        backdrop.notifyUpdated()
    }

    override fun onDetach() {
        ownedLayer?.let { layer ->
            if (backdrop.layer === layer) {
                backdrop.layer = null
                backdrop.hasContent = false
            }
            requireGraphicsContext().releaseGraphicsLayer(layer)
        }
        ownedLayer = null
    }
}

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
private class LiquidGlassEffectHolder(
    private val shader: RuntimeShader,
) {
    private var cachedEffect: RenderEffect? = null
    private var lastParams = FloatArray(15) { Float.NaN }

    fun get(
        widthPx: Float,
        heightPx: Float,
        cornerRadiusPx: Float,
        density: Float,
        isDark: Boolean,
        intensity: Float,
        tint: Color,
        blurRadiusPx: Float,
        bendScale: Float,
        pressGlow: Float,
        pressCenterX: Float,
        pressCenterY: Float,
    ): RenderEffect {
        val params =
            floatArrayOf(
                widthPx,
                heightPx,
                cornerRadiusPx,
                density,
                if (isDark) 1f else 0f,
                intensity,
                tint.red,
                tint.green,
                tint.blue,
                tint.alpha,
                blurRadiusPx,
                bendScale,
                pressGlow,
                pressCenterX,
                pressCenterY,
            )
        val cached = cachedEffect
        if (cached != null && params.contentEquals(lastParams)) return cached
        params.copyInto(lastParams)

        shader.setFloatUniform("resolution", widthPx.coerceAtLeast(1f), heightPx.coerceAtLeast(1f))
        shader.setFloatUniform("halfSize", widthPx * 0.5f, heightPx * 0.5f)
        shader.setFloatUniform("cornerRadius", cornerRadiusPx.coerceAtLeast(0f))
        shader.setFloatUniform("density", density.coerceAtLeast(0.5f))
        shader.setFloatUniform("dark", if (isDark) 1f else 0f)
        shader.setFloatUniform("intensity", intensity.coerceIn(0f, 1f))
        shader.setFloatUniform("tint", tint.red, tint.green, tint.blue, tint.alpha)
        shader.setFloatUniform("lightDir", -0.18f, -1.0f)
        shader.setFloatUniform("pressGlow", pressGlow.coerceIn(0f, 1f))
        shader.setFloatUniform("pressCenter", pressCenterX, pressCenterY)
        shader.setFloatUniform("bendScale", bendScale.coerceIn(0f, 2f))

        val shaderEffect = RenderEffect.createRuntimeShaderEffect(shader, "content")
        val result =
            if (blurRadiusPx >= 0.5f) {
                val blurEffect = RenderEffect.createBlurEffect(blurRadiusPx, blurRadiusPx, Shader.TileMode.CLAMP)
                RenderEffect.createChainEffect(shaderEffect, blurEffect)
            } else {
                shaderEffect
            }
        cachedEffect = result
        return result
    }
}

private fun resolveCornerRadiusPx(
    shape: Shape,
    size: Size,
    layoutDirection: LayoutDirection,
    density: Density,
): Float {
    val maxR = min(size.width, size.height) * 0.5f
    return when (val outline = shape.createOutline(size, layoutDirection, density)) {
        is Outline.Rounded -> {
            val r = outline.roundRect
            maxOf(
                r.topLeftCornerRadius.x,
                r.topRightCornerRadius.x,
                r.bottomLeftCornerRadius.x,
                r.bottomRightCornerRadius.x,
            ).coerceIn(0f, maxR)
        }

        is Outline.Rectangle -> 0f

        is Outline.Generic -> maxR
    }
}

@Composable
actual fun Modifier.liquidGlassSurface(
    shape: Shape,
    backdrop: LiquidGlassBackdrop?,
    isDark: Boolean,
    intensity: Float,
    tint: Color?,
    blurRadius: Dp,
    bendScale: Float,
    interactionSource: InteractionSource?,
): Modifier {
    val safeIntensity = intensity.coerceIn(0f, 1f)
    if (backdrop == null || Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
        return this.liquidGlassSheen(isDark = isDark, shape = shape, intensity = safeIntensity)
    }

    val density = LocalDensity.current
    val blurRadiusPx = with(density) { blurRadius.toPx() }.coerceAtLeast(0f)
    val resolvedTint = tint ?: Color.Transparent
    val isPressed = interactionSource?.collectIsPressedAsState()?.value == true
    val pressGlow by animateFloatAsState(
        targetValue = if (isPressed) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.85f, stiffness = 500f),
        label = "liquidGlassPressGlow",
    )

    return this
        .clip(shape)
        .then(
            LiquidGlassBackdropDrawElement(
                backdrop = backdrop,
                shape = shape,
                isDark = isDark,
                intensity = safeIntensity,
                tint = resolvedTint,
                blurRadiusPx = blurRadiusPx,
                bendScale = bendScale,
                pressGlow = pressGlow,
            ),
        )
}

private data class LiquidGlassBackdropDrawElement(
    val backdrop: LiquidGlassBackdrop,
    val shape: Shape,
    val isDark: Boolean,
    val intensity: Float,
    val tint: Color,
    val blurRadiusPx: Float,
    val bendScale: Float,
    val pressGlow: Float,
) : ModifierNodeElement<LiquidGlassBackdropDrawNode>() {
    override fun create(): LiquidGlassBackdropDrawNode =
        LiquidGlassBackdropDrawNode(backdrop, shape, isDark, intensity, tint, blurRadiusPx, bendScale, pressGlow)

    override fun update(node: LiquidGlassBackdropDrawNode) {
        node.updateParams(backdrop, shape, isDark, intensity, tint, blurRadiusPx, bendScale, pressGlow)
    }

    override fun InspectorInfo.inspectableProperties() {
        name = "liquidGlassSurface"
    }
}

private class LiquidGlassBackdropDrawNode(
    private var backdrop: LiquidGlassBackdrop,
    private var shape: Shape,
    private var isDark: Boolean,
    private var intensity: Float,
    private var tint: Color,
    private var blurRadiusPx: Float,
    private var bendScale: Float,
    private var pressGlow: Float,
) : Modifier.Node(),
    DrawModifierNode,
    GlobalPositionAwareModifierNode {
    private var selfPositionInWindow: Offset = Offset.Zero
    private var sliceLayer: GraphicsLayer? = null
    private val shaderHolder: Any? =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            runCatching { LiquidGlassEffectHolder(RuntimeShader(LIQUID_GLASS_AGSL)) }.getOrNull()
        } else {
            null
        }
    private val observer: () -> Unit = {
        if (isAttached) {
            invalidateDraw()
        }
    }

    fun updateParams(
        nextBackdrop: LiquidGlassBackdrop,
        nextShape: Shape,
        nextDark: Boolean,
        nextIntensity: Float,
        nextTint: Color,
        nextBlurRadiusPx: Float,
        nextBendScale: Float,
        nextPressGlow: Float,
    ) {
        if (backdrop !== nextBackdrop) {
            backdrop.unregister(observer)
            backdrop = nextBackdrop
            if (isAttached) backdrop.register(observer)
        }
        shape = nextShape
        isDark = nextDark
        intensity = nextIntensity
        tint = nextTint
        blurRadiusPx = nextBlurRadiusPx
        bendScale = nextBendScale
        pressGlow = nextPressGlow
        invalidateDraw()
    }

    override fun onAttach() {
        backdrop.register(observer)
    }

    override fun onDetach() {
        backdrop.unregister(observer)
        sliceLayer?.let { requireGraphicsContext().releaseGraphicsLayer(it) }
        sliceLayer = null
    }

    override fun onGloballyPositioned(coordinates: LayoutCoordinates) {
        val pos = coordinates.positionInWindow()
        if (pos != selfPositionInWindow) {
            selfPositionInWindow = pos
            invalidateDraw()
        }
    }

    override fun ContentDrawScope.draw() {
        val sourceLayer = backdrop.layer
        val width = size.width
        val height = size.height
        if (sourceLayer != null && backdrop.hasContent && width > 1f && height > 1f && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val offsetX = selfPositionInWindow.x - backdrop.positionInWindow.x
            val offsetY = selfPositionInWindow.y - backdrop.positionInWindow.y
            val graphicsContext = requireGraphicsContext()
            val layer = sliceLayer ?: graphicsContext.createGraphicsLayer().also { sliceLayer = it }
            layer.clip = true
            layer.record(size = IntSize(width.roundToInt().coerceAtLeast(1), height.roundToInt().coerceAtLeast(1))) {
                clipRect(0f, 0f, width, height) {
                    translate(left = -offsetX, top = -offsetY) {
                        drawLayer(sourceLayer)
                    }
                }
            }
            val effect =
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && shaderHolder is LiquidGlassEffectHolder) {
                    val cornerPx = resolveCornerRadiusPx(shape, size, layoutDirection, this)
                    shaderHolder
                        .get(
                            widthPx = width,
                            heightPx = height,
                            cornerRadiusPx = cornerPx,
                            density = density,
                            isDark = isDark,
                            intensity = intensity,
                            tint = tint,
                            blurRadiusPx = blurRadiusPx,
                            bendScale = bendScale,
                            pressGlow = pressGlow,
                            pressCenterX = width * 0.5f,
                            pressCenterY = height * 0.5f,
                        ).asComposeRenderEffect()
                } else if (blurRadiusPx >= 0.5f) {
                    RenderEffect
                        .createBlurEffect(blurRadiusPx, blurRadiusPx, Shader.TileMode.CLAMP)
                        .asComposeRenderEffect()
                } else {
                    null
                }
            layer.renderEffect = effect
            drawLayer(layer)
        } else if (tint.alpha > 0f) {
            drawRect(color = tint)
        }
        drawContent()
    }
}

@Composable
actual fun Modifier.liquidGlassShaderLayer(
    shape: Shape,
    isDark: Boolean,
    intensity: Float,
    tint: Color?,
    blurRadiusPx: Float,
    bendScale: Float,
    interactionSource: InteractionSource?,
): Modifier {
    val safeIntensity = intensity.coerceIn(0f, 1f)
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
        return this.clip(shape).liquidGlassSheen(isDark = isDark, shape = shape, intensity = safeIntensity)
    }

    val isPressed = interactionSource?.collectIsPressedAsState()?.value == true
    val pressGlow by animateFloatAsState(
        targetValue = if (isPressed) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.85f, stiffness = 500f),
        label = "liquidGlassLayerPressGlow",
    )
    val density = LocalDensity.current
    val layoutDirection = LocalLayoutDirection.current
    val resolvedTint = tint ?: Color.Transparent
    val holder =
        remember {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                runCatching { LiquidGlassEffectHolder(RuntimeShader(LIQUID_GLASS_AGSL)) }.getOrNull()
            } else {
                null
            }
        }

    return this
        .clip(shape)
        .graphicsLayer {
            val w = size.width
            val h = size.height
            if (w <= 1f || h <= 1f) {
                renderEffect = null
                return@graphicsLayer
            }
            renderEffect =
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && holder != null) {
                    val cornerPx = resolveCornerRadiusPx(shape, size, layoutDirection, density)
                    holder
                        .get(
                            widthPx = w,
                            heightPx = h,
                            cornerRadiusPx = cornerPx,
                            density = density.density,
                            isDark = isDark,
                            intensity = safeIntensity,
                            tint = resolvedTint,
                            blurRadiusPx = blurRadiusPx,
                            bendScale = bendScale,
                            pressGlow = pressGlow,
                            pressCenterX = w * 0.5f,
                            pressCenterY = h * 0.5f,
                        ).asComposeRenderEffect()
                } else if (blurRadiusPx >= 0.5f) {
                    RenderEffect
                        .createBlurEffect(blurRadiusPx, blurRadiusPx, Shader.TileMode.CLAMP)
                        .asComposeRenderEffect()
                } else {
                    null
                }
        }
}
