/*
 * Copyright (c) 2015 Kendanware
 *
 * Redistribution and use in source and binary forms, with or without
 * modification, are permitted provided that the following conditions are met:
 *
 * 1. Redistributions of source code must retain the above copyright notice, this
 *    list of conditions and the following disclaimer.
 *
 * 2. Redistributions in binary form must reproduce the above copyright notice,
 *    this list of conditions and the following disclaimer in the documentation
 *    and/or other materials provided with the distribution.
 *
 * 3. Neither the name of onegui, Kendanware nor the names of its
 *    contributors may be used to endorse or promote products derived from
 *    this software without specific prior written permission.
 *
 * THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS "AS IS"
 * AND ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE
 * IMPLIED WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE ARE
 * DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT HOLDER OR CONTRIBUTORS BE LIABLE
 * FOR ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR CONSEQUENTIAL
 * DAMAGES (INCLUDING, BUT NOT LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS OR
 * SERVICES; LOSS OF USE, DATA, OR PROFITS; OR BUSINESS INTERRUPTION) HOWEVER
 * CAUSED AND ON ANY THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY,
 * OR TORT (INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE
 * OF THIS SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.
 */
package com.kendanware.onegui.core;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;

import org.junit.Test;

import com.kendanware.onegui.core.GraphicsSettings.AlphaInterpolation;
import com.kendanware.onegui.core.GraphicsSettings.ImageInterpolation;
import com.kendanware.onegui.core.GraphicsSettings.Rendering;

public class GraphicsSettingsTest {

    private Graphics2D createGraphics() {
        return new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB).createGraphics();
    }

    @Test
    public void testDefaults() {
        final GraphicsSettings settings = new GraphicsSettings();

        assertTrue(settings.isAntialias());
        assertEquals(ImageInterpolation.BICUBIC, settings.getImageInterpolation());
        assertEquals(AlphaInterpolation.QUALITY, settings.getAlphaInterpolation());
        assertEquals(Rendering.QUALITY, settings.getRendering());
    }

    @Test
    public void testConstructorStoresValues() {
        final GraphicsSettings settings = new GraphicsSettings(false, ImageInterpolation.NEAREST_NEIGHBOR, AlphaInterpolation.SPEED,
                Rendering.DEFAULT);

        assertEquals(false, settings.isAntialias());
        assertEquals(ImageInterpolation.NEAREST_NEIGHBOR, settings.getImageInterpolation());
        assertEquals(AlphaInterpolation.SPEED, settings.getAlphaInterpolation());
        assertEquals(Rendering.DEFAULT, settings.getRendering());
    }

    @Test
    public void testNullImageInterpolation() {
        try {
            new GraphicsSettings(true, null, AlphaInterpolation.QUALITY, Rendering.QUALITY);
            fail("Expected NullPointerException");
        } catch (final NullPointerException e) {
            assertEquals("ImageInterpolation is null", e.getMessage());
        }
    }

    @Test
    public void testNullAlphaInterpolation() {
        try {
            new GraphicsSettings(true, ImageInterpolation.BICUBIC, null, Rendering.QUALITY);
            fail("Expected NullPointerException");
        } catch (final NullPointerException e) {
            assertEquals("AlphaInterpolation is null", e.getMessage());
        }
    }

    @Test
    public void testNullRendering() {
        try {
            new GraphicsSettings(true, ImageInterpolation.BICUBIC, AlphaInterpolation.QUALITY, null);
            fail("Expected NullPointerException");
        } catch (final NullPointerException e) {
            assertEquals("Rendering is null", e.getMessage());
        }
    }

    @Test
    public void testApplyDefaults() {
        final Graphics2D graphics = createGraphics();
        try {
            new GraphicsSettings().apply(graphics);

            assertEquals(RenderingHints.VALUE_ANTIALIAS_ON, graphics.getRenderingHint(RenderingHints.KEY_ANTIALIASING));
            assertEquals(RenderingHints.VALUE_INTERPOLATION_BICUBIC, graphics.getRenderingHint(RenderingHints.KEY_INTERPOLATION));
            assertEquals(RenderingHints.VALUE_RENDER_QUALITY, graphics.getRenderingHint(RenderingHints.KEY_RENDERING));
            assertEquals(RenderingHints.VALUE_ALPHA_INTERPOLATION_QUALITY,
                    graphics.getRenderingHint(RenderingHints.KEY_ALPHA_INTERPOLATION));
        } finally {
            graphics.dispose();
        }
    }

    @Test
    public void testApplyCustom() {
        final Graphics2D graphics = createGraphics();
        try {
            new GraphicsSettings(false, ImageInterpolation.NEAREST_NEIGHBOR, AlphaInterpolation.SPEED, Rendering.SPEED).apply(graphics);

            assertEquals(RenderingHints.VALUE_ANTIALIAS_OFF, graphics.getRenderingHint(RenderingHints.KEY_ANTIALIASING));
            assertEquals(RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR, graphics.getRenderingHint(RenderingHints.KEY_INTERPOLATION));
            assertEquals(RenderingHints.VALUE_RENDER_SPEED, graphics.getRenderingHint(RenderingHints.KEY_RENDERING));
            assertEquals(RenderingHints.VALUE_ALPHA_INTERPOLATION_SPEED, graphics.getRenderingHint(RenderingHints.KEY_ALPHA_INTERPOLATION));
        } finally {
            graphics.dispose();
        }
    }

    @Test
    public void testApplyBilinearAndDefaults() {
        final Graphics2D graphics = createGraphics();
        try {
            new GraphicsSettings(true, ImageInterpolation.BILINEAR, AlphaInterpolation.DEFAULT, Rendering.DEFAULT).apply(graphics);

            assertEquals(RenderingHints.VALUE_INTERPOLATION_BILINEAR, graphics.getRenderingHint(RenderingHints.KEY_INTERPOLATION));
            assertEquals(RenderingHints.VALUE_RENDER_DEFAULT, graphics.getRenderingHint(RenderingHints.KEY_RENDERING));
            assertEquals(RenderingHints.VALUE_ALPHA_INTERPOLATION_DEFAULT,
                    graphics.getRenderingHint(RenderingHints.KEY_ALPHA_INTERPOLATION));
        } finally {
            graphics.dispose();
        }
    }
}
